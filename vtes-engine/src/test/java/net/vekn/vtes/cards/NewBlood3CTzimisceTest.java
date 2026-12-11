package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.GameWindow;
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
 * Integration tests for New Blood III (Companion) — Tzimisce (NB3C:PT) finish cards:
 * Rapid Change (101542), Crypt's Sons (100476), The Vozhd of Gravesend (102363),
 * and The Vozhd of Szczecin (102365).
 */
class NewBlood3CTzimisceTest {

    // Clara Hjortshøj (Tzimisce, ANARCH, Cap 5, ani aus dom PRO)
    private static final String CLARA = "201669";
    // Antonio Delgado (Lasombra, Cap 9, tha DOM OBT POT)
    private static final String ANTONIO = "200117";
    // Anson (Camarilla Toreador, Cap 8)
    private static final String ANSON = "200105";
    // Blood Fury (1 blood, [tha] strike card)
    private static final String BLOOD_FURY = "100201";
    // Aggressive Corpse (Ally)
    private static final String AGGRESSIVE_CORPSE = "102286";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allNb3cTzimisceCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("101542", "100476", "102363", "102365", "100720")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void rapidChangeGrantsStealthAtInfAndStrikeCombatEndsAtSup() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView clara = t.spawnVampire(t.alice(), CLARA, 5);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView rc1 = t.spawnHandCard(t.alice(), "101542");
        CardView rc2 = t.spawnHandCard(t.alice(), "101542");

