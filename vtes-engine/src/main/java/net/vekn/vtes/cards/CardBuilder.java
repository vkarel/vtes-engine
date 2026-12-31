package net.vekn.vtes.cards;

import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.View;

import java.util.*;
import java.util.function.Predicate;

/**
 * Fluent builder for creating {@link Card} instances.
 */
public final class CardBuilder {
    private final Map<String, String> attributes = new LinkedHashMap<>();
    private final List<String> gameActionIds = new ArrayList<>();
    private final List<String> providedGameActionIds = new ArrayList<>();
    private final List<GameActionDefinition> definedGameActions = new ArrayList<>();
    private final List<ActionDefinition> definedActionDefinitions = new ArrayList<>();
    private final List<ActionEffectDefinition> definedActionEffectDefinitions = new ArrayList<>();
    private final List<ReferendumDefinition> definedReferendumDefinitions = new ArrayList<>();
    private final List<CombatEffectDefinition> definedCombatEffectDefinitions = new ArrayList<>();
    private WeaponDefinition weaponDefinition;
    private final List<PendingAction> pendingGameActions = new ArrayList<>();
    private final List<AttributeEffect> attributeEffects = new ArrayList<>();
    private final List<CrossTableBlockPredicate> crossTableBlockPredicates = new ArrayList<>();
    private final List<String> triggerIds = new ArrayList<>();
    private final List<TriggerDefinition> definedTriggers = new ArrayList<>();
    private final List<TriggerDefinitionBuilder> pendingTriggers = new ArrayList<>();
    private final List<CostModifier> costModifiers = new ArrayList<>();
    private final List<CostModifier.AlternateCostSource> alternateCostSources = new ArrayList<>();
    private final List<CostModifier.TitleContestCostModifier> titleContestCostModifiers = new ArrayList<>();
    private final List<CostModifier.RescueCostModifier> rescueCostModifiers = new ArrayList<>();
    private final List<CombatModifier> combatModifiers = new ArrayList<>();
    private final List<ReferendumModifier> referendumModifiers = new ArrayList<>();
    private final List<ActionModifier> actionModifiers = new ArrayList<>();
    private final List<CardPlayClanMatcher> cardPlayClanMatchers = new ArrayList<>();
    private Boolean implementedOverride;

    private record PendingAction(GameActionDefinitionBuilder builder, boolean provided) {
    }

    private CardBuilder() {
    }

    /**
     * Creates an empty card builder.
     *
     * @return a new builder
     */
    public static CardBuilder create() {
        return new CardBuilder();
    }

    /**
     * Creates a card builder initialized with a card ID.
     *
     * @param id the card ID
     * @return a new builder
     */
    public static CardBuilder create(String id) {
        return new CardBuilder().id(id);
    }

    /**
     * Sets the card ID.
     *
     * @param id card id
     * @return this builder
     */
    public CardBuilder id(String id) {
        attributes.put(Card.ID, id);
        return this;
    }

    /**
     * Sets the card name.
     *
     * @param name card name
     * @return this builder
     */
    public CardBuilder name(String name) {
        attributes.put(Card.NAME, name);
        return this;
    }

    /**
     * Sets the card type.
     *
     * @param type card type
     * @return this builder
     */
    public CardBuilder type(String type) {
        attributes.put(Card.TYPE, type);
        return this;
    }

    /**
     * Sets the card clan.
     *
     * @param clan card clan
     * @return this builder
     */
    public CardBuilder clan(Clan clan) {
        if (clan != null) {
            attributes.put(Card.CLAN, clan.displayName());
        }
        return this;
    }

    /**
     * Sets multiple allowed clans on a card requirement (e.g., {@code Tremere / Tremere antitribu}).
     *
     * @param first  first clan
     * @param second second clan
     * @param rest   any additional clans
     * @return this builder
     */
    public CardBuilder clan(Clan first, Clan second, Clan... rest) {
        StringBuilder sb = new StringBuilder();
        sb.append(first.displayName()).append(" / ").append(second.displayName());
        if (rest != null) {
            for (Clan c : rest) {
                if (c != null) {
                    sb.append(" / ").append(c.displayName());
                }
            }
        }
        attributes.put(Card.CLAN, sb.toString());
        return this;
    }

    /**
     * Sets the card clan by name.
     *
     * @param clan clan name
     * @return this builder
     */
    public CardBuilder clan(String clan) {
        attributes.put(Card.CLAN, clan);
        return this;
    }

    /**
     * Sets the card sect.
     *
     * @param sect card sect
     * @return this builder
     */
    public CardBuilder sect(Sect sect) {
        attributes.put(Card.SECT, sect.toString());
        return this;
    }

    /**
     * Sets multiple allowed sects on a library card requirement (e.g. {@code Independent or Anarch}).
     *
     * @param first  first sect
     * @param second second sect
     * @param rest   any additional sects
     * @return this builder
     */
    public CardBuilder sect(Sect first, Sect second, Sect... rest) {
        StringBuilder sb = new StringBuilder();
        sb.append(first.toString()).append(", ").append(second.toString());
        if (rest != null) {
            for (Sect s : rest) {
                sb.append(", ").append(s.toString());
            }
        }
        attributes.put(Card.SECT, sb.toString());
        return this;
    }

    /**
     * Sets the vampire title.
     *
     * @param title card title
     * @return this builder
     */
    public CardBuilder title(Title title) {
        attributes.put(Card.TITLE, title.toString());
        return this;
    }

    /**
     * Sets the localized title city.
     *
     * @param city title city
     * @return this builder
     */
    public CardBuilder city(String city) {
        attributes.put(Card.CITY, city);
        return this;
    }

    /**
     * Sets the crypt card grouping.
     *
     * @param group crypt group number
     * @return this builder
     */
    public CardBuilder group(int group) {
        attributes.put(Card.GROUP, Integer.toString(group));
        return this;
    }

    /**
     * Sets the crypt card grouping.
     *
     * @param group crypt group string
     * @return this builder
     */
    public CardBuilder group(String group) {
        attributes.put(Card.GROUP, group);
        return this;
    }

    /**
     * Sets minion base strength.
     *
     * @param strength base strength
     * @return this builder
     */
    public CardBuilder strength(int strength) {
        attributes.put(Card.STRENGTH, Integer.toString(strength));
        return this;
    }

    /**
     * Sets minion base bleed.
     *
     * @param bleed base bleed
     * @return this builder
     */
    public CardBuilder bleed(int bleed) {
        attributes.put(Card.BLEED, Integer.toString(bleed));
        return this;
    }

    /**
     * Sets the creature or card subtype (e.g. {@code Zombie}, {@code Ghoul}).
     *
     * @param subtype subtype name
     * @return this builder
     */
    /**
     * Appends a creature or card subtype (e.g. {@code Zombie}, {@code Ghoul}, {@code Mortal},
     * {@code Operation Antigen}) without overwriting previously added subtypes.
     *
     * @param subtype subtype name
     * @return this builder
     */
    public CardBuilder subtype(String subtype) {
        if (subtype == null || subtype.isBlank()) {
            return this;
        }
        String existing = attributes.get(Card.SUBTYPE);
        if (existing == null || existing.isBlank()) {
            attributes.put(Card.SUBTYPE, subtype.trim());
            return this;
        }
        for (String token : existing.split(",")) {
            if (token.trim().equalsIgnoreCase(subtype.trim())) {
                return this;
            }
        }
        attributes.put(Card.SUBTYPE, existing + ", " + subtype.trim());
        return this;
    }

    /**
     * Sets minion base stealth modifier.
     *
     * @param stealth base stealth
     * @return this builder
     */
    public CardBuilder stealth(int stealth) {
        attributes.put(Card.STEALTH, Integer.toString(stealth));
        return this;
    }

    /**
     * Sets minion base intercept modifier.
     *
     * @param intercept base intercept
     * @return this builder
     */
    public CardBuilder intercept(int intercept) {
        attributes.put(Card.INTERCEPT, Integer.toString(intercept));
        return this;
    }

    /**
     * Sets vampire base capacity.
     *
     * @param capacity vampire capacity
     * @return this builder
     */
    public CardBuilder capacity(int capacity) {
        attributes.put(Card.CAPACITY, Integer.toString(capacity));
        return this;
    }

    /**
     * Sets ally or retainer starting life.
     *
     * @param life starting life
     * @return this builder
     */
    public CardBuilder life(int life) {
        attributes.put(Card.LIFE, Integer.toString(life));
        return this;
    }

    /**
     * Adds a discipline and its level to the card.
     *
     * @param discipline discipline name
     * @param level      discipline proficiency level
     * @return this builder
     */
    public CardBuilder discipline(String discipline, DisciplineLevel level) {
        attributes.put(discipline, level.toString());
        return this;
    }

    /**
     * Parses and assigns disciplines from an abbreviation string (e.g. "dom PRE for").
     *
     * @param disciplines discipline abbreviation string
     * @return this builder
     */
    public CardBuilder disciplines(String disciplines) {
        if (disciplines != null && !disciplines.isBlank()) {
            DisciplineHelper.parse(disciplines).forEach(entry -> discipline(entry.discipline(), entry.level()));
        }
        return this;
    }

    /**
     * Adds a list of parsed discipline entries.
     *
     * @param disciplines list of discipline entries
     * @return this builder
     */
    public CardBuilder disciplines(List<DisciplineHelper.DisciplineEntry> disciplines) {
        if (disciplines != null) {
            disciplines.forEach(entry -> discipline(entry.discipline(), entry.level()));
        }
        return this;
    }

    /**
     * Sets the card blood cost.
     *
     * @param cost blood cost
     * @return this builder
     */
    public CardBuilder bloodCost(int cost) {
        attributes.put(Card.BLOOD_COST, Integer.toString(cost));
        return this;
    }

    /**
     * Sets the card blood cost.
     *
     * @param cost blood cost string
     * @return this builder
     */
    public CardBuilder bloodCost(String cost) {
        attributes.put(Card.BLOOD_COST, cost);
        return this;
    }

    /**
     * Sets the card pool cost.
     *
     * @param cost pool cost
     * @return this builder
     */
    public CardBuilder poolCost(int cost) {
        attributes.put(Card.POOL_COST, Integer.toString(cost));
        return this;
    }

    /**
     * Sets the card pool cost.
     *
     * @param cost pool cost string
     * @return this builder
     */
    public CardBuilder poolCost(String cost) {
        attributes.put(Card.POOL_COST, cost);
        return this;
    }

    /**
     * Sets the card conviction cost.
     *
     * @param cost conviction cost
     * @return this builder
     */
    public CardBuilder convictionCost(int cost) {
        attributes.put(Card.CONVICTION_COST, Integer.toString(cost));
        return this;
    }

