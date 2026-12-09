package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.VampireSpecialRules;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 9B Group 5 crypt vampires (20 special-text Group 5 vampires:
 * {@code 200048}, {@code 200319}, {@code 201640}, {@code 200349}, {@code 200360}, {@code 200381},
 * {@code 200383}, {@code 200389}, {@code 200486}, {@code 200489}, {@code 200497}, {@code 200507},
 * {@code 200521}, {@code 200527}, {@code 200580}, {@code 200650}, {@code 200682}, {@code 200722},
 * {@code 200741}, {@code 200744}).
 */
class VampireWave9BTest {

    private static final String ALLY_CARLTON = "100298";      // Carlton Van Wyk (Ally, life 2)
    private static final String CARD_MAGNUM = "100001";       // .44 Magnum (Weapon Equipment, 2 pool)
    private static final String CARD_FLAK_JACKET = "100739";  // Flak Jacket (Non-weapon/electronic/vehicle Equipment)
    private static final String CARD_IR_GOGGLES = "101007";   // IR Goggles (Electronic Equipment)
    private static final String CARD_LOCATION = "100037";     // Alamut (Master Location)
    private static final String CARD_POLITICAL = "101053";    // Kine Resources Contested
    private static final String CARD_QUI_COMBAT = "101944";   // Taste of Death ([qui] Combat)
    private static final String CARD_ARSON = "100094";        // Arson (burn location action)
    private static final String VAMP_SABBAT_YOUNG = "200246"; // Carmen (Sabbat, Tremere antitribu, cap 5, untitled)
    private static final String VAMP_CAP3 = "200080";         // Andre LeRoux (cap 3)
    private static final String VAMP_CAP8 = "200131";         // Ariadne (cap 8)

