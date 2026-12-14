package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 20 Wave 8C Group 6 (V5) crypt vampires ({@code 200015}–{@code 200891}).
 */
class VampireWave8CTest {

    private static final String VAMP_MINISTRY = "200512";       // Ghede (Ministry, cap 10)
    private static final String VAMP_CAMARILLA = "201292";      // Sir Walter Nash (Camarilla, cap 7)
    private static final String VAMP_YOUNG_CAP3 = "200312";     // Dan Murdock (cap 3)
    private static final String VAMP_GIOVANNI = "200382";       // Dr. Oliver Genet (Giovanni)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment)
    private static final String CARD_KRC = "101053";            // Kine Resources Contested
    private static final String CARD_HUNTING_GROUND = "100037"; // Alamut (Master: Location)

    @Test
    void adriInterceptVsMinistryAndAlabastromUnlocksGargoyleAndAlcoanPeeksHand() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ministry = t.spawnVampire(t.alice(), VAMP_MINISTRY, 10);
        CardView alabastrom = t.spawnVampire(t.alice(), "200039", 7);
        CardView otherGargoyle = t.spawnVampire(t.alice(), "200264", 7);
        otherGargoyle.set(Attributes.LOCKED, true);
        CardView alcoan = t.spawnVampire(t.alice(), "200042", 7);

