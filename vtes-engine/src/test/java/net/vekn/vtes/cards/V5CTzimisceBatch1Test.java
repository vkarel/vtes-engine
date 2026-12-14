package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for V5C Tzimisce batch 1 cards:
 * Papillon (101350), Anarch Revolt (100055), Homunculus (100932),
 * Invigorate (102251), and Living Manse (101114).
 */
class V5CTzimisceBatch1Test {

    // Adrino Manauara (G6 Tzimisce Anarch, Cap 8, pot ANI DOM PRO, Baron)
    private static final String ADRINO = "201664";
    // Prentis Derby (G6 Tzimisce Anarch, Cap 4, ani dom pro, untitled)
    private static final String PRENTIS = "201682";
    // Clara Hjortshoj (G6 Tzimisce Anarch, Cap 5, ani aus dom PRO, untitled)
    private static final String CLARA = "201669";
    // Non-Anarch Camarilla vampire (Anson, Cap 8, Prince)
    private static final String ANSON = "200105";
    // Screamer ally (can normally block vampires; used to test Invigorate [dom] block restriction)
    private static final String ALLY_ID = "102292";

    private static boolean isUsable(CardTestHarness t, String actionId, net.vekn.vtes.views.View subject,
            net.vekn.vtes.views.View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allBatchCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("101350", "100055", "100932", "102251", "101114")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void papillonRequiresCityTitleAndGrantsTwoBloodToTitledVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView untitled = t.spawnVampire(t.alice(), PRENTIS, 1);
        CardView papillon = t.spawnHandCard(t.alice(), "101350");

        t.enterMasterPhase(t.alice(), 1);
        assertThat(isUsable(t, "101350", t.alice(), papillon)).isFalse();

        // Spawn a city-titled vampire (Baron) so Papillon becomes playable
        CardView baron = t.spawnVampire(t.alice(), ADRINO, 5);
        baron.set(Attributes.TITLE, Title.BARON.name());
        t.game().reconcile();
        assertThat(isUsable(t, "101350", t.alice(), papillon)).isTrue();

        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), papillon);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 3);
        assertThat(papillon.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.cards().byId("101350").isUnique()).isTrue();

        // Next unlock phase: Papillon gives +2 blood to ready titled vampire (not untitled)
        t.enterUnlockPhase(t.alice());
        String hgActionId = t.cards().byId("101350").providedGameActions(t.game()).findFirst().orElseThrow().id();
        assertThat(isUsable(t, hgActionId, t.alice(), papillon)).isTrue();

        t.playAction(t.alice(), hgActionId, t.alice(), papillon, Arg.of(Attributes.TARGET_MINION, baron));
        assertThat(baron.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(untitled.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(isUsable(t, hgActionId, t.alice(), papillon)).isFalse();
    }

    @Test
    void anarchRevoltBurnsPoolWithoutReadyAnarchAndCanBeBurnedByReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), ADRINO, 8);
        CardView nonAnarch = t.spawnVampire(t.bob(), ANSON, 8);
        nonAnarch.set(Attributes.TITLE, Title.PRINCE.name());
        CardView revolt1 = t.spawnHandCard(t.alice(), "100055");
        CardView revolt2 = t.spawnHandCard(t.alice(), "100055");
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), revolt1);
        t.playMaster(t.alice(), revolt2);
        assertThat(revolt1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(revolt2.region()).isEqualTo(Region.IN_PLAY);

        // Alice controls a ready Anarch -> Anarch Revolt not mandatory; Alice can end unlock directly
        int alicePoolBefore = t.alice().pool();
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
        t.chooseAction(t.alice(), StandardGameActions.END_PHASE, t.alice());
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);

        // Bob controls NO ready Anarch -> 2 mandatory Anarch Revolt unlock actions block END_PHASE;
        // Bob can interleave optional unlock actions (e.g., gaining blood/pool) in any chosen order before paying!
        int bobPoolBefore = t.bob().pool();
        t.enterUnlockPhase(t.bob());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        assertThat(isUsable(t, "100055:unlock_burn", t.bob(), revolt1)).isTrue();
        assertThat(isUsable(t, "100055:unlock_burn", t.bob(), revolt2)).isTrue();

        // Bob chooses to resolve revolt2 first, then revolt1
        t.playAction(t.bob(), "100055:unlock_burn", t.bob(), revolt2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();

        t.playAction(t.bob(), "100055:unlock_burn", t.bob(), revolt1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
        t.chooseAction(t.bob(), StandardGameActions.END_PHASE, t.bob());

        // Bob's vampire calls the +1 stealth referendum on revolt1 to burn it
        t.enterMinionPhase(t.bob());
        assertThat(isUsable(t, "100055:burn", nonAnarch, revolt1)).isTrue();
        t.playAction(t.bob(), "100055:burn", nonAnarch, revolt1);
        assertThat(t.currentAction().stealth()).isGreaterThanOrEqualTo(1);
        t.resolveCurrentActionUnblocked();

        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        t.resolveReferendumFor(t.bob(), nonAnarch);

        assertThat(revolt1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(revolt2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(anarch.region()).isEqualTo(Region.READY);
    }

    @Test
    void homunculusEmploysWithLifeByLevelAndUnlocksDuringAnyUnlockPhase() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView inferiorVamp = t.spawnVampire(t.alice(), PRENTIS, 4);
        CardView superiorVamp = t.spawnVampire(t.alice(), CLARA, 5);
        CardView hInf = t.spawnHandCard(t.alice(), "100932");
        CardView hSup = t.spawnHandCard(t.alice(), "100932");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100932", inferiorVamp, hInf);
        t.resolveCurrentActionUnblocked();
        assertThat(hInf.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hInf.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        t.playAction(t.alice(), "100932_2", superiorVamp, hSup);
        t.resolveCurrentActionUnblocked();
        assertThat(hSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hSup.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // During Bob's unlock phase, Alice's locked superiorVamp can burn 1 blood via Homunculus to unlock
        superiorVamp.set(Attributes.LOCKED, true);
        t.enterUnlockPhase(t.bob());
        assertThat(isUsable(t, "100932:unlock", superiorVamp, hSup)).isTrue();
        int bloodBefore = superiorVamp.optionalInteger(Attributes.BLOOD, 0);
        t.playAction(t.alice(), "100932:unlock", superiorVamp, hSup);
        assertThat(superiorVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(superiorVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 1);
        assertThat(isUsable(t, "100932:unlock", superiorVamp, hSup)).isFalse();
    }

    @Test
    void invigorateProvidesStrengthUnblockableByAlliesAndAggravatedHandStrikes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), ADRINO, 8);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_ID, 2);

        CardView invDom = t.spawnHandCard(t.alice(), "102251");
        CardView invAni = t.spawnHandCard(t.alice(), "102251");
        CardView invPro = t.spawnHandCard(t.alice(), "102251");

        // Test [dom]: allies cannot block this action
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), anarch);
        t.playAction(t.alice(), "102251_2", anarch, invDom);
        t.passActionImpulse(t.alice());
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobAlly)).isFalse();
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobVamp)).isTrue();

        // Bob's vampire blocks; both pass impulse -> enters combat
        t.declareBlock(t.bob(), bobVamp);
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // [ani]: +1 strength this action
        anarch.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.BLOOD, 8);
        t.game().reconcile();

        t.declareBleed(t.alice(), anarch);
        t.playAction(t.alice(), "102251", anarch, invAni);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(combat.effectiveStrength(anarch.id())).isEqualTo(2);
        t.resolveHandStrikeCombat();
        // Adrino Manauara has a mandatory press to continue, so Invigorate's +1 strength (2 damage/round)
        // deals 2 damage in round 1 + 2 damage in round 2 = 4 total damage (8 -> 4 blood).
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // [pro]: aggravated hand strikes
        anarch.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.BLOOD, 4);
        t.game().reconcile();

        t.declareBleed(t.alice(), anarch);
        t.playAction(t.alice(), "102251_3", anarch, invPro);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passAllActionImpulse();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Aggravated damage sends defending vampire to torpor
        assertThat(bobVamp.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void livingManseGrantsBleedCountsAsLocationLimitOneAndBurnsToEndCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), ADRINO, 8);
        CardView blocker = t.spawnVampire(t.bob(), ANSON, 8);
        CardView manse1 = t.spawnHandCard(t.alice(), "101114");
        CardView manse2 = t.spawnHandCard(t.alice(), "101114");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101114", vamp, manse1);
        t.resolveCurrentActionUnblocked();

        assertThat(manse1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(Integer.parseInt(vamp.value(Attributes.BLEED_AMOUNT, "1").value())).isEqualTo(2);
        // Counts as location, NOT equipment while in play
        assertThat(CardRequirements.isLocationPermanent().test(t.game(), manse1)).isTrue();
        assertThat(t.cards().byId("101114").isLocation()).isTrue();

        // Limit 1 Living Manse per vampire
        vamp.set(Attributes.LOCKED, false);
        t.game().reconcile();
        assertThat(isUsable(t, "101114", vamp, manse2)).isFalse();

        // Bleed gets blocked -> burn Living Manse before range to end combat
        t.bleedAndBlock(t.alice(), vamp, t.bob(), blocker);

        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(isUsable(t, "101114:end_combat", vamp, manse1)).isTrue();

        t.playAction(t.alice(), "101114:end_combat", vamp, manse1);
        assertThat(manse1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentCombat().step()).isEqualTo(CombatStep.END_OF_COMBAT);
        t.finishCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();
        // Bleed bonus gone after Living Manse burned
        assertThat(Integer.parseInt(vamp.value(Attributes.BLEED_AMOUNT, "1").value())).isEqualTo(1);
    }
}
