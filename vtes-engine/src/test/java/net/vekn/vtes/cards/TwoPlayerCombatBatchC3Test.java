package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * End-to-end integration tests for Combat Batch C3 cards in {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerCombatBatchC3Test {

    private static CardTestHarness createStandardFixture() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (int i = 0; i < 6; i++) {
            t.spawnLibraryCard(t.alice(), "100567");
            t.spawnLibraryCard(t.bob(), "100567");
        }
        return t.enterMinionPhase(t.alice());
    }

    private static MinionView addVampire(
            CardTestHarness t,
            PlayerView controller,
            int capacity,
            int blood,
            String clan,
            String path,
            Map<String, DisciplineLevel> disciplines) {
        Entity.Builder builder = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.CAPACITY, capacity)
                .attribute(Attributes.BLOOD, blood);
        if (clan != null) {
            builder.attribute(Attributes.CLAN, clan);
        }
        if (path != null) {
            builder.attribute(Card.PATH, path);
        }
        for (Map.Entry<String, DisciplineLevel> entry : disciplines.entrySet()) {
            builder.attribute(entry.getKey(), entry.getValue());
        }
        Entity entity = builder.build();
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), MinionView.class);
    }

    private static CombatView startRushCombat(CardTestHarness t, MinionView actor, MinionView defender) {
        CardView bumsRush = t.spawnHandCard(t.alice(), "100266");
        t.playAction(t.alice(), "100266", actor, bumsRush, Arg.of(Attributes.TARGET_MINION, defender))
                .resolveCurrentActionUnblocked();
        return t.currentCombat();
    }

    @Test
    void rageOfApedemakGrantsHandSizeAndHandStrikeDamageAndRestoresAtCombatEnd() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, null, "Caine", Map.of(
                Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of());

        CardView rage1 = t.spawnHandCard(t.alice(), "102336");
        CardView rage2 = t.spawnHandCard(t.alice(), "102336");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        assertThat(t.alice().handSize()).isEqualTo(7);

        // Play [POT] Rage of Apedemak -> hand size +1 (8), hand strikes +2 damage (1 + 2 = 3N)
        t.playAction(t.alice(), "102336_2", aliceActor, rage1);
        assertThat(t.alice().handSize()).isEqualTo(8);
        assertThat(combat.handStrikeDamageBonus(aliceActor.id())).isEqualTo(2);

        // Only one Rage of Apedemak per combat
        t.passCombatImpulseTo(t.alice());
        assertThatThrownBy(() -> t.playAction(t.alice(), "102336_2", aliceActor, rage2))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep(); // -> GAIN_ADDITIONAL_STRIKE
        assertThat(bobDefender.blood()).isEqualTo(2); // 5 - (1 + 2)

        t.finishCombat(); // -> combat ends -> hand size restored to 7
        assertThat(t.alice().handSize()).isEqualTo(7);
    }

    @Test
    void tranquilityShieldCancelsAndBlocksFrenzyAndPreventsDamageEachRound() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, "Salubri", "Caine", Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR,
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of());

        CardView rage = t.spawnHandCard(t.alice(), "102336");
        CardView shield = t.spawnHandCard(t.alice(), "102362");
        CardView rageAfter = t.spawnHandCard(t.alice(), "102336");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.playAction(t.alice(), "102336", aliceActor, rage);
        assertThat(combat.handStrikeDamageBonus(aliceActor.id())).isEqualTo(1);
        assertThat(t.alice().handSize()).isEqualTo(8);

        // Play [FOR] Tranquility Shield (costs 1 blood -> 4 left) -> cancels Rage of Apedemak & blocks further frenzy
        t.passCombatImpulseTo(t.alice())
                .playAction(t.alice(), "102362_2", aliceActor, shield);
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(combat.isFrenzyBlocked(aliceActor.id())).isTrue();
        assertThat(combat.handStrikeDamageBonus(aliceActor.id())).isEqualTo(0);
        assertThat(t.alice().handSize()).isEqualTo(7);

        t.passCombatImpulseTo(t.alice());
        assertThatThrownBy(() -> t.playAction(t.alice(), "102336", aliceActor, rageAfter))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        CombatEffectView shieldEffect = t.findCombatEffect("102362_2");
        int packetId = t.damagePacketFor(aliceActor).packetId();
        t.preventDamage(t.alice(), packetId, shieldEffect.id(), "prevent", 1);
        assertThat(aliceActor.blood()).isEqualTo(4);
    }

    @Test
    void morbidityMovesBloodReturnsAfterCombatAndIncreasesOpposingCombatCardCostAtSuperior() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, null, "Death and the Soul", Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR));

        CardView morbidity = t.spawnHandCard(t.alice(), "102332");
        CardView skinOfSteel = t.spawnHandCard(t.bob(), "101792"); // normally 1 blood -> 2 blood under [THA] Morbidity

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.playAction(t.alice(), "102332_2", aliceActor, morbidity);

        // Moved 2 blood from Bob (5 -> 3) onto Morbidity in play
        assertThat(bobDefender.blood()).isEqualTo(3);
        assertThat(morbidity.region()).isEqualTo(Region.IN_PLAY);
        assertThat(morbidity.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Bob plays Skin of Steel (1 base + 1 Morbidity surcharge = 2 blood: 3 -> 1)
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob())
                .playAction(t.bob(), "101792", bobDefender, skinOfSteel);
        assertThat(bobDefender.blood()).isEqualTo(1);

        t.passCombatStep(); // -> GAIN_ADDITIONAL_STRIKE (Bob takes 1N -> 0 blood)
        assertThat(bobDefender.blood()).isEqualTo(0);

        t.finishCombat(); // -> combat ends: Morbidity returns 2 blood to Bob (0 -> 2) and burns
        assertThat(bobDefender.blood()).isEqualTo(2);
        assertThat(morbidity.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void wallOfFilthAttachesAndBurnsToPreventDamage() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, null, "Caine", Map.of(
                Disciplines.PROTEAN, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of(
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));

        CardView wall = t.spawnHandCard(t.alice(), "102347");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.playAction(t.alice(), "102347_2", aliceActor, wall);
        assertThat(wall.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceActor.attachedViews()).extracting(View::id).contains(wall.id());

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        // Burn Wall of Filth to attach prevention effect, then prevent 1 damage
        t.playAction(t.alice(), "102347:burn", aliceActor, wall);
        assertThat(wall.region()).isEqualTo(Region.ASH_HEAP);
        CombatEffectView wallPrevent = t.findCombatEffect("102347:prevent_sup");
        int packetId = t.damagePacketFor(aliceActor).packetId();
        t.preventDamage(t.alice(), packetId, wallPrevent.id(), "prevent", 1);
        assertThat(aliceActor.blood()).isEqualTo(5);
    }

    @Test
    void pulledFangsAttachesAtEndOfRoundInflictsOneDamageBlocksHuntAndBurnsAfterTwoActions() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, null, null, Map.of(
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of());
        MinionView bobHelper = addVampire(t, t.bob(), 5, 4, null, null, Map.of());

        CardView pulledFangs = t.spawnHandCard(t.alice(), "101515");
        CardView tornSignpost = t.spawnHandCard(t.alice(), "101993");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES)
                .playAction(t.alice(), "101993", aliceActor, tornSignpost) // +1 strength -> 2N vs Bob's 1N
                .passCombatStep() // -> CHOOSE_STRIKES
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);

        // Play Pulled Fangs at END_OF_ROUND: attaches to Bob and inflicts 1 damage (3 -> 2)
        t.playAction(t.alice(), "101515", aliceActor, pulledFangs);
        assertThat(pulledFangs.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobDefender.attachedViews()).extracting(View::id).contains(pulledFangs.id());
        assertThat(bobDefender.blood()).isEqualTo(2);

        t.finishCombat();

        // Attached vampire cannot hunt
        t.enterMinionPhase(t.bob());
        assertThatThrownBy(() -> t.chooseAction(t.bob(), StandardGameActions.HUNT, bobDefender))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Two +1 stealth actions burn Pulled Fangs (first by bobDefender, second by bobHelper)
        for (MinionView actor : new MinionView[] { bobDefender, bobHelper }) {
            t.playAction(t.bob(), "101515:burn", actor, pulledFangs)
                    .resolveCurrentActionUnblocked();
        }
        assertThat(pulledFangs.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void martyrsResiliencePreventsDamageFromNonCombatantAndScalesWithBurnedBloodAtSuperior() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, null, null, Map.of());
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of());
        MinionView bobSupporter = addVampire(t, t.bob(), 7, 5, null, null, Map.of(
                Disciplines.AUSPEX, DisciplineLevel.SUPERIOR,
                Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR));

        CardView martyrs = t.spawnHandCard(t.bob(), "101175");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob())
                // Unlocked non-combatant bobSupporter plays [AUS][FOR] Martyr's Resilience, burns 0 blood -> prevents 1 damage
                .playAction(t.bob(), "101175_2", bobSupporter, martyrs, Arg.of(Attributes.BLOOD_TO_BURN, "0"));

        assertThat(bobDefender.blood()).isEqualTo(5); // 1N completely prevented
    }

    @Test
    void contrabandEquipsNonUniqueEquipmentAndAllowsHalfBloodPaymentAtSuperior() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, "Ravnos", null, Map.of(
                Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of());

        CardView contraband = t.spawnHandCard(t.alice(), "102352");
        CardView magnum = t.spawnHandCard(t.alice(), "100001"); // .44 Magnum: poolCost 2, non-unique

        startRushCombat(t, aliceActor, bobDefender);

        // [OBF] Contraband equips .44 Magnum (poolCost 2) and pays 1 with blood (half rounded down) + 1 pool
        t.playAction(t.alice(), "102352_2", aliceActor, contraband,
                Arg.of(Attributes.EQUIPMENT_CARD, magnum),
                Arg.of(Attributes.BLOOD_TO_BURN, "1"));

        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceActor.attachedViews()).extracting(View::id).contains(magnum.id());
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(t.alice().pool()).isEqualTo(19);
    }
}
