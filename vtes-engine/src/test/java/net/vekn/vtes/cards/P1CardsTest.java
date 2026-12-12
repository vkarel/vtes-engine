package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;

/**
 * Comprehensive unit and integration tests for all 18 Priority 1 (P1) cards
 * and the Bum's Rush carryover verification.
 */
class P1CardsTest {

    private static CardTestHarness createTable() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.carol().set(Attributes.MASTER_ACTIONS, 1);
        t.game().view().setPriorityPlayer(t.alice().id());
        return t;
    }

    private static CardView addVampire(
            CardTestHarness t,
            PlayerView owner,
            int blood,
            int capacity,
            Map<String, DisciplineLevel> disciplines,
            String clan,
            Region region) {
        CardView vamp = region == Region.TORPOR
                ? t.spawnTorporVampire(owner, "200001", blood)
                : t.spawnVampire(owner, "200001", blood);
        vamp.set(Attributes.CAPACITY, capacity);
        vamp.set(Attributes.STRENGTH, 1);
        vamp.set(Attributes.BLEED_AMOUNT, 1);
        vamp.set(Attributes.LOCKED, false);
        for (Map.Entry<String, DisciplineLevel> e : disciplines.entrySet()) {
            vamp.set(e.getKey(), e.getValue());
        }
        if (clan != null && !clan.isBlank()) {
            vamp.set(Attributes.CLAN, clan);
        }
        t.game().reconcile();
        return vamp;
    }

    @Test
    void shouldImplementLostInCrowdsInferiorAndSuperior() {
        CardTestHarness t = createTable();
        CardView actor = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Nosferatu", Region.READY);
        CardView blocker = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView card = t.spawnHandCard(t.alice(), "101125");

        ActionView action = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());

        assertThat(action.stealth()).isEqualTo(0);
        t.playCardAction(t.alice(), card, 1, actor); // [OBF] +2 stealth
        assertThat(action.stealth()).isEqualTo(2);

        t.resolveCurrentActionUnblocked();

        CardView card2 = t.spawnHandCard(t.alice(), "101125");
        CardView actor2 = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR), "Nosferatu", Region.READY);
        CardView blocker2 = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        ActionView action2 = t.declareBleed(t.alice(), actor2);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker2).passActionImpulse(t.bob());

        t.playCardAction(t.alice(), card2, 0, actor2); // [obf] +1 stealth
        assertThat(action2.stealth()).isEqualTo(1);
    }

    @Test
    void shouldImplementCloakTheGatheringWithNonActingSuperiorVampire() {
        CardTestHarness t = createTable();
        CardView actor = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Malkavian", Region.READY);
        CardView helper = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Malkavian", Region.READY);
        CardView blocker = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView cloak = t.spawnHandCard(t.alice(), "100362");

        ActionView action = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());

        var supDef = t.game().gameActionDefinitions().byId(cloak.card().gameActionIds().get(1));
        assertThat(supDef.isUsable(t.game(), actor)).isFalse();
        assertThat(supDef.isUsable(t.game(), helper)).isTrue();

        t.playCardAction(t.alice(), cloak, 1, helper);
        assertThat(action.stealth()).isEqualTo(1);
    }

    @Test
    void shouldImplementChangeOfTargetAndPreventRepeatActionThisTurn() {
        CardTestHarness t = createTable();
        CardView actor = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
        CardView blocker = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView cot = t.spawnHandCard(t.alice(), "100323");

        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());

        t.playCardAction(t.alice(), cot, 0, actor);

        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.bob().pool()).isEqualTo(20);

        var bleedDef = t.game().gameActionDefinitions().byId(StandardGameActions.BLEED);
        assertThat(bleedDef.isUsable(t.game(), actor)).isFalse();

        t.pushAndHandle(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
        assertThat(bleedDef.isUsable(t.game(), actor)).isTrue();
    }

    @Test
    void shouldGrantAmbushManeuverAndBumsRushPressOnlyWhenUnblocked() {
        // 1. Unblocked Ambush grants 1 maneuver
        CardTestHarness t1 = createTable();
        CardView a1 = addVampire(t1, t1.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
        CardView d1 = addVampire(t1, t1.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView ambush = t1.spawnHandCard(t1.alice(), "100046");

        t1.playCardAction(t1.alice(), ambush, 0, a1, Arg.of(Attributes.TARGET_MINION, d1))
                .resolveCurrentActionUnblocked()
                .advanceCombatTo(CombatStep.DETERMINE_RANGE);

        CombatView combat1 = t1.currentCombat();
        assertThat(combat1.availableManeuverGrants(a1.id())).isNotEmpty();
        UUID maneuverSrc = combat1.availableManeuverGrants(a1.id()).getFirst().sourceId();
        t1.maneuver(t1.alice(), maneuverSrc, "maneuver", CombatRange.LONG);
        assertThat(combat1.range()).isEqualTo(CombatRange.LONG);

        // 2. Blocked Ambush does NOT grant maneuver
        CardTestHarness t2 = createTable();
        CardView a2 = addVampire(t2, t2.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
        CardView d2 = addVampire(t2, t2.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView blocker2 = addVampire(t2, t2.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView ambush2 = t2.spawnHandCard(t2.alice(), "100046");

        t2.playCardAction(t2.alice(), ambush2, 0, a2, Arg.of(Attributes.TARGET_MINION, d2))
                .passActionImpulse(t2.alice())
                .declareBlock(t2.bob(), blocker2)
                .passActionImpulse(t2.bob())
                .declareBlocked(t2.alice())
                .passActionImpulse(t2.bob());
        assertThat(t2.currentCombat().availableManeuverGrants(a2.id())).isEmpty();

        // 3. Unblocked Bum's Rush grants maneuver, blocked Bum's Rush does NOT
        CardTestHarness t3 = createTable();
        CardView a3 = addVampire(t3, t3.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
        CardView d3 = addVampire(t3, t3.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView rush = t3.spawnHandCard(t3.alice(), "100266");

        t3.playCardAction(t3.alice(), rush, 0, a3, Arg.of(Attributes.TARGET_MINION, d3))
                .resolveCurrentActionUnblocked();
        assertThat(t3.currentCombat().attachedEffects())
                .anyMatch(e -> "100266:maneuver".equals(e.definitionId()));

        CardTestHarness t4 = createTable();
        CardView a4 = addVampire(t4, t4.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
        CardView d4 = addVampire(t4, t4.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView blocker4 = addVampire(t4, t4.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView rush4 = t4.spawnHandCard(t4.alice(), "100266");

        t4.playCardAction(t4.alice(), rush4, 0, a4, Arg.of(Attributes.TARGET_MINION, d4))
                .passActionImpulse(t4.alice())
                .declareBlock(t4.bob(), blocker4)
                .passActionImpulse(t4.bob())
                .declareBlocked(t4.alice())
                .passActionImpulse(t4.bob());
        assertThat(t4.currentCombat().attachedEffects())
                .noneMatch(e -> "100266:maneuver".equals(e.definitionId()));
    }

    @Test
    void shouldImplementArmyOfRatsTriggerAndBurnAction() {
        CardTestHarness t = createTable();
        CardView actor = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR), "Nosferatu", Region.READY);
        CardView rats = t.spawnHandCard(t.alice(), "100093");

        t.playCardAction(t.alice(), rats, 0, actor);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(rats.isInPlay()).isTrue();

        // Mandatory unlock-phase action on controller's unlock phase burns 1 pool from prey (Bob)
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "100093:unlock_burn", t.alice(), rats);
        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // Burn in-play Army of Rats via (D) action by Bob's minion
        CardView bobMinion = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
        t.enterMinionPhase(t.bob())
                .playAction(t.bob(), "burn_in_play:100093", bobMinion, rats, Arg.of(Attributes.TARGET_CARD, rats))
                .resolveCurrentActionUnblocked();
        assertThat(rats.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldImplementDominateKineBleedAndStealLocation() {
        CardTestHarness t = createTable();
        CardView actor = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR), "Ventrue", Region.READY);
        CardView dk1 = t.spawnHandCard(t.alice(), "100573");

        t.playCardAction(t.alice(), dk1, 0, actor);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        assertThat(actor.blood()).isEqualTo(3);
        assertThat(t.bob().pool()).isEqualTo(18);

        actor.set(Attributes.LOCKED, false);
        CardView barrens = t.attachInPlayCard(t.bob(), t.bob(), "100135");
        CardView dk2 = t.spawnHandCard(t.alice(), "100573");

        t.playCardAction(t.alice(), dk2, 1, actor, Arg.of(Attributes.TARGET_CARD, barrens))
                .resolveCurrentActionUnblocked();

        assertThat(actor.blood()).isEqualTo(1);
        assertThat(barrens.controllerId()).isEqualTo(t.alice().id());
        assertThat(barrens.isInPlay()).isTrue();
    }

    @Test
    void shouldImplementRollingWithThePunchesSoakTheftAndWeightedStickAndCarrionCrows() {
        CardTestHarness t = createTable();
        CardView aliceVamp = addVampire(t, t.alice(), 5, 6,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR,
                        Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR),
                "Ventrue", Region.READY);
        CardView bobVamp = addVampire(t, t.bob(), 5, 6,
                Map.of(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR), "Nosferatu", Region.READY);
        bobVamp.set(Attributes.STRENGTH, 3);

        CardView carrion = t.spawnHandCard(t.bob(), "100301");
        CardView rolling = t.spawnHandCard(t.alice(), "101649");
        CardView soak = t.spawnHandCard(t.alice(), "101817");
        CardView theft = t.spawnHandCard(t.alice(), "101966");
        CardView stick = t.spawnHandCard(t.bob(), "102169");

        assertThat(stick.card().isImplemented()).isTrue();
        assertThat(rolling.card().isImplemented()).isTrue();
        assertThat(soak.card().isImplemented()).isTrue();
        assertThat(theft.card().isImplemented()).isTrue();
        assertThat(carrion.card().isImplemented()).isTrue();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        t.passCombatImpulse(t.alice()).playCardAction(t.bob(), carrion, 1, bobVamp);

        CardView carrion2 = t.spawnHandCard(t.bob(), "100301");
        var carrionDef = t.game().gameActionDefinitions().byId(carrion2.card().gameActionIds().get(1));
        assertThat(carrionDef.isUsable(t.game(), bobVamp)).isFalse();

        t.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        if (t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
            t.playCardAction(t.alice(), theft, 1, aliceVamp)
                    .playCardAction(t.bob(), stick, 0, bobVamp);
        } else {
            t.playCardAction(t.bob(), stick, 0, bobVamp)
                    .playCardAction(t.alice(), theft, 1, aliceVamp);
        }
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseCardStrike(t.alice(), StrikeKind.SPECIAL, theft, "101966:sup")
                .chooseWeaponStrike(t.bob(), stick, "102169:strike");

        assertThat(bobVamp.blood()).isEqualTo(3);
        assertThat(aliceVamp.blood()).isEqualTo(6);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.pendingDamagePackets()).hasSize(2);

        t.playCardAction(t.alice(), rolling, 1, aliceVamp);
        var minionPacket = combat.pendingDamagePackets().stream()
                .filter(p -> p.sourceKind() == DamageSourceKind.MINION)
                .findFirst().orElseThrow();
        var cardPacket = combat.pendingDamagePackets().stream()
                .filter(p -> p.sourceKind() == DamageSourceKind.CARD)
                .findFirst().orElseThrow();

        UUID rollingEffId = t.findCombatEffectByCard(aliceVamp, "101649").id();
        assertThatThrownBy(() -> t.preventDamage(t.alice(), cardPacket.packetId(), rollingEffId, "prevent_all", 2))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.preventDamage(t.alice(), minionPacket.packetId(), rollingEffId, "prevent_all", 4);
        t.passCombatImpulseTo(t.alice()).playCardAction(t.alice(), soak, 0, aliceVamp);
        UUID soakEffId = t.findCombatEffectByCard(aliceVamp, "101817").id();
        t.preventDamage(t.alice(), cardPacket.packetId(), soakEffId, "prevent", 2);

        assertThat(aliceVamp.blood()).isEqualTo(6);
    }

    @Test
    void shouldImplementTheBarrensChantryAndFame() {
        CardTestHarness t = createTable();
        t.enterMasterPhase(t.alice(), 1);

        CardView tremere = addVampire(t, t.alice(), 4, 5,
                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR), "Tremere", Region.READY);
        CardView torporTremere = addVampire(t, t.alice(), 2, 5,
                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR), "Tremere", Region.TORPOR);
        CardView barrens = t.spawnHandCard(t.alice(), "100135");
        CardView handFodder = t.spawnHandCard(t.alice(), "101125");
        CardView libCard = t.spawnLibraryCard(t.alice(), "100362");

        t.playCardAction(t.alice(), barrens, 0, t.alice());
        assertThat(barrens.isInPlay()).isTrue();

        t.playAction(t.alice(), "100135:use", t.alice(), barrens, Arg.of(Attributes.TARGET_CARD, handFodder));
        assertThat(barrens.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(handFodder.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libCard.region()).isEqualTo(Region.HAND);

        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        CardView chantry = t.spawnHandCard(t.alice(), "100329");
        t.playCardAction(t.alice(), chantry, 0, t.alice());
        assertThat(chantry.isInPlay()).isTrue();

        t.playAction(t.alice(), "100329:use", t.alice(), chantry, Arg.of(Attributes.TARGET_MINION, torporTremere));
        assertThat(chantry.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(torporTremere.region()).isEqualTo(Region.READY);

        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        CardView fame = t.spawnHandCard(t.alice(), "100698");
        t.playCardAction(t.alice(), fame, 0, t.alice(), Arg.of(Attributes.TARGET_MINION, tremere));
        assertThat(fame.isInPlay()).isTrue();

        t.pushAndHandle(Events.changeMinionRegion(tremere.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(t.alice().pool()).isEqualTo(16);

        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "100698:unlock_burn", t.alice(), fame);
        assertThat(t.alice().pool()).isEqualTo(15);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // While the vampire with Fame remains in torpor, OTHER Methuselahs must also burn 1 pool during their unlock phase
        int bobPoolBefore = t.bob().pool();
        t.enterUnlockPhase(t.bob());
        fame.clearUsedThisTurn();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.bob(), "100698:unlock_burn", t.bob(), fame);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void shouldImplementGuardDogsInstinctiveReactionPrecognitionAndCatsGuidance() {
        CardTestHarness t = createTable();
        CardView charlesActor = addVampire(t, t.carol(), 5, 5, Map.of(), "Ventrue", Region.READY);
        charlesActor.set(Attributes.STEALTH, 2);
        CardView aliceBlocker = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR,
                        Disciplines.AUSPEX, DisciplineLevel.SUPERIOR),
                "Nosferatu", Region.READY);
        aliceBlocker.set(Attributes.LOCKED, true);

        t.game().view().setActivePlayer(t.carol().id());
        t.game().view().setPriorityPlayer(t.carol().id());
        CardView guardDogs = t.spawnHandCard(t.alice(), "100863");
        CardView instinct = t.spawnHandCard(t.alice(), "100995");
        CardView precog = t.spawnHandCard(t.alice(), "101475");

        ActionView action = t.declareBleed(t.carol(), charlesActor);
        t.passActionImpulse(t.carol())
                .playCardAction(t.alice(), guardDogs, 1, aliceBlocker);
        assertThat(aliceBlocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        t.declareBlock(t.alice(), aliceBlocker)
                .playCardAction(t.alice(), instinct, 1, aliceBlocker)
                .playCardAction(t.alice(), precog, 1, aliceBlocker);
        assertThat(action.intercept()).isEqualTo(2);

        t.passActionImpulse(t.alice())
                .declareBlocked(t.carol())
                .passActionImpulse(t.alice());

        CombatView combat = t.currentCombat();
        assertThat(t.findCombatEffectByCard(aliceBlocker, "101475")).isNotNull();
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.availableManeuverGrants(aliceBlocker.id())).isNotEmpty();

        // 2. Cats' Guidance [ani] POST_BLOCK unlock window
        CardTestHarness t2 = createTable();
        CardView actor2 = addVampire(t2, t2.alice(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView blocker2 = addVampire(t2, t2.bob(), 5, 5,
                Map.of(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR), "Nosferatu", Region.READY);
        CardView cats = t2.spawnHandCard(t2.bob(), "100308");

        t2.declareBleed(t2.alice(), actor2);
        t2.passActionImpulse(t2.alice())
                .declareBlock(t2.bob(), blocker2)
                .passActionImpulse(t2.bob())
                .declareBlocked(t2.alice())
                .passActionImpulse(t2.bob())
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t2.alice(), StrikeKind.DODGE)
                .chooseStrike(t2.bob(), StrikeKind.DODGE)
                .finishCombat();

        assertThat(t2.currentAction().state()).isEqualTo(ActionState.POST_BLOCK);
        assertThat(blocker2.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        t2.playCardAction(t2.bob(), cats, 0, blocker2);
        assertThat(blocker2.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        t2.passActionImpulse(t2.bob());
        assertThat(t2.game().view().currentAction()).isEmpty();
        assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
    }

    @Test
    void shouldManageWeightedWalkingStickCountersAndBurnRules() {
        // 1. Equip during combat -> IN_PLAY attached with 5 counters + serialized to UI
        CardTestHarness t = createTable();
        CardView aliceVamp = addVampire(t, t.alice(), 5, 6, Map.of(), "Ventrue", Region.READY);
        CardView bobVamp = addVampire(t, t.bob(), 5, 6,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR), "Ventrue", Region.READY);
        CardView stick = t.spawnHandCard(t.alice(), "102169");
        CardView majesty = t.spawnHandCard(t.bob(), "101144");

        t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), stick, 0, aliceVamp);

        assertThat(stick.isInPlay()).isTrue();
        assertThat(stick.optionalId(Attributes.ATTACHED_TO)).contains(aliceVamp.id());
        assertThat(stick.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);

        var serialized = ClientStateSerializer.create().project(t.game(), t.alice().id());
        var stickEntity = serialized.entities().stream()
                .filter(e -> stick.id().equals(e.id()))
                .findFirst().orElseThrow();
        assertThat(stickEntity.evaluatedAttributes()).containsKey(Attributes.COUNTERS);
        assertThat(stickEntity.evaluatedAttributes().get(Attributes.COUNTERS).value()).isEqualTo("5");

        // Advance to CHOOSE_STRIKES: Bob plays Combat Ends (Majesty) -> 0 counters removed
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseWeaponStrike(t.alice(), stick, "102169:strike")
                .chooseCardStrike(t.bob(), StrikeKind.COMBAT_ENDS, majesty, "101144:sce");
        assertThat(stick.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);
        assertThat(stick.isInPlay()).isTrue();

        // 2. New combat where Bob plays Dodge -> 0 counters removed
        CardTestHarness t2 = createTable();
        CardView a2 = addVampire(t2, t2.alice(), 5, 6, Map.of(), "Ventrue", Region.READY);
        CardView b2 = addVampire(t2, t2.bob(), 5, 6,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR), "Ventrue", Region.READY);
        CardView stick2 = t2.spawnHandCard(t2.alice(), "102169");
        CardView dodge2 = t2.spawnHandCard(t2.bob(), "100567");
        CardView soak2 = t2.spawnHandCard(t2.bob(), "101817");

        t2.startCombatAtStep(a2, b2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), stick2, 0, a2)
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseWeaponStrike(t2.alice(), stick2, "102169:strike")
                .chooseCardStrike(t2.bob(), StrikeKind.DODGE, dodge2, "100567:dodge");
        assertThat(stick2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);
        t2.finishCombat();

        // Combat 3: Alice strikes (2 damage), Bob prevents all 2 with Soak -> 2 counters removed (5 -> 3)
        CombatView combat3 = t2.startCombatAtStep(a2, b2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.chooseWeaponStrike(t2.alice(), stick2, "102169:strike")
                .chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat3.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(stick2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        t2.passCombatImpulseTo(t2.bob()).playCardAction(t2.bob(), soak2, 0, b2);
        var pkt = combat3.pendingDamagePackets().getFirst();
        UUID soakEffId = t2.findCombatEffectByCard(b2, "101817").id();
        t2.preventDamage(t2.bob(), pkt.packetId(), soakEffId, "prevent", 2);
        assertThat(stick2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        assertThat(stick2.isInPlay()).isTrue();
        t2.finishCombat();

        // 3. Combat 4 with strength 2 -> 3 damage reduces counters 3 -> 0 and burns stick to ASH_HEAP
        a2.set(Attributes.STRENGTH, 2);
        t2.startCombatAtStep(a2, b2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.chooseWeaponStrike(t2.alice(), stick2, "102169:strike")
                .chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(stick2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(a2.attachedViews()).doesNotContain(stick2);

        // 4. State-based CheckGameStateEvent burns an in-play stick whose counters reach 0
        CardView stick3 = t2.attachInPlayCard(t2.alice(), a2, "102169");
        stick3.set(Attributes.COUNTERS, 0);
        t2.pushAndHandle(Events.checkGameState());
        assertThat(stick3.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(a2.attachedViews()).doesNotContain(stick3);

        // 5. Standard vampire without explicit entity STRENGTH attribute + combat strength bonus (Torn Signpost +2):
        // effectiveStrength (1 base + 2 Torn Signpost) + 1 stick = 4 damage -> 4 counters removed (5 -> 1) even if prevented
        CardTestHarness t3 = createTable();
        CardView defaultStrVamp = t3.spawnVampire(t3.alice(), "200001", 6);
        defaultStrVamp.set(Disciplines.POTENCE, DisciplineLevel.SUPERIOR);
        CardView defender3 = addVampire(t3, t3.bob(), 5, 6,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR), "Ventrue", Region.READY);
        CardView stick4 = t3.attachInPlayCard(t3.alice(), defaultStrVamp, "102169");
        stick4.set(Attributes.COUNTERS, 5);
        CardView tornSignpost = t3.spawnHandCard(t3.alice(), "101993");
        CardView skinOfSteel = t3.spawnHandCard(t3.bob(), "101792");

        CombatView combat5 = t3.startCombatAtStep(defaultStrVamp, defender3, CombatStep.BEFORE_STRIKES, t3.alice());
        t3.playAction(t3.alice(), "101993_2", defaultStrVamp, tornSignpost)
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseWeaponStrike(t3.alice(), stick4, "102169:strike")
                .chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat5.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat5.pendingDamagePackets().getFirst().initialAmount()).isEqualTo(4);
        // Prevent 2 damage with Skin of Steel -> stick still burned all 4 counters (5 -> 1)
        t3.passCombatImpulseTo(t3.bob()).playAction(t3.bob(), "101792", defender3, skinOfSteel);
        assertThat(stick4.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(stick4.isInPlay()).isTrue();
    }
}
