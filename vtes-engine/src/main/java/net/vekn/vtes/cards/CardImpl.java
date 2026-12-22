package net.vekn.vtes.cards;

import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.TitleUniqueness;
import net.vekn.vtes.triggers.TriggerDefinition;

import java.util.*;

/**
 * Immutable implementation of {@link Card} backed by attribute and effect maps.
 */
class CardImpl implements Card {
    private final Map<String, String> attributes;
    private final List<String> gameActionIds;
    private final List<String> providedGameActionIds;
    private final List<GameActionDefinition> definedGameActions;
    private final List<ActionDefinition> definedActionDefinitions;
    private final List<ActionEffectDefinition> definedActionEffectDefinitions;
    private final List<ReferendumDefinition> definedReferendumDefinitions;
    private final List<CombatEffectDefinition> definedCombatEffectDefinitions;
    private final WeaponDefinition weaponDefinition;
    private final List<AttributeEffect> attributeEffects;
    private final List<CrossTableBlockPredicate> crossTableBlockPredicates;
    private final List<String> triggerIds;
    private final List<TriggerDefinition> definedTriggers;
    private final List<CostModifier> costModifiers;
    private final List<CostModifier.AlternateCostSource> alternateCostSources;
    private final List<CostModifier.TitleContestCostModifier> titleContestCostModifiers;
    private final List<CostModifier.RescueCostModifier> rescueCostModifiers;
    private final List<CombatModifier> combatModifiers;
    private final List<ReferendumModifier> referendumModifiers;
    private final List<ActionModifier> actionModifiers;
    private final List<CardPlayClanMatcher> cardPlayClanMatchers;

    CardImpl(Map<String, String> attributes, List<String> gameActionIds) {
        this(attributes, gameActionIds, List.of(), List.of(), List.of(), List.of(), List.of());
    }