    /**
     * Sets the card conviction cost.
     *
     * @param cost conviction cost string
     * @return this builder
     */
    public CardBuilder convictionCost(String cost) {
        attributes.put(Card.CONVICTION_COST, cost);
        return this;
    }

    /**
     * Marks the card as having a burn option.
     *
     * @return this builder
     */
    public CardBuilder burnOption() {
        return burnOption(true);
    }

    /**
     * Sets whether the card has a burn option.
     *
     * @param burnOption whether card has burn option
     * @return this builder
     */
    public CardBuilder burnOption(boolean burnOption) {
        attributes.put(Card.BURN_OPTION, Boolean.toString(burnOption));
        return this;
    }

    /**
     * Marks the card as banned.
     *
     * @return this builder
     */
    public CardBuilder banned() {
        return banned(true);
    }

    /**
     * Sets whether the card is banned.
     *
     * @param banned whether card is banned
     * @return this builder
     */
    public CardBuilder banned(boolean banned) {
        attributes.put(Card.BANNED, Boolean.toString(banned));
        return this;
    }

    /**
     * Associates an intrinsic self game action ID with the card.
     *
     * @param gameAction action definition ID, must not be null
     * @return this builder
     */
    public CardBuilder gameAction(String gameAction) {
        Objects.requireNonNull(gameAction, "gameAction is null");
        addUnique(this.gameActionIds, gameAction);
        return this;
    }

    /**
     * Registers a {@link GameActionDefinition} directly on the card as an intrinsic
     * self game action.
     *
     * @param definition action definition, must not be null
     * @return this builder
     */
    public CardBuilder gameAction(GameActionDefinition definition) {
        Objects.requireNonNull(definition, "definition is null");
        this.definedGameActions.add(definition);
        return gameAction(definition.id());
    }

    /**
     * Registers a {@link GameActionDefinitionBuilder} directly on the card as an
     * intrinsic self game action, defaulting missing ID and name from the card.
     *
     * @param builder action definition builder, must not be null
     * @return this builder
     */
    public CardBuilder gameAction(GameActionDefinitionBuilder builder) {
        Objects.requireNonNull(builder, "builder is null");
        this.pendingGameActions.add(new PendingAction(builder, false));
        return this;
    }

    /**
     * Associates a game action ID provided by this card while in play to
     * attached hosts or qualifying in-play permanents.
     *
     * @param gameAction provided action definition ID, must not be null
     * @return this builder
     */
    public CardBuilder providedGameAction(String gameAction) {
        Objects.requireNonNull(gameAction, "gameAction is null");
        addUnique(this.providedGameActionIds, gameAction);
        return this;
    }

    /**
     * Registers a {@link GameActionDefinition} provided by this card while in play
     * to attached hosts or qualifying in-play permanents.
     *
     * @param definition provided action definition, must not be null
     * @return this builder
     */
    public CardBuilder providedGameAction(GameActionDefinition definition) {
        Objects.requireNonNull(definition, "definition is null");
        this.definedGameActions.add(definition);
        return providedGameAction(definition.id());
    }

    /**
     * Registers a {@link GameActionDefinitionBuilder} provided by this card while in
     * play to attached hosts or qualifying in-play permanents, defaulting missing ID
     * and name from the card.
     *
     * @param builder provided action definition builder, must not be null
     * @return this builder
     */
    public CardBuilder providedGameAction(GameActionDefinitionBuilder builder) {
        Objects.requireNonNull(builder, "builder is null");
        builder.inPlayProvidedAbility();
        this.pendingGameActions.add(new PendingAction(builder, true));
        return this;
    }

    /**
     * Registers an ongoing {@link ActionDefinition} directly on the card.
     *
     * @param definition the ongoing action definition, must not be null
     * @return this builder
     */
    public CardBuilder actionDefinition(ActionDefinition definition) {
        this.definedActionDefinitions.add(Objects.requireNonNull(definition, "definition is null"));
        return this;
    }

    /**
     * Registers an {@link ActionEffectDefinition} directly on the card.
     *
     * @param definition the attached action effect definition, must not be null
     * @return this builder
     */
    public CardBuilder actionEffectDefinition(ActionEffectDefinition definition) {
        this.definedActionEffectDefinitions.add(Objects.requireNonNull(definition, "definition is null"));
        return this;
    }

    /**
     * Registers a {@link ReferendumDefinition} directly on the card.
     *
     * @param definition the referendum definition, must not be null
     * @return this builder
     */
    public CardBuilder referendumDefinition(ReferendumDefinition definition) {
        this.definedReferendumDefinitions.add(Objects.requireNonNull(definition, "definition is null"));
        return this;
    }

    /**
     * Adds an ongoing attribute effect provided by this card.
     *
     * @param effect the attribute effect
     * @return this builder
     */
    public CardBuilder attributeEffect(AttributeEffect effect) {
        Objects.requireNonNull(effect, "effect is null");
        this.attributeEffects.add(effect);
        return this;
    }

    /**
     * Adds a numeric delta attribute effect unconditionally.
     *
     * @param attribute target attribute
     * @param delta     numeric delta
     * @return this builder
     */
    public CardBuilder attributeEffect(String attribute, int delta) {
        return attributeEffect(attribute, delta, null, null);
    }

    /**
     * Adds a numeric delta attribute effect scoped to a play-mode effect level.
     *
     * @param attribute   target attribute
     * @param delta       numeric delta
     * @param effectLevel required effect level marker on the card entity, or {@code null}
     * @return this builder
     */
    public CardBuilder attributeEffect(String attribute, int delta, String effectLevel) {
        return attributeEffect(attribute, delta, null, effectLevel);
    }

    /**
     * Adds a numeric delta attribute effect conditionally.
     *
     * @param attribute target attribute
     * @param delta     numeric delta
     * @param condition predicate condition on host view
     * @return this builder
     */
    public CardBuilder attributeEffect(String attribute, int delta, Predicate<View> condition) {
        return attributeEffect(attribute, delta, condition, null);
    }

    /**
     * Adds a numeric delta attribute effect conditionally and scoped to an effect level.
     *
     * @param attribute   target attribute
     * @param delta       numeric delta
     * @param condition   predicate condition on host view, or {@code null}
     * @param effectLevel required effect level marker on the card entity, or {@code null}
     * @return this builder
     */
    public CardBuilder attributeEffect(String attribute, int delta, Predicate<View> condition, String effectLevel) {
        String cardName = attributes.get(Card.NAME);
        String signed = delta >= 0 ? "+" + delta : String.valueOf(delta);
        String desc = cardName != null ? signed + " from " + cardName : signed;
        return attributeEffect(NumericAttributeEffect.delta(attribute, delta, desc, condition, effectLevel));
    }

    /**
     * Adds an enum override attribute effect unconditionally.
     *
     * @param <E>       enum type
     * @param attribute target attribute
     * @param enumValue new enum value
     * @return this builder
     */
    public <E extends Enum<E>> CardBuilder attributeEffect(String attribute, E enumValue) {
        return attributeEffect(attribute, enumValue, null, null);
    }

    /**
     * Adds an enum override attribute effect scoped to a play-mode effect level.
     *
     * @param <E>         enum type
     * @param attribute   target attribute
     * @param enumValue   new enum value
     * @param effectLevel required effect level marker on the card entity, or {@code null}
     * @return this builder
     */
    public <E extends Enum<E>> CardBuilder attributeEffect(String attribute, E enumValue, String effectLevel) {
        return attributeEffect(attribute, enumValue, null, effectLevel);
    }

    /**
     * Adds an enum override attribute effect conditionally.
     *
     * @param <E>       enum type
     * @param attribute target attribute
     * @param enumValue new enum value
     * @param condition predicate condition on host view
     * @return this builder
     */
    public <E extends Enum<E>> CardBuilder attributeEffect(String attribute, E enumValue, Predicate<View> condition) {
        return attributeEffect(attribute, enumValue, condition, null);
    }

    /**
     * Adds an enum override attribute effect conditionally and scoped to an effect level.
     *
     * @param <E>         enum type
     * @param attribute   target attribute
     * @param enumValue   new enum value
     * @param condition   predicate condition on host view, or {@code null}
     * @param effectLevel required effect level marker on the card entity, or {@code null}
     * @return this builder
     */
    public <E extends Enum<E>> CardBuilder attributeEffect(
            String attribute,
            E enumValue,
            Predicate<View> condition,
            String effectLevel) {
        String cardName = attributes.get(Card.NAME);
        String desc = attribute + " set to " + enumValue +
                (cardName != null ? " by " + cardName : "");
        return attributeEffect(EnumAttributeEffect.set(attribute, enumValue, desc, condition, effectLevel));
    }

    /**
     * Adds a constant string override attribute effect unconditionally (for example, granting a
     * city name via {@link net.vekn.vtes.views.Attributes#CITY} on title cards).
     *
     * @param attribute target attribute name, must not be null
     * @param value     string value to set, must not be null
     * @return this builder
     */
    public CardBuilder attributeEffect(String attribute, String value) {
        return attributeEffect(attribute, value, null);
    }

