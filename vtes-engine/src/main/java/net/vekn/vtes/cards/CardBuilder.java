package net.vekn.vtes.cards;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.CrossTableBlockPredicate;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.View;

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
        return new CardBuilder().withId(id);
    }

    /**
     * Sets the card ID.
     *
     * @param id card id
     * @return this builder
     */
    public CardBuilder withId(String id) {
        attributes.put(Card.ID, id);
        return this;
    }

    /**
     * Sets the card ID.
     *
     * @param id card id
     * @return this builder
     */
    public CardBuilder id(String id) {
        return withId(id);
    }

    /**
     * Sets the card name.
     *
     * @param name card name
     * @return this builder
     */
    public CardBuilder withName(String name) {
        attributes.put(Card.NAME, name);
        return this;
    }

    /**
     * Sets the card name.
     *
     * @param name card name
     * @return this builder
     */
    public CardBuilder name(String name) {
        return withName(name);
    }

    /**
     * Sets the card type.
     *
     * @param type card type
     * @return this builder
     */
    public CardBuilder withType(String type) {
        attributes.put(Card.TYPE, type);
        return this;
    }

    /**
     * Sets the card type.
     *
     * @param type card type
     * @return this builder
     */
    public CardBuilder type(String type) {
        return withType(type);
    }

    /**
     * Sets the card clan.
     *
     * @param clan card clan
     * @return this builder
     */
    public CardBuilder withClan(Clan clan) {
        attributes.put(Card.CLAN, clan.toString());
        return this;
    }

    /**
     * Sets the card clan by name.
     *
     * @param clan clan name
     * @return this builder
     */
    public CardBuilder withClan(String clan) {
        attributes.put(Card.CLAN, clan);
        return this;
    }

    /**
     * Sets the card clan.
     *
     * @param clan card clan
     * @return this builder
     */
    public CardBuilder clan(Clan clan) {
        return withClan(clan);
    }

    /**
     * Sets the card clan by name.
     *
     * @param clan clan name
     * @return this builder
     */
    public CardBuilder clan(String clan) {
        return withClan(clan);
    }

    /**
     * Sets the card sect.
     *
     * @param sect card sect
     * @return this builder
     */
    public CardBuilder withSect(Sect sect) {
        attributes.put(Card.SECT, sect.toString());
        return this;
    }

    /**
     * Sets the card sect.
     *
     * @param sect card sect
     * @return this builder
     */
    public CardBuilder sect(Sect sect) {
        return withSect(sect);
    }

    /**
     * Sets the vampire title.
     *
     * @param title card title
     * @return this builder
     */
    public CardBuilder withTitle(Title title) {
        attributes.put(Card.TITLE, title.toString());
        return this;
    }

    /**
     * Sets the vampire title.
     *
     * @param title card title
     * @return this builder
     */
    public CardBuilder title(Title title) {
        return withTitle(title);
    }

    /**
     * Sets the localized title city.
     *
     * @param city title city
     * @return this builder
     */
    public CardBuilder withCity(String city) {
        attributes.put(Card.CITY, city);
        return this;
    }

    /**
     * Sets the localized title city.
     *
     * @param city title city
     * @return this builder
     */
    public CardBuilder city(String city) {
        return withCity(city);
    }

    /**
     * Sets the crypt card grouping.
     *
     * @param group crypt group number
     * @return this builder
     */
    public CardBuilder withGroup(int group) {
        attributes.put(Card.GROUP, Integer.toString(group));
        return this;
    }

    /**
     * Sets the crypt card grouping.
     *
     * @param group crypt group string
     * @return this builder
     */
    public CardBuilder withGroup(String group) {
        attributes.put(Card.GROUP, group);
        return this;
    }

    /**
     * Sets the crypt card grouping.
     *
     * @param group crypt group number
     * @return this builder
     */
    public CardBuilder group(int group) {
        return withGroup(group);
    }

    /**
     * Sets the crypt card grouping.
     *
     * @param group crypt group string
     * @return this builder
     */
    public CardBuilder group(String group) {
        return withGroup(group);
    }

    /**
     * Sets minion base strength.
     *
     * @param strength base strength
     * @return this builder
     */
    public CardBuilder withStrength(int strength) {
        attributes.put(Card.STRENGTH, Integer.toString(strength));
        return this;
    }

    /**
     * Sets minion base strength.
     *
     * @param strength base strength
     * @return this builder
     */
    public CardBuilder strength(int strength) {
        return withStrength(strength);
    }

    /**
     * Sets minion base bleed.
     *
     * @param bleed base bleed
     * @return this builder
     */
    public CardBuilder withBleed(int bleed) {
        attributes.put(Card.BLEED, Integer.toString(bleed));
        return this;
    }

    /**
     * Sets minion base bleed.
     *
     * @param bleed base bleed
     * @return this builder
     */
    public CardBuilder bleed(int bleed) {
        return withBleed(bleed);
    }

    /**
     * Sets the creature or card subtype (e.g. {@code Zombie}, {@code Ghoul}).
     *
     * @param subtype subtype name
     * @return this builder
     */
    public CardBuilder subtype(String subtype) {
        attributes.put(Card.SUBTYPE, subtype);
        return this;
    }

    /**
     * Sets minion base stealth modifier.
     *
     * @param stealth base stealth
     * @return this builder
     */
    public CardBuilder withStealth(int stealth) {
        attributes.put(Card.STEALTH, Integer.toString(stealth));
        return this;
    }

    /**
     * Sets minion base stealth modifier.
     *
     * @param stealth base stealth
     * @return this builder
     */
    public CardBuilder stealth(int stealth) {
        return withStealth(stealth);
    }

    /**
     * Sets minion base intercept modifier.
     *
     * @param intercept base intercept
     * @return this builder
     */
    public CardBuilder withIntercept(int intercept) {
        attributes.put(Card.INTERCEPT, Integer.toString(intercept));
        return this;
    }

    /**
     * Sets minion base intercept modifier.
     *
     * @param intercept base intercept
     * @return this builder
     */
    public CardBuilder intercept(int intercept) {
        return withIntercept(intercept);
    }

    /**
     * Sets vampire base capacity.
     *
     * @param capacity vampire capacity
     * @return this builder
     */
    public CardBuilder withCapacity(int capacity) {
        attributes.put(Card.CAPACITY, Integer.toString(capacity));
        return this;
    }

    /**
     * Sets vampire base capacity.
     *
     * @param capacity vampire capacity
     * @return this builder
     */
    public CardBuilder capacity(int capacity) {
        return withCapacity(capacity);
    }

    /**
     * Sets ally or retainer starting life.
     *
     * @param life starting life
     * @return this builder
     */
    public CardBuilder withLife(int life) {
        attributes.put(Card.LIFE, Integer.toString(life));
        return this;
    }

    /**
     * Sets ally or retainer starting life.
     *
     * @param life starting life
     * @return this builder
     */
    public CardBuilder life(int life) {
        return withLife(life);
    }

    /**
     * Adds a discipline and its level to the card.
     *
     * @param discipline discipline name
     * @param level      discipline proficiency level
     * @return this builder
     */
    public CardBuilder withDiscipline(String discipline, DisciplineLevel level) {
        attributes.put(discipline, level.toString());
        return this;
    }

    /**
     * Parses and assigns disciplines from an abbreviation string (e.g. "dom PRE for").
     *
     * @param disciplines discipline abbreviation string
     * @return this builder
     */
    public CardBuilder withDisciplines(String disciplines) {
        if (disciplines != null && !disciplines.isBlank()) {
            DisciplineHelper.parse(disciplines).forEach(entry -> withDiscipline(entry.discipline(), entry.level()));
        }
        return this;
    }

    /**
     * Parses and assigns disciplines from an abbreviation string.
     *
     * @param disciplines discipline abbreviation string
     * @return this builder
     */
    public CardBuilder disciplines(String disciplines) {
        return withDisciplines(disciplines);
    }

    /**
     * Adds a list of parsed discipline entries.
     *
     * @param disciplines list of discipline entries
     * @return this builder
     */
    public CardBuilder withDisciplines(List<DisciplineHelper.DisciplineEntry> disciplines) {
        if (disciplines != null) {
            disciplines.forEach(entry -> withDiscipline(entry.discipline(), entry.level()));
        }
        return this;
    }

    /**
     * Sets the card blood cost.
     *
     * @param cost blood cost
     * @return this builder
     */
    public CardBuilder withBloodCost(int cost) {
        attributes.put(Card.BLOOD_COST, Integer.toString(cost));
        return this;
    }

    /**
     * Sets the card blood cost.
     *
     * @param cost blood cost string
     * @return this builder
     */
    public CardBuilder withBloodCost(String cost) {
        attributes.put(Card.BLOOD_COST, cost);
        return this;
    }

    /**
     * Sets the card blood cost.
     *
     * @param cost blood cost
     * @return this builder
     */
    public CardBuilder bloodCost(int cost) {
        return withBloodCost(cost);
    }

    /**
     * Sets the card blood cost.
     *
     * @param cost blood cost string
     * @return this builder
     */
    public CardBuilder bloodCost(String cost) {
        return withBloodCost(cost);
    }

    /**
     * Sets the card pool cost.
     *
     * @param cost pool cost
     * @return this builder
     */
    public CardBuilder withPoolCost(int cost) {
        attributes.put(Card.POOL_COST, Integer.toString(cost));
        return this;
    }

    /**
     * Sets the card pool cost.
     *
     * @param cost pool cost string
     * @return this builder
     */
    public CardBuilder withPoolCost(String cost) {
        attributes.put(Card.POOL_COST, cost);
        return this;
    }

    /**
     * Sets the card pool cost.
     *
     * @param cost pool cost
     * @return this builder
     */
    public CardBuilder poolCost(int cost) {
        return withPoolCost(cost);
    }

    /**
     * Sets the card pool cost.
     *
     * @param cost pool cost string
     * @return this builder
     */
    public CardBuilder poolCost(String cost) {
        return withPoolCost(cost);
    }

    /**
     * Sets the card conviction cost.
     *
     * @param cost conviction cost
     * @return this builder
     */
    public CardBuilder withConvictionCost(int cost) {
        attributes.put(Card.CONVICTION_COST, Integer.toString(cost));
        return this;
    }

    /**
     * Sets the card conviction cost.
     *
     * @param cost conviction cost string
     * @return this builder
     */
    public CardBuilder withConvictionCost(String cost) {
        attributes.put(Card.CONVICTION_COST, cost);
        return this;
    }

    /**
     * Sets the card conviction cost.
     *
     * @param cost conviction cost
     * @return this builder
     */
    public CardBuilder convictionCost(int cost) {
        return withConvictionCost(cost);
    }

    /**
     * Sets the card conviction cost.
     *
     * @param cost conviction cost string
     * @return this builder
     */
    public CardBuilder convictionCost(String cost) {
        return withConvictionCost(cost);
    }

    /**
     * Sets whether the card has a burn option.
     *
     * @param burnOption whether card has burn option
     * @return this builder
     */
    public CardBuilder withBurnOption(boolean burnOption) {
        attributes.put(Card.BURN_OPTION, Boolean.toString(burnOption));
        return this;
    }

    /**
     * Marks the card as having a burn option.
     *
     * @return this builder
     */
    public CardBuilder burnOption() {
        return withBurnOption(true);
    }

    /**
     * Sets whether the card has a burn option.
     *
     * @param burnOption whether card has burn option
     * @return this builder
     */
    public CardBuilder burnOption(boolean burnOption) {
        return withBurnOption(burnOption);
    }

    /**
     * Sets whether the card is banned.
     *
     * @param banned whether card is banned
     * @return this builder
     */
    public CardBuilder withBanned(boolean banned) {
        attributes.put(Card.BANNED, Boolean.toString(banned));
        return this;
    }

    /**
     * Marks the card as banned.
     *
     * @return this builder
     */
    public CardBuilder banned() {
        return withBanned(true);
    }

    /**
     * Sets whether the card is banned.
     *
     * @param banned whether card is banned
     * @return this builder
     */
    public CardBuilder banned(boolean banned) {
        return withBanned(banned);
    }

    /**
     * Associates an intrinsic self game action ID with the card.
     *
     * @param gameAction action definition ID, must not be null
     * @return this builder
     */
    public CardBuilder withGameAction(String gameAction) {
        Objects.requireNonNull(gameAction, "gameAction is null");
        addUnique(this.gameActionIds, gameAction);
        return this;
    }

    /**
     * Associates an intrinsic self game action ID with the card.
     *
     * @param gameAction action definition ID, must not be null
     * @return this builder
     */
    public CardBuilder gameAction(String gameAction) {
        return withGameAction(gameAction);
    }

    /**
     * Registers a {@link GameActionDefinition} directly on the card as an intrinsic
     * self game action.
     *
     * @param definition action definition, must not be null
     * @return this builder
     */
    public CardBuilder withGameAction(GameActionDefinition definition) {
        Objects.requireNonNull(definition, "definition is null");
        this.definedGameActions.add(definition);
        return withGameAction(definition.id());
    }

    /**
     * Registers a {@link GameActionDefinition} directly on the card as an intrinsic
     * self game action.
     *
     * @param definition action definition, must not be null
     * @return this builder
     */
    public CardBuilder gameAction(GameActionDefinition definition) {
        return withGameAction(definition);
    }

    /**
     * Registers a {@link GameActionDefinitionBuilder} directly on the card as an
     * intrinsic self game action, defaulting missing ID and name from the card.
     *
     * @param builder action definition builder, must not be null
     * @return this builder
     */
    public CardBuilder withGameAction(GameActionDefinitionBuilder builder) {
        Objects.requireNonNull(builder, "builder is null");
        this.pendingGameActions.add(new PendingAction(builder, false));
        return this;
    }

    /**
     * Registers a {@link GameActionDefinitionBuilder} directly on the card as an
     * intrinsic self game action, defaulting missing ID and name from the card.
     *
     * @param builder action definition builder, must not be null
     * @return this builder
     */
    public CardBuilder gameAction(GameActionDefinitionBuilder builder) {
        return withGameAction(builder);
    }

    /**
     * Associates a game action ID provided by this card while in play to
     * attached hosts or qualifying in-play permanents.
     *
     * @param gameAction provided action definition ID, must not be null
     * @return this builder
     */
    public CardBuilder withProvidedGameAction(String gameAction) {
        Objects.requireNonNull(gameAction, "gameAction is null");
        addUnique(this.providedGameActionIds, gameAction);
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
        return withProvidedGameAction(gameAction);
    }

    /**
     * Registers a {@link GameActionDefinition} provided by this card while in play
     * to attached hosts or qualifying in-play permanents.
     *
     * @param definition provided action definition, must not be null
     * @return this builder
     */
    public CardBuilder withProvidedGameAction(GameActionDefinition definition) {
        Objects.requireNonNull(definition, "definition is null");
        this.definedGameActions.add(definition);
        return withProvidedGameAction(definition.id());
    }

    /**
     * Registers a {@link GameActionDefinition} provided by this card while in play
     * to attached hosts or qualifying in-play permanents.
     *
     * @param definition provided action definition, must not be null
     * @return this builder
     */
    public CardBuilder providedGameAction(GameActionDefinition definition) {
        return withProvidedGameAction(definition);
    }

    /**
     * Registers a {@link GameActionDefinitionBuilder} provided by this card while in
     * play to attached hosts or qualifying in-play permanents, defaulting missing ID
     * and name from the card.
     *
     * @param builder provided action definition builder, must not be null
     * @return this builder
     */
    public CardBuilder withProvidedGameAction(GameActionDefinitionBuilder builder) {
        Objects.requireNonNull(builder, "builder is null");
        this.pendingGameActions.add(new PendingAction(builder, true));
        return this;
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
        return withProvidedGameAction(builder);
    }

    /**
     * Registers an ongoing {@link ActionDefinition} directly on the card.
     *
     * @param definition the ongoing action definition, must not be null
     * @return this builder
     */
    public CardBuilder withActionDefinition(ActionDefinition definition) {
        this.definedActionDefinitions.add(Objects.requireNonNull(definition, "definition is null"));
        return this;
    }

    /**
     * Registers an ongoing {@link ActionDefinition} directly on the card.
     *
     * @param definition the ongoing action definition, must not be null
     * @return this builder
     */
    public CardBuilder actionDefinition(ActionDefinition definition) {
        return withActionDefinition(definition);
    }

    /**
     * Registers an {@link ActionEffectDefinition} directly on the card.
     *
     * @param definition the attached action effect definition, must not be null
     * @return this builder
     */
    public CardBuilder withActionEffectDefinition(ActionEffectDefinition definition) {
        this.definedActionEffectDefinitions.add(Objects.requireNonNull(definition, "definition is null"));
        return this;
    }

    /**
     * Registers an {@link ActionEffectDefinition} directly on the card.
     *
     * @param definition the attached action effect definition, must not be null
     * @return this builder
     */
    public CardBuilder actionEffectDefinition(ActionEffectDefinition definition) {
        return withActionEffectDefinition(definition);
    }

    /**
     * Registers a {@link ReferendumDefinition} directly on the card.
     *
     * @param definition the referendum definition, must not be null
     * @return this builder
     */
    public CardBuilder withReferendumDefinition(ReferendumDefinition definition) {
        this.definedReferendumDefinitions.add(Objects.requireNonNull(definition, "definition is null"));
        return this;
    }

    /**
     * Registers a {@link ReferendumDefinition} directly on the card.
     *
     * @param definition the referendum definition, must not be null
     * @return this builder
     */
    public CardBuilder referendumDefinition(ReferendumDefinition definition) {
        return withReferendumDefinition(definition);
    }

    /**
     * Adds an ongoing attribute effect provided by this card.
     *
     * @param effect the attribute effect
     * @return this builder
     */
    public CardBuilder withAttributeEffect(AttributeEffect effect) {
        Objects.requireNonNull(effect, "effect is null");
        this.attributeEffects.add(effect);
        return this;
    }

    /**
     * Adds an ongoing attribute effect provided by this card.
     *
     * @param effect the attribute effect
     * @return this builder
     */
    public CardBuilder attributeEffect(AttributeEffect effect) {
        return withAttributeEffect(effect);
    }

    /**
     * Adds a numeric delta attribute effect unconditionally.
     *
     * @param attribute target attribute
     * @param delta     numeric delta
     * @return this builder
     */
    public CardBuilder withAttributeEffect(String attribute, int delta) {
        return withAttributeEffect(attribute, delta, null, null);
    }

    /**
     * Adds a numeric delta attribute effect scoped to a play-mode effect level.
     *
     * @param attribute   target attribute
     * @param delta       numeric delta
     * @param effectLevel required effect level marker on the card entity, or {@code null}
     * @return this builder
     */
    public CardBuilder withAttributeEffect(String attribute, int delta, String effectLevel) {
        return withAttributeEffect(attribute, delta, null, effectLevel);
    }

    /**
     * Adds a numeric delta attribute effect conditionally.
     *
     * @param attribute target attribute
     * @param delta     numeric delta
     * @param condition predicate condition on host view
     * @return this builder
     */
    public CardBuilder withAttributeEffect(String attribute, int delta, Predicate<View> condition) {
        return withAttributeEffect(attribute, delta, condition, null);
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
    public CardBuilder withAttributeEffect(String attribute, int delta, Predicate<View> condition, String effectLevel) {
        String cardName = attributes.get(Card.NAME);
        String desc = (delta >= 0 ? "+" + delta : String.valueOf(delta)) + " " + attribute +
                (cardName != null ? " from " + cardName : "");
        return withAttributeEffect(NumericAttributeEffect.delta(attribute, delta, desc, condition, effectLevel));
    }

    /**
     * Adds a numeric delta attribute effect unconditionally.
     *
     * @param attribute target attribute
     * @param delta     numeric delta
     * @return this builder
     */
    public CardBuilder attributeEffect(String attribute, int delta) {
        return withAttributeEffect(attribute, delta);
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
        return withAttributeEffect(attribute, delta, effectLevel);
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
        return withAttributeEffect(attribute, delta, condition);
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
        return withAttributeEffect(attribute, delta, condition, effectLevel);
    }

    /**
     * Adds an enum override attribute effect unconditionally.
     *
     * @param <E>       enum type
     * @param attribute target attribute
     * @param enumValue new enum value
     * @return this builder
     */
    public <E extends Enum<E>> CardBuilder withAttributeEffect(String attribute, E enumValue) {
        return withAttributeEffect(attribute, enumValue, null, null);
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
    public <E extends Enum<E>> CardBuilder withAttributeEffect(String attribute, E enumValue, String effectLevel) {
        return withAttributeEffect(attribute, enumValue, null, effectLevel);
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
    public <E extends Enum<E>> CardBuilder withAttributeEffect(String attribute, E enumValue, Predicate<View> condition) {
        return withAttributeEffect(attribute, enumValue, condition, null);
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
    public <E extends Enum<E>> CardBuilder withAttributeEffect(
            String attribute,
            E enumValue,
            Predicate<View> condition,
            String effectLevel) {
        String cardName = attributes.get(Card.NAME);
        String desc = attribute + " set to " + enumValue +
                (cardName != null ? " by " + cardName : "");
        return withAttributeEffect(EnumAttributeEffect.set(attribute, enumValue, desc, condition, effectLevel));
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
        return withAttributeEffect(attribute, enumValue);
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
        return withAttributeEffect(attribute, enumValue, effectLevel);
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
        return withAttributeEffect(attribute, enumValue, condition);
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
        return withAttributeEffect(attribute, enumValue, condition, effectLevel);
    }

    /**
     * Adds an ongoing attribute effect increasing a vampire's discipline proficiency by one level.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return this builder
     */
    public CardBuilder withDisciplineEffect(String discipline) {
        Objects.requireNonNull(discipline, "discipline is null");
        return withAttributeEffect(StandardGameActions.disciplineLevelEffect(discipline, attributes.get(Card.NAME)));
    }

    /**
     * Adds an ongoing attribute effect increasing a vampire's discipline proficiency by one level.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return this builder
     */
    public CardBuilder disciplineEffect(String discipline) {
        return withDisciplineEffect(discipline);
    }

    /**
     * Adds the ongoing attribute effects for a Discipline Master card (one increasing
     * {@code discipline} by one level, and for non-Maleficia/non-Striga cards one increasing
     * capacity by 1).
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return this builder
     */
    public CardBuilder withDisciplineMasterEffects(String discipline) {
        Objects.requireNonNull(discipline, "discipline is null");
        this.attributes.put(net.vekn.vtes.views.Attributes.DISCIPLINE_CARD, "true");
        disciplineMaster(discipline);
        for (AttributeEffect effect : StandardGameActions.disciplineMasterEffects(discipline, attributes.get(Card.NAME))) {
            withAttributeEffect(effect);
        }
        return this;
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
        return withDisciplineMasterEffects(discipline);
    }

    /**
     * Sets whether this card is unique.
     *
     * @param unique uniqueness status
     * @return this builder
     */
    public CardBuilder withUnique(boolean unique) {
        this.attributes.put(Card.UNIQUE, String.valueOf(unique));
        return this;
    }

    /**
     * Sets whether this card is unique.
     *
     * @param unique uniqueness status
     * @return this builder
     */
    public CardBuilder unique(boolean unique) {
        return withUnique(unique);
    }

    /**
     * Marks the card as unique.
     *
     * @return this builder
     */
    public CardBuilder unique() {
        return withUnique(true);
    }

    /**
     * Marks the card as non-unique.
     *
     * @return this builder
     */
    public CardBuilder nonUnique() {
        return withUnique(false);
    }

    /**
     * Sets whether this card is a location permanent.
     *
     * @param location whether card is a location
     * @return this builder
     */
    public CardBuilder withLocation(boolean location) {
        this.attributes.put(Card.LOCATION, Boolean.toString(location));
        return this;
    }

    /**
     * Sets whether this card is a location permanent.
     *
     * @param location whether card is a location
     * @return this builder
     */
    public CardBuilder location(boolean location) {
        return withLocation(location);
    }

    /**
     * Marks this card as a location permanent.
     *
     * @return this builder
     */
    public CardBuilder location() {
        return withLocation(true);
    }

    /**
     * Sets whether this card is a hunting ground.
     *
     * @param huntingGround whether card is a hunting ground
     * @return this builder
     */
    public CardBuilder withHuntingGround(boolean huntingGround) {
        this.attributes.put(Card.HUNTING_GROUND, Boolean.toString(huntingGround));
        return this;
    }

    /**
     * Sets whether this card is a hunting ground.
     *
     * @param huntingGround whether card is a hunting ground
     * @return this builder
     */
    public CardBuilder huntingGround(boolean huntingGround) {
        return withHuntingGround(huntingGround);
    }

    /**
     * Marks this card as a hunting ground.
     *
     * @return this builder
     */
    public CardBuilder huntingGround() {
        return withHuntingGround(true);
    }

    /**
     * Sets whether this card is an archetype master card.
     *
     * @param archetype whether card is an archetype
     * @return this builder
     */
    public CardBuilder withArchetype(boolean archetype) {
        this.attributes.put(Card.ARCHETYPE, Boolean.toString(archetype));
        return this;
    }

    /**
     * Sets whether this card is an archetype master card.
     *
     * @param archetype whether card is an archetype
     * @return this builder
     */
    public CardBuilder archetype(boolean archetype) {
        return withArchetype(archetype);
    }

    /**
     * Marks this card as an archetype master card.
     *
     * @return this builder
     */
    public CardBuilder archetype() {
        return withArchetype(true);
    }

    /**
     * Sets whether this card has the {@code Trifle} keyword.
     *
     * @param trifle whether card is a trifle
     * @return this builder
     */
    public CardBuilder withTrifle(boolean trifle) {
        this.attributes.put(Card.TRIFLE, Boolean.toString(trifle));
        return this;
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
     * Grants immunity to {@code Frenzy} cards to this vampire or to the minion this card
     * (equipment, path, retainer, or attached master) is attached to via
     * {@link Attributes#FRENZY_IMMUNE}.
     *
     * @return this builder
     */
    public CardBuilder frenzyImmune() {
        String cardName = attributes.get(Card.NAME);
        String sourceLabel = cardName != null && !cardName.isBlank() ? cardName : attributes.get(Card.ID);
        String desc = "Immune to frenzy cards" + (sourceLabel != null ? " (" + sourceLabel + ")" : "");
        return withAttributeEffect(new AttributeEffect() {
            @Override
            public String attribute() {
                return net.vekn.vtes.views.Attributes.FRENZY_IMMUNE;
            }

            @Override
            public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                return current != null
                        ? current.alter(Boolean.TRUE.toString(), desc)
                        : net.vekn.vtes.views.Value.of(Boolean.TRUE.toString(), desc);
            }
        });
    }

    /**
     * Sets whether this card has the {@code Trifle} keyword.
     *
     * @param trifle whether card is a trifle
     * @return this builder
     */
    public CardBuilder trifle(boolean trifle) {
        return withTrifle(trifle);
    }

    /**
     * Marks this card with the {@code Trifle} keyword.
     *
     * @return this builder
     */
    public CardBuilder trifle() {
        return withTrifle(true);
    }

    /**
     * Sets whether this card cannot act.
     *
     * @param cannotAct whether card cannot act
     * @return this builder
     */
    public CardBuilder withCannotAct(boolean cannotAct) {
        this.attributes.put(Card.CANNOT_ACT, Boolean.toString(cannotAct));
        return this;
    }

    /**
     * Sets whether this card cannot act.
     *
     * @param cannotAct whether card cannot act
     * @return this builder
     */
    public CardBuilder cannotAct(boolean cannotAct) {
        return withCannotAct(cannotAct);
    }

    /**
     * Marks this card as unable to perform actions.
     *
     * @return this builder
     */
    public CardBuilder cannotAct() {
        return withCannotAct(true);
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
    public CardBuilder withBlackHand(boolean blackHand) {
        attributes.put(Card.BLACK_HAND, Boolean.toString(blackHand));
        return this;
    }

    /**
     * Sets whether the vampire has the Black Hand trait.
     *
     * @param blackHand whether card has the Black Hand trait
     * @return this builder
     */
    public CardBuilder blackHand(boolean blackHand) {
        return withBlackHand(blackHand);
    }

    /**
     * Marks the vampire as having the Black Hand trait.
     *
     * @return this builder
     */
    public CardBuilder blackHand() {
        return withBlackHand(true);
    }

    /**
     * Sets whether the vampire has the Seraph trait.
     *
     * @param seraph whether card has the Seraph trait
     * @return this builder
     */
    public CardBuilder withSeraph(boolean seraph) {
        attributes.put(Card.SERAPH, Boolean.toString(seraph));
        return this;
    }

    /**
     * Sets whether the vampire has the Seraph trait.
     *
     * @param seraph whether card has the Seraph trait
     * @return this builder
     */
    public CardBuilder seraph(boolean seraph) {
        return withSeraph(seraph);
    }

    /**
     * Marks the vampire as having the Seraph trait.
     *
     * @return this builder
     */
    public CardBuilder seraph() {
        return withSeraph(true);
    }

    /**
     * Sets whether the vampire has the Infernal trait.
     *
     * @param infernal whether card has the Infernal trait
     * @return this builder
     */
    public CardBuilder withInfernal(boolean infernal) {
        attributes.put(Card.INFERNAL, Boolean.toString(infernal));
        return this;
    }

    /**
     * Sets whether the vampire has the Infernal trait.
     *
     * @param infernal whether card has the Infernal trait
     * @return this builder
     */
    public CardBuilder infernal(boolean infernal) {
        return withInfernal(infernal);
    }

    /**
     * Marks the vampire as having the Infernal trait.
     *
     * @return this builder
     */
    public CardBuilder infernal() {
        return withInfernal(true);
    }

    /**
     * Sets whether the vampire has the Red List trait.
     *
     * @param redList whether card has the Red List trait
     * @return this builder
     */
    public CardBuilder withRedList(boolean redList) {
        attributes.put(Card.RED_LIST, Boolean.toString(redList));
        return this;
    }

    /**
     * Sets whether the vampire has the Red List trait.
     *
     * @param redList whether card has the Red List trait
     * @return this builder
     */
    public CardBuilder redList(boolean redList) {
        return withRedList(redList);
    }

    /**
     * Marks the vampire as having the Red List trait.
     *
     * @return this builder
     */
    public CardBuilder redList() {
        return withRedList(true);
    }

    /**
     * Sets whether the vampire has the Sterile trait.
     *
     * @param sterile whether card has the Sterile trait
     * @return this builder
     */
    public CardBuilder withSterile(boolean sterile) {
        attributes.put(Card.STERILE, Boolean.toString(sterile));
        return this;
    }

    /**
     * Sets whether the vampire has the Sterile trait.
     *
     * @param sterile whether card has the Sterile trait
     * @return this builder
     */
    public CardBuilder sterile(boolean sterile) {
        return withSterile(sterile);
    }

    /**
     * Marks the vampire as having the Sterile trait.
     *
     * @return this builder
     */
    public CardBuilder sterile() {
        return withSterile(true);
    }

    /**
     * Sets whether the vampire has the Scarce trait.
     *
     * @param scarce whether card has the Scarce trait
     * @return this builder
     */
    public CardBuilder withScarce(boolean scarce) {
        attributes.put(Card.SCARCE, Boolean.toString(scarce));
        return this;
    }

    /**
     * Sets whether the vampire has the Scarce trait.
     *
     * @param scarce whether card has the Scarce trait
     * @return this builder
     */
    public CardBuilder scarce(boolean scarce) {
        return withScarce(scarce);
    }

    /**
     * Marks the vampire as having the Scarce trait.
     *
     * @return this builder
     */
    public CardBuilder scarce() {
        return withScarce(true);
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
    public CardBuilder withPath(String path) {
        Objects.requireNonNull(path, "path is null");
        this.attributes.put(Card.PATH, path);
        return this;
    }

    /**
     * Sets the Path of Enlightenment required or followed by the card.
     *
     * @param path the path name, must not be null
     * @return this builder
     */
    public CardBuilder path(String path) {
        return withPath(path);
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
        boolean isCrypt = isVampire || "Imbued".equals(type) || attributes.get(Card.GROUP) != null;
        if (isCrypt) {
            addUnique(resolvedGameActions, StandardGameActions.INFLUENCE_TO);
            addUnique(resolvedGameActions, StandardGameActions.INFLUENCE_FROM);
            addUnique(resolvedGameActions, StandardGameActions.INFLUENCE_OUT);
            addUnique(resolvedGameActions, StandardGameActions.BLEED);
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
                titleContestCostModifiers);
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

    private static void addUnique(List<String> list, String value) {
        if (!list.contains(value)) {
            list.add(value);
        }
    }
}
