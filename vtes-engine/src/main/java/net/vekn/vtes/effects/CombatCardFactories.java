package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainLimitedAdditionalStrike;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories and composable combat-effect helpers for families of Combat
 * Strike cards (Strike: Combat Ends, Dodge, Steal Blood, Ranged/Aggravated/Unpreventable Damage,
 * and Hand/Melee Strike modifiers).
 */
public final class CombatCardFactories {

    private static final String COMBAT_TYPE = "Combat";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);
    private static final Set<CombatRange> LONG_ONLY = Set.of(CombatRange.LONG);

    private CombatCardFactories() {
    }

    // -------------------------------------------------------------------------
    // Wave 3A: S:CE, Dodge, and Steal Blood (19 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Spiritual Intervention} ({@code 101852}): {@code [nec]} dodge; {@code [NEC]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritualIntervention(String id) {
        return combatCard(id, "Spiritual Intervention", "nec", 0)
                .gameAction(discOption(dodgeEffect(id + ":inf", BOTH_RANGES, false, null, false), "nec", false, 0, null))
                .gameAction(discOption(sceEffect(id + ":sup", false, false, false), "nec", true, 0, null));
    }

    /**
     * Builds {@code Flesh Bond} ({@code 100748}): cost 1; {@code [ani]} 2R; {@code [ANI]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fleshBond(String id) {
        return combatCard(id, "Flesh Bond", "ani", 1)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "ani", false, 1, null))
                .gameAction(discOption(sceEffect(id + ":sup", false, false, false), "ani", true, 1, null));
    }

    /**
     * Builds {@code Leapfrog} ({@code 101079}): {@code [obf]} maneuver to long; {@code [spi]} maneuver; {@code [SPI]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leapfrog(String id) {
        return combatCard(id, "Leapfrog", "spi obf", 0)
                .gameAction(discOption(maneuverEffect(id + ":obf", CombatRangeDirection.LONG), "obf", false, 0, null))
                .gameAction(discOption(maneuverEffect(id + ":spi", CombatRangeDirection.EITHER), "spi", false, 0, null))
                .gameAction(discOption(sceEffect(id + ":sup", false, false, false), "spi", true, 0, null));
    }

    /**
     * Builds {@code Meld with the Land} ({@code 101196}): {@code [vic]} S:CE and unlock opponent; {@code [VIC]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder meldWithTheLand(String id) {
        return combatCard(id, "Meld with the Land", "vic", 0)
                .gameAction(discOption(sceEffect(id + ":inf", false, false, true), "vic", false, 0, null))
                .gameAction(discOption(sceEffect(id + ":sup", false, false, false), "vic", true, 0, null));
    }

    /**
     * Builds {@code Bond with the Mountain} ({@code 100235}): cost 1; {@code [tha]} dodge + press;
     * {@code [vis]} S:CE + unlock both; {@code [VIS]} S:CE + unlock self.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bondWithTheMountain(String id) {
        return combatCard(id, "Bond with the Mountain", "vis tha", 1)
                .gameAction(discOption(dodgeEffect(id + ":tha", BOTH_RANGES, false, PressDirection.EITHER, false), "tha", false, 1, null))
                .gameAction(discOption(sceEffect(id + ":vis", false, true, true), "vis", false, 1, null))
                .gameAction(discOption(sceEffect(id + ":sup", false, true, false), "vis", true, 1, null));
    }

    /**
     * Builds {@code Mercy for the Weak} ({@code 101204}): cost 2; S:CE only if striker has more
     * blood than opposing vampire; opposing vampire gains 1 blood (capped).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mercyForTheWeak(String id) {
        BiPredicate<Game, View> moreBloodThanOppVamp = (game, subject) -> {
            if (game == null || subject == null || !isVampire().test(game, subject)) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(subject.id())) {
                return false;
            }
            View opp = game.getView(combat.opposingMinionId(subject.id()));
            return opp != null
                    && isVampire().test(game, opp)
                    && subject.optionalInteger(Attributes.BLOOD, 0) > opp.optionalInteger(Attributes.BLOOD, 0);
        };
        CombatEffectDefinition.Builder eff = CombatEffectDefinition.builder(id + ":sce")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            if (opp != null && isVampire().test(game, opp)) {
                                StandardGameActions.gainBloodCapped(opp, 1);
                            }
                        })
                        .build());
        return combatCard(id, "Mercy for the Weak", null, 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eff)
                        .assignable(isVampire())
                        .usable(allOf(canPayBlood(2), moreBloodThanOppVamp)));
    }

    /**
     * Builds {@code Torrent} ({@code 101995}): cost 2; {@code [cel]} limited additional strike;
     * {@code [CEL]} S:CE continuing action if blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder torrent(String id) {
        return combatCard(id, "Torrent", "cel", 2)
                .gameAction(discOption(limitedAddStrikeEffect(id + ":inf"), "cel", false, 2, canGainLimitedAdditionalStrike()))
                .gameAction(discOption(sceEffect(id + ":sup", true, false, false), "cel", true, 2, null));
    }

    /**
     * Builds {@code Flow Within the Mountain} ({@code 100751}): cost 1; {@code [tha]} press;
     * {@code [vis]} S:CE; {@code [VIS]} S:CE continuing action if blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flowWithinTheMountain(String id) {
        return combatCard(id, "Flow Within the Mountain", "vis tha", 1)
                .gameAction(discOption(pressEffect(id + ":tha", PressDirection.EITHER), "tha", false, 1, null))
                .gameAction(discOption(sceEffect(id + ":vis", false, false, false), "vis", false, 1, null))
                .gameAction(discOption(sceEffect(id + ":sup", true, false, false), "vis", true, 1, null));
    }

    /**
     * Builds {@code Fade from View} ({@code 100688}): cost 1; {@code [obf]} press; {@code [OBF]} dodge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fadeFromView(String id) {
        return combatCard(id, "Fade from View", "obf", 1)
                .gameAction(discOption(pressEffect(id + ":inf", PressDirection.EITHER), "obf", false, 1, null))
                .gameAction(discOption(dodgeEffect(id + ":sup", BOTH_RANGES, false, null, false), "obf", true, 1, null));
    }

    /**
     * Builds {@code Quick Exit} ({@code 101528}): {@code [obf]} press to end; {@code [OBF]} dodge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder quickExit(String id) {
        return combatCard(id, "Quick Exit", "obf", 0)
                .gameAction(discOption(pressEffect(id + ":inf", PressDirection.END), "obf", false, 0, null))
                .gameAction(discOption(dodgeEffect(id + ":sup", BOTH_RANGES, false, null, false), "obf", true, 0, null));
    }

    /**
     * Builds {@code Backflip} ({@code 100123}): long range only; dodge with optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder backflip(String id) {
        return combatCard(id, "Backflip", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(dodgeEffect(id + ":dodge", LONG_ONLY, false, PressDirection.EITHER, false))
                        .assignable(isMinion())
                        .usable(atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Vampiric Speed} ({@code 102089}): {@code [cel]} dodge; {@code [CEL]} dodge + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vampiricSpeed(String id) {
        return combatCard(id, "Vampiric Speed", "cel", 0)
                .gameAction(discOption(dodgeEffect(id + ":inf", BOTH_RANGES, false, null, false), "cel", false, 0, null))
                .gameAction(discOption(dodgeEffect(id + ":sup", BOTH_RANGES, false, PressDirection.EITHER, false), "cel", true, 0, null));
    }

    /**
     * Builds {@code Arms of the Abyss} ({@code 100091}): {@code [obt]} dodge; {@code [OBT]} dodge + 1 limited additional strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder armsOfTheAbyss(String id) {
        return combatCard(id, "Arms of the Abyss", "obt", 0)
                .gameAction(discOption(dodgeEffect(id + ":inf", BOTH_RANGES, false, null, false), "obt", false, 0, null))
                .gameAction(discOption(dodgeEffect(id + ":sup", BOTH_RANGES, false, null, true), "obt", true, 0, null));
    }

    /**
     * Builds {@code Preternatural Evasion} ({@code 101482}): {@code [cel]} dodge; {@code [CEL]} burn 1 blood for S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder preternaturalEvasion(String id) {
        CombatEffectDefinition.Builder sup = sceEffect(id + ":sup", false, false, false)
                .onAttach((game, combat, effect) -> effect.subject()
                        .ifPresent(s -> StandardGameActions.payBlood(s, 1)));
        return combatCard(id, "Preternatural Evasion", "cel", 0)
                .gameAction(discOption(dodgeEffect(id + ":inf", BOTH_RANGES, false, null, false), "cel", false, 0, null))
                .gameAction(discOption(sup, "cel", true, 1, null));
    }

    /**
     * Builds {@code Amria} ({@code 100047}): {@code [chi]} maneuver to long; {@code [CHI]} dodge + press to end.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder amria(String id) {
        return combatCard(id, "Amria", "chi", 0)
                .gameAction(discOption(maneuverEffect(id + ":inf", CombatRangeDirection.LONG), "chi", false, 0, null))
                .gameAction(discOption(dodgeEffect(id + ":sup", BOTH_RANGES, false, PressDirection.END, false), "chi", true, 0, null));
    }

    /**
     * Builds {@code Dust to Dust} ({@code 100596}): {@code [obf]} press to end; {@code [thn]} dodge + press;
     * {@code [THN]} dodge + press + maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dustToDust(String id) {
        return combatCard(id, "Dust to Dust", "thn obf", 0)
                .gameAction(discOption(pressEffect(id + ":obf", PressDirection.END), "obf", false, 0, null))
                .gameAction(discOption(dodgeEffect(id + ":thn", BOTH_RANGES, false, PressDirection.EITHER, false), "thn", false, 0, null))
                .gameAction(discOption(dodgeEffect(id + ":sup", BOTH_RANGES, true, PressDirection.EITHER, false), "thn", true, 0, null));
    }

    /**
     * Builds {@code Tongue of the Serpent} ({@code 101988}): close range; {@code [ser]} steal 1 blood/life;
     * {@code [SER]} steal 2 blood/life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tongueOfTheSerpent(String id) {
        return combatCard(id, "Tongue of the Serpent", "ser", 0)
                .gameAction(discOption(stealBloodEffect(id + ":inf", 1, CLOSE_ONLY, true), "ser", false, 0, null))
                .gameAction(discOption(stealBloodEffect(id + ":sup", 2, CLOSE_ONLY, true), "ser", true, 0, null));
    }

    /**
     * Builds {@code Drain Essence} ({@code 100582}): cost 1, not round 1, ranged; {@code [tha]} steal 2 blood;
     * {@code [THA]} steal 4 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder drainEssence(String id) {
        return combatCard(id, "Drain Essence", "tha", 1)
                .gameAction(discOption(stealBloodEffect(id + ":inf", 2, BOTH_RANGES, false), "tha", false, 1, thaRoundAtLeast(2)))
                .gameAction(discOption(stealBloodEffect(id + ":sup", 4, BOTH_RANGES, false), "tha", true, 1, thaRoundAtLeast(2)));
    }

    /**
     * Builds {@code Call the Lamprey} ({@code 100281}): close range; {@code [obt]} steal 1 life from opposing ally;
     * {@code [OBT]} steal 1 blood/life from opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder callTheLamprey(String id) {
        return combatCard(id, "Call the Lamprey", "obt", 0)
                .gameAction(discOption(stealBloodEffect(id + ":inf", 1, CLOSE_ONLY, true), "obt", false, 0, opposingIsAlly()))
                .gameAction(discOption(stealBloodEffect(id + ":sup", 1, CLOSE_ONLY, true), "obt", true, 0, null));
    }

    // -------------------------------------------------------------------------
    // Wave 3B: Aggravated, Ranged, Unpreventable & Direct/Hand Strikes (22 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Song in the Dark} ({@code 101825}): cost 2, close range; {@code [ani]} 2 normal; {@code [ANI]} 2 agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder songInTheDark(String id) {
        return combatCard(id, "Song in the Dark", "ani", 2)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CLOSE_ONLY, false, false, null, false), "ani", false, 2, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 2, DamageType.AGGRAVATED, CLOSE_ONLY, false, false, null, false), "ani", true, 2, null));
    }

    /**
     * Builds {@code Conflagration} ({@code 100403}): cost 1; {@code [pot]} 2R; {@code [dai]} 1R agg; {@code [DAI]} 2R agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conflagration(String id) {
        return combatCard(id, "Conflagration", "dai pot", 1)
                .gameAction(discOption(fixedStrikeEffect(id + ":pot", 2, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "pot", false, 1, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":dai", 1, DamageType.AGGRAVATED, BOTH_RANGES, false, false, null, false), "dai", false, 1, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 2, DamageType.AGGRAVATED, BOTH_RANGES, false, false, null, false), "dai", true, 1, null));
    }

    /**
     * Builds {@code Torment the Soul} ({@code 101992}): not round 1; {@code [nec]} 1R; {@code [NEC]} 1R agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tormentTheSoul(String id) {
        return combatCard(id, "Torment the Soul", "nec", 0)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "nec", false, 0, roundAtLeast(2)))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 1, DamageType.AGGRAVATED, BOTH_RANGES, false, false, null, false), "nec", true, 0, roundAtLeast(2)));
    }

    /**
     * Builds {@code Compress} ({@code 100389}): cost 2; {@code [pot]} hand strike +2; {@code [thn]} 2 agg; {@code [THN]} 3 agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder compress(String id) {
        return combatCard(id, "Compress", "thn pot", 2)
                .gameAction(discOption(handStrikeEffect(id + ":pot", 2, false), "pot", false, 2, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":thn", 2, DamageType.AGGRAVATED, CLOSE_ONLY, false, false, null, false), "thn", false, 2, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 3, DamageType.AGGRAVATED, CLOSE_ONLY, false, false, null, false), "thn", true, 2, null));
    }

    /**
     * Builds {@code Burst of Sunlight} ({@code 100273}): {@code [tha]} 1R agg + 1 agg self; {@code [THA]} 2R agg + 2 agg self.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder burstOfSunlight(String id) {
        return combatCard(id, "Burst of Sunlight", "tha", 0)
                .gameAction(discOption(burstOfSunlightEffect(id + ":inf", 1), "tha", false, 0, null))
                .gameAction(discOption(burstOfSunlightEffect(id + ":sup", 2), "tha", true, 0, null));
    }

    /**
     * Builds {@code Earth Swords} ({@code 100602}): {@code [pot]} 1R; {@code [myt]} 2R; {@code [MYT]} 3R.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder earthSwords(String id) {
        return combatCard(id, "Earth Swords", "myt pot", 0)
                .gameAction(discOption(fixedStrikeEffect(id + ":pot", 1, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "pot", false, 0, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":myt", 2, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "myt", false, 0, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "myt", true, 0, null));
    }

    /**
     * Builds {@code Mercury's Arrow} ({@code 101202}): cost 1; {@code [cel]} 1R + maneuver; {@code [CEL]} 3R.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mercurysArrow(String id) {
        return combatCard(id, "Mercury's Arrow", "cel", 1)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, BOTH_RANGES, false, true, null, false), "cel", false, 1, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "cel", true, 1, null));
    }

    /**
     * Builds {@code Shadow Parasite} ({@code 101742}): cost 1, long range only; {@code [obt]} 3R; {@code [OBT]} 4R.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowParasite(String id) {
        return combatCard(id, "Shadow Parasite", "obt", 1)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 3, DamageType.NORMAL, LONG_ONLY, false, false, null, false), "obt", false, 1, atRange(CombatRange.LONG)))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 4, DamageType.NORMAL, LONG_ONLY, false, false, null, false), "obt", true, 1, atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Starvation of Marena} ({@code 101861}): cost 1; {@code [vic]} 2R + press; {@code [VIC]} 3R + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder starvationOfMarena(String id) {
        return combatCard(id, "Starvation of Marena", "vic", 1)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, BOTH_RANGES, false, false, PressDirection.EITHER, false), "vic", false, 1, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, BOTH_RANGES, false, false, PressDirection.EITHER, false), "vic", true, 1, null));
    }

    /**
     * Builds {@code Shadow Strike} ({@code 101745}): cost 1; {@code [obt]} strength ranged + maneuver;
     * {@code [OBT]} strength ranged + maneuver + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowStrike(String id) {
        return combatCard(id, "Shadow Strike", "obt", 1)
                .gameAction(discOption(strengthRangedStrikeEffect(id + ":inf", 0, false, true, null), "obt", false, 1, null))
                .gameAction(discOption(strengthRangedStrikeEffect(id + ":sup", 0, false, true, PressDirection.EITHER), "obt", true, 1, null));
    }

    /**
     * Builds {@code Blood Sweat} ({@code 100211}): cost 1, long range only; {@code [qui]} 2R unpreventable;
     * {@code [QUI]} 3R unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodSweat(String id) {
        return combatCard(id, "Blood Sweat", "qui", 1)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, LONG_ONLY, true, false, null, false), "qui", false, 1, atRange(CombatRange.LONG)))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, LONG_ONLY, true, false, null, false), "qui", true, 1, atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Exuding Blood} ({@code 100677}): long range only; {@code [qui]} 1R unpreventable;
     * {@code [QUI]} 2R unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder exudingBlood(String id) {
        return combatCard(id, "Exuding Blood", "qui", 0)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, LONG_ONLY, true, false, null, false), "qui", false, 0, atRange(CombatRange.LONG)))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 2, DamageType.NORMAL, LONG_ONLY, true, false, null, false), "qui", true, 0, atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Well-Aimed Car} ({@code 102171}): long range only, not round 1; {@code [pot]} 4R; {@code [POT]} 4R + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wellAimedCar(String id) {
        BiPredicate<Game, View> cond = allOf(atRange(CombatRange.LONG), roundAtLeast(2));
        return combatCard(id, "Well-Aimed Car", "pot", 0)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 4, DamageType.NORMAL, LONG_ONLY, false, false, null, false), "pot", false, 0, cond))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 4, DamageType.NORMAL, LONG_ONLY, false, false, PressDirection.EITHER, false), "pot", true, 0, cond));
    }

    /**
     * Builds {@code Coagulate Blood} ({@code 100368}): {@code [qui]} 1R (+1 vs ally); {@code [QUI]} 2R (+1 vs ally).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder coagulateBlood(String id) {
        return combatCard(id, "Coagulate Blood", "qui", 0)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, BOTH_RANGES, false, false, null, true), "qui", false, 0, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 2, DamageType.NORMAL, BOTH_RANGES, false, false, null, true), "qui", true, 0, null));
    }

    /**
     * Builds {@code Stone Quills} ({@code 101874}): cost 1; {@code [tha]} 2R; {@code [vis]} 2R + maneuver;
     * {@code [VIS]} 3R + maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stoneQuills(String id) {
        return combatCard(id, "Stone Quills", "vis tha", 1)
                .gameAction(discOption(fixedStrikeEffect(id + ":tha", 2, DamageType.NORMAL, BOTH_RANGES, false, false, null, false), "tha", false, 1, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":vis", 2, DamageType.NORMAL, BOTH_RANGES, false, true, null, false), "vis", false, 1, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, BOTH_RANGES, false, true, null, false), "vis", true, 1, null));
    }

    /**
     * Builds {@code Channeling the Beast} ({@code 100328}): cost 1; hand strike or melee weapon strike at +1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder channelingTheBeast(String id) {
        return combatCard(id, "Channeling the Beast", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeBonusStrikeEffect(id + ":strike", 1))
                        .assignable(isMinion())
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Cauldron of Blood} ({@code 100309}): cost 1, not round 1; {@code [tha]} hand +2; {@code [THA]} hand +4.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cauldronOfBlood(String id) {
        return combatCard(id, "Cauldron of Blood", "tha", 1)
                .gameAction(discOption(handStrikeEffect(id + ":inf", 2, false), "tha", false, 1, thaRoundAtLeast(2)))
                .gameAction(discOption(handStrikeEffect(id + ":sup", 4, false), "tha", true, 1, thaRoundAtLeast(2)));
    }

    /**
     * Builds {@code Dead Hand} ({@code 100503}): {@code [nec]} hand +1; {@code [NEC]} hand +1 Fortitude-unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deadHand(String id) {
        return combatCard(id, "Dead Hand", "nec", 0)
                .gameAction(discOption(handStrikeEffect(id + ":inf", 1, false), "nec", false, 0, null))
                .gameAction(discOption(handStrikeEffect(id + ":sup", 1, true), "nec", true, 0, null));
    }

    /**
     * Builds {@code Vascular Explosion} ({@code 102091}): cost 2, close range; {@code [qui]} 2 unpreventable (+1 vs ally);
     * {@code [QUI]} 3 unpreventable (+1 vs ally).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vascularExplosion(String id) {
        return combatCard(id, "Vascular Explosion", "qui", 2)
                .gameAction(discOption(fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CLOSE_ONLY, true, false, null, true), "qui", false, 2, null))
                .gameAction(discOption(fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, CLOSE_ONLY, true, false, null, true), "qui", true, 2, null));
    }

    /**
     * Builds {@code Entombment} ({@code 100651}): cost 2, close range; {@code [obt]} burn opposing ally;
     * {@code [OBT]} send opposing vampire to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder entombment(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":inf", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            if (opp != null && isAlly().test(game, opp)) {
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            }
                        })
                        .build());
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            if (opp != null && isVampire().test(game, opp)) {
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        opp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            }
                        })
                        .build());
        return combatCard(id, "Entombment", "obt", 2)
                .gameAction(discOption(inf, "obt", false, 2, opposingIsAlly()))
                .gameAction(discOption(sup, "obt", true, 2, opposingIsVampire()));
    }

    /**
     * Builds {@code Earthshock} ({@code 100604}): cost 1, not usable vs Flight;
     * {@code [pot]} strength ranged undodgeable; {@code [POT]} strength+1 ranged undodgeable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder earthshock(String id) {
        return combatCard(id, "Earthshock", "pot", 1)
                .gameAction(discOption(strengthRangedStrikeEffect(id + ":inf", 0, true, false, null), "pot", false, 1, opposingNotFlight()))
                .gameAction(discOption(strengthRangedStrikeEffect(id + ":sup", 1, true, false, null), "pot", true, 1, opposingNotFlight()));
    }

    /**
     * Builds {@code Growing Fury} ({@code 100862}): not round 1; {@code [pot]} hand/melee +2; {@code [POT]} hand/melee +3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder growingFury(String id) {
        return combatCard(id, "Growing Fury", "pot", 0)
                .gameAction(discOption(handOrMeleeBonusStrikeEffect(id + ":inf", 2), "pot", false, 0, roundAtLeast(2)))
                .gameAction(discOption(handOrMeleeBonusStrikeEffect(id + ":sup", 3), "pot", true, 0, roundAtLeast(2)));
    }

    // -------------------------------------------------------------------------
    // Shared Composable Building Blocks
    // -------------------------------------------------------------------------

    private static CardBuilder combatCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(COMBAT_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    private static GameActionDefinitionBuilder discOption(
            CombatEffectDefinition.Builder effect,
            String disc,
            boolean superior,
            int bloodCost,
            BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .combat(effect)
                .assignable(superior ? vampireWithSuperior(disc) : vampireWith(disc));
        if (bloodCost > 0 && extraUsable != null) {
            b.usable(allOf(canPayBlood(bloodCost), extraUsable));
        } else if (bloodCost > 0) {
            b.usable(canPayBlood(bloodCost));
        } else if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b;
    }

    private static CombatEffectDefinition.Builder sceEffect(
            String id, boolean continueIfBlocked, boolean unlockSelf, boolean unlockOpponent) {
        StrikeDefinition.Builder strike = StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                .allowedRanges(BOTH_RANGES)
                .continueActionAfterCombat(continueIfBlocked);
        if (unlockSelf || unlockOpponent) {
            strike.resolver((game, combat, striker, source, declared, opposing) -> {
                if (unlockSelf && striker != null) {
                    striker.set(Attributes.LOCKED, false);
                }
                if (unlockOpponent && striker != null) {
                    View opp = game.getView(combat.opposingMinionId(striker.id()));
                    if (opp != null) {
                        opp.set(Attributes.LOCKED, false);
                    }
                }
            });
        }
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(strike.build());
    }

    private static CombatEffectDefinition.Builder dodgeEffect(
            String id,
            Set<CombatRange> ranges,
            boolean withManeuver,
            PressDirection pressDir,
            boolean withLimitedAdditionalStrike) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.DODGE)
                        .allowedRanges(ranges)
                        .build());
        if (withManeuver || pressDir != null || withLimitedAdditionalStrike) {
            b.duration(CombatEffectDuration.ROUND);
            List<CombatStep> steps = new ArrayList<>();
            if (withManeuver) {
                steps.add(CombatStep.BEFORE_RANGE);
                steps.add(CombatStep.DETERMINE_RANGE);
                b.maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            steps.add(CombatStep.BEFORE_STRIKES);
            steps.add(CombatStep.CHOOSE_STRIKES);
            if (pressDir != null) {
                steps.add(CombatStep.PRESS);
                b.pressGrant(PressGrant.builder("press")
                        .direction(pressDir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            if (withLimitedAdditionalStrike) {
                b.limitedAdditionalStrike(true)
                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                            if (combat.canGainLimitedAdditionalStrike(s.id())) {
                                combat.addLimitedAdditionalStrike(s.id());
                            }
                        }));
            }
            b.usableSteps(steps.toArray(CombatStep[]::new));
        } else {
            b.duration(CombatEffectDuration.STRIKE)
                    .usableSteps(CombatStep.CHOOSE_STRIKES)
                    .initialUses(1);
        }
        return b;
    }

    private static CombatEffectDefinition.Builder fixedStrikeEffect(
            String id,
            int baseAmount,
            DamageType damageType,
            Set<CombatRange> ranges,
            boolean unpreventable,
            boolean withManeuver,
            PressDirection pressDir,
            boolean plusOneVsAlly) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(ranges)
                .fixedDamage(baseAmount)
                .damageType(damageType)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID targetId = combat.opposingMinionId(striker.id());
                    View target = game.getView(targetId);
                    int amount = baseAmount + (plusOneVsAlly && target != null && isAlly().test(game, target) ? 1 : 0);
                    if (amount > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(targetId)
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null)
                                .damageType(damageType)
                                .initialAmount(amount)
                                .unpreventable(unpreventable)
                                .build());
                    }
                })
                .build();
        return wrapStrikeWithOptionalGrants(id, strike, withManeuver, pressDir);
    }

    private static CombatEffectDefinition.Builder strengthRangedStrikeEffect(
            String id, int bonusDamage, boolean undodgeable, boolean withManeuver, PressDirection pressDir) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(BOTH_RANGES)
                .bonusDamage(bonusDamage)
                .damageType(DamageType.NORMAL)
                .undodgeable(undodgeable)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (!undodgeable && opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + bonusDamage);
                    if (amount > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(amount)
                                .build());
                    }
                })
                .build();
        return wrapStrikeWithOptionalGrants(id, strike, withManeuver, pressDir);
    }

    private static CombatEffectDefinition.Builder burstOfSunlightEffect(String id, int amount) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(BOTH_RANGES)
                .fixedDamage(amount)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    String cardId = source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null;
                    if (opposing.kind() != StrikeKind.DODGE) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(cardId)
                                .damageType(DamageType.AGGRAVATED)
                                .initialAmount(amount)
                                .build());
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(striker.id())
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(source != null ? source.id() : striker.id())
                            .sourceCardId(cardId)
                            .damageType(DamageType.AGGRAVATED)
                            .initialAmount(amount)
                            .build());
                })
                .build();
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(strike);
    }

    private static CombatEffectDefinition.Builder stealBloodEffect(
            String id, int amount, Set<CombatRange> ranges, boolean includeAllyLife) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(ranges)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    View opp = game.getView(combat.opposingMinionId(striker.id()));
                    if (opp == null) {
                        return;
                    }
                    if (isAlly().test(game, opp)) {
                        if (!includeAllyLife) {
                            return;
                        }
                        int available = opp.optionalInteger(Attributes.LIFE, 0);
                        int stolen = Math.min(amount, available);
                        if (stolen > 0) {
                            opp.set(Attributes.LIFE, available - stolen);
                            StandardGameActions.gainBloodCapped(striker, stolen);
                        }
                    } else {
                        int available = opp.optionalInteger(Attributes.BLOOD, 0);
                        int stolen = Math.min(amount, available);
                        if (stolen > 0) {
                            StandardGameActions.payBlood(opp, stolen);
                            StandardGameActions.gainBloodCapped(striker, stolen);
                        }
                    }
                })
                .build();
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(strike);
    }

    private static CombatEffectDefinition.Builder handStrikeEffect(
            String id, int bonusDamage, boolean fortitudeUnpreventable) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                        id, bonusDamage, DamageType.NORMAL, false, false, fortitudeUnpreventable));
    }

    private static CombatEffectDefinition.Builder handOrMeleeBonusStrikeEffect(String id, int bonusDamage) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .bonusDamage(bonusDamage)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int total = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id())
                                    + bonusDamage);
                            if (total > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null)
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(total)
                                        .build());
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder maneuverEffect(String id, CombatRangeDirection dir) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(dir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
    }

    private static CombatEffectDefinition.Builder pressEffect(String id, PressDirection dir) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.PRESS)
                .pressGrant(PressGrant.builder("press")
                        .direction(dir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
    }

    private static CombatEffectDefinition.Builder limitedAddStrikeEffect(String id) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.GAIN_ADDITIONAL_STRIKE)
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                    if (combat.canGainLimitedAdditionalStrike(s.id())) {
                        combat.addLimitedAdditionalStrike(s.id());
                    }
                }));
    }

    private static CombatEffectDefinition.Builder wrapStrikeWithOptionalGrants(
            String id, StrikeDefinition strike, boolean withManeuver, PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id).strikeDefinition(strike);
        if (withManeuver || pressDir != null) {
            b.duration(CombatEffectDuration.ROUND);
            List<CombatStep> steps = new ArrayList<>();
            if (withManeuver) {
                steps.add(CombatStep.BEFORE_RANGE);
                steps.add(CombatStep.DETERMINE_RANGE);
                b.maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            steps.add(CombatStep.BEFORE_STRIKES);
            steps.add(CombatStep.CHOOSE_STRIKES);
            if (pressDir != null) {
                steps.add(CombatStep.PRESS);
                b.pressGrant(PressGrant.builder("press")
                        .direction(pressDir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            b.usableSteps(steps.toArray(CombatStep[]::new));
        } else {
            b.duration(CombatEffectDuration.STRIKE)
                    .usableSteps(CombatStep.CHOOSE_STRIKES)
                    .initialUses(1);
        }
        return b;
    }

    private static BiPredicate<Game, View> roundAtLeast(int minRound) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.round() >= minRound).orElse(false);
    }

    private static BiPredicate<Game, View> thaRoundAtLeast(int minRound) {
        return (game, subject) -> game != null
                && game.view().currentCombat()
                        .map(c -> c.round() >= minRound
                                || (c.round() == 1
                                        && VampireSpecialRules.allowsFirstRoundBloodSorceryStrike(game, subject)))
                        .orElse(false);
    }

    private static BiPredicate<Game, View> atRange(CombatRange range) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.range() == range).orElse(false);
    }

    private static BiPredicate<Game, View> opposingIsAlly() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingIsVampire() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingNotFlight() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> opp.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() == null)
                .orElse(false);
    }

    private static java.util.Optional<View> opposingCombatant(Game game, View subject) {
        if (game == null || subject == null) {
            return java.util.Optional.empty();
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }
}