    @Test
    void alexWilkinsDanyloDariusDmitraAndDonCaravelliWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alex = t.spawnVampire(t.alice(), "200048", 1);
        CardView danylo = t.spawnVampire(t.alice(), "200319", 4);
        CardView darius = t.spawnVampire(t.alice(), "201640", 6);
        CardView dmitra = t.spawnVampire(t.alice(), "200349", 4);
        CardView don = t.spawnVampire(t.alice(), "200360", 8);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP8, 8);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), CARD_POLITICAL);
        }
        CardView libLoc = t.spawnLibraryCard(t.alice(), CARD_LOCATION);
        CardView bobFlak = t.attachInPlayCard(t.bob(), bobVamp, CARD_FLAK_JACKET);
        CardView bobIr = t.attachInPlayCard(t.bob(), bobVamp, CARD_IR_GOGGLES);
        CardView bobWeapon = t.attachInPlayCard(t.bob(), bobVamp, CARD_MAGNUM);
        t.game().reconcile();

        // Alex Wilkins: after successful bleed, bled Methuselah burns 1 pool to steal Alex
        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), alex);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        t.playAction(t.bob(), "200048:steal_alex", t.bob(), alex);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(alex.controllerId()).isEqualTo(t.bob().id());

        // Danylo: search library for a location costing 1 pool
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), "200319:search_location", danylo, danylo,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, libLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(libLoc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        t.discardDownToHandSize(t.alice(), libLoc);

        // Darius Shirazi: steals non-electronic, non-vehicle, non-weapon equipment (Flak Jacket)
        t.playAction(t.alice(), "201640:steal_equipment", darius, darius,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobFlak));
        t.resolveCurrentActionUnblocked();
        assertThat(bobFlak.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobFlak.optionalId(Attributes.ATTACHED_TO)).contains(darius.id());
        assertThat(bobIr.controllerId()).isEqualTo(t.bob().id());
        assertThat(bobWeapon.controllerId()).isEqualTo(t.bob().id());

        // Dmitra Ilyanova: +1 stealth political action to distribute 4 blood among ready vampires
        int dmitraBloodBefore = dmitra.blood();
        t.playAction(t.alice(), "200349:distribute_blood", dmitra, dmitra);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, dmitra.id() + ":4");
        t.resolveReferendumFor(t.alice(), dmitra);
        assertThat(dmitra.blood()).isEqualTo(dmitraBloodBefore + 4);

        // Don Caravelli: burn 1 blood during PRESS step to give another controlled vampire 1 press
        int donBloodBefore = don.blood();
        CombatView combat = t.startCombatAtStep(darius, bobVamp, CombatStep.PRESS, t.alice());
        t.playAction(t.alice(), "200360:give_press", darius, don);
        assertThat(don.blood()).isEqualTo(donBloodBefore - 1);
        t.pressFromEffect(t.alice(), "200360:press_effect", "200360:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);
        t.resolveHandStrikeCombat();
    }

    @Test
    void drMorrowDrSolomonDrozodnyFustukAndGabrielleWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView morrow = t.spawnVampire(t.alice(), "200381", 5);
        CardView drozodny = t.spawnVampire(t.alice(), "200389", 7);
        CardView fustuk = t.spawnTorporVampire(t.alice(), "200486", 4);
        fustuk.set(Attributes.LOCKED, false);
        CardView treAnti = t.spawnVampire(t.alice(), VAMP_SABBAT_YOUNG, 5);
        treAnti.set(Attributes.LOCKED, true);
        CardView gabrielle = t.spawnVampire(t.alice(), "200489", 5);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_CARLTON, 3);
        CardView ashPol = t.spawnHandCard(t.alice(), CARD_POLITICAL);
        t.alice().discardCard(ashPol);
        t.game().reconcile();

        // Dr. Solomon Grey: burns 1 pool when entering play (checkGameState)
        int alicePoolBefore = t.alice().pool();
        t.spawnVampire(t.alice(), "200383", 2);
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        // Does not burn again on subsequent state checks
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);

        // Fustuk (even in torpor, has Flight): locks to unlock a Tremere antitribu
        assertThat(CardRequirements.vampireWith("fli").test(t.game(), fustuk)).isTrue();
        t.playAction(t.alice(), "200486:unlock_tremere_anti", t.alice(), fustuk,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, treAnti));
        assertThat(fustuk.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(treAnti.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Dr. Morrow: puts graft counter on ally; grafted ally gets -1 stealth
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200381:graft_ally", morrow, morrow,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.optionalInteger(VampireWave9BFactories.GRAFT_COUNTERS, 0)).isEqualTo(1);

        // Drozodny: moves political action card from ash heap to hand as +1 stealth action
        t.playAction(t.alice(), "200389:retrieve_political", drozodny, drozodny,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ashPol));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(ashPol.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);

        // Gabrielle di Righetti: steals 2 life (becoming blood) from ready ally as +1 stealth Ⓓ action
        int gabBloodBefore = gabrielle.blood();
        t.playAction(t.alice(), "200489:steal_blood_life", gabrielle, gabrielle,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(gabrielle.blood()).isEqualTo(gabBloodBefore + 2);
        assertThat(bobAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // Grafted ally gets -1 stealth when acting
        t.enterMinionPhase(t.bob());
        ActionView allyBleed = t.declareBleed(t.bob(), bobAlly);
        assertThat(VampireSpecialRules.actionStealthDelta(t.game(), allyBleed, bobAlly)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void gavryloGeraldGiovanniGoldPanDanAndHecateWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gavrylo = t.spawnVampire(t.alice(), "200497", 4);
        CardView gerald = t.spawnVampire(t.alice(), "200507", 7);
        CardView youngSabbat = t.spawnVampire(t.alice(), "200527", 6); // Gold Pan Dan (cap 6 < 7, Sabbat, untitled)
        CardView giovanni = t.spawnVampire(t.alice(), "200521", 3);
        CardView hecate = t.spawnVampire(t.alice(), "200580", 6);
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_CAP3, 3);
        CardView bobOlder = t.spawnVampire(t.bob(), VAMP_CAP8, 8);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_CARLTON, 1);
        CardView preyAsh1 = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        CardView preyAsh2 = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        t.bob().discardCard(preyAsh1);
        t.bob().discardCard(preyAsh2);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), CARD_POLITICAL);
        }
        CardView bobLibTop = t.spawnLibraryCard(t.bob(), CARD_LOCATION);
        t.game().reconcile();

        // Gerald FitzGerald: during unlock phase, burn 1 blood to make younger untitled Sabbat Black Hand
        t.enterUnlockPhase(t.alice());
        int geraldBlood = gerald.blood();
        t.playAction(t.alice(), "200507:make_black_hand", t.alice(), gerald,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, youngSabbat));
        assertThat(gerald.blood()).isEqualTo(geraldBlood - 1);
        assertThat(youngSabbat.optionalString(Card.BLACK_HAND)).contains("true");

        // Gavrylo: allies and younger vampires get -1 intercept; older vampire gets 0
        t.enterMinionPhase(t.alice());
        ActionView gavBleed = t.declareBleed(t.alice(), gavrylo);
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), gavBleed, gavrylo, bobYoung)).isEqualTo(-1);
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), gavBleed, gavrylo, bobAlly)).isEqualTo(-1);
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), gavBleed, gavrylo, bobOlder)).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Giovanni del Georgio: remove 2 copies from prey's ash heap for +2 hunt (+3 total) at +1 stealth
        int gioBloodBefore = giovanni.blood();
        t.playAction(t.alice(), "200521:ash_hunt", giovanni, giovanni,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, preyAsh1));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(giovanni.blood()).isEqualTo(gioBloodBefore + 3);
        assertThat(preyAsh1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(preyAsh2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);

        // Hecate: after successful bleed, burn top card of bled Methuselah's library
        t.declareBleed(t.alice(), hecate);
        t.resolveCurrentActionUnblocked();
        t.playAction(t.alice(), "200580:burn_top_library", t.alice(), hecate);
        assertThat(bobLibTop.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Gold Pan Dan: after combat where opposing minion is no longer ready, burn 1 blood to unlock
        youngSabbat.set(Attributes.LOCKED, true);
        t.startStandaloneCombat(youngSabbat, bobAlly);
        t.resolveHandStrikeCombat();
        assertThat(bobAlly.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        int danBloodBefore = youngSabbat.blood();
        t.playAction(t.alice(), "200527:post_combat_unlock", t.alice(), youngSabbat);
        assertThat(youngSabbat.blood()).isEqualTo(danBloodBefore - 1);
        assertThat(youngSabbat.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void izhimJayakumarJosephKabedeAndKalilaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView izhim = t.spawnVampire(t.alice(), "200650", 9);
        CardView jayakumar = t.spawnVampire(t.alice(), "200682", 6);
        CardView joseph = t.spawnVampire(t.alice(), "200722", 6);
        joseph.set(Attributes.LOCKED, true);
        CardView kabede = t.spawnVampire(t.bob(), "200741", 9);
        CardView kalila = t.spawnVampire(t.alice(), "200744", 3);
        CardView bobEquip = t.attachInPlayCard(t.bob(), kabede, CARD_MAGNUM);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_LOCATION);
        CardView arsonCard = t.spawnHandCard(t.alice(), CARD_ARSON);
        CardView polCard = t.spawnHandCard(t.alice(), CARD_POLITICAL);
        t.game().reconcile();

        // Joseph DiGiaccomo: unlocks when a master location enters play
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(joseph.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Izhim abd Azrael: [qui] cards cost -1 blood; weapons cost -1 blood or pool
        Card quiCard = t.game().cards().byId(CARD_QUI_COMBAT);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), quiCard, null, GameActionType.COMBAT, izhim, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(0);
        Card magnum = t.game().cards().byId(CARD_MAGNUM);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), magnum, null, GameActionType.ACTION, izhim, t.alice(), null, 0, 2, 0, 0)).poolCost())
                .isEqualTo(1);

        // Jayakumar: steals equipment as Ⓓ action costing 2 blood
        t.enterMinionPhase(t.alice());
        int jayaBlood = jayakumar.blood();
        t.playAction(t.alice(), "200682:steal_equipment", jayakumar, jayakumar,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobEquip));
        t.resolveCurrentActionUnblocked();
        assertThat(jayakumar.blood()).isEqualTo(jayaBlood - 2);
        assertThat(bobEquip.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobEquip.optionalId(Attributes.ATTACHED_TO)).contains(jayakumar.id());

        // Kalila: +1 stealth on actions directed at a location (Arson)
        t.playAction(t.alice(), arsonCard.card().gameActionIds().getFirst(), kalila, arsonCard,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Kabede Maru: +1 intercept during political actions
        t.playAction(t.alice(), polCard.card().gameActionIds().getFirst(), izhim, polCard);
        ActionView polAction = t.game().view().currentAction().orElseThrow();
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), polAction, izhim, kabede)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), izhim);
    }
}
