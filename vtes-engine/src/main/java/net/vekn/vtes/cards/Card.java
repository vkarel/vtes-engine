package net.vekn.vtes.cards;

import java.util.List;
import java.util.Optional;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.CrossTableBlockPredicate;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.model.AttributeEffectProvider;
import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.GameActionProvider;
import net.vekn.vtes.model.TriggerProvider;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.View;

/**
 * Represents a card in VTES with attributes, action capabilities, and ongoing effects.
 */
public interface Card extends AttributeProvider, GameActionProvider, AttributeEffectProvider, TriggerProvider {
    /** Card ID attribute key. */
    String ID = "id";
    /** Card name attribute key. */
    String NAME = "name";
    /** Card type attribute key. */
    String TYPE = "type";
    /** Creature/card subtype attribute key (e.g. {@code Zombie}, {@code Ghoul}). */
    String SUBTYPE = "subtype";
    /** Clan attribute key. */
    String CLAN = "clan";
    /** Sect attribute key. */
    String SECT = "sect";
    /** Title attribute key. */
    String TITLE = "title";
    /** City attribute key for localized titles. */
    String CITY = "city";
    /** Crypt card group attribute key. */
    String GROUP = "group";
    /** Minion strength attribute key. */
    String STRENGTH = "strength";
    /** Minion bleed attribute key. */
    String BLEED = "bleedAmount";
    /** Minion stealth attribute key. */
    String STEALTH = "stealth";
    /** Minion intercept attribute key. */
    String INTERCEPT = "intercept";
    /** Black Hand trait attribute key. */
    String BLACK_HAND = "blackHand";
    /** Seraph trait attribute key. */
    String SERAPH = "seraph";
    /** Infernal trait attribute key. */
    String INFERNAL = "infernal";
    /** Red List trait attribute key. */
    String RED_LIST = "redList";
    /** Sterile trait attribute key. */
    String STERILE = "sterile";
    /** Vampire capacity attribute key. */
    String CAPACITY = "capacity";
    /** Ally/retainer life attribute key. */
    String LIFE = "life";
    /** Blood cost attribute key. */
    String BLOOD_COST = "bloodCost";
    /** Pool cost attribute key. */
    String POOL_COST = "poolCost";
    /** Conviction cost attribute key for Imbued cards. */
    String CONVICTION_COST = "convictionCost";
    /** Burn option attribute key. */
    String BURN_OPTION = "burnOption";
    /** Banned status attribute key. */
    String BANNED = "banned";
    /** Uniqueness attribute key. */
    String UNIQUE = "unique";
    /** Location trait attribute key. */
    String LOCATION = "location";
    /** Hunting ground trait attribute key. */
    String HUNTING_GROUND = "huntingGround";
    /** Frenzy combat card trait attribute key. */
    String FRENZY = "frenzy";
    /** Archetype trait attribute key. */
    String ARCHETYPE = "archetype";
    /** Trifle trait attribute key on Master cards. */
    String TRIFLE = "trifle";
    /** Cannot-act trait attribute key (prevents the ally from taking actions). */
    String CANNOT_ACT = "cannotAct";
    /** Card implementation completeness flag attribute key. */
    String IMPLEMENTED = "implemented";
    /** Path of Enlightenment attribute key. */
    String PATH = "path";

    /**
     * The unique card identifier.
     *
     * @return card id
     */
    String id();

    /**
     * The card name.
     *
     * @return card name
     */
    String name();

    /**
     * Checks if this card is tournament-banned.
     *
     * @return {@code true} if banned, {@code false} otherwise
     */
    default boolean isBanned() {
        return Boolean.parseBoolean(get(BANNED));
    }

    /**
     * Checks if this card belongs in the crypt deck (Vampire or Imbued).
     *
     * @return {@code true} if crypt card, {@code false} if library card
     */
    default boolean isCrypt() {
        String type = get(TYPE);
        return "Vampire".equals(type) || "Imbued".equals(type) || get(GROUP) != null;
    }

    /**
     * Checks if this card is a Vampire crypt card.
     *
     * @return {@code true} if vampire card, {@code false} otherwise
     */
    default boolean isVampire() {
        return "Vampire".equals(get(TYPE));
    }

    /**
     * Checks if this card is an Imbued crypt card.
     *
     * @return {@code true} if imbued card, {@code false} otherwise
     */
    default boolean isImbued() {
        return "Imbued".equals(get(TYPE));
    }

    /**
     * Checks whether this card is an Ally library card.
     *
     * @return {@code true} if ally card, {@code false} otherwise
     */
    default boolean isAlly() {
        return "Ally".equals(get(TYPE));
    }

    /**
     * Checks whether this card is permanently prohibited from taking actions (e.g. "cannot act").
     *
     * @return {@code true} if cannot act, {@code false} otherwise
     */
    default boolean cannotAct() {
        return Boolean.parseBoolean(get(CANNOT_ACT));
    }

