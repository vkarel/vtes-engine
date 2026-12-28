package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.utils.Conversions;

import java.util.*;

/**
 * Package-private collaborator owned by {@link View} via composition to manage
 * direct/provided {@link AttributeEffect} lists and execute the layered
 * attribute modifier evaluation pipeline (base value -&gt; direct effects -&gt;
 * card/merged-card effects -&gt; attached effects -&gt; extra effects -&gt;
 * global in-play card effects with re-entrancy cycle guard).
 */
final class AttributeEffectPipeline {

    private static final ThreadLocal<Set<String>> ACTIVE_GLOBAL_EVAL = ThreadLocal.withInitial(HashSet::new);
    private static final ThreadLocal<Boolean> CHECKING_EQUIP_FORBIDDEN = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private final View owner;
    private final List<AttributeEffect> directEffects = new ArrayList<>();

    /**
     * Constructs an attribute-effect pipeline for the given owning view.
     *
     * @param owner the owning view
     */
    AttributeEffectPipeline(View owner) {
        this.owner = owner;
    }

    /**
     * Registers a direct attribute effect on the owning view.
     *
     * @param effect the attribute effect to register
     */
    void add(AttributeEffect effect) {
        directEffects.add(effect);
    }

    /**
     * Removes a previously registered direct attribute effect from the owning view.
     *
     * @param effect the attribute effect to remove
     */
    void remove(AttributeEffect effect) {
        directEffects.remove(effect);
    }

    /**
     * Clears all direct attribute effects registered on the owning view.
     */
    void clear() {
        directEffects.clear();
    }

    /**
     * Returns an unmodifiable snapshot view of direct attribute effects registered
     * on the owning view.
     *
     * @return list of direct attribute effects
     */
    List<AttributeEffect> directEffects() {
        return Collections.unmodifiableList(directEffects);
    }

    /**
     * Returns the attribute effects provided by the owning view to a host view
     * (e.g. when attached). Returns an empty list if the owning view is out of play
     * or contested.
     *
     * @param host the host view receiving the effects
     * @return unmodifiable list of provided attribute effects
     */
    List<AttributeEffect> providedEffects(View host) {
        if (owner.isAnyContested()
                || (owner.optionalEnum(Attributes.REGION, Region.class, null) != null && !owner.isInPlay())
                || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(owner.game(), owner)) {
            return List.of();
        }
        if (host != null && isNonLocationEquipmentOwner() && isHostEquipmentForbidden(host)) {
            return List.of();
        }
        if (host != null && isRetainerSuppressedByHost(host)) {
            return List.of();
        }
        List<AttributeEffect> effects = new ArrayList<>();
        for (AttributeEffect effect : directEffects) {
            if (!effect.isGlobal() && effect.matchesEffectLevel(owner)) {
                effects.add(effect);
            }
        }
        owner.optionalCard().ifPresent(card -> {
            for (AttributeEffect effect : card.attributeEffects()) {
                if (!effect.isGlobal() && effect.matchesEffectLevel(owner)) {
                    effects.add(effect);
                }
            }
        });
        return Collections.unmodifiableList(effects);
    }

