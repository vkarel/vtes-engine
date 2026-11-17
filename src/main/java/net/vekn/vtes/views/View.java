package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.exceptions.ValueFormatException;
import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.Conversions;

public abstract class View implements AttributeProvider {
    private final Game game;
    private final UUID entityId;
    private final List<View> attachedViews = new ArrayList<>();
    private final List<AttributeEffect> attributeEffects = new ArrayList<>();

    protected View(Game game, UUID entityId) {
        this.game = game;
        this.entityId = entityId;
        if (!typeAssert())
            throw new EntityException(game.id(), entityId, String.format("not of type %s", this.getClass().getName()));
    }

    public UUID id() {
        return entityId;
    }

    public EntityType type() {
        return getEntity().type();
    }

    void markDirty() {
        game.markDirty(entityId);
    }

    protected Game game() {
        return game;
    }

    public void set(String attribute, String value) {
        String current = get(attribute);
        if (!Objects.equals(current, value)) {
            getEntity().set(attribute, value);
            markDirty();
        }
    }

    public void set(String attribute, int value) {
        set(attribute, String.valueOf(value));
    }

    public void set(String attribute, boolean value) {
        set(attribute, String.valueOf(value));
    }

    public void set(String attribute, UUID value) {
        set(attribute, value != null ? value.toString() : null);
    }

    public <E extends Enum<E>> void set(String attribute, E value) {
        set(attribute, value != null ? value.name() : null);
    }

    public <U extends View> U as(Class<U> javaClass) {
        if (javaClass.isInstance(this)) {
            return javaClass.cast(this);
        }
        throw new EntityException(game.id(), entityId, String.format("Cannot cast to %s", javaClass.getName()));
    }

    public Region region() {
        return mandatoryEnum(Attributes.REGION, Region.class);
    }

    public void moveTo(Region region) {
        Objects.requireNonNull(region, "Region is null");
        set(Attributes.REGION, region);
    }

    public boolean isInPlay() {
        Region r = optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR || r == Region.IN_PLAY;
    }

    public boolean isContested() {
        return optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED
                || optionalBoolean(Attributes.CONTESTED, false);
    }

    public void contest() {
        moveTo(Region.CONTESTED);
        set(Attributes.CONTESTED, true);
    }

    public String cardId() {
        return mandatoryString(Attributes.CARD_ID);
    }

    public UUID ownerId() {
        return mandatoryId(Attributes.OWNER);
    }

    public UUID controllerId() {
        return mandatoryId(Attributes.CONTROLLER);
    }

    public abstract View owner();

    public abstract View controller();

    public List<View> attachedViews() {
        return Collections.unmodifiableList(attachedViews);
    }

    public Optional<UUID> attachedToId() {
        return optionalId(Attributes.ATTACHED_TO);
    }

    public Optional<View> attachedTo() {
        return attachedToId().map(game::getView);
    }

    public void attachView(View view) {
        Objects.requireNonNull(view, "View is null");
        view.set(Attributes.ATTACHED_TO, id());
        if (!attachedViews.contains(view)) {
            attachedViews.add(view);
        }
    }

    public void detachView(View view) {
        Objects.requireNonNull(view, "View is null");
        if (Optional.of(id()).equals(view.optionalId(Attributes.ATTACHED_TO))) {
            view.set(Attributes.ATTACHED_TO, (String) null);
        }
        attachedViews.remove(view);
    }

    public void addAttributeEffect(AttributeEffect effect) {
        Objects.requireNonNull(effect, "effect is null");
        this.attributeEffects.add(effect);
    }

    public void removeAttributeEffect(AttributeEffect effect) {
        this.attributeEffects.remove(effect);
    }

    public void clearAttributeEffects() {
        this.attributeEffects.clear();
    }

    public List<AttributeEffect> attributeEffects() {
        return Collections.unmodifiableList(attributeEffects);
    }

    public List<AttributeEffect> providedAttributeEffects(View host) {
        if (isContested()) {
            return List.of();
        }
        List<AttributeEffect> effects = new ArrayList<>(this.attributeEffects);
        Optional<String> cId = optionalString(Attributes.CARD_ID);
        if (cId.isPresent()) {
            Card card = game().cards().byId(cId.get());
            if (card != null) {
                effects.addAll(card.attributeEffects());
            }
        }
        return Collections.unmodifiableList(effects);
    }

    public List<AttributeEffect> allAttributeEffects() {
        if (isContested()) {
            return List.of();
        }
        List<AttributeEffect> all = new ArrayList<>(this.attributeEffects);
        for (View attached : attachedViews()) {
            all.addAll(attached.providedAttributeEffects(this));
        }
        return Collections.unmodifiableList(all);
    }

    public Value<String> value(String attribute) {
        return value(attribute, null);
    }

    public Value<String> value(String attribute, String defaultValue) {
        Objects.requireNonNull(attribute, "attribute is null");

        if (isContested()) {
            return Value.of(defaultValue, defaultValue != null ? "Contested (default value)" : null);
        }

        Value<String> current = resolveBaseValue(attribute, defaultValue);
        for (AttributeEffect effect : attributeEffects) {
            if (effect.appliesTo(attribute, this)) {
                current = effect.alter(current);
            }
        }
        for (View attached : attachedViews()) {
            for (AttributeEffect effect : attached.providedAttributeEffects(this)) {
                if (effect.appliesTo(attribute, this)) {
                    current = effect.alter(current);
                }
            }
        }
        return current;
    }