    /**
     * Checks whether this card has a meaningful rules-engine implementation (rather than being
     * a metadata-only stub).
     *
     * @return {@code true} if implemented, {@code false} otherwise
     */
    default boolean isImplemented() {
        return Boolean.parseBoolean(get(IMPLEMENTED));
    }

    /**
     * Checks whether this card is unique in play.
     *
     * @return {@code true} if unique, {@code false} otherwise
     */
    default boolean isUnique() {
        String uniqueAttr = get(UNIQUE);
        if (uniqueAttr != null) {
            return Boolean.parseBoolean(uniqueAttr);
        }
        return isCrypt();
    }

    /**
     * Checks whether this card is a location permanent.
     *
     * @return {@code true} if location, {@code false} otherwise
     */
    default boolean isLocation() {
        return Boolean.parseBoolean(get(LOCATION));
    }

    /**
     * Checks whether this card is a hunting ground.
     *
     * @return {@code true} if hunting ground, {@code false} otherwise
     */
    default boolean isHuntingGround() {
        return Boolean.parseBoolean(get(HUNTING_GROUND));
    }

    /**
     * Checks whether this card is an archetype master card.
     *
     * @return {@code true} if archetype, {@code false} otherwise
     */
    default boolean isArchetype() {
        return Boolean.parseBoolean(get(ARCHETYPE));
    }

    /**
     * Checks whether this card has the {@code Trifle} keyword.
     *
     * @return {@code true} if trifle, {@code false} otherwise
     */
    default boolean isTrifle() {
        return Boolean.parseBoolean(get(TRIFLE));
    }

    /**
     * Checks whether this card has the {@code Frenzy} combat keyword.
     *
     * @return {@code true} if frenzy, {@code false} otherwise
     */
    default boolean isFrenzy() {
        return Boolean.parseBoolean(get(FRENZY));
    }

    @Override
    default List<AttributeEffect> attributeEffects() {
        return List.of();
    }

    /**
     * Returns any inline {@link ActionDefinition} instances declared directly by this card.
     *
     * @return unmodifiable list of card-defined action definitions
     */
    default List<ActionDefinition> definedActionDefinitions() {
        return List.of();
    }

    /**
     * Returns any inline {@link ActionEffectDefinition} instances declared directly by this card.
     *
     * @return unmodifiable list of card-defined action effect definitions
     */
    default List<ActionEffectDefinition> definedActionEffectDefinitions() {
        return List.of();
    }

    /**
     * Returns any inline {@link ReferendumDefinition} instances declared directly by this card.
     *
     * @return unmodifiable list of card-defined referendum definitions
     */
    default List<ReferendumDefinition> definedReferendumDefinitions() {
        return List.of();
    }

    /**
     * Returns any inline {@link CombatEffectDefinition} instances declared directly by this card.
     *
     * @return unmodifiable list of card-defined combat effect definitions
     */
    default List<CombatEffectDefinition> definedCombatEffectDefinitions() {
        return List.of();
    }

    /**
     * Returns the optional {@link WeaponDefinition} attached to this equipment/weapon card.
     *
     * @return optional weapon definition
     */
    default Optional<WeaponDefinition> weaponDefinition() {
        return Optional.empty();
    }

    /**
     * Returns predicates representing passive card abilities that permit a minion backed by
     * this card to attempt cross-table blocks outside normal prey, predator, or target
     * restrictions.
     *
     * @return unmodifiable list of cross-table block predicates
     */
    default List<CrossTableBlockPredicate> crossTableBlockPredicates() {
        return List.of();
    }

    /**
     * Tests whether a minion backed by this card is permitted by passive card abilities
     * to attempt a cross-table block against {@code action}.
     *
     * @param game            the current game instance
     * @param action          the active minion action view
     * @param candidateMinion the candidate blocking minion view
     * @return {@code true} if any predicate allows cross-table blocking
     */
    default boolean allowsCrossTableBlock(Game game, ActionView action, View candidateMinion) {
        return crossTableBlockPredicates().stream()
                .anyMatch(predicate -> predicate.allowsCrossTableBlock(game, action, candidateMinion));
    }

    /**
     * Returns any {@link CostModifier} instances contributed while a copy of this card is in play.
     *
     * @return unmodifiable list of cost modifiers
     */
    default List<CostModifier> costModifiers() {
        return List.of();
    }

    /**
     * Returns any {@link CostModifier.AlternateCostSource} instances contributed while a copy of
     * this card is in play.
     *
     * @return unmodifiable list of alternate cost sources
     */
    default List<CostModifier.AlternateCostSource> alternateCostSources() {
        return List.of();
    }

    /**
     * Returns any {@link CostModifier.TitleContestCostModifier} instances contributed while a copy
     * of this card is in play.
     *
     * @return unmodifiable list of title contest cost modifiers
     */
    default List<CostModifier.TitleContestCostModifier> titleContestCostModifiers() {
        return List.of();
    }
}