    private boolean isRetainerSuppressedByHost(View host) {
        Card card = owner.optionalCard().orElse(null);
        if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
            return false;
        }
        if (!card.isRetainerTorporActive()
                && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
            return true;
        }
        if (Boolean.TRUE.equals(CHECKING_EQUIP_FORBIDDEN.get())) {
            return false;
        }
        CHECKING_EQUIP_FORBIDDEN.set(Boolean.TRUE);
        try {
            return host.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value();
        } finally {
            CHECKING_EQUIP_FORBIDDEN.set(Boolean.FALSE);
        }
    }

    private boolean isNonLocationEquipmentOwner() {
        return owner.optionalCard()
                .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)) && !card.isLocation())
                .orElse(false);
    }

    private boolean isHostEquipmentForbidden(View host) {
        if (Boolean.TRUE.equals(CHECKING_EQUIP_FORBIDDEN.get())) {
            return false;
        }
        CHECKING_EQUIP_FORBIDDEN.set(Boolean.TRUE);
        try {
            if (host.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                    || host.booleanValue(Attributes.CANNOT_USE_EQUIPMENT, false).value()) {
                return true;
            }
            Game game = owner.game();
            return game.view().currentCombat()
                    .filter(combat -> combat.isCombatant(host.id()))
                    .map(combat -> combat.isEquipmentForbidden(host.id()))
                    .orElse(false);
        } finally {
            CHECKING_EQUIP_FORBIDDEN.set(Boolean.FALSE);
        }
    }

    /**
     * Returns an unmodifiable list of all attribute effects applicable to the
     * owning view, including direct effects and effects provided by attached views.
     *
     * @return list of all applicable attribute effects
     */
    List<AttributeEffect> allEffects() {
        if (owner.isAnyContested()) {
            return List.of();
        }
        List<AttributeEffect> all = new ArrayList<>(directEffects);
        for (View attached : owner.attachedViews()) {
            all.addAll(attached.providedAttributeEffects(owner));
        }
        return Collections.unmodifiableList(all);
    }

    /**
     * Evaluates the string value of an attribute through the full modifier pipeline.
     *
     * @param attribute    the attribute name, must not be null
     * @param defaultValue fallback value if absent
     * @return evaluated {@link Value}
     */
    Value<String> evaluate(String attribute, String defaultValue) {
        TraceContext.of(owner, "value")
                .argument("attribute", attribute)
                .requireNonNull(attribute, "attribute is null");

        Value<String> current = resolveBaseValue(attribute, defaultValue);
        if (owner.isAnyContested()) {
            return current;
        }
        for (AttributeEffect effect : directEffects) {
            if (effect.appliesTo(attribute, owner, owner)) {
                current = effect.alter(owner, current);
            }
        }
        if (!Attributes.HAND_SIZE.equals(attribute) && owner.isInPlay()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(owner.game(), owner)) {
            Card card = owner.optionalCard().orElse(null);
            if (card != null && (card.isVampire() || card.isAlly() || card.isImbued() || card.isLocation()
                    || owner.optionalBoolean(Attributes.SETS_CURSE_ALLY, false))) {
                current = applyCardEffects(card, attribute, current);
            }
            Card mergedCard = owner.optionalMergedCard().orElse(null);
            if (mergedCard != null) {
                current = applyCardEffects(mergedCard, attribute, current);
            }
        }
        List<View> attachedList = owner.attachedViews();
        if (Attributes.SECT.equals(attribute) && attachedList.size() > 1) {
            attachedList = attachedList.stream()
                    .sorted(Comparator.comparingInt(v -> v.optionalInteger(Attributes.ATTACHED_SEQUENCE, 0)))
                    .toList();
        }
        for (View attached : attachedList) {
            for (AttributeEffect effect : attached.providedAttributeEffects(owner)) {
                if (effect.appliesTo(attribute, attached, owner)) {
                    current = effect.alter(attached, owner, current);
                }
            }
        }
        for (AttributeEffect effect : owner.extraAttributeEffects()) {
            if (effect.appliesTo(attribute, owner, owner)) {
                current = effect.alter(owner, owner, current);
            }
        }
        return applyGlobalEffects(attribute, current);
    }

    /**
     * Evaluates an integer attribute through the modifier pipeline.
     *
     * @param attribute    the attribute name
     * @param defaultValue default integer value
     * @return evaluated integer {@link Value}
     */
    Value<Integer> evaluateInteger(String attribute, int defaultValue) {
        return evaluate(attribute, String.valueOf(defaultValue)).map(Conversions::toInteger);
    }

    /**
     * Evaluates an enum attribute through the modifier pipeline with a default value.
     *
     * @param <E>          the enum type
     * @param attribute    the attribute name
     * @param enumClass    the enum class, must not be null
     * @param defaultValue default enum constant
     * @return evaluated enum {@link Value}
     */
    <E extends Enum<E>> Value<E> evaluateEnum(String attribute, Class<E> enumClass, E defaultValue) {
        TraceContext context = TraceContext.of(owner, "enumValue")
                .argument("attribute", attribute)
                .argument("enumClass", enumClass)
                .argument("default", defaultValue)
                .requireNonNull(enumClass, "enumClass is null")
                .enter();
        try {
            Value<String> raw = evaluate(attribute, defaultValue != null ? defaultValue.name() : null);
            return raw.map(v -> v != null && !v.isBlank() ? Conversions.toEnum(v, enumClass) : defaultValue);
        } finally {
            context.leave();
        }
    }

    /**
     * Evaluates a boolean attribute through the modifier pipeline.
     *
     * @param attribute    the attribute name
     * @param defaultValue default boolean value
     * @return evaluated boolean {@link Value}
     */
    Value<Boolean> evaluateBoolean(String attribute, boolean defaultValue) {
        return evaluate(attribute, String.valueOf(defaultValue)).map(Boolean::valueOf);
    }

    private Value<String> applyCardEffects(Card card, String attribute, Value<String> current) {
        Value<String> result = current;
        for (AttributeEffect effect : card.attributeEffects()) {
            if (!effect.isGlobal()
                    && effect.matchesEffectLevel(owner)
                    && effect.appliesTo(attribute, owner, owner)) {
                result = effect.alter(owner, owner, result);
            }
        }
        return result;
    }

    private Value<String> applyGlobalEffects(String attribute, Value<String> current) {
        Game game = owner.game();
        if (game == null || game.cards() == null) {
            return current;
        }
        String evalKey = owner.id() + ":" + attribute;
        Set<String> active = ACTIVE_GLOBAL_EVAL.get();
        if (!active.add(evalKey)) {
            return current;
        }
        try {
            Value<String> result = current;
            List<View> providers = game.views().toList();
            for (View provider : providers) {
                if (!provider.isInPlay()) {
                    continue;
                }
                Card providerCard = provider.optionalCard().orElse(null);
                Card mergedCard = provider.optionalMergedCard().orElse(null);
                boolean hasMatchingPrimary = hasGlobalEffectFor(providerCard, attribute);
                boolean hasMatchingMerged = mergedCard != null
                        && (providerCard == null || !mergedCard.id().equals(providerCard.id()))
                        && hasGlobalEffectFor(mergedCard, attribute);
                if (!hasMatchingPrimary && !hasMatchingMerged) {
                    continue;
                }
                if (provider.isAnyContested()
                        || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)) {
                    continue;
                }
                if (hasMatchingPrimary) {
                    result = applyGlobalCardEffects(providerCard, attribute, provider, result);
                }
                if (hasMatchingMerged) {
                    result = applyGlobalCardEffects(mergedCard, attribute, provider, result);
                }
            }
            return result;
        } finally {
            active.remove(evalKey);
            if (active.isEmpty()) {
                ACTIVE_GLOBAL_EVAL.remove();
            }
        }
    }

    private static boolean hasGlobalEffectFor(Card card, String attribute) {
        if (card == null) {
            return false;
        }
        for (AttributeEffect effect : card.attributeEffects()) {
            if (effect.isGlobal() && attribute.equals(effect.attribute())) {
                return true;
            }
        }
        return false;
    }

    private Value<String> applyGlobalCardEffects(
            Card providerCard, String attribute, View provider, Value<String> current) {
        Value<String> result = current;
        for (AttributeEffect effect : providerCard.attributeEffects()) {
            if (effect.isGlobal()
                    && attribute.equals(effect.attribute())
                    && effect.appliesTo(attribute, provider, owner)) {
                result = effect.alter(provider, owner, result);
            }
        }
        return result;
    }

    private Value<String> resolveBaseValue(String attribute, String defaultValue) {
        String entityValue = owner.getEntity().get(attribute);
        if (entityValue != null) {
            return Value.of(entityValue, "Entity attribute");
        }

        Card card = owner.optionalCard().orElse(null);
        if (card != null) {
            String cardValue = card.get(attribute);
            Card mergedCard = owner.optionalMergedCard().orElse(null);
            if (mergedCard != null
                    && (Attributes.BLEED_AMOUNT.equals(attribute)
                    || Attributes.STRENGTH.equals(attribute)
                    || Attributes.INTERCEPT.equals(attribute)
                    || Attributes.STEALTH.equals(attribute))) {
                String mergedValue = mergedCard.get(attribute);
                if (mergedValue != null) {
                    int baseline = (Attributes.BLEED_AMOUNT.equals(attribute) || Attributes.STRENGTH.equals(attribute)) ? 1 : 0;
                    int topInt = cardValue != null
                            ? net.vekn.vtes.utils.Conversions.optionalInteger(cardValue).orElse(baseline)
                            : baseline;
                    int mergedInt = net.vekn.vtes.utils.Conversions.optionalInteger(mergedValue).orElse(baseline);
                    int combined = baseline + (topInt - baseline) + (mergedInt - baseline);
                    String cardName = card.name() != null ? card.name() : owner.optionalString(Attributes.CARD_ID).orElse("");
                    return Value.of(Integer.toString(combined), "Base from merged card " + cardName);
                }
            }
            if (cardValue != null) {
                String cardName = card.name() != null ? card.name() : owner.optionalString(Attributes.CARD_ID).orElse("");
                return Value.of(cardValue, "Base from card " + cardName);
            }
            if (mergedCard != null
                    && (Attributes.CANNOT_CALL_BLOOD_HUNT.equals(attribute)
                    || Card.SERAPH.equals(attribute)
                    || Card.BLACK_HAND.equals(attribute)
                    || Card.STERILE.equals(attribute)
                    || Card.SCARCE.equals(attribute)
                    || Card.BLOOD_CURSED.equals(attribute))) {
                String mergedValue = mergedCard.get(attribute);
                if (mergedValue != null) {
                    String mergedName = mergedCard.name() != null ? mergedCard.name() : mergedCard.id();
                    return Value.of(mergedValue, "Base from merged card " + mergedName);
                }
            }
        }

        return Value.of(defaultValue, defaultValue != null ? "Default value" : null);
    }
}
