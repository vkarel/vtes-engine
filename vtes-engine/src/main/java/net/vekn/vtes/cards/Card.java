package net.vekn.vtes.cards;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.CrossTableBlockPredicate;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.model.AttributeEffectProvider;
import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.GameActionProvider;
import net.vekn.vtes.model.TriggerProvider;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Optional;

/**
 * Represents a card in VTES with attributes, action capabilities, and ongoing effects.
 */
public interface Card extends AttributeProvider, GameActionProvider, AttributeEffectProvider, TriggerProvider {
    /**
     * Card ID attribute key.
     */
    String ID = "id";
    /**
     * Card name attribute key.
     */
    String NAME = "name";
    /**
     * Card type attribute key.
     */
    String TYPE = "type";
    /**
     * Creature/card subtype attribute key (e.g. {@code Zombie}, {@code Ghoul}).
     */
    String SUBTYPE = "subtype";
    /**
     * Clan attribute key.
     */
    String CLAN = "clan";
    /**
     * Sect attribute key.
     */
    String SECT = "sect";
    /**
     * Title attribute key.
     */
    String TITLE = "title";
    /**
     * City attribute key for localized titles.
     */
    String CITY = "city";
    /**
     * Crypt card group attribute key.
     */
    String GROUP = "group";
    /**
     * Minion strength attribute key.
     */
    String STRENGTH = "strength";
    /**
     * Minion bleed attribute key.
     */
    String BLEED = "bleedAmount";
    /**
     * Minion stealth attribute key.
     */
    String STEALTH = "stealth";
    /**
     * Minion intercept attribute key.
     */
    String INTERCEPT = "intercept";
    /**
     * Black Hand trait attribute key.
     */
    String BLACK_HAND = "blackHand";
    /**
     * Seraph trait attribute key.
     */
    String SERAPH = "seraph";
    /**
     * Infernal trait attribute key.
     */
    String INFERNAL = "infernal";
    /**
     * Red List trait attribute key.
     */
    String RED_LIST = "redList";
    /**
     * Sterile trait attribute key.
     */
    String STERILE = "sterile";
    /**
     * Scarce clan trait attribute key.
     */
    String SCARCE = "scarce";
    /**
     * Cannot-block trait attribute key (minion cannot block actions).
     */
    String CANNOT_BLOCK = "cannotBlock";
    /**
     * Cannot-bleed trait attribute key (minion cannot attempt bleed actions).
     */
    String CANNOT_BLEED = "cannotBleed";
    /**
     * Blood Cursed trait attribute key (vampire cannot commit diablerie).
     */
    String BLOOD_CURSED = "bloodCursed";
    /**
     * Slave clan trait attribute key (name of the master clan, e.g. {@code Tremere}).
     */
    String SLAVE_CLAN = "slaveClan";
    /**
     * Vehicle equipment subtype attribute key (a minion may have only one vehicle).
     */
    String VEHICLE = "vehicle";
    /**
     * Electronic equipment subtype attribute key.
     */
    String ELECTRONIC = "electronic";
    /**
     * Trophy master keyword attribute key (paired with Red List).
     */
    String TROPHY = "trophy";
    /**
     * Boon keyword attribute key.
     */
    String BOON = "boon";
    /**
     * Investment master keyword attribute key.
     */
    String INVESTMENT = "investment";
    /**
     * Gehenna event keyword attribute key.
     */
    String GEHENNA = "gehenna";
    /**
     * Watchtower master keyword attribute key.
     */
    String WATCHTOWER = "watchtower";
    /**
     * Discipline master skill card keyword attribute key.
     */
    String DISCIPLINE_MASTER = "disciplineMaster";
    /**
     * Advanced crypt vampire flag attribute key.
     */
    String ADVANCED = "advanced";
    /**
     * Reflex cancel-window keyword attribute key.
     */
    String REFLEX = "reflex";
    /**
     * Discipline code granted by a {@code Master: Discipline} skill card (e.g. {@code "dom"}).
     */
    String DISCIPLINE_GRANTED = "disciplineGranted";
    /**
     * Vampire capacity attribute key.
     */
    String CAPACITY = "capacity";
    /**
     * Ally/retainer life attribute key.
     */
    String LIFE = "life";
    /**
     * Blood cost attribute key.
     */
    String BLOOD_COST = "bloodCost";
    /**
     * Pool cost attribute key.
     */
    String POOL_COST = "poolCost";
    /**
     * Conviction cost attribute key for Imbued cards.
     */
    String CONVICTION_COST = "convictionCost";
    /**
     * Burn option attribute key.
     */
    String BURN_OPTION = "burnOption";
    /**
     * Banned status attribute key.
     */
    String BANNED = "banned";
    /**
     * Uniqueness attribute key.
     */
    String UNIQUE = "unique";
    /**
     * Location trait attribute key.
     */
    String LOCATION = "location";
    /**
     * Hunting ground trait attribute key.
     */
    String HUNTING_GROUND = "huntingGround";
    /**
     * Frenzy combat card trait attribute key.
     */
    String FRENZY = "frenzy";
    /**
     * Grapple combat card keyword attribute key.
     */
    String GRAPPLE = "grapple";
    /**
     * Aim combat card keyword attribute key.
     */
    String AIM = "aim";
    /**
     * Ammo combat card trait attribute key (e.g., {@code Dragon's Breath Rounds}, {@code Glaser Rounds}).
     */
    String AMMO = "ammo";
    /**
     * Archetype trait attribute key.
     */
    String ARCHETYPE = "archetype";
    /**
     * Trifle trait attribute key on Master cards.
     */
    String TRIFLE = "trifle";
    /**
     * Cannot-act trait attribute key (prevents the ally from taking actions).
     */
    String CANNOT_ACT = "cannotAct";
    /**
     * Card implementation completeness flag attribute key.
     */
    String IMPLEMENTED = "implemented";
    /**
     * Path of Enlightenment attribute key.
     */
    String PATH = "path";
    /**
     * Library card flag indicating that this card makes a vampire Anarch (e.g. {@code Go Anarch}, {@code Galaric's Legacy}).
     */
    String MAKES_ANARCH = "makesAnarch";
    /**
     * Retainer/equipment card flag enforcing at most one copy of this card per minion across
     * employ, put-into-play, and transfer effects (e.g., {@code Elephant Guardian}, {@code Ilomba},
     * {@code Priestess of Sekhmet}, {@code Swarm}).
     */
    String MAX_ONE_PER_MINION = "maxOnePerMinion";
    /**
     * Retainer card flag indicating that its effects remain active even while its employing vampire
     * is in torpor (e.g., {@code Charnas the Imp}, {@code Faithful Servant}, {@code Swarm}).
     */
    String RETAINER_TORPOR_ACTIVE = "retainerTorporActive";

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
     * Checks whether this card is a minion library card (any library card other than a Master,
     * Event, or Conviction card).
     *
     * @return {@code true} if minion library card, {@code false} otherwise
     */
    default boolean isMinionCard() {
        if (isCrypt()) {
            return false;
        }
        String type = get(TYPE);
        if (type == null || type.isBlank()) {
            return false;
        }
        return !"Master".equalsIgnoreCase(type)
                && !"Event".equalsIgnoreCase(type)
                && !"Conviction".equalsIgnoreCase(type);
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
     * Checks whether at most one copy of this card may be attached to any single minion.
     *
     * @return {@code true} if restricted to max 1 per minion
     */
    default boolean isMaxOnePerMinion() {
        return Boolean.parseBoolean(get(MAX_ONE_PER_MINION));
    }

    /**
     * Checks whether this retainer card remains active while attached to a vampire in torpor.
     *
     * @return {@code true} if active while host is in torpor
     */
    default boolean isRetainerTorporActive() {
        return Boolean.parseBoolean(get(RETAINER_TORPOR_ACTIVE));
    }

    /**
     * Checks whether this card is permanently prohibited from blocking actions.
     *
     * @return {@code true} if cannot block, {@code false} otherwise
     */
    default boolean cannotBlock() {
        return Boolean.parseBoolean(get(CANNOT_BLOCK));
    }

    /**
     * Checks whether this card is permanently prohibited from bleeding.
     *
     * @return {@code true} if cannot bleed, {@code false} otherwise
     */
    default boolean cannotBleed() {
        return Boolean.parseBoolean(get(CANNOT_BLEED));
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

    /**
     * Checks whether this card has the {@code Grapple} combat keyword.
     *
     * @return {@code true} if grapple, {@code false} otherwise
     */
    default boolean isGrapple() {
        return Boolean.parseBoolean(get(GRAPPLE));
    }

    /**
     * Checks whether this card has the {@code Aim} combat keyword.
     *
     * @return {@code true} if aim, {@code false} otherwise
     */
    default boolean isAim() {
        return Boolean.parseBoolean(get(AIM));
    }

    /**
     * Checks whether this card has the {@code Ammo} combat trait.
     *
     * @return {@code true} if ammo, {@code false} otherwise
     */
    default boolean isAmmo() {
        return Boolean.parseBoolean(get(AMMO));
    }

    /**
     * Checks whether this card declares the given {@code subtype} (case-insensitive, supporting
     * single or comma-separated subtypes).
     *
     * @param subtype expected subtype name (e.g. {@code "Animal"}, {@code "Wraith"}, {@code "Contract"})
     * @return {@code true} if the card carries {@code subtype}, {@code false} otherwise
     */
    default boolean hasSubtype(String subtype) {
        if (subtype == null || subtype.isBlank()) {
            return false;
        }
        String raw = get(SUBTYPE);
        if (raw == null || raw.isBlank()) {
            return false;
        }
        String needle = subtype.trim();
        for (String token : raw.split(",")) {
            if (needle.equalsIgnoreCase(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether this card's {@link #SECT} attribute includes {@code sect} (case-insensitive,
     * supporting single or comma-separated multi-sect requirements such as
     * {@code INDEPENDENT, ANARCH}).
     *
     * @param sect sect to check, may be {@code null}
     * @return {@code true} if the card lists {@code sect}, {@code false} otherwise
     */
    default boolean hasSect(Sect sect) {
        if (sect == null) {
            return false;
        }
        String raw = get(SECT);
        if (raw == null || raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (sect.name().equalsIgnoreCase(trimmed) || sect.toString().equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether this library card requires an Anarch vampire (including cards requiring a
     * Baron, per VEKN rulings {@code [LSJ 20050128]} / {@code [ANK 20250320]}).
     *
     * @return {@code true} if this is a library card requiring an Anarch or Baron
     */
    default boolean requiresAnarch() {
        return !isCrypt() && (hasSect(Sect.ANARCH) || Title.BARON.name().equalsIgnoreCase(get(TITLE)));
    }

    /**
     * Checks whether this library card makes a vampire Anarch (used by {@code Powerbase: Los
     * Angeles} and {@code CrimethInc.}).
     *
     * @return {@code true} if this card makes a vampire Anarch, {@code false} otherwise
     */
    default boolean makesAnarch() {
        return Boolean.parseBoolean(get(MAKES_ANARCH));
    }

    /**
     * Checks whether this card has the {@code Infernal} trait.
     *
     * @return {@code true} if infernal, {@code false} otherwise
     */
    default boolean isInfernal() {
        return Boolean.parseBoolean(get(INFERNAL));
    }

    /**
     * Checks whether this card has the {@code Scarce} trait.
     *
     * @return {@code true} if scarce, {@code false} otherwise
     */
    default boolean isScarce() {
        return Boolean.parseBoolean(get(SCARCE));
    }

    /**
     * Checks whether this card has the {@code Sterile} trait.
     *
     * @return {@code true} if sterile, {@code false} otherwise
     */
    default boolean isSterile() {
        return Boolean.parseBoolean(get(STERILE));
    }

    /**
     * Checks whether this card has the {@code Burn Option} icon.
     *
     * @return {@code true} if burn option, {@code false} otherwise
     */
    default boolean isBurnOption() {
        return Boolean.parseBoolean(get(BURN_OPTION));
    }

    /**
     * Checks whether this card has the {@code Red List} trait.
     *
     * @return {@code true} if Red List, {@code false} otherwise
     */
    default boolean isRedList() {
        return Boolean.parseBoolean(get(RED_LIST));
    }

    /**
     * Checks whether this card has the {@code Blood Cursed} trait.
     *
     * @return {@code true} if Blood Cursed, {@code false} otherwise
     */
    default boolean isBloodCursed() {
        return Boolean.parseBoolean(get(BLOOD_CURSED));
    }

    /**
     * Returns the master clan name if this minion is a {@code Slave}, or empty otherwise.
     *
     * @return optional master clan name
     */
    default Optional<String> slaveClan() {
        String clan = get(SLAVE_CLAN);
        return clan == null || clan.isBlank() ? Optional.empty() : Optional.of(clan);
    }

    /**
     * Checks whether this equipment card is a {@code Vehicle}.
     *
     * @return {@code true} if vehicle, {@code false} otherwise
     */
    default boolean isVehicle() {
        return Boolean.parseBoolean(get(VEHICLE));
    }

    /**
     * Checks whether this equipment card is {@code Electronic} equipment.
     *
     * @return {@code true} if electronic equipment, {@code false} otherwise
     */
    default boolean isElectronic() {
        return Boolean.parseBoolean(get(ELECTRONIC));
    }

    /**
     * Checks whether this card has the {@code Trophy} keyword.
     *
     * @return {@code true} if trophy, {@code false} otherwise
     */
    default boolean isTrophy() {
        return Boolean.parseBoolean(get(TROPHY));
    }

    /**
     * Checks whether this card has the {@code Boon} keyword.
     *
     * @return {@code true} if boon, {@code false} otherwise
     */
    default boolean isBoon() {
        return Boolean.parseBoolean(get(BOON));
    }

    /**
     * Checks whether this card has the {@code Investment} keyword.
     *
     * @return {@code true} if investment, {@code false} otherwise
     */
    default boolean isInvestment() {
        return Boolean.parseBoolean(get(INVESTMENT));
    }

    /**
     * Checks whether this card has the {@code Gehenna} keyword.
     *
     * @return {@code true} if Gehenna, {@code false} otherwise
     */
    default boolean isGehenna() {
        return Boolean.parseBoolean(get(GEHENNA));
    }

    /**
     * Checks whether this card has the {@code Watchtower} keyword.
     *
     * @return {@code true} if watchtower, {@code false} otherwise
     */
    default boolean isWatchtower() {
        return Boolean.parseBoolean(get(WATCHTOWER));
    }

    /**
     * Checks whether this card is a {@code Master: Discipline} skill card.
     *
     * @return {@code true} if discipline master, {@code false} otherwise
     */
    default boolean isDisciplineMaster() {
        return Boolean.parseBoolean(get(DISCIPLINE_MASTER));
    }

    /**
     * Checks whether this crypt card is an {@code Advanced} vampire.
     *
     * @return {@code true} if advanced, {@code false} otherwise
     */
    default boolean isAdvanced() {
        return Boolean.parseBoolean(get(ADVANCED));
    }

    /**
     * Checks whether this card has the {@code Reflex} cancel-window keyword.
     *
     * @return {@code true} if reflex, {@code false} otherwise
     */
    default boolean isReflex() {
        return Boolean.parseBoolean(get(REFLEX));
    }

    /**
     * Returns the discipline code granted by a {@code Master: Discipline} skill card, if declared.
     *
     * @return optional discipline code or name
     */
    default Optional<String> disciplineGranted() {
        String disc = get(DISCIPLINE_GRANTED);
        return disc == null || disc.isBlank() ? Optional.empty() : Optional.of(disc);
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

    /**
     * Returns any {@link CostModifier.RescueCostModifier} instances contributed while a copy of
     * this card is in play.
     *
     * @return unmodifiable list of rescue cost modifiers
     */
    default List<CostModifier.RescueCostModifier> rescueCostModifiers() {
        return List.of();
    }

    /**
     * Returns any {@link CombatModifier} instances contributed while a copy of this card is in play.
     *
     * @return unmodifiable list of combat modifiers
     */
    default List<CombatModifier> combatModifiers() {
        return List.of();
    }

    /**
     * Returns any {@link ReferendumModifier} instances contributed while a copy of this card is in play.
     *
     * @return unmodifiable list of referendum modifiers
     */
    default List<ReferendumModifier> referendumModifiers() {
        return List.of();
    }

    /**
     * Returns any {@link ActionModifier} instances contributed while a copy of this card is in play.
     *
     * @return unmodifiable list of action modifiers
     */
    default List<ActionModifier> actionModifiers() {
        return List.of();
    }

    /**
     * Returns any {@link CardPlayClanMatcher} hooks contributed by this card to satisfy
     * clan requirements during card play (e.g., {@code Kemintiri (ADV)}, {@code Petaniqua (ADV)},
     * {@code Winterlich}, {@code Vidal Jarbeaux}).
     *
     * @return unmodifiable list of card-play clan matchers
     */
    default List<CardPlayClanMatcher> cardPlayClanMatchers() {
        return List.of();
    }
}
