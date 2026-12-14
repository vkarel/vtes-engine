package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Fifth Edition (Sabbat) — Path of Caine (SV5:PCaine) cards:
 * Abbot (100006), Dread Mastiff (102317), Twisted Bloodhound (102344),
 * Hunting the Quarry (102329), Soulgrinder (102340), Depravity (100526),
 * Unholy Sacrament (102345), and Yawp Court (102199).
 */
class SV5PathOfCaineTest {

    // Algirdas, The Solar Prophet (G6): Cap 7, Sabbat Bishop, pot ANI CEL THA, Path of Caine
    private static final String ALGIRDAS = "201738";
    // Crossbreaker (G6): Cap 8, Sabbat Bishop, ANI OBF POT THA, Path of Caine
    private static final String CROSSBREAKER = "201745";
    // Berenguela, The Vicious (G6): Cap 6, Sabbat untitled, ANI OBF POT, Path of Caine
    private static final String BERENGUELA = "201742";
    // Aaradhya, The Callous Tyrant (G6): Cap 10, Sabbat Cardinal, ANI DOM FOR POT PRE
    private static final String AARADHYA = "201733";
    // Anson: Cap 8, Camarilla Prince
    private static final String ANSON = "200105";
    // Kine Resources Contested (Political Action)
    private static final String KINE_RESOURCES = "101053";
    // Skin of Steel (Fortitude damage prevention)
    private static final String SKIN_OF_STEEL = "101792";
    // Aggressive Corpse (Ally)
    private static final String AGGRESSIVE_CORPSE = "102286";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allPathOfCaineCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("100006", "102317", "102344", "102329", "102340", "100526", "102345", "102199")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void abbotAttachesUnlocksGrantsInterceptAgainstControllerAndMaxOnePerVampire() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView algirdas = t.spawnVampire(t.alice(), ALGIRDAS, 7);
        CardView carolVamp = t.spawnVampire(t.carol(), ANSON, 8);
        CardView abbot1 = t.spawnHandCard(t.alice(), "100006");
        CardView abbot2 = t.spawnHandCard(t.alice(), "100006");

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), abbot1, 0, algirdas);
        ActionView action = t.currentAction();
        assertThat(action.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        assertThat(abbot1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(abbot1.optionalId(Attributes.ATTACHED_TO)).contains(algirdas.id());
        assertThat(algirdas.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Second Abbot cannot be played by a vampire who already has an Abbot
        assertThat(isUsable(t, "100006", algirdas, abbot2)).isFalse();

        // Carol bleeds Alice (directed at Alice) -> Abbot gives Algirdas +1 intercept
        t.enterMinionPhase(t.carol());
        t.declareBleed(t.carol(), carolVamp);
        ActionView carolBleed = t.currentAction();
        t.passActionImpulse(t.carol());
        carolBleed.declareBlock(t.alice().id(), algirdas.id());
        assertThat(carolBleed.intercept()).isEqualTo(1);
    }

    @Test
    void dreadMastiffDealsCloseRangeRetainerDamageAndSuperiorGrantsOneOptionalPress() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView algirdas = t.spawnVampire(t.alice(), ALGIRDAS, 7);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView mastiff = t.spawnHandCard(t.alice(), "102317");

        // Employ Dread Mastiff at superior [ANI]
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), mastiff, 1, algirdas);
        t.resolveCurrentActionUnblocked();
        assertThat(mastiff.region()).isEqualTo(Region.IN_PLAY);
        assertThat(mastiff.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(mastiff.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);

        // Enter combat at close range: even if Anson dodges, Dread Mastiff deals 1 environmental retainer damage
        algirdas.set(Attributes.LOCKED, false);
        int ansonBloodBefore = anson.optionalInteger(Attributes.BLOOD, 0);
        CombatView combat = t.startStandaloneCombat(algirdas, anson);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Dread Mastiff dealt 1 damage despite Dodge
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(ansonBloodBefore - 1);

        // Superior Dread Mastiff provides 1 optional press in PRESS step -> immediately presses to CONTINUE
        assertThat(isUsable(t, "102317:press", algirdas, mastiff)).isTrue();
        t.playAction(t.alice(), "102317:press", algirdas, mastiff);
        assertThat(combat.pressContinues()).isTrue();
        // Cannot use Dread Mastiff's press a second time in the same combat
        assertThat(isUsable(t, "102317:press", algirdas, mastiff)).isFalse();
        // Finish round 2 cleanly
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.DODGE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.finishCombat();
    }

    @Test
    void twistedBloodhoundAllowsEmployerToEnterCombatAsDirectedAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView algirdas = t.spawnVampire(t.alice(), ALGIRDAS, 7);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView hound = t.spawnHandCard(t.alice(), "102344");

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), hound, 0, algirdas);
        t.resolveCurrentActionUnblocked();
        assertThat(hound.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hound.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Employer uses Twisted Bloodhound to enter combat with Anson
        algirdas.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "102344:enter_combat", algirdas, hound, Arg.of(Attributes.TARGET_MINION, anson.id()));
        t.resolveCurrentActionUnblocked();

        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(algirdas.id());
        assertThat(combat.defendingMinionId()).isEqualTo(anson.id());
        t.resolveHandStrikeCombat();
    }

    @Test
    void huntingTheQuarryInferiorAttachesAndBurnsToEnterCombatAndSuperiorStartsNewRound() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView algirdas = t.spawnVampire(t.alice(), ALGIRDAS, 7);
        CardView crossbreaker = t.spawnVampire(t.alice(), CROSSBREAKER, 8);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView htq1 = t.spawnHandCard(t.alice(), "102329");
        CardView htq2 = t.spawnHandCard(t.alice(), "102329");
        CardView htq3 = t.spawnHandCard(t.alice(), "102329");

        // 1. Superior [CEL]/[THA] at END_OF_COMBAT burns 1 blood and starts a new round; 1 per combat
        t.enterMinionPhase(t.alice());
        int bloodBefore = algirdas.optionalInteger(Attributes.BLOOD, 0);
        CombatView combat = t.startStandaloneCombat(algirdas, anson);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.END_OF_COMBAT);

        assertThat(isUsable(t, "102329_2", algirdas, htq1)).isTrue();
        t.playAction(t.alice(), "102329_2", algirdas, htq1);
        assertThat(algirdas.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 1);
        assertThat(combat.round()).isEqualTo(2);

        // Reach END_OF_COMBAT in round 2: cannot play a second Hunting the Quarry in same combat
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.END_OF_COMBAT);
        assertThat(isUsable(t, "102329", algirdas, htq2)).isFalse();
        assertThat(isUsable(t, "102329_2", algirdas, htq2)).isFalse();
        t.finishCombat();

        // 2. New combat: Inferior [cel]/[tha] attaches to opposing minion keeping Alice's control
        CombatView combat2 = t.startStandaloneCombat(algirdas, anson);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.END_OF_COMBAT);

        assertThat(isUsable(t, "102329", algirdas, htq3)).isTrue();
        t.playAction(t.alice(), "102329", algirdas, htq3);
        t.finishCombat();

        assertThat(htq3.region()).isEqualTo(Region.IN_PLAY);
        assertThat(htq3.optionalId(Attributes.ATTACHED_TO)).contains(anson.id());
        assertThat(htq3.controllerId()).isEqualTo(t.alice().id());

        // Another vampire Alice controls burns Hunting the Quarry to attempt +1 stealth enter combat with Anson
        t.playAction(t.alice(), "102329:enter_combat", crossbreaker, htq3);
        ActionView rush = t.currentAction();
        assertThat(htq3.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(rush.stealth()).isEqualTo(1);
        assertThat(rush.targetMinionId()).contains(anson.id());
        t.resolveCurrentActionUnblocked();

        CombatView combat3 = t.currentCombat();
        assertThat(combat3.actingMinionId()).isEqualTo(crossbreaker.id());
        assertThat(combat3.defendingMinionId()).isEqualTo(anson.id());
        t.resolveHandStrikeCombat();
    }

    @Test
    void soulgrinderDealsPlusTwoHandStrikeAndSuperiorIsFortitudeUnpreventable() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView crossbreaker = t.spawnVampire(t.alice(), CROSSBREAKER, 8);
        CardView aaradhya = t.spawnVampire(t.bob(), AARADHYA, 10);
        CardView soulInf = t.spawnHandCard(t.alice(), "102340");
        CardView soulSup = t.spawnHandCard(t.alice(), "102340");
        CardView skin1 = t.spawnHandCard(t.bob(), SKIN_OF_STEEL);
        CardView skin2 = t.spawnHandCard(t.bob(), SKIN_OF_STEEL);

        // 1. Inferior [pot]/[tha]: hand strike at +2 (3 total), CAN be prevented by Skin of Steel
        t.enterMinionPhase(t.alice());
        CombatView combat1 = t.startStandaloneCombat(crossbreaker, aaradhya);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "102340", crossbreaker, soulInf);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.damagePacketFor(aaradhya).fortitudeUnpreventable()).isFalse();
        t.passCombatImpulse(t.alice());
        t.playAction(t.bob(), SKIN_OF_STEEL, aaradhya, skin1);
        t.passCombatImpulse(t.alice());
        var skinEff1 = t.findCombatEffectByCard(aaradhya, SKIN_OF_STEEL);
        combat1.preventDamage(t.bob().id(), skinEff1.id(), "prevent",
                t.damagePacketFor(aaradhya).packetId(), 2);
        t.finishCombat();

        // 2. Superior [POT]/[THA]: hand strike at +2 (3 total), CANNOT be prevented by Skin of Steel
        int aaradhyaBloodBefore = aaradhya.optionalInteger(Attributes.BLOOD, 0);
        CombatView combat2 = t.startStandaloneCombat(crossbreaker, aaradhya);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "102340_2", crossbreaker, soulSup);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.damagePacketFor(aaradhya).fortitudeUnpreventable()).isTrue();
        t.passCombatImpulse(t.alice());
        t.playAction(t.bob(), SKIN_OF_STEEL, aaradhya, skin2);
        t.passCombatImpulse(t.alice());
        var skinEff2 = t.findCombatEffectByCard(aaradhya, SKIN_OF_STEEL);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> combat2.preventDamage(
                t.bob().id(), skinEff2.id(), "prevent",
                t.damagePacketFor(aaradhya).packetId(), 2))
                .hasMessageContaining("Fortitude");
        t.finishCombat();
        assertThat(aaradhya.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(aaradhyaBloodBefore - 3 - 1);
    }

    @Test
    void depravityBoostsStrengthAndDiablerieStealthAndBlocksAlliesAndRetainers() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView algirdas = t.spawnVampire(t.alice(), ALGIRDAS, 7);
        CardView torporVamp = t.spawnTorporVampire(t.bob(), ANSON, 0);
        CardView depravity = t.spawnHandCard(t.alice(), "100526");
        CardView ally = t.spawnHandCard(t.alice(), AGGRESSIVE_CORPSE);
        CardView retainer = t.spawnHandCard(t.alice(), "102344");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), depravity, Arg.of(Attributes.TARGET_MINION, algirdas.id()));

        assertThat(depravity.region()).isEqualTo(Region.IN_PLAY);
        assertThat(depravity.optionalId(Attributes.ATTACHED_TO)).contains(algirdas.id());
        assertThat(algirdas.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        // Cannot recruit allies or employ retainers
        t.enterMinionPhase(t.alice());
        assertThat(isUsable(t, AGGRESSIVE_CORPSE, algirdas, ally)).isFalse();
        assertThat(isUsable(t, "102344", algirdas, retainer)).isFalse();

        // Gets +1 stealth during diablerie actions
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, algirdas, null,
                Arg.of(Attributes.TARGET_MINION, torporVamp.id()));
        ActionView diablerie = t.currentAction();
        assertThat(diablerie.stealth()).isEqualTo(1);
    }

    @Test
    void unholySacramentAddsThreeBloodToUncontrolledTitledSabbatVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView titledSabbat = t.spawnUncontrolled(t.alice(), ALGIRDAS, 1);
        CardView untitledSabbat = t.spawnUncontrolled(t.alice(), BERENGUELA, 1);
        CardView sacrament = t.spawnHandCard(t.alice(), "102345");

        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().optionalInteger(Attributes.POOL, 0);
        t.playMaster(t.alice(), sacrament, Arg.of(Attributes.TARGET_CARD, titledSabbat.id()));

        assertThat(t.alice().optionalInteger(Attributes.POOL, 0)).isEqualTo(poolBefore - 3);
        assertThat(titledSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(untitledSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(sacrament.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void yawpCourtEntersCombatBeforeReferendumAndInflictsTwoDamageOrCancelsReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceCaller = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView bobSabbat = t.spawnVampire(t.bob(), ALGIRDAS, 7);
        CardView yawpCourt = t.spawnHandCard(t.bob(), "102199");
        CardView krc1 = t.spawnHandCard(t.alice(), KINE_RESOURCES);
        CardView krc2 = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        // Bob plays Yawp Court in Master phase
        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), yawpCourt);
        assertThat(yawpCourt.region()).isEqualTo(Region.IN_PLAY);

        // Case A: Alice calls political action unblocked -> Bob triggers Yawp Court -> both survive ->
        // bobSabbat takes 2 environmental damage and referendum opens as normal.
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), krc1, 0, aliceCaller);
        t.passAllActionImpulse();

        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id())
                .isEqualTo(StandardGameActions.YAWP_COURT_INTERCEPT);

        int bobBloodBefore = bobSabbat.optionalInteger(Attributes.BLOOD, 0);
        t.provideArg(t.bob(), Attributes.TARGET_MINION, bobSabbat);

        assertThat(yawpCourt.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobSabbat.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(aliceCaller.id());
        assertThat(combat.defendingMinionId()).isEqualTo(bobSabbat.id());

        // Dodge both ways so both survive with no combat damage
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.DODGE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.finishCombat();

        // Bob's Sabbat vampire took 2 environmental damage, and referendum is now open
        assertThat(bobSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore - 2);
        assertThat(t.game().view().currentReferendum()).isPresent();

        // Resolve referendum so Case B starts cleanly
        t.resolveReferendumFor(t.alice(), aliceCaller);
        if (t.game().view().currentWindow() == net.vekn.vtes.enums.GameWindow.POST_ACTION) {
            t.passActionImpulse(t.alice());
        }

        // Case B: Acting vampire goes to torpor during Yawp Court combat -> no 2 damage, no referendum
        aliceCaller.set(Attributes.LOCKED, false);
        aliceCaller.set(Attributes.BLOOD, 1);
        bobSabbat.set(Attributes.LOCKED, false);
        bobSabbat.set(Attributes.BLOOD, 7);
        yawpCourt.set(Attributes.LOCKED, false);

        t.playCardAction(t.alice(), krc2, 0, aliceCaller);
        t.passAllActionImpulse();
        int bobBloodBeforeB = bobSabbat.optionalInteger(Attributes.BLOOD, 0);
        t.provideArg(t.bob(), Attributes.TARGET_MINION, bobSabbat);

        // Drain aliceCaller to 0 blood once combat begins so Bob's 1 hand strike sends her to torpor
        aliceCaller.set(Attributes.BLOOD, 0);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(aliceCaller.region()).isEqualTo(Region.TORPOR);
        assertThat(bobSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBeforeB - 1);
        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();
    }
}