    CardImpl(Map<String, String> attributes, List<String> gameActionIds, List<AttributeEffect> attributeEffects) {
        this(attributes, gameActionIds, List.of(), attributeEffects, List.of(), List.of(), List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects, List.of(), List.of(), List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, List.of(), List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions, List.of(), null);
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, List.of(), List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, triggerIds, definedTriggers,
                List.of(), List.of(), List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers,
            List<CostModifier> costModifiers,
            List<CostModifier.AlternateCostSource> alternateCostSources) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, triggerIds, definedTriggers,
                costModifiers, alternateCostSources, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers,
            List<CostModifier> costModifiers,
            List<CostModifier.AlternateCostSource> alternateCostSources,
            List<CostModifier.TitleContestCostModifier> titleContestCostModifiers) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, triggerIds, definedTriggers,
                costModifiers, alternateCostSources, titleContestCostModifiers, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers,
            List<CostModifier> costModifiers,
            List<CostModifier.AlternateCostSource> alternateCostSources,
            List<CostModifier.TitleContestCostModifier> titleContestCostModifiers,
            List<CostModifier.RescueCostModifier> rescueCostModifiers) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, triggerIds, definedTriggers,
                costModifiers, alternateCostSources, titleContestCostModifiers,
                rescueCostModifiers, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers,
            List<CostModifier> costModifiers,
            List<CostModifier.AlternateCostSource> alternateCostSources,
            List<CostModifier.TitleContestCostModifier> titleContestCostModifiers,
            List<CostModifier.RescueCostModifier> rescueCostModifiers,
            List<CombatModifier> combatModifiers) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, triggerIds, definedTriggers,
                costModifiers, alternateCostSources, titleContestCostModifiers,
                rescueCostModifiers, combatModifiers, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers,
            List<CostModifier> costModifiers,
            List<CostModifier.AlternateCostSource> alternateCostSources,
            List<CostModifier.TitleContestCostModifier> titleContestCostModifiers,
            List<CostModifier.RescueCostModifier> rescueCostModifiers,
            List<CombatModifier> combatModifiers,
            List<ReferendumModifier> referendumModifiers) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, triggerIds, definedTriggers,
                costModifiers, alternateCostSources, titleContestCostModifiers,
                rescueCostModifiers, combatModifiers, referendumModifiers, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers,
            List<CostModifier> costModifiers,
            List<CostModifier.AlternateCostSource> alternateCostSources,
            List<CostModifier.TitleContestCostModifier> titleContestCostModifiers,
            List<CostModifier.RescueCostModifier> rescueCostModifiers,
            List<CombatModifier> combatModifiers,
            List<ReferendumModifier> referendumModifiers,
            List<ActionModifier> actionModifiers) {
        this(attributes, gameActionIds, providedGameActionIds, attributeEffects,
                definedGameActions, definedActionDefinitions, definedActionEffectDefinitions,
                crossTableBlockPredicates, definedReferendumDefinitions,
                definedCombatEffectDefinitions, weaponDefinition, triggerIds, definedTriggers,
                costModifiers, alternateCostSources, titleContestCostModifiers,
                rescueCostModifiers, combatModifiers, referendumModifiers, actionModifiers, List.of());
    }

    CardImpl(
            Map<String, String> attributes,
            List<String> gameActionIds,
            List<String> providedGameActionIds,
            List<AttributeEffect> attributeEffects,
            List<GameActionDefinition> definedGameActions,
            List<ActionDefinition> definedActionDefinitions,
            List<ActionEffectDefinition> definedActionEffectDefinitions,
            List<CrossTableBlockPredicate> crossTableBlockPredicates,
            List<ReferendumDefinition> definedReferendumDefinitions,
            List<CombatEffectDefinition> definedCombatEffectDefinitions,
            WeaponDefinition weaponDefinition,
            List<String> triggerIds,
            List<TriggerDefinition> definedTriggers,
            List<CostModifier> costModifiers,
            List<CostModifier.AlternateCostSource> alternateCostSources,
            List<CostModifier.TitleContestCostModifier> titleContestCostModifiers,
            List<CostModifier.RescueCostModifier> rescueCostModifiers,
            List<CombatModifier> combatModifiers,
            List<ReferendumModifier> referendumModifiers,
            List<ActionModifier> actionModifiers,
            List<CardPlayClanMatcher> cardPlayClanMatchers) {
        this.attributes = Map.copyOf(attributes);
        this.gameActionIds = gameActionIds != null ? List.copyOf(gameActionIds) : List.of();
        this.providedGameActionIds = providedGameActionIds != null ? List.copyOf(providedGameActionIds) : List.of();
        this.attributeEffects = attributeEffects != null ? List.copyOf(attributeEffects) : List.of();
        this.definedGameActions = definedGameActions != null ? List.copyOf(definedGameActions) : List.of();
        this.definedActionDefinitions = definedActionDefinitions != null
                ? List.copyOf(definedActionDefinitions)
                : List.of();
        this.definedActionEffectDefinitions = definedActionEffectDefinitions != null
                ? List.copyOf(definedActionEffectDefinitions)
                : List.of();
        this.crossTableBlockPredicates = crossTableBlockPredicates != null
                ? List.copyOf(crossTableBlockPredicates)
                : List.of();
        this.definedReferendumDefinitions = definedReferendumDefinitions != null
                ? List.copyOf(definedReferendumDefinitions)
                : List.of();
        this.definedCombatEffectDefinitions = definedCombatEffectDefinitions != null
                ? List.copyOf(definedCombatEffectDefinitions)
                : List.of();
        this.weaponDefinition = weaponDefinition;
        this.triggerIds = triggerIds != null ? List.copyOf(triggerIds) : List.of();
        this.definedTriggers = definedTriggers != null ? List.copyOf(definedTriggers) : List.of();
        this.costModifiers = costModifiers != null ? List.copyOf(costModifiers) : List.of();
        this.alternateCostSources = alternateCostSources != null ? List.copyOf(alternateCostSources) : List.of();
        this.titleContestCostModifiers = titleContestCostModifiers != null
                ? List.copyOf(titleContestCostModifiers)
                : List.of();
        this.rescueCostModifiers = rescueCostModifiers != null
                ? List.copyOf(rescueCostModifiers)
                : List.of();
        this.combatModifiers = combatModifiers != null ? List.copyOf(combatModifiers) : List.of();
        this.referendumModifiers = referendumModifiers != null ? List.copyOf(referendumModifiers) : List.of();
        this.actionModifiers = actionModifiers != null ? List.copyOf(actionModifiers) : List.of();
        this.cardPlayClanMatchers = cardPlayClanMatchers != null ? List.copyOf(cardPlayClanMatchers) : List.of();
    }

    @Override
    public List<CardPlayClanMatcher> cardPlayClanMatchers() {
        return cardPlayClanMatchers;
    }

    @Override
    public List<CostModifier> costModifiers() {
        return costModifiers;
    }

    @Override
    public List<CostModifier.AlternateCostSource> alternateCostSources() {
        return alternateCostSources;
    }

    @Override
    public List<CostModifier.TitleContestCostModifier> titleContestCostModifiers() {
        return titleContestCostModifiers;
    }

    @Override
    public List<CostModifier.RescueCostModifier> rescueCostModifiers() {
        return rescueCostModifiers;
    }

    @Override
    public List<CombatModifier> combatModifiers() {
        return combatModifiers;
    }

    @Override
    public List<ReferendumModifier> referendumModifiers() {
        return referendumModifiers;
    }

    @Override
    public List<ActionModifier> actionModifiers() {
        return actionModifiers;
    }

    @Override
    public List<String> triggerIds() {
        return triggerIds;
    }

    @Override
    public List<TriggerDefinition> definedTriggers() {
        return definedTriggers;
    }

    @Override
    public List<ReferendumDefinition> definedReferendumDefinitions() {
        return definedReferendumDefinitions;
    }

    @Override
    public List<CombatEffectDefinition> definedCombatEffectDefinitions() {
        return definedCombatEffectDefinitions;
    }

    @Override
    public Optional<WeaponDefinition> weaponDefinition() {
        return Optional.ofNullable(weaponDefinition);
    }

    @Override
    public List<CrossTableBlockPredicate> crossTableBlockPredicates() {
        return crossTableBlockPredicates;
    }

    @Override
    public List<GameActionDefinition> definedGameActions() {
        return definedGameActions;
    }

    @Override
    public List<ActionDefinition> definedActionDefinitions() {
        return definedActionDefinitions;
    }

    @Override
    public List<ActionEffectDefinition> definedActionEffectDefinitions() {
        return definedActionEffectDefinitions;
    }

    @Override
    public List<AttributeEffect> attributeEffects() {
        return attributeEffects;
    }

    @Override
    public List<String> gameActionIds() {
        return gameActionIds;
    }

    @Override
    public List<String> providedGameActionIds() {
        return providedGameActionIds;
    }

    @Override
    public String id() {
        return attributes.get(Card.ID);
    }

    @Override
    public String name() {
        return attributes.get(Card.NAME);
    }

    @Override
    public String get(String key) {
        return attributes.get(key);
    }

    /**
     * Blood cost string of this card.
     *
     * @return blood cost
     */
    public String bloodCost() {
        return get(Card.BLOOD_COST);
    }

    /**
     * Pool cost string of this card.
     *
     * @return pool cost
     */
    public String poolCost() {
        return get(Card.POOL_COST);
    }

    /**
     * Conviction cost string of this card.
     *
     * @return conviction cost
     */
    public String convictionCost() {
        return get(Card.CONVICTION_COST);
    }

    /**
     * Whether this card has a burn option.
     *
     * @return {@code true} if burn option present, {@code false} otherwise
     */
    public boolean burnOption() {
        return Boolean.parseBoolean(get(Card.BURN_OPTION));
    }

    @Override
    public String toString() {
        return "\"" + name() + "\" [" + id() + "] { " + titleString() + get(Card.CAPACITY) + "," + disciplineString()
                + " }";
    }

    private String titleString() {
        String titleAttr = get(Card.TITLE);
        if (titleAttr != null) {
            Title title = Title.valueOf(titleAttr);
            String city = get(Card.CITY);
            if (title.uniqueness() == TitleUniqueness.PER_CITY && city != null)
                return title.displayName() + " of " + city + ",";
            return title.displayName() + ",";
        }
        return "";
    }

    private String disciplineString() {
        return DisciplineHelper.toDisciplineString(gatherDisciplines());
    }

    private Map<String, DisciplineLevel> gatherDisciplines() {
        Map<String, DisciplineLevel> disciplines = new LinkedHashMap<>();
        for (String discipline : Disciplines.ALL) {
            String value = get(discipline);
            if (value != null) {
                try {
                    DisciplineLevel level = DisciplineLevel.valueOf(value.toUpperCase(Locale.ROOT));
                    disciplines.put(discipline, level);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return disciplines;
    }
}