    public Value<Integer> integerValue(String attribute, int defaultValue) {
        Value<String> raw = value(attribute, String.valueOf(defaultValue));
        return raw.map(Conversions::toInteger);
    }

    public <E extends Enum<E>> Value<E> enumValue(String attribute, Class<E> enumClass) {
        return enumValue(attribute, enumClass, null);
    }

    public <E extends Enum<E>> Value<E> enumValue(String attribute, Class<E> enumClass, E defaultValue) {
        Objects.requireNonNull(enumClass, "enumClass is null");
        Value<String> raw = value(attribute, defaultValue != null ? defaultValue.name() : null);
        return raw.map(v -> v != null ? Conversions.toEnum(v, enumClass) : defaultValue);
    }

    public Value<Boolean> booleanValue(String attribute, boolean defaultValue) {
        Value<String> raw = value(attribute, String.valueOf(defaultValue));
        return raw.map(Boolean::valueOf);
    }

    private Value<String> resolveBaseValue(String attribute, String defaultValue) {
        String entityValue = getEntity().get(attribute);
        if (entityValue != null) {
            return Value.of(entityValue, "Entity attribute");
        }

        Optional<String> cId = optionalString(Attributes.CARD_ID);
        if (cId.isPresent()) {
            Card card = game().cards().byId(cId.get());
            if (card != null) {
                String cardValue = card.get(attribute);
                if (cardValue != null) {
                    String cardName = card.name() != null ? card.name() : cId.get();
                    return Value.of(cardValue, "Base from card " + cardName);
                }
            }
        }

        return Value.of(defaultValue, defaultValue != null ? "Default value" : null);
    }

    protected Entity getEntity() {
        return game.getEntity(entityId);
    }

    @Override
    public String get(String attribute) {
        return getEntity().get(attribute);
    }

    public Card card() {
        return game.cards().byId(cardId());
    }

    public List<GameActionDefinition> gameActions() {
        card().gameActions(game())
                .filter(ga -> false);
        return null;
    }

    private <T> T convert(String attribute, Function<String, T> converter) {
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            throw new EntityException(game.id(), entityId,
                    String.format("Conversion failed for attribute '%s'", attribute));
        }
        try {
            return converter.apply(raw);
        } catch (ValueFormatException e) {
            throw new EntityException(game.id(), entityId,
                    String.format("Conversion failed for attribute '%s'", attribute), e);
        }
    }

    private <T> Optional<T> convertOptional(String attribute, Function<String, T> converter) {
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(converter.apply(raw));
        } catch (ValueFormatException e) {
            throw new EntityException(game.id(), entityId,
                    String.format("Conversion failed for attribute '%s'", attribute), e);
        }
    }

    public String mandatoryString(String attribute) {
        return convert(attribute, Function.identity());
    }

    public Integer mandatoryInteger(String attribute) {
        return convert(attribute, Conversions::toInteger);
    }

    public UUID mandatoryId(String attribute) {
        return convert(attribute, Conversions::toId);
    }

    public <E extends Enum<E>> E mandatoryEnum(String attribute, Class<E> enumClass) {
        return convert(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    public Boolean mandatoryBoolean(String attribute) {
        return convert(attribute, Boolean::valueOf);
    }

    public Optional<String> optionalString(String attribute) {
        return convertOptional(attribute, Function.identity());
    }

    public Optional<Integer> optionalInteger(String attribute) {
        return convertOptional(attribute, Conversions::toInteger);
    }

    public Optional<UUID> optionalId(String attribute) {
        return convertOptional(attribute, Conversions::toId);
    }

    public <E extends Enum<E>> Optional<E> optionalEnum(String attribute, Class<E> enumClass) {
        return convertOptional(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    public Optional<Boolean> optionalBoolean(String attribute) {
        return convertOptional(attribute, Boolean::valueOf);
    }

    public String optionalString(String attribute, String defaultValue) {
        return optionalString(attribute).orElse(defaultValue);
    }

    public Integer optionalInteger(String attribute, int defaultValue) {
        return optionalInteger(attribute).orElse(defaultValue);
    }

    public UUID optionalId(String attribute, UUID defaultValue) {
        return optionalId(attribute).orElse(defaultValue);
    }

    public <E extends Enum<E>> E optionalEnum(String attribute, Class<E> enumClass, E defaultValue) {
        return optionalEnum(attribute, enumClass).orElse(defaultValue);
    }

    public Boolean optionalBoolean(String attribute, boolean defaultValue) {
        return optionalBoolean(attribute).orElse(defaultValue);
    }

    protected abstract boolean typeAssert();

    public void reconcile() {
        attachedViews.clear();
        game.views()
                .filter(view -> Optional.of(entityId).equals(view.optionalId(Attributes.ATTACHED_TO)))
                .forEach(attachedViews::add);
    }
}