        CardView adri = t.spawnVampire(t.bob(), "200015", 2);
        CardView young = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 3);
        CardView bobCard = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        t.game().reconcile();

        // Alabastrom has Flight and unlocks another ready Gargoyle once per turn
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t.game(), alabastrom)).isTrue();
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200039:unlock_gargoyle", t.alice(), alabastrom,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, otherGargoyle));
        assertThat(otherGargoyle.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Adri gets +1 intercept against Ministries
        ActionView bleed = t.declareBleed(t.alice(), ministry);
        bleed.set(Attributes.STEALTH, 2);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), adri);
        assertThat(bleed.intercept()).isEqualTo(1);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Alcoan peeks opposing controller's hand before range in round 1 vs younger vampire
        t.startStandaloneCombat(alcoan, young);
        t.playAction(t.alice(), "200042:peek_hand", t.alice(), alcoan);
        assertThat(t.game().view().optionalId(Attributes.LAST_REVEALED_CARD)).contains(bobCard.id());
    }

    @Test
    void anuBoostsBleedAndAzraelRedirectsHuntBloodAndCannotPressToEnd() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anu = t.spawnVampire(t.alice(), "200119", 7);
        CardView azrael = t.spawnVampire(t.alice(), "200156", 4);
        CardView allyVamp = t.spawnVampire(t.alice(), VAMP_YOUNG_CAP3, 1);
        CardView opp = t.spawnVampire(t.bob(), VAMP_CAMARILLA, 7);
        t.game().reconcile();

        // Anu burns 1 blood to give another acting minion +1 bleed
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), allyVamp);
        t.playAction(t.alice(), "200119:bleed_boost", t.alice(), anu);
        assertThat(anu.blood()).isEqualTo(6);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Azrael hunts (+1 blood -> 5) and redirects 1 hunt blood to allyVamp (1 -> 2) during POST_ACTION
        t.playAction(t.alice(), StandardGameActions.HUNT, azrael, null);
        t.advanceActionTo(net.vekn.vtes.enums.ActionState.POST_ACTION);
        assertThat(azrael.blood()).isEqualTo(5);
        t.playAction(t.alice(), "200156:hunt_redirect", t.alice(), azrael,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, allyVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(azrael.blood()).isEqualTo(4);
        assertThat(allyVamp.blood()).isEqualTo(2);

        // Azrael cannot press to end combat
        CombatView combat = t.startStandaloneCombat(azrael, opp);
        assertThat(combat.isPressToEndForbidden(azrael.id())).isTrue();
    }

    @Test
    void bezDiscardsTwoRandomOnLeaveReadyAndCostDiscountsForChalcedonyOliverGhede() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bez = t.spawnVampire(t.alice(), "200195", 2);
        t.spawnHandCard(t.alice(), CARD_MAGNUM);
        t.spawnHandCard(t.alice(), CARD_KRC);
        t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView chalcedony = t.spawnVampire(t.alice(), "200264", 7);
        CardView oliver = t.spawnVampire(t.alice(), "200382", 6);
        CardView ghede = t.spawnVampire(t.alice(), "200512", 10);
        t.game().reconcile();

        // Bez leaves ready -> discards 2 cards at random (3 -> 1)
        t.pushAndHandle(Events.changeMinionRegion(bez.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(t.alice().hand()).hasSize(1);
        assertThat(t.alice().ashHeap()).hasSize(2);

        // Chalcedony: Gargoyle cards cost 1 fewer blood or pool
        Card gargCard = CardBuilder.create("sample:garg").name("Sample Garg").type("Action")
                .clan("Gargoyle").bloodCost(2).build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), gargCard, null, GameActionType.ACTION, chalcedony, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(1);

        // Dr. Oliver Genet: Allies/retainers requiring Necromancy or Giovanni cost 1 fewer blood or pool
        Card necAlly = CardBuilder.create("sample:nec_ally").name("Sample Wraith").type("Ally")
                .disciplines("nec").poolCost(2).build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), necAlly, null, GameActionType.ACTION, oliver, t.alice(), null, 0, 2, 0, 0)).poolCost())
                .isEqualTo(1);

        // Ghede: Serpentis combat cards cost 1 fewer blood
        Card serCombat = CardBuilder.create("sample:ser_combat").name("Sample Ser").type("Combat")
                .disciplines("ser").bloodCost(2).build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), serCombat, null, GameActionType.COMBAT, ghede, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
    }

    @Test
    void grotesqueRemovesWhenLocationLostAndHarlanNoBloodHuntAndIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView grotesque = t.spawnVampire(t.alice(), "200541", 3);
        CardView loc = t.spawnInPlayCard(t.alice(), CARD_HUNTING_GROUND);
        CardView harlan = t.spawnVampire(t.bob(), "200570", 4);
        harlan.set(Attributes.INTERCEPT, 1);
        CardView diablerist = t.spawnVampire(t.alice(), VAMP_CAMARILLA, 7);
        t.game().reconcile();

        // Grotesque binds to controlled location; losing location removes Grotesque on checkGameState
        t.playAction(t.alice(), "200541:bind_location", t.alice(), grotesque,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, loc));
        assertThat(grotesque.optionalId(Attributes.GROTESQUE_LOCATION)).contains(loc.id());
        loc.burn(Region.ASH_HEAP);
        t.pushAndHandle(Events.checkGameState());
        assertThat(grotesque.region()).isEqualTo(Region.REMOVED);

        // Harlan gets -1 intercept on non-bleed actions (hunt: 1 - 1 = 0)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, diablerist, null);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), harlan);
        assertThat(t.currentAction().intercept()).isEqualTo(0);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Diablerizing Harlan calls NO Blood Hunt referendum
        harlan.moveTo(Region.TORPOR);
        diablerist.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, diablerist, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, harlan));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentReferendum()).isEmpty();
    }

    @Test
    void hillanvaleBleedBoostAndInterceptAndImannaAndLegbaReferendums() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hillanvale = t.spawnVampire(t.alice(), "200598", 5);
        hillanvale.set(Attributes.INTERCEPT, 1);
        CardView imanna = t.spawnVampire(t.alice(), "200630", 7);
        CardView legba = t.spawnVampire(t.alice(), "200828", 8);
        CardView camActor = t.spawnVampire(t.bob(), VAMP_CAMARILLA, 7);
        CardView bobMinTitled = t.spawnVampire(t.bob(), VAMP_MINISTRY, 10);
        bobMinTitled.set(Attributes.VOTES, 2);
        CardView melCard = t.spawnHandCard(t.alice(), "101786"); // Siren's Lure (mel cel)
        t.game().reconcile();

        // Hillanvale burns 1 blood and discards [mel] card for +1 bleed
        t.enterMinionPhase(t.alice());
        ActionView hillBleed = t.declareBleed(t.alice(), hillanvale);
        t.playAction(t.alice(), "200598:discard_bleed", t.alice(), hillanvale,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, melCard));
        assertThat(hillanvale.blood()).isEqualTo(4);
        assertThat(hillBleed.bleedAmount()).isEqualTo(2);
        assertThat(melCard.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();

        // Imanna gets +1 vote (1 title + 1 caller bonus = 2) in referendums she calls
        CardView krc1 = t.spawnHandCard(t.alice(), CARD_KRC);
        t.playAction(t.alice(), CARD_KRC, imanna, krc1);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref1 = t.currentReferendum();
        assertThat(ref1.totalVotesForMinion(imanna)).isEqualTo(2);
        t.resolveReferendumFor(t.alice(), imanna);

        // Legba blocks other Methuselahs' Ministries from voting in referendums he calls
        CardView krc2 = t.spawnHandCard(t.alice(), CARD_KRC);
        t.playAction(t.alice(), CARD_KRC, legba, krc2);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref2 = t.currentReferendum();
        assertThat(ref2.totalVotesForMinion(bobMinTitled)).isEqualTo(0);
        assertThat(ref2.totalVotesForMinion(legba)).isEqualTo(2);
        t.resolveReferendumFor(t.alice(), legba);

        // Hillanvale gets -1 intercept against Camarilla vampire (1 - 1 = 0)
        hillanvale.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        ActionView bobBleed = t.declareBleed(t.bob(), camActor);
        bobBleed.set(Attributes.STEALTH, 1);
        t.passActionImpulseTo(t.alice());
        t.declareBlock(t.alice(), hillanvale);
        assertThat(bobBleed.intercept()).isEqualTo(0);
        t.ceaseBlock(t.alice());
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void jeanLisleJosetteKarmenitaLaViudaLupoAndLydiaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jean = t.spawnVampire(t.alice(), "200685", 8);
        CardView josette = t.spawnVampire(t.alice(), "200725", 8);
        CardView karmenita = t.spawnVampire(t.alice(), "200756", 9);
        CardView viuda = t.spawnVampire(t.alice(), "200801", 6);
        CardView lupo = t.spawnVampire(t.alice(), "200888", 6);
        CardView gio = t.spawnVampire(t.alice(), VAMP_GIOVANNI, 4);
        CardView lydia = t.spawnVampire(t.alice(), "200891", 9);

        CardView torporVictim = t.spawnTorporVampire(t.bob(), VAMP_YOUNG_CAP3, 1);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_HUNTING_GROUND);
        CardView defender = t.spawnVampire(t.bob(), VAMP_CAMARILLA, 7);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), CARD_MAGNUM);
        }
        t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        t.spawnLibraryCard(t.alice(), CARD_KRC);
        t.game().reconcile();

        // Lupo: unlock phase gives another ready controlled Giovanni +1 blood
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "200888:unlock_blood", t.alice(), lupo,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, gio));
        assertThat(gio.blood()).isEqualTo(5);

        // Jean Lisle: burn 1 blood for aggravated hand strikes this round
        CombatView combat = t.startCombatAtStep(jean, defender, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "200685:agg_hand", t.alice(), jean);
        assertThat(jean.blood()).isEqualTo(7);
        assertThat(combat.handStrikeDamageType(jean.id())).isEqualTo(DamageType.AGGRAVATED);
        t.resolveHandStrikeCombat();

        // Josette: 2 blood D action steals vampire in torpor (stays in torpor)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200725:steal_torpor", josette, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, torporVictim));
        t.resolveCurrentActionUnblocked();
        assertThat(josette.blood()).isEqualTo(6);
        assertThat(torporVictim.controllerId()).isEqualTo(t.alice().id());
        assertThat(torporVictim.region()).isEqualTo(Region.TORPOR);

        // Karmenita: 1 blood D action burns location or equipment
        t.playAction(t.alice(), "200756:burn_equip_loc", karmenita, null,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(karmenita.blood()).isEqualTo(8);
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);

        // La Viuda Blanca: +1 stealth action draws 2 cards
        int handBefore = t.alice().hand().size();
        t.playAction(t.alice(), "200801:draw_cards", viuda, null,
                CardTestHarness.Arg.of(Attributes.OPTION, "2"));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().hand()).hasSize(handBefore + 2);
        t.discardDownToHandSize(t.alice());

        // Lydia: cannot use Celerity cards (even if given Celerity), can burn 1 blood for +1 stealth
        lydia.set(Disciplines.CELERITY, "SUPERIOR");
        assertThat(CardRequirements.hasDiscipline("cel").test(t.game(), lydia)).isFalse();
        assertThat(CardRequirements.hasSuperiorDiscipline("cel").test(t.game(), lydia)).isFalse();
        CardView lydiaBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 3);
        lydiaBlocker.set(Attributes.INTERCEPT, 2);
        ActionView lydiaBleed = t.declareBleed(t.alice(), lydia);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), lydiaBlocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "200891:burn_stealth", lydia, null);
        assertThat(lydiaBleed.stealth()).isEqualTo(1);
        assertThat(lydia.blood()).isEqualTo(8);
    }
}