        // 1. [pro] +1 stealth action modifier (costs 1 blood, usable when stealth is needed)
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.BLEED, clara);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.stealth()).isZero();
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), anson);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101542", clara, rc1);
        assertThat(clara.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(bleed.stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // 2. [PRO] Strike: combat ends (costs 1 blood)
        CombatView combat = CombatView.createStandalone(t.game(), clara.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(isUsable(t, "101542_2", clara, rc2)).isTrue();
        t.playAction(t.alice(), "101542_2", clara, rc2);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(clara.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
    }

    @Test
    void cryptsSonsCancelsBlockByBurningLifeAndInflicts1RDuringNormalStrikes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView clara = t.spawnVampire(t.alice(), CLARA, 5);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView cryptsSons = t.spawnHandCard(t.alice(), "100476");

        // Employ Crypt's Sons (1 pool, 3 life)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100476", clara, cryptsSons);
        t.resolveCurrentActionUnblocked();
        assertThat(cryptsSons.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cryptsSons.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // 1. Block cancel: Clara bleeds, Anson blocks, Clara declares blocked -> ACTION_BLOCKED -> burn 1 life
        clara.set(Attributes.LOCKED, false);
        t.chooseAction(t.alice(), StandardGameActions.BLEED, clara);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        t.passActionImpulse(t.alice()); // AS_THE_ACTION_IS_ANNOUNCED -> SELECT_BLOCKERS (impulse -> Bob)
        bleed.declareBlock(t.bob().id(), anson.id());
        t.passActionImpulse(t.bob()); // impulse -> Alice
        bleed.declareBlocked(t.alice().id());
        assertThat(bleed.state()).isEqualTo(ActionState.ACTION_BLOCKED);

        assertThat(isUsable(t, "100476:cancel_block", clara, cryptsSons)).isTrue();
        t.playAction(t.alice(), "100476:cancel_block", clara, cryptsSons);
        assertThat(cryptsSons.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(anson.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleed.blockingMinionId()).isEmpty();
        t.resolveCurrentActionUnblocked();

        // 2. Combat 1R damage during normal strike resolution (even against a Dodge!)
        CombatView combat = CombatView.createStandalone(t.game(), clara.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        // Dodge cancels Clara's hand strike, but Crypt's Sons still inflicts 1R retainer damage!
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.damagePacketFor(anson).sourceKind()).isEqualTo(DamageSourceKind.RETAINER);
        assertThat(t.damagePacketFor(anson).initialAmount()).isEqualTo(1);
    }

    @Test
    void vozhdOfGravesendSacrificesAllyPrevents1DamageAndCancelsStrikeCard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView clara = t.spawnVampire(t.alice(), CLARA, 5);
        CardView antonio = t.spawnVampire(t.bob(), ANTONIO, 9);
        CardView fodder = t.spawnAlly(t.alice(), AGGRESSIVE_CORPSE, 3);
        CardView vozhd = t.spawnHandCard(t.alice(), "102363");
        CardView bloodFury = t.spawnHandCard(t.bob(), BLOOD_FURY);

        // 1. Recruit Vozhd of Gravesend -> opens WAR_GHOUL_SACRIFICE -> burn fodder
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102363", clara, vozhd);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.WAR_GHOUL_SACRIFICE);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, fodder);
        assertThat(fodder.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(vozhd.region()).isEqualTo(Region.UNCONTROLLED);

        // Move Vozhd to ready for combat tests
        vozhd.moveTo(Region.READY);
        vozhd.set(Attributes.LIFE, 5);

        // 2. Burn 1 life in CANCEL_WINDOW to cancel opposing strike card (cost not paid!)
        CombatView combat = CombatView.createStandalone(t.game(), vozhd.id(), antonio.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseAction(t.bob(), BLOOD_FURY, antonio, bloodFury);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(isUsable(t, "102363:cancel_strike", vozhd, vozhd)).isTrue();
        t.chooseAction(t.alice(), "102363:cancel_strike", vozhd, vozhd);
        t.passCancelWindow();

        assertThat(vozhd.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(antonio.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(9); // cost NOT paid
        assertThat(bloodFury.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.declaredStrike(antonio.id())).isEmpty();

        // 3. Prevent 1 damage during DAMAGE_RESOLUTION
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(isUsable(t, "102363:prevent", vozhd, vozhd)).isTrue();
        t.playAction(t.alice(), "102363:prevent", vozhd, vozhd);
        var preventEffect = combat.attachedEffects().stream()
                .filter(e -> "102363:prevent_eff".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t.passCombatImpulse(t.bob());
        combat.preventDamage(t.alice().id(), preventEffect.id(), "prevent",
                t.damagePacketFor(vozhd).packetId(), 1);
        t.advanceCombatTo(CombatStep.PRESS);
        // Prevented the 1 damage from Antonio's hand strike -> life stays 4
        assertThat(vozhd.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
    }

    @Test
    void vozhdOfSzczecinSacrificesAllyDiscardsProToPrevent2AndUnlocksOnOpponentsTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView clara = t.spawnVampire(t.alice(), CLARA, 5);
        CardView antonio = t.spawnVampire(t.bob(), ANTONIO, 9);
        antonio.set(Attributes.STRENGTH, 2);
        CardView fodder = t.spawnAlly(t.alice(), AGGRESSIVE_CORPSE, 3);
        CardView vozhd = t.spawnHandCard(t.alice(), "102365");
        CardView proCard = t.spawnHandCard(t.alice(), "101542"); // Rapid Change ([pro])

        // 1. Recruit Vozhd of Szczecin -> burn fodder
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102365", clara, vozhd);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, fodder);
        assertThat(fodder.region()).isEqualTo(Region.ASH_HEAP);

        vozhd.moveTo(Region.READY);
        vozhd.set(Attributes.LIFE, 5);

        // 2. Discard [pro] card once each combat to prevent 2 damage
        CombatView combat = CombatView.createStandalone(t.game(), vozhd.id(), antonio.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        assertThat(isUsable(t, "102365:prevent", vozhd, vozhd)).isTrue();
        t.playAction(t.alice(), "102365:prevent", vozhd, vozhd, Arg.of(Attributes.TARGET_CARD, proCard));
        assertThat(proCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(isUsable(t, "102365:prevent", vozhd, vozhd)).isFalse(); // once each combat
        var preventEffect = combat.attachedEffects().stream()
                .filter(e -> "102365:prevent_eff".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t.passCombatImpulse(t.bob());
        combat.preventDamage(t.alice().id(), preventEffect.id(), "prevent",
                t.damagePacketFor(vozhd).packetId(), 2);
        t.finishCombat();
        assertThat(vozhd.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);

        // 3. During Bob's minion phase, Tzimisce (Clara) burns 1 blood to unlock Vozhd
        vozhd.set(Attributes.LOCKED, true);
        clara.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());
        assertThat(isUsable(t, "102365:unlock", clara, vozhd)).isFalse(); // not Alice's own minion phase
        t.enterMinionPhase(t.bob());
        assertThat(isUsable(t, "102365:unlock", clara, vozhd)).isTrue();
        t.playAction(t.alice(), "102365:unlock", clara, vozhd);
        assertThat(clara.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(vozhd.optionalBoolean(Attributes.LOCKED, true)).isFalse();
    }
}