    /**
     * Adds a constant string override attribute effect conditionally.
     *
     * @param attribute target attribute name, must not be null
     * @param value     string value to set, must not be null
     * @param condition optional predicate condition on host view, may be {@code null}
     * @return this builder
     */
    public CardBuilder attributeEffect(String attribute, String value, Predicate<View> condition) {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(value, "value is null");
        String cardName = attributes.get(Card.NAME);
        String desc = attribute + " set to " + value
                + (cardName != null ? " by " + cardName : "");
        return attributeEffect(new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public boolean test(View host) {
                return condition == null || condition.test(host);
            }

            @Override
            public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                return current != null
                        ? current.alter(value, desc)
                        : net.vekn.vtes.views.Value.of(value, desc);
            }
        });
    }

    /**
     * Adds an ongoing attribute effect increasing a vampire's discipline proficiency by one level.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return this builder
     */
    public CardBuilder disciplineEffect(String discipline) {
        Objects.requireNonNull(discipline, "discipline is null");
        return attributeEffect(StandardGameActions.disciplineLevelEffect(discipline, attributes.get(Card.NAME)));
    }

    /**
     * Adds the ongoing attribute effects for a Discipline Master card (one increasing
     * {@code discipline} by one level, and for non-Maleficia/non-Striga cards one increasing
     * capacity by 1).
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return this builder
     */
    public CardBuilder disciplineMasterEffects(String discipline) {
        Objects.requireNonNull(discipline, "discipline is null");
        this.attributes.put(net.vekn.vtes.views.Attributes.DISCIPLINE_CARD, "true");
        disciplineMaster(discipline);
        for (AttributeEffect effect : StandardGameActions.disciplineMasterEffects(discipline, attributes.get(Card.NAME))) {
            attributeEffect(effect);
        }
        return this;
    }

    /**
     * Adds the ongoing attribute effects for a non-Discipline Master card that grants a skill level
     * (such as {@code Maleficia} {@code 101149} or {@code Striga} — explicitly marked
     * {@code "(not a Discipline)"}), without setting {@link Card#DISCIPLINE_MASTER} or
     * {@link net.vekn.vtes.views.Attributes#DISCIPLINE_CARD}.
     *
     * @param skill the 3-letter skill code (e.g., {@code "mal"}), must not be null
     * @return this builder
     */
    public CardBuilder nonDisciplineSkillMasterEffects(String skill) {
        Objects.requireNonNull(skill, "skill is null");
        for (AttributeEffect effect : StandardGameActions.disciplineMasterEffects(skill, attributes.get(Card.NAME))) {
            attributeEffect(effect);
        }
        return this;
    }

    /**
     * Marks this card as playable only once per game (recorded on play and cancellation per
     * {@code [ANK 20190104]}).
     *
     * @return this builder
     */
    public CardBuilder oncePerGame() {
        this.attributes.put(net.vekn.vtes.views.Attributes.ONCE_PER_GAME, "true");
        return this;
    }

    /**
     * Marks this card as playable only once per turn (recorded on play and cancellation per
     * {@code [ANK 20190104]}).
     *
     * @return this builder
     */
    public CardBuilder oncePerTurn() {
        this.attributes.put(net.vekn.vtes.views.Attributes.ONCE_PER_TURN, "true");
        return this;
    }

    /**
     * Sets whether this card is unique.
     *
     * @param unique uniqueness status
     * @return this builder
     */
    public CardBuilder unique(boolean unique) {
        this.attributes.put(Card.UNIQUE, String.valueOf(unique));
        return this;
    }

    /**
     * Marks the card as unique.
     *
     * @return this builder
     */
    public CardBuilder unique() {
        return unique(true);
    }

    /**
     * Marks the card as non-unique.
     *
     * @return this builder
     */
    public CardBuilder nonUnique() {
        return unique(false);
    }

    /**
     * Declares that this permanent uses counters stored in {@code counterAttribute} (e.g.,
     * {@link net.vekn.vtes.views.Attributes#COUNTERS}, {@link net.vekn.vtes.views.Attributes#BLOOD},
     * or {@link net.vekn.vtes.views.Attributes#POOL}) so counter-adding effects such as
     * {@code Church of the Order of St. Blaise} ({@code 100347}) can target it even when at {@code 0}.
     *
     * @param counterAttribute the serialized counter attribute name, must not be null or blank
     * @return this builder
     */
    public CardBuilder usesCounters(String counterAttribute) {
        Objects.requireNonNull(counterAttribute, "counterAttribute is null");
        this.attributes.put(net.vekn.vtes.views.Attributes.CARD_COUNTER_ATTRIBUTE, counterAttribute);
        return this;
    }

    /**
     * Declares that this permanent uses generic counters stored in
     * {@link net.vekn.vtes.views.Attributes#COUNTERS}.
     *
     * @return this builder
     */
    public CardBuilder usesCounters() {
        return usesCounters(net.vekn.vtes.views.Attributes.COUNTERS);
    }

    /**
     * Marks this permanent as surviving with {@code 0} generic counters (not auto-burned by
     * {@code GameEventHandler.handleCheckGameState()}, e.g. {@code Powerbase: Madrid} {@code 101437}
     * and {@code Powerbase: Rome} {@code 101441}).
     *
     * @return this builder
     */
    public CardBuilder survivesZeroCounters() {
        this.attributes.put(net.vekn.vtes.views.Attributes.SURVIVES_ZERO_COUNTERS, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this permanent (using blood counters in {@link net.vekn.vtes.views.Attributes#BLOOD})
     * as automatically burned when its blood counter count reaches {@code 0} (e.g.
     * {@code Powerbase: Barranquilla} {@code 101431}, {@code Powerbase: Mexico City} {@code 101438},
     * {@code Powerbase: New York} {@code 101440}, {@code Protracted Investment} {@code 101502}).
     *
     * @return this builder
     */
    public CardBuilder burnsAtZeroBlood() {
        this.attributes.put(net.vekn.vtes.views.Attributes.BURNS_AT_ZERO_BLOOD, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Master card with the {@code "Path"} subtype (enforcing the VTES rule that a
     * vampire can have only one Path card attached).
     *
     * @return this builder
     */
    public CardBuilder pathSubtype() {
        return subtype("Path");
    }

    /**
     * Marks this Master card as counting as a Master: Discipline card only while in play
     * (e.g., {@code Spontaneous Power} {@code 101855}).
     *
     * @return this builder
     */
    public CardBuilder inPlayDisciplineCard() {
        this.attributes.put(net.vekn.vtes.views.Attributes.IN_PLAY_DISCIPLINE_CARD, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Master card with the {@code "Hunter-list"} subtype (e.g., {@code Unity}
     * {@code 102074}).
     *
     * @return this builder
     */
    public CardBuilder hunterList() {
        return subtype("Hunter-list");
    }

    /**
     * Sets whether this card is a location permanent.
     *
     * @param location whether card is a location
     * @return this builder
     */
    public CardBuilder location(boolean location) {
        this.attributes.put(Card.LOCATION, Boolean.toString(location));
        return this;
    }

    /**
     * Marks this card as a location permanent.
     *
     * @return this builder
     */
    public CardBuilder location() {
        return location(true);
    }

    /**
     * Sets whether this card is a hunting ground.
     *
     * @param huntingGround whether card is a hunting ground
     * @return this builder
     */
    public CardBuilder huntingGround(boolean huntingGround) {
        this.attributes.put(Card.HUNTING_GROUND, Boolean.toString(huntingGround));
        return this;
    }

    /**
     * Marks this card as a hunting ground.
     *
     * @return this builder
     */
    public CardBuilder huntingGround() {
        return huntingGround(true);
    }

    /**
     * Sets whether this card is an archetype master card.
     *
     * @param archetype whether card is an archetype
     * @return this builder
     */
    public CardBuilder archetype(boolean archetype) {
        this.attributes.put(Card.ARCHETYPE, Boolean.toString(archetype));
        return this;
    }

    /**
     * Marks this card as an archetype master card.
     *
     * @return this builder
     */
    public CardBuilder archetype() {
        return archetype(true);
    }

    /**
     * Marks this card as having the {@code Frenzy} keyword.
     *
     * @return this builder
     */
    public CardBuilder frenzy() {
        this.attributes.put(Card.FRENZY, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this card as having the {@code Grapple} combat keyword.
     *
     * @return this builder
     */
    public CardBuilder grapple() {
        this.attributes.put(Card.GRAPPLE, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this card as having the {@code Aim} combat keyword.
     *
     * @return this builder
     */
    public CardBuilder aim() {
        this.attributes.put(Card.AIM, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this card as having the {@code Ammo} combat trait.
     *
     * @return this builder
     */
    public CardBuilder ammo() {
        this.attributes.put(Card.AMMO, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this library card as making a vampire Anarch (for {@code Powerbase: Los Angeles}
     * and {@code CrimethInc.}).
     *
     * @return this builder
     */
    public CardBuilder makesAnarch() {
        this.attributes.put(Card.MAKES_ANARCH, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Grants immunity to {@code Frenzy} cards to this vampire or to the minion this card
     * (equipment, path, retainer, or attached master) is attached to via
     * {@link net.vekn.vtes.views.Attributes#FRENZY_IMMUNE}.
     *
     * @return this builder
     */
    public CardBuilder frenzyImmune() {
        return frenzyImmune(null);
    }

    /**
     * Marks hosts satisfying {@code condition} as immune to frenzy cards via
     * {@link net.vekn.vtes.views.Attributes#FRENZY_IMMUNE}.
     *
     * @param condition host predicate (or {@code null} for unconditional)
     * @return this builder
     */
    public CardBuilder frenzyImmune(java.util.function.Predicate<net.vekn.vtes.views.View> condition) {
        String cardName = attributes.get(Card.NAME);
        String sourceLabel = cardName != null && !cardName.isBlank() ? cardName : attributes.get(Card.ID);
        String desc = "Immune to frenzy cards" + (sourceLabel != null ? " (" + sourceLabel + ")" : "");
        AttributeEffect effect = new AttributeEffect() {
            @Override
            public String attribute() {
                return net.vekn.vtes.views.Attributes.FRENZY_IMMUNE;
            }

            @Override
            public boolean test(net.vekn.vtes.views.View host) {
                return condition == null || (host != null && condition.test(host));
            }

            @Override
            public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                return current != null
                        ? current.alter(Boolean.TRUE.toString(), desc)
                        : net.vekn.vtes.views.Value.of(Boolean.TRUE.toString(), desc);
            }
        };
        return attributeEffect(effect);
    }

    /**
     * Sets whether this card has the {@code Trifle} keyword.
     *
     * @param trifle whether card is a trifle
     * @return this builder
     */
    public CardBuilder trifle(boolean trifle) {
        this.attributes.put(Card.TRIFLE, Boolean.toString(trifle));
        return this;
    }

    /**
     * Marks this card with the {@code Trifle} keyword.
     *
     * @return this builder
     */
    public CardBuilder trifle() {
        return trifle(true);
    }

    /**
     * Sets whether this card cannot act.
     *
     * @param cannotAct whether card cannot act
     * @return this builder
     */
    public CardBuilder cannotAct(boolean cannotAct) {
        this.attributes.put(Card.CANNOT_ACT, Boolean.toString(cannotAct));
        return this;
    }

    /**
     * Marks this card as unable to perform actions.
     *
     * @return this builder
     */
    public CardBuilder cannotAct() {
        return cannotAct(true);
    }

    /**
     * Marks this card as unable to block actions (e.g., {@code Informant} {@code 100983}).
     *
     * @return this builder
     */
    public CardBuilder cannotBlock() {
        this.attributes.put(Card.CANNOT_BLOCK, "true");
        return this;
    }

    /**
     * Marks this card as unable to bleed (e.g., {@code Caiaphas Smith} {@code 100276}).
     *
     * @return this builder
     */
    public CardBuilder cannotBleed() {
        this.attributes.put(Card.CANNOT_BLEED, "true");
        return this;
    }

    /**
     * Marks this vampire card as unable to perform political actions (e.g. Bela).
     *
     * @return this builder
     */
    public CardBuilder cannotPerformPoliticalActions() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_PERFORM_POLITICAL_ACTIONS, "true");
        return this;
    }

    /**
     * Allows this vampire to mimic {@code clan} when checking card play requirements only
     * (without altering its actual clan in play).
     *
     * @param clan clan name to mimic for card requirements, must not be null
     * @return this builder
     */
    public CardBuilder playAsClan(String clan) {
        if (clan != null && !clan.isBlank()) {
            String key = net.vekn.vtes.views.Attributes.PLAY_AS_CLAN;
            String existing = this.attributes.get(key);
            this.attributes.put(key, existing == null || existing.isBlank() ? clan.trim() : existing + "," + clan.trim());
        }
        return this;
    }

    /**
     * Allows this vampire and her controller to play cards requiring any clan and/or sect as if
     * she belonged to that required clan and/or sect (e.g., {@code Mata Hari} {@code 200955}),
     * without altering her actual clan or sect in play.
     *
     * @return this builder
     */
    public CardBuilder playAsAnyClanAndSect() {
        this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_ANY_CLAN_AND_SECT, "true");
        return this;
    }

    /**
     * Marks this vampire as unable to block titled vampires while untitled.
     *
     * @return this builder
     */
    public CardBuilder cannotBlockTitledWhileUntitled() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_BLOCK_TITLED_WHILE_UNTITLED, "true");
        return this;
    }

    /**
     * Grants {@code bonus} stealth during actions to put vampires in play.
     *
     * @param bonus stealth bonus amount
     * @return this builder
     */
    public CardBuilder stealthOnPutVampireInPlay(int bonus) {
        this.attributes.put(net.vekn.vtes.views.Attributes.STEALTH_ON_PUT_VAMPIRE_IN_PLAY, Integer.toString(bonus));
        return this;
    }

    /**
     * Marks this minion as unable to block minions of the specified {@code clan}.
     *
     * @param clan excluded clan name
     * @return this builder
     */
    public CardBuilder cannotBlockClan(String clan) {
        if (clan != null && !clan.isBlank()) {
            String key = net.vekn.vtes.views.Attributes.CANNOT_BLOCK_CLAN;
            String existing = this.attributes.get(key);
            this.attributes.put(key, existing == null || existing.isBlank() ? clan.trim() : existing + "," + clan.trim());
        }
        return this;
    }

    /**
     * Marks this minion as unable to block vampires.
     *
     * @return this builder
     */
    public CardBuilder cannotBlockVampires() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_BLOCK_VAMPIRES, "true");
        return this;
    }

    /**
     * Marks this minion as unable to have or use equipment or retainers.
     *
     * @return this builder
     */
    public CardBuilder cannotHaveEquipmentOrRetainers() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, "true");
        return this;
    }

    /**
     * Marks this minion as unable to have or use equipment (e.g., {@code Helen Fairchild}).
     *
     * @return this builder
     */
    public CardBuilder cannotHaveOrUseEquipment() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, "true");
        return this;
    }

    /**
     * Marks this vampire so that any other vampire contesting its title must yield during their
     * unlock phase (e.g., {@code Hardestadt}).
     *
     * @return this builder
     */
    public CardBuilder titleContestForceYield() {
        this.attributes.put(net.vekn.vtes.views.Attributes.TITLE_CONTEST_FORCE_YIELD, "true");
        return this;
    }

    /**
     * Allows an ally to play cards requiring the specified {@code disciplines} as a vampire with
     * the given {@code capacity} (lowercase codes = inferior only, uppercase = up to superior).
     *
     * @param disciplines comma- or space-separated discipline codes
     * @param capacity    effective vampire capacity when playing those cards
     * @return this builder
     */
    public CardBuilder playDisciplineCardsAsVampire(String disciplines, int capacity) {
        if (disciplines != null && !disciplines.isBlank()) {
            this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, disciplines.trim());
        }
        if (capacity > 0) {
            this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_VAMPIRE_CAPACITY, Integer.toString(capacity));
        }
        return this;
    }

    /**
     * Allows an ally to play cards requiring the specified {@code disciplines} as a vampire of
     * {@code sect} with the given {@code capacity}.
     *
     * @param disciplines comma- or space-separated discipline codes
     * @param capacity    effective vampire capacity when playing those cards
     * @param sect        effective vampire sect while playing those cards, or {@code null} for Independent
     * @return this builder
     */
    public CardBuilder playDisciplineCardsAsVampire(String disciplines, int capacity, Sect sect) {
        playDisciplineCardsAsVampire(disciplines, capacity);
        if (sect != null) {
            this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_VAMPIRE_SECT, sect.name());
        }
        return this;
    }

    /**
     * Allows an ally to play cards requiring one of the specified {@code disciplines} ("X or Y")
     * as a vampire with the given {@code capacity}, enforcing that at most one discipline
     * requirement is satisfied per card ({@code [LSJ 20011217]}, {@code [LSJ 20090508]}).
     *
     * @param disciplines comma- or space-separated discipline codes
     * @param capacity    effective vampire capacity when playing those cards
     * @return this builder
     */
    public CardBuilder playSingleDisciplineCardsAsVampire(String disciplines, int capacity) {
        playDisciplineCardsAsVampire(disciplines, capacity);
        this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_VAMPIRE_SINGLE_DISCIPLINE, "true");
        return this;
    }

    /**
     * Allows an ally to play {@code Combat} cards only requiring the specified {@code disciplines}
     * as a vampire with the given {@code capacity} (e.g., {@code Reanimated Corpse} {@code 101563}).
     *
     * @param disciplines comma- or space-separated discipline codes
     * @param capacity    effective vampire capacity when playing those combat cards
     * @return this builder
     */
    public CardBuilder playCombatDisciplineCardsAsVampire(String disciplines, int capacity) {
        playDisciplineCardsAsVampire(disciplines, capacity);
        this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_VAMPIRE_COMBAT_ONLY, "true");
        return this;
    }

    /**
     * Allows an ally to play non-action cards requiring the specified {@code disciplines} as a vampire
     * (e.g., Spectral Servitor playing basic {@code [obl]} action modifiers, reactions, and combat cards).
     *
     * @param disciplines comma- or space-separated discipline codes
     * @return this builder
     */
    public CardBuilder playNonActionDisciplineCardsAsVampire(String disciplines) {
        if (disciplines != null && !disciplines.isBlank()) {
            this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, disciplines.trim());
            this.attributes.put(net.vekn.vtes.views.Attributes.PLAY_AS_VAMPIRE_NON_ACTION_ONLY, "true");
        }
        return this;
    }

    /**
     * Marks an ally as unable to gain life while in play (any life it would gain goes to the blood bank,
     * e.g., Aggressive Corpse).
     *
     * @return this builder
     */
    public CardBuilder cannotGainLife() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_GAIN_LIFE, "true");
        return this;
    }

    /**
     * Marks a minion as untargetable by directed actions requiring any of the specified 3-letter
     * discipline codes (e.g., {@code "dom", "pre"} on Aggressive Corpse).
     *
     * @param disciplines 3-letter discipline codes
     * @return this builder
     */
    public CardBuilder untargetableByDirectedActionDisciplines(String... disciplines) {
        if (disciplines != null && disciplines.length > 0) {
            String joined = java.util.Arrays.stream(disciplines)
                    .filter(Objects::nonNull)
                    .map(s -> s.trim().toLowerCase(java.util.Locale.ROOT))
                    .filter(s -> !s.isBlank())
                    .collect(java.util.stream.Collectors.joining(","));
            if (!joined.isBlank()) {
                this.attributes.put(net.vekn.vtes.views.Attributes.UNTARGETABLE_BY_DIRECTED_DISCIPLINES, joined);
            }
        }
        return this;
    }

    /**
     * Grants {@code bonus} extra votes in a referendum after a Methuselah burns the Edge for a vote.
     *
     * @param bonus vote bonus amount
     * @return this builder
     */
    public CardBuilder bonusVotesAfterEdgeBurned(int bonus) {
        this.attributes.put(net.vekn.vtes.views.Attributes.BONUS_VOTES_AFTER_EDGE_BURNED, Integer.toString(bonus));
        return this;
    }

    /**
     * Upgrades normal combat damage inflicted by this minion against {@code clan} to aggravated damage.
     *
     * @param clan target clan
     * @return this builder
     */
    public CardBuilder aggravatedDamageAgainstClan(Clan clan) {
        return clan != null ? aggravatedDamageAgainstClan(clan.displayName()) : this;
    }

    /**
     * Upgrades normal combat damage inflicted by this minion against {@code clan} to aggravated damage.
     *
     * @param clan target clan name
     * @return this builder
     */
    public CardBuilder aggravatedDamageAgainstClan(String clan) {
        if (clan != null && !clan.isBlank()) {
            String key = net.vekn.vtes.views.Attributes.AGGRAVATED_DAMAGE_AGAINST_CLAN;
            String existing = this.attributes.get(key);
            this.attributes.put(key, existing == null || existing.isBlank() ? clan.trim() : existing + "," + clan.trim());
        }
        return this;
    }

    /**
     * Causes an opposing vampire that uses a press to continue combat with this minion to burn
     * {@code amount} blood.
     *
     * @param amount blood burned per continue press
     * @return this builder
     */
    public CardBuilder burnBloodOnOpponentContinuePress(int amount) {
        this.attributes.put(net.vekn.vtes.views.Attributes.BURN_BLOOD_ON_OPPONENT_CONTINUE_PRESS, Integer.toString(amount));
        return this;
    }

    /**
     * Marks this vampire as unable to cast votes or ballots against blood hunt referendums.
     *
     * @return this builder
     */
    public CardBuilder cannotVoteAgainstBloodHunt() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_VOTE_AGAINST_BLOOD_HUNT, "true");
        return this;
    }

    /**
     * Marks this vampire so a Blood Hunt referendum cannot be called on it after committing diablerie.
     *
     * @return this builder
     */
    public CardBuilder cannotCallBloodHunt() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_CALL_BLOOD_HUNT, "true");
        return this;
    }

    /**
     * Marks this vampire so a passed Blood Hunt referendum sends it to torpor instead of burning it.
     *
     * @return this builder
     */
    public CardBuilder bloodHuntSendsToTorpor() {
        this.attributes.put(net.vekn.vtes.views.Attributes.BLOOD_HUNT_TORPOR_INSTEAD_OF_BURN, "true");
        return this;
    }

    /**
     * Marks this minion so the controller of the opposing minion in combat plays with an open hand.
     *
     * @return this builder
     */
    public CardBuilder openOpponentHandInCombat() {
        this.attributes.put(net.vekn.vtes.views.Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, "true");
        return this;
    }

    /**
     * Sets whether the vampire has the Black Hand trait.
     *
     * @param blackHand whether card has the Black Hand trait
     * @return this builder
     */
    public CardBuilder blackHand(boolean blackHand) {
        attributes.put(Card.BLACK_HAND, Boolean.toString(blackHand));
        return this;
    }

    /**
     * Marks the vampire as having the Black Hand trait.
     *
     * @return this builder
     */
    public CardBuilder blackHand() {
        return blackHand(true);
    }

    /**
     * Sets whether the vampire has the Seraph trait.
     *
     * @param seraph whether card has the Seraph trait
     * @return this builder
     */
    public CardBuilder seraph(boolean seraph) {
        attributes.put(Card.SERAPH, Boolean.toString(seraph));
        return this;
    }

    /**
     * Marks the vampire as having the Seraph trait.
     *
     * @return this builder
     */
    public CardBuilder seraph() {
        return seraph(true);
    }

    /**
     * Sets whether the vampire has the Infernal trait.
     *
     * @param infernal whether card has the Infernal trait
     * @return this builder
     */
    public CardBuilder infernal(boolean infernal) {
        attributes.put(Card.INFERNAL, Boolean.toString(infernal));
        return this;
    }

    /**
     * Marks the vampire as having the Infernal trait.
     *
     * @return this builder
     */
    public CardBuilder infernal() {
        return infernal(true);
    }

    /**
     * Sets whether the vampire has the Red List trait.
     *
     * @param redList whether card has the Red List trait
     * @return this builder
     */
    public CardBuilder redList(boolean redList) {
        attributes.put(Card.RED_LIST, Boolean.toString(redList));
        return this;
    }

    /**
     * Marks the vampire as having the Red List trait.
     *
     * @return this builder
     */
    public CardBuilder redList() {
        return redList(true);
    }

    /**
     * Sets whether the vampire has the Sterile trait.
     *
     * @param sterile whether card has the Sterile trait
     * @return this builder
     */
    public CardBuilder sterile(boolean sterile) {
        attributes.put(Card.STERILE, Boolean.toString(sterile));
        return this;
    }

    /**
     * Marks the vampire as having the Sterile trait.
     *
     * @return this builder
     */
    public CardBuilder sterile() {
        return sterile(true);
    }

    /**
     * Sets whether the vampire has the Scarce trait.
     *
     * @param scarce whether card has the Scarce trait
     * @return this builder
     */
    public CardBuilder scarce(boolean scarce) {
        attributes.put(Card.SCARCE, Boolean.toString(scarce));
        return this;
    }

    /**
     * Marks the vampire as having the Scarce trait.
     *
     * @return this builder
     */
    public CardBuilder scarce() {
        return scarce(true);
    }

    /**
     * Marks the vampire as having the Blood Cursed trait (cannot commit diablerie).
     *
     * @return this builder
     */
    public CardBuilder bloodCursed() {
        attributes.put(Card.BLOOD_CURSED, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this minion as a slave to the specified master clan (e.g. {@code "Tremere"}).
     *
     * @param masterClan the master clan name, must not be null or blank
     * @return this builder
     */
    public CardBuilder slave(String masterClan) {
        if (masterClan != null && !masterClan.isBlank()) {
            attributes.put(Card.SLAVE_CLAN, masterClan.trim());
        }
        return this;
    }

    /**
     * Marks this equipment card as a {@code Vehicle} (max one per minion).
     *
     * @return this builder
     */
    public CardBuilder vehicle() {
        attributes.put(Card.VEHICLE, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this equipment card as {@code Electronic} equipment.
     *
     * @return this builder
     */
    public CardBuilder electronic() {
        attributes.put(Card.ELECTRONIC, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Master card with the {@code Trophy} keyword.
     *
     * @return this builder
     */
    public CardBuilder trophy() {
        attributes.put(Card.TROPHY, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this card with the {@code Boon} keyword.
     *
     * @return this builder
     */
    public CardBuilder boon() {
        attributes.put(Card.BOON, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Master card with the {@code Investment} keyword.
     *
     * @return this builder
     */
    public CardBuilder investment() {
        attributes.put(Card.INVESTMENT, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Event card with the {@code Gehenna} keyword.
     *
     * @return this builder
     */
    public CardBuilder gehenna() {
        attributes.put(Card.GEHENNA, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Master card with the {@code Watchtower} keyword.
     *
     * @return this builder
     */
    public CardBuilder watchtower() {
        attributes.put(Card.WATCHTOWER, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Master card as a {@code Discipline} skill card.
     *
     * @return this builder
     */
    public CardBuilder disciplineMaster() {
        attributes.put(Card.DISCIPLINE_MASTER, Boolean.TRUE.toString());
        attributes.put(net.vekn.vtes.views.Attributes.DISCIPLINE_CARD, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this Master card as a {@code Discipline} skill card granting the given discipline.
     *
     * @param discipline the 3-letter code or full discipline name
     * @return this builder
     */
    public CardBuilder disciplineMaster(String discipline) {
        attributes.put(Card.DISCIPLINE_MASTER, Boolean.TRUE.toString());
        attributes.put(net.vekn.vtes.views.Attributes.DISCIPLINE_CARD, Boolean.TRUE.toString());
        if (discipline != null && !discipline.isBlank()) {
            attributes.put(Card.DISCIPLINE_GRANTED, discipline.trim());
        }
        return this;
    }

    /**
     * Marks this card as having the {@code Reflex} cancel-window keyword.
     *
     * @return this builder
     */
    public CardBuilder reflex() {
        attributes.put(Card.REFLEX, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Marks this crypt card as an {@code Advanced} vampire.
     *
     * @return this builder
     */
    public CardBuilder advanced() {
        attributes.put(Card.ADVANCED, Boolean.TRUE.toString());
        return this;
    }

    /**
     * Sets the Path of Enlightenment required or followed by the card.
     *
     * @param path the path name, must not be null
     * @return this builder
     */
    public CardBuilder path(String path) {
        Objects.requireNonNull(path, "path is null");
        this.attributes.put(Card.PATH, path);
        return this;
    }

    /**
     * Registers a passive {@link CrossTableBlockPredicate} permitting a minion backed by this card
     * to attempt cross-table blocks outside normal prey, predator, or target restrictions.
     *
     * @param predicate the cross-table block predicate, must not be null
     * @return this builder
     * @throws NullPointerException if {@code predicate} is null
     */
    public CardBuilder allowsCrossTableBlock(CrossTableBlockPredicate predicate) {
        crossTableBlockPredicates.add(Objects.requireNonNull(predicate, "CrossTableBlockPredicate is null"));
        return this;
    }

    /**
     * Configures the {@link WeaponDefinition} for this equipment/weapon card.
     *
     * @param weaponDefinition weapon definition, must not be null
     * @return this builder
     * @throws NullPointerException if {@code weaponDefinition} is null
     */
    public CardBuilder weapon(WeaponDefinition weaponDefinition) {
        this.weaponDefinition = Objects.requireNonNull(weaponDefinition, "WeaponDefinition is null");
        return this;
    }

    /**
     * Configures the {@link WeaponDefinition} for this equipment/weapon card from a builder.
     *
     * @param builder weapon definition builder, must not be null
     * @return this builder
     * @throws NullPointerException if {@code builder} is null
     */
    public CardBuilder weapon(WeaponDefinition.Builder builder) {
        return weapon(Objects.requireNonNull(builder, "WeaponDefinition builder is null").build());
    }

    /**
     * Registers an inline {@link CombatEffectDefinition} provided by this card.
     *
     * @param definition combat effect definition, must not be null
     * @return this builder
     * @throws NullPointerException if {@code definition} is null
     */
    public CardBuilder combatEffect(CombatEffectDefinition definition) {
        definedCombatEffectDefinitions.add(Objects.requireNonNull(definition, "CombatEffectDefinition is null"));
        return this;
    }

    /**
     * Registers an inline {@link CombatEffectDefinition} built from {@code builder}, defaulting
     * any unset identifier to the card ID if already configured on this builder.
     *
     * @param builder combat effect definition builder, must not be null
     * @return this builder
     * @throws NullPointerException if {@code builder} is null
     */
    public CardBuilder combatEffect(CombatEffectDefinition.Builder builder) {
        Objects.requireNonNull(builder, "CombatEffectDefinition builder is null");
        if (builder.id() == null && attributes.get(Card.ID) != null) {
            builder.id(attributes.get(Card.ID));
        }
        return combatEffect(builder.build());
    }

    /**
     * Associates a registered trigger definition ID with this card.
     *
     * @param triggerId the trigger definition ID, must not be null or blank
     * @return this builder
     */
    public CardBuilder trigger(String triggerId) {
        Objects.requireNonNull(triggerId, "Trigger ID is null");
        if (triggerId.isBlank()) {
            throw new IllegalArgumentException("Trigger ID must not be blank");
        }
        addUnique(triggerIds, triggerId);
        return this;
    }

    /**
     * Associates an inline {@link TriggerDefinition} directly with this card and registers its ID.
     *
     * @param triggerDefinition the trigger definition, must not be null
     * @return this builder
     */
    public CardBuilder trigger(TriggerDefinition triggerDefinition) {
        Objects.requireNonNull(triggerDefinition, "TriggerDefinition is null");
        definedTriggers.add(triggerDefinition);
        addUnique(triggerIds, triggerDefinition.id());
        return this;
    }

    /**
     * Queues a fluent {@link TriggerDefinitionBuilder} to be completed when this card is built,
     * deriving default name and unique ID from this card when omitted.
     *
     * @param triggerBuilder the trigger definition builder, must not be null
     * @return this builder
     */
    public CardBuilder trigger(TriggerDefinitionBuilder triggerBuilder) {
        Objects.requireNonNull(triggerBuilder, "TriggerDefinitionBuilder is null");
        pendingTriggers.add(triggerBuilder);
        return this;
    }

    /**
     * Explicitly overrides whether this card is considered implemented in the rules engine.
     *
     * @param implemented {@code true} if meaningfully implemented, {@code false} if unfinished
     * @return this builder
     */
    public CardBuilder implemented(boolean implemented) {
        this.implementedOverride = implemented;
        return this;
    }

    /**
     * Builds and returns an immutable {@link Card} instance, automatically attaching
     * standard crypt and vampire game actions based on card classification.
     *
     * @return the constructed card
     */
    public Card build() {
        List<String> resolvedGameActions = new ArrayList<>(gameActionIds);
        List<String> resolvedProvidedActions = new ArrayList<>(providedGameActionIds);
        List<GameActionDefinition> resolvedDefinitions = new ArrayList<>(definedGameActions);
        List<ActionDefinition> resolvedActionDefs = new ArrayList<>(definedActionDefinitions);
        List<ActionEffectDefinition> resolvedEffectDefs = new ArrayList<>(definedActionEffectDefinitions);
        List<ReferendumDefinition> resolvedReferendumDefs = new ArrayList<>(definedReferendumDefinitions);
        List<CombatEffectDefinition> resolvedCombatEffectDefs = new ArrayList<>(definedCombatEffectDefinitions);
        Set<String> usedDefinitionIds = new HashSet<>();
        for (GameActionDefinition existing : resolvedDefinitions) {
            usedDefinitionIds.add(existing.id());
        }
        String cardId = attributes.get(Card.ID);
        String cardName = attributes.get(Card.NAME);
        for (PendingAction pending : pendingGameActions) {
            GameActionDefinitionBuilder actionBuilder = pending.builder();
            if (actionBuilder.cardId() == null && cardId != null) {
                actionBuilder.cardId(cardId);
            }
            if (actionBuilder.name() == null && cardName != null) {
                actionBuilder.name(cardName);
            }
            if (actionBuilder.id() == null) {
                Objects.requireNonNull(cardId, "Card ID must be set when adding an unnamed GameActionDefinitionBuilder");
                String candidateId = cardId;
                if (usedDefinitionIds.contains(candidateId)) {
                    int suffix = 2;
                    while (usedDefinitionIds.contains(cardId + "_" + suffix)) {
                        suffix++;
                    }
                    candidateId = cardId + "_" + suffix;
                }
                actionBuilder.id(candidateId);
            }
            if (!pending.provided() && Boolean.parseBoolean(attributes.get(Card.VEHICLE))) {
                actionBuilder.usable(CardRequirements.not(CardRequirements.hasAttachedVehicle()));
            }
            GameActionDefinition def = actionBuilder.build();
            usedDefinitionIds.add(def.id());
            resolvedDefinitions.add(def);
            actionBuilder.definedActionDefinition().ifPresent(resolvedActionDefs::add);
            actionBuilder.definedActionEffectDefinition().ifPresent(resolvedEffectDefs::add);
            actionBuilder.definedReferendumDefinition().ifPresent(resolvedReferendumDefs::add);
            actionBuilder.definedCombatEffectDefinition().ifPresent(resolvedCombatEffectDefs::add);
            actionBuilder.definedReferendumTermsGameActionDefinition().ifPresent(termsDef -> {
                usedDefinitionIds.add(termsDef.id());
                resolvedDefinitions.add(termsDef);
            });
            if (pending.provided()) {
                addUnique(resolvedProvidedActions, def.id());
            } else {
                addUnique(resolvedGameActions, def.id());
            }
        }
        for (ReferendumDefinition refDef : resolvedReferendumDefs) {
            String termsId = refDef.termsGameActionId();
            if (!usedDefinitionIds.contains(termsId)) {
                GameActionDefinition termsDef = GameActionDefinitionBuilder.create(termsId)
                        .name((cardName != null ? cardName : refDef.id()) + " (Terms)")
                        .type(net.vekn.vtes.enums.GameActionType.REFERENDUM)
                        .arguments(refDef.terms())
                        .evaluate((game, termsAction) -> net.vekn.vtes.views.ReferendumView.createFrom(
                                game, termsAction, refDef))
                        .build();
                usedDefinitionIds.add(termsId);
                resolvedDefinitions.add(termsDef);
            }
        }
        List<String> resolvedTriggerIds = new ArrayList<>(triggerIds);
        List<TriggerDefinition> resolvedDefinedTriggers = new ArrayList<>(definedTriggers);
        Set<String> usedTriggerIds = new HashSet<>();
        for (TriggerDefinition existing : resolvedDefinedTriggers) {
            usedTriggerIds.add(existing.id());
        }
        for (TriggerDefinitionBuilder triggerBuilder : pendingTriggers) {
            if (triggerBuilder.name() == null && cardName != null) {
                triggerBuilder.name(cardName);
            }
            if (triggerBuilder.id() == null) {
                Objects.requireNonNull(cardId, "Card ID must be set when adding an unnamed TriggerDefinitionBuilder");
                String candidateId = cardId + ":trigger";
                if (usedTriggerIds.contains(candidateId)) {
                    int suffix = 2;
                    while (usedTriggerIds.contains(cardId + ":trigger_" + suffix)) {
                        suffix++;
                    }
                    candidateId = cardId + ":trigger_" + suffix;
                }
                triggerBuilder.id(candidateId);
            }
            TriggerDefinition built = triggerBuilder.build();
            usedTriggerIds.add(built.id());
            resolvedDefinedTriggers.add(built);
            addUnique(resolvedTriggerIds, built.id());
        }
        String type = attributes.get(Card.TYPE);
        boolean isVampire = "Vampire".equals(type);
        boolean isImbued = "Imbued".equals(type);
        if (isImbued && attributes.get(Card.LIFE) == null && attributes.get(Card.CAPACITY) != null) {
            attributes.put(Card.LIFE, attributes.get(Card.CAPACITY));
        }
        boolean isCrypt = isVampire || isImbued || attributes.get(Card.GROUP) != null;
        if (isCrypt) {
            addUnique(resolvedGameActions, StandardGameActions.INFLUENCE_TO);
            addUnique(resolvedGameActions, StandardGameActions.INFLUENCE_FROM);
            addUnique(resolvedGameActions, StandardGameActions.INFLUENCE_OUT);
            addUnique(resolvedGameActions, StandardGameActions.BLEED);
        }
        if (isImbued) {
            addUnique(resolvedGameActions, StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED);
        }
        if (isVampire) {
            addUnique(resolvedGameActions, StandardGameActions.HUNT);
            addUnique(resolvedGameActions, StandardGameActions.GO_ANARCH);
            addUnique(resolvedGameActions, StandardGameActions.RESCUE);
            addUnique(resolvedGameActions, StandardGameActions.RESCUE_SELF);
            addUnique(resolvedGameActions, StandardGameActions.DIABLERIE);
            addUnique(resolvedGameActions, StandardGameActions.CAST_VOTES);
            addUnique(resolvedGameActions, StandardGameActions.CAST_BALLOT);
            addUnique(resolvedGameActions, StandardGameActions.PAY_TITLE_CONTEST);
            addUnique(resolvedGameActions, StandardGameActions.YIELD_TITLE_CONTEST);
        }
        if (Boolean.parseBoolean(attributes.get(Card.INFERNAL))) {
            addUnique(resolvedGameActions, StandardGameActions.INFERNAL_UNLOCK);
        }
        if (Boolean.parseBoolean(attributes.get(Card.BURN_OPTION))) {
            addUnique(resolvedGameActions, StandardGameActions.BURN_OPTION_DISCARD);
        }
        if (Boolean.parseBoolean(attributes.get(Card.RED_LIST))) {
            addUnique(resolvedProvidedActions, StandardGameActions.RED_LIST_MARK);
            addUnique(resolvedProvidedActions, StandardGameActions.RED_LIST_ENTER_COMBAT);
        }
        String slaveClan = attributes.get(Card.SLAVE_CLAN);
        if (slaveClan != null && !slaveClan.isBlank()) {
            addUnique(resolvedGameActions, StandardGameActions.SLAVE_INTERCEPT_COMBAT);
        }
        if (Boolean.parseBoolean(attributes.get(Card.ADVANCED))) {
            addUnique(resolvedGameActions, StandardGameActions.MERGE_VAMPIRE);
            addUnique(resolvedProvidedActions, StandardGameActions.MERGE_VAMPIRE);
        }
        boolean implemented = implementedOverride != null
                ? implementedOverride
                : isCrypt
                || !definedGameActions.isEmpty()
                || definedActionDefinitions.stream().anyMatch(ActionDefinition::hasMeaningfulBehavior)
                || !definedActionEffectDefinitions.isEmpty()
                || definedReferendumDefinitions.stream().anyMatch(ReferendumDefinition::hasMeaningfulBehavior)
                || !definedCombatEffectDefinitions.isEmpty()
                || weaponDefinition != null
                || !attributeEffects.isEmpty()
                || !costModifiers.isEmpty()
                || !alternateCostSources.isEmpty()
                || !titleContestCostModifiers.isEmpty()
                || !rescueCostModifiers.isEmpty()
                || !combatModifiers.isEmpty()
                || !referendumModifiers.isEmpty()
                || !actionModifiers.isEmpty()
                || !crossTableBlockPredicates.isEmpty()
                || !definedTriggers.isEmpty()
                || !pendingTriggers.isEmpty()
                || !triggerIds.isEmpty()
                || !providedGameActionIds.isEmpty()
                || pendingGameActions.stream().anyMatch(p -> p.builder().hasMeaningfulBehavior());
        attributes.put(Card.IMPLEMENTED, Boolean.toString(implemented));
        return new CardImpl(
                attributes,
                resolvedGameActions,
                resolvedProvidedActions,
                attributeEffects,
                resolvedDefinitions,
                resolvedActionDefs,
                resolvedEffectDefs,
                crossTableBlockPredicates,
                resolvedReferendumDefs,
                resolvedCombatEffectDefs,
                weaponDefinition,
                resolvedTriggerIds,
                resolvedDefinedTriggers,
                costModifiers,
                alternateCostSources,
                titleContestCostModifiers,
                rescueCostModifiers,
                combatModifiers,
                referendumModifiers,
                actionModifiers,
                cardPlayClanMatchers);
    }

    /**
     * Adds a {@link CardPlayClanMatcher} hook allowing a minion backed by this card to satisfy
     * clan requirements during card play via a card-specific ability.
     *
     * @param matcher the clan play matcher to add
     * @return this builder
     */
    public CardBuilder cardPlayClanMatcher(CardPlayClanMatcher matcher) {
        if (matcher != null) {
            cardPlayClanMatchers.add(matcher);
        }
        return this;
    }

    /**
     * Adds a {@link CostModifier} contributed while this card is in play.
     *
     * @param modifier the cost modifier to add
     * @return this builder
     */
    public CardBuilder costModifier(CostModifier modifier) {
        if (modifier != null) {
            costModifiers.add(modifier);
        }
        return this;
    }

    /**
     * Adds an {@link CostModifier.AlternateCostSource} contributed while this card is in play.
     *
     * @param source the alternate cost source to add
     * @return this builder
     */
    public CardBuilder alternateCostSource(CostModifier.AlternateCostSource source) {
        if (source != null) {
            alternateCostSources.add(source);
        }
        return this;
    }

    /**
     * Adds a {@link CostModifier.TitleContestCostModifier} contributed while this card is in play.
     *
     * @param modifier the title contest cost modifier to add
     * @return this builder
     */
    public CardBuilder titleContestCostModifier(CostModifier.TitleContestCostModifier modifier) {
        if (modifier != null) {
            titleContestCostModifiers.add(modifier);
        }
        return this;
    }

    /**
     * Adds a {@link CostModifier.RescueCostModifier} contributed while this card is in play.
     *
     * @param modifier the rescue cost modifier to add
     * @return this builder
     */
    public CardBuilder rescueCostModifier(CostModifier.RescueCostModifier modifier) {
        if (modifier != null) {
            rescueCostModifiers.add(modifier);
        }
        return this;
    }

    /**
     * Modifies the blood cost paid when this card rescues <em>another</em> vampire from torpor.
     *
     * @param delta signed blood cost delta (e.g., {@code -1} for 1 fewer blood)
     * @return this builder
     */
    public CardBuilder rescueOtherCostDelta(int delta) {
        return rescueCostModifier((game, source, actor, target) ->
                actor != null && target != null
                        && source.id().equals(actor.id())
                        && !actor.id().equals(target.id())
                        ? delta
                        : 0);
    }

    /**
     * Modifies the blood cost paid when this card performs a leave-torpor (self-rescue) action.
     *
     * @param delta signed blood cost delta (e.g., {@code -1} for 1 fewer blood)
     * @return this builder
     */
    public CardBuilder selfRescueCostDelta(int delta) {
        return rescueCostModifier((game, source, actor, target) ->
                actor != null && target != null
                        && source.id().equals(actor.id())
                        && actor.id().equals(target.id())
                        ? delta
                        : 0);
    }

    /**
     * Modifies the blood cost paid by any vampire rescuing this card from torpor.
     *
     * @param delta signed blood cost delta (e.g., {@code -2} for 2 fewer blood, {@code +1} for 1 extra blood)
     * @return this builder
     */
    public CardBuilder beingRescuedCostDelta(int delta) {
        return rescueCostModifier((game, source, actor, target) ->
                target != null && source.id().equals(target.id()) ? delta : 0);
    }

    /**
     * Grants a temporary hand-size bonus to this minion's controller while this minion is in combat.
     *
     * @param bonus positive hand-size bonus while in combat
     * @return this builder
     */
    public CardBuilder combatHandSizeBonus(int bonus) {
        return attributeEffect(net.vekn.vtes.views.Attributes.COMBAT_HAND_SIZE_BONUS, bonus);
    }

    /**
     * Grants a temporary hand-size bonus to this minion's controller while this minion is merged
     * ({@link net.vekn.vtes.views.Attributes#MERGED}) and in combat.
     *
     * @param bonus positive hand-size bonus while merged and in combat
     * @return this builder
     */
    public CardBuilder mergedCombatHandSizeBonus(int bonus) {
        return attributeEffect(new AttributeEffect() {
            @Override
            public String attribute() {
                return net.vekn.vtes.views.Attributes.COMBAT_HAND_SIZE_BONUS;
            }

            @Override
            public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                return current;
            }

            @Override
            public net.vekn.vtes.views.Value<String> alter(
                    net.vekn.vtes.views.View host, net.vekn.vtes.views.Value<String> current) {
                if (host == null || host.isContested()
                        || !host.optionalBoolean(net.vekn.vtes.views.Attributes.MERGED, false)) {
                    return current;
                }
                int cur = Integer.parseInt(current.value());
                return current.alter(String.valueOf(cur + bonus), "+" + bonus + " combat hand size [MERGED]");
            }
        });
    }

    /**
     * Marks this minion as allowed to use Blood Sorcery ({@code [tha]}) strikes that normally
     * cannot be used on the first round of combat.
     *
     * @return this builder
     */
    public CardBuilder allowsFirstRoundBloodSorceryStrike() {
        this.attributes.put(net.vekn.vtes.views.Attributes.ALLOWS_FIRST_ROUND_THA_STRIKE, "true");
        return this;
    }

    /**
     * Marks this vampire so non-abstaining Tremere cast their votes and ballots with her at
     * referendum tally (unless she abstains or casts no votes).
     *
     * @return this builder
     */
    public CardBuilder alignsTremereVotes() {
        this.attributes.put(net.vekn.vtes.views.Attributes.ALIGNS_TREMERE_VOTES, "true");
        return this;
    }

    /**
     * Marks this vampire as counting as a member of any Blood Brother circle for Sanguinus
     * ({@code [san]}) card effects.
     *
     * @return this builder
     */
    public CardBuilder wildcardBloodBrotherCircle() {
        this.attributes.put(net.vekn.vtes.views.Attributes.WILDCARD_BLOOD_BROTHER_CIRCLE, "true");
        return this;
    }

    /**
     * Marks this minion as unable to play reaction cards while uncontested (e.g., {@code Basir}).
     *
     * @return this builder
     */
    public CardBuilder cannotPlayReactionCards() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_PLAY_REACTION_CARDS, "true");
        return this;
    }

    /**
     * Marks this vampire so that when it would be burned while controlled and uncontested, it
     * instead receives 1 burn counter and moves to torpor, being removed from the game at 3
     * burn counters (e.g., {@code Byzar}).
     *
     * @return this builder
     */
    public CardBuilder burnReplacesWithTorporAndCounters() {
        this.attributes.put(net.vekn.vtes.views.Attributes.BURN_REPLACES_WITH_TORPOR_AND_COUNTERS, "true");
        return this;
    }

    /**
     * Adds a {@link CombatModifier} contributed while this card is in play.
     *
     * @param modifier the combat modifier to add
     * @return this builder
     */
    public CardBuilder combatModifier(CombatModifier modifier) {
        if (modifier != null) {
            combatModifiers.add(modifier);
        }
        return this;
    }

    /**
     * Adds a {@link ReferendumModifier} contributed while this card is in play.
     *
     * @param modifier the referendum modifier to add
     * @return this builder
     */
    public CardBuilder referendumModifier(ReferendumModifier modifier) {
        if (modifier != null) {
            referendumModifiers.add(modifier);
        }
        return this;
    }

    /**
     * Adds an {@link ActionModifier} contributed while this card is in play.
     *
     * @param modifier the action modifier to add
     * @return this builder
     */
    public CardBuilder actionModifier(ActionModifier modifier) {
        if (modifier != null) {
            actionModifiers.add(modifier);
        }
        return this;
    }

    /**
     * Marks this minion so it can move an action card it played from its controller's ash heap
     * to their library after resolution.
     *
     * @return this builder
     */
    public CardBuilder recyclePlayedActionToLibrary() {
        this.attributes.put(net.vekn.vtes.views.Attributes.RECYCLE_PLAYED_ACTION_TO_LIBRARY, "true");
        return this;
    }

    /**
     * Marks this minion so it can move a cancelled card with exact name {@code cardName} from
     * its controller's ash heap to their library.
     *
     * @param cardName exact card name (e.g. {@code "Golconda: Inner Peace"})
     * @return this builder
     */
    public CardBuilder recycleCancelledCardName(String cardName) {
        if (cardName != null && !cardName.isBlank()) {
            this.attributes.put(net.vekn.vtes.views.Attributes.RECYCLE_CANCELLED_CARD_NAME, cardName.trim());
        }
        return this;
    }

    /**
     * Marks a discipline key from {@link Disciplines} that this minion is forbidden from using
     * cards requiring (e.g., True Brujah cannot play cards requiring {@link Disciplines#CELERITY}).
     *
     * @param disciplineKey full discipline key from {@link Disciplines}
     * @return this builder
     */
    public CardBuilder forbiddenDiscipline(String disciplineKey) {
        if (disciplineKey != null && !disciplineKey.isBlank()) {
            String key = disciplineKey.trim();
            String existing = this.attributes.get(net.vekn.vtes.views.Attributes.FORBIDDEN_DISCIPLINES);
            if (existing == null || existing.isBlank()) {
                this.attributes.put(net.vekn.vtes.views.Attributes.FORBIDDEN_DISCIPLINES, key);
            } else {
                this.attributes.put(net.vekn.vtes.views.Attributes.FORBIDDEN_DISCIPLINES, existing + "," + key);
            }
        }
        return this;
    }

    /**
     * Imposes an extra pool cost on any other Methuselah paying to continue contesting a unique
     * card with this card's controller while this card is ready and uncontested (e.g.,
     * {@code Democritus}).
     *
     * @param extraPool non-negative extra pool cost
     * @return this builder
     */
    public CardBuilder contestTax(int extraPool) {
        if (extraPool > 0) {
            this.attributes.put(net.vekn.vtes.views.Attributes.CONTEST_TAX, Integer.toString(extraPool));
        }
        return this;
    }

    /**
     * Marks this card so that while it is ready and uncontested, Master discipline cards may be
     * played as trifles (e.g., {@code Reiner Stoschka}).
     *
     * @return this builder
     */
    public CardBuilder masterDisciplineCardsAreTrifles() {
        this.attributes.put(net.vekn.vtes.views.Attributes.MASTER_DISCIPLINE_CARDS_ARE_TRIFLES, "true");
        return this;
    }

    /**
     * Marks this card so that while it is ready and uncontested, vampires controlled by its
     * controller pay 0 blood to perform the Go Anarch action (e.g., {@code Brunhilde (ADV)}).
     *
     * @return this builder
     */
    public CardBuilder freeGoAnarch() {
        this.attributes.put(net.vekn.vtes.views.Attributes.FREE_GO_ANARCH, "true");
        return this;
    }

    /**
     * Marks a ranged weapon card as not being a gun (e.g., {@code Flamethrower}, {@code Ivory Bow}),
     * excluding it from gun-only First Strike effects.
     *
     * @return this builder
     */
    public CardBuilder notGun() {
        this.attributes.put(net.vekn.vtes.views.Attributes.NOT_GUN, "true");
        return this;
    }

    /**
     * Marks a retainer card as automatically dealing {@code amount} normal damage to the opposing
     * minion during normal strike resolution (optionally restricted to close range).
     *
     * @param amount         positive normal damage dealt per combat round
     * @param closeRangeOnly {@code true} if damage applies only at close range
     * @return this builder
     */
    public CardBuilder retainerCombatDamage(int amount, boolean closeRangeOnly) {
        return retainerCombatDamage(amount, closeRangeOnly, 0, null, false);
    }

    /**
     * Marks a retainer card as automatically dealing normal damage to the opposing minion during
     * normal strike resolution via the pre-strike snapshotted retainer combat pipeline, with
     * optional superior-level damage, required host {@link Clan}, and acting-minion-only target filter.
     *
     * @param amount         positive normal damage dealt at base/inferior level
     * @param closeRangeOnly {@code true} if damage applies only at close range
     * @param superiorAmount superior-level normal damage (0 to use {@code amount})
     * @param hostClan       optional required clan on the employing minion, or {@code null}
     * @param vsActingOnly   {@code true} if damage applies only against the acting minion
     * @return this builder
     */
    public CardBuilder retainerCombatDamage(
            int amount, boolean closeRangeOnly, int superiorAmount, Clan hostClan, boolean vsActingOnly) {
        if (amount > 0) {
            this.attributes.put(net.vekn.vtes.views.Attributes.RETAINER_COMBAT_DAMAGE, Integer.toString(amount));
            if (closeRangeOnly) {
                this.attributes.put(net.vekn.vtes.views.Attributes.RETAINER_COMBAT_DAMAGE_CLOSE_ONLY, "true");
            }
            if (superiorAmount > 0) {
                this.attributes.put(
                        net.vekn.vtes.views.Attributes.RETAINER_COMBAT_SUPERIOR_DAMAGE,
                        Integer.toString(superiorAmount));
            }
            if (hostClan != null) {
                this.attributes.put(net.vekn.vtes.views.Attributes.RETAINER_COMBAT_HOST_CLAN, hostClan.displayName());
            }
            if (vsActingOnly) {
                this.attributes.put(net.vekn.vtes.views.Attributes.RETAINER_COMBAT_VS_ACTING_ONLY, "true");
            }
        }
        return this;
    }

    /**
     * Marks this card as restricted to at most one copy per minion across employ, put-into-play,
     * and transfer effects.
     *
     * @return this builder
     */
    public CardBuilder maxOnePerMinion() {
        this.attributes.put(Card.MAX_ONE_PER_MINION, "true");
        return this;
    }

    /**
     * Marks this retainer card as remaining active even while attached to a vampire in torpor.
     *
     * @return this builder
     */
    public CardBuilder retainerTorporActive() {
        this.attributes.put(Card.RETAINER_TORPOR_ACTIVE, "true");
        return this;
    }

    /**
     * Records starting life for a retainer when employed at superior discipline level (e.g.,
     * {@code Raven Spy [ANI]}).
     *
     * @param life positive superior starting life
     * @return this builder
     */
    public CardBuilder superiorLife(int life) {
        if (life > 0) {
            this.attributes.put(net.vekn.vtes.views.Attributes.SUPERIOR_LIFE, Integer.toString(life));
        }
        return this;
    }

    /**
     * Marks this card as untargetable by Master cards played by other Methuselahs (e.g.,
     * {@code Mimir}).
     *
     * @return this builder
     */
    public CardBuilder immuneToOtherPlayerMasters() {
        this.attributes.put(net.vekn.vtes.views.Attributes.IMMUNE_TO_OTHER_PLAYER_MASTERS, "true");
        return this;
    }

    /**
     * Marks this attached card as making its host untargetable by actions played by other
     * Methuselahs (optionally only while the host is in the ready region).
     *
     * @param readyOnly {@code true} if protection applies only while the host is ready
     * @return this builder
     */
    public CardBuilder hostImmuneToOtherPlayerActions(boolean readyOnly) {
        this.attributes.put(
                readyOnly
                        ? net.vekn.vtes.views.Attributes.HOST_IMMUNE_TO_OTHER_PLAYER_ACTIONS_WHEN_READY
                        : net.vekn.vtes.views.Attributes.HOST_IMMUNE_TO_OTHER_PLAYER_ACTIONS,
                "true");
        return this;
    }

    /**
     * Marks this vampire as satisfying all sect and title requirements on cards (e.g.,
     * {@code Vlad Tepes}).
     *
     * @return this builder
     */
    public CardBuilder meetsAllSectAndTitleRequirements() {
        this.attributes.put(net.vekn.vtes.views.Attributes.MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS, "true");
        return this;
    }

    /**
     * Marks this vampire as counting as holding {@code title} for card requirements (e.g.,
     * {@code Addison Payne} counts as a Prince).
     *
     * @param title political title satisfied for card requirements
     * @return this builder
     */
    public CardBuilder countsAsTitleForRequirements(Title title) {
        if (title != null) {
            this.attributes.put(net.vekn.vtes.views.Attributes.COUNTS_AS_TITLE_FOR_REQUIREMENTS, title.name());
        }
        return this;
    }

    /**
     * Marks this retainer card as immune to non-aggravated damage (e.g., {@code Masquer},
     * {@code Spiritual Protector}).
     *
     * @return this builder
     */
    public CardBuilder immuneToNonAggravated() {
        this.attributes.put(net.vekn.vtes.views.Attributes.IMMUNE_TO_NON_AGGRAVATED, "true");
        return this;
    }

    /**
     * Marks this retainer card so that when it would burn life or be burned while its host is in
     * play, the host burns blood/life instead (e.g., {@code Ilomba}).
     *
     * @return this builder
     */
    public CardBuilder hostTakesRetainerLoss() {
        this.attributes.put(net.vekn.vtes.views.Attributes.HOST_TAKES_RETAINER_LOSS, "true");
        return this;
    }

    /**
     * Marks this attached card so that when a minion controlled by its controller's prey would be
     * burned, the minion is removed from the game instead and this card gains 1 counter (e.g.,
     * {@code Charigger, The Axe}).
     *
     * @return this builder
     */
    public CardBuilder exilePreyBurnedMinionForCounter() {
        this.attributes.put(net.vekn.vtes.views.Attributes.EXILE_PREY_BURNED_MINION_FOR_COUNTER, "true");
        return this;
    }

    /**
     * Marks this vampire as unable to receive any political title (e.g., {@code Lena Rowe}).
     *
     * @return this builder
     */
    public CardBuilder cannotReceiveTitle() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_RECEIVE_TITLE, "true");
        return this;
    }

    /**
     * Marks this Imbued as not gaining a conviction as normal when entering play
     * (e.g., {@code Liz "Ticket312" Thornton}).
     *
     * @return this builder
     */
    public CardBuilder noEnterPlayConviction() {
        this.attributes.put(net.vekn.vtes.views.Attributes.NO_ENTER_PLAY_CONVICTION, "true");
        return this;
    }

    /**
     * Marks this minion as unable to maneuver to long range (e.g., {@code Lorrie Dunsirn}).
     *
     * @return this builder
     */
    public CardBuilder cannotManeuverToLong() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_MANEUVER_TO_LONG, "true");
        return this;
    }

    /**
     * Marks this minion as unable to press to end combat (e.g., {@code Lorrie Dunsirn}).
     *
     * @return this builder
     */
    public CardBuilder cannotPressToEnd() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_PRESS_TO_END, "true");
        return this;
    }

    /**
     * Marks this minion as unable to press to continue combat (e.g., {@code Mukhtar Bey}).
     *
     * @return this builder
     */
    public CardBuilder cannotPressToContinue() {
        this.attributes.put(net.vekn.vtes.views.Attributes.CANNOT_PRESS_TO_CONTINUE, "true");
        return this;
    }

    /**
     * Marks this minion as granting its controller two base master phase actions instead of one
     * while ready (e.g., {@code Nana Buruku} {@code 201035}).
     *
     * @return this builder
     */
    public CardBuilder twoBaseMasterPhaseActions() {
        this.attributes.put(net.vekn.vtes.views.Attributes.TWO_BASE_MASTER_PHASE_ACTIONS, "true");
        return this;
    }

    /**
     * Awards {@code bonus} additional pool when this card's controller ousts their prey, optionally
     * burning this card when triggered (e.g., {@code War of Ages}, {@code Khabar: Glory}).
     *
     * @param bonus         additional pool gained on oust
     * @param burnOnTrigger {@code true} if this card burns to the ash heap when granting the bonus
     * @return this builder
     */
    public CardBuilder predatorOustPoolBonus(int bonus, boolean burnOnTrigger) {
        if (bonus > 0) {
            this.attributes.put(net.vekn.vtes.views.Attributes.PREDATOR_OUST_POOL_BONUS, Integer.toString(bonus));
            if (burnOnTrigger) {
                this.attributes.put(net.vekn.vtes.views.Attributes.BURN_ON_PREDATOR_OUST, "true");
            }
        }
        return this;
    }

    /**
     * Marks this attached card as transferring to a diablerist of {@code sect} when its host is
     * diablerized (e.g., {@code Regent} transfers to a Sabbat diablerist).
     *
     * @param sect sect eligible to take over this attached card on diablerie
     * @return this builder
     */
    public CardBuilder transfersOnDiablerieToSect(Sect sect) {
        if (sect != null) {
            this.attributes.put(net.vekn.vtes.views.Attributes.TRANSFER_ON_DIABLERIE_SECT, sect.name());
        }
        return this;
    }

    /**
     * Marks this action modifier card as distributing the diablerized vampire's blood to every
     * ready vampire controlled by the beneficiary (e.g., {@code Ritual of the Bitter Rose}).
     *
     * @return this builder
     */
    public CardBuilder distributesDiablerieBloodToReadyVampires() {
        this.attributes.put(net.vekn.vtes.views.Attributes.DISTRIBUTE_DIABLERIE_BLOOD, "true");
        return this;
    }

    /**
     * Marks this attached card so it burns when its host resolves a bleed against the card's
     * recorded {@link net.vekn.vtes.views.Attributes#TARGET_PLAYER}, adding {@code bonus} bleed
     * (e.g., {@code Spying Mission}).
     *
     * @param bonus additional bleed applied when burned
     * @return this builder
     */
    public CardBuilder burnAttachedForTargetBleedBonus(int bonus) {
        if (bonus > 0) {
            this.attributes.put(
                    net.vekn.vtes.views.Attributes.BURN_ATTACHED_FOR_TARGET_BLEED_BONUS,
                    Integer.toString(bonus));
        }
        return this;
    }

    /**
     * Records comma-separated {@code cardId:minCount} attachment requirements for Burn Option
     * eligibility checks (e.g., {@code Transcendent Laibon}).
     *
     * @param spec comma-separated {@code cardId:minCount} specification
     * @return this builder
     */
    public CardBuilder burnOptionRequiredAttachments(String spec) {
        if (spec != null && !spec.isBlank()) {
            this.attributes.put(net.vekn.vtes.views.Attributes.BURN_OPTION_REQUIRED_ATTACHMENTS, spec.trim());
        }
        return this;
    }

    private static void addUnique(List<String> list, String value) {
        if (!list.contains(value)) {
            list.add(value);
        }
    }
}
