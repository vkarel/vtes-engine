package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive unit and integration tests for all 21 Priority 2 (P2) Batch 1 cards.
 */
class P2CardsBatch1Test {

    private static CardTestHarness createTable() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.alice().set(Attributes.POOL, 20);
        t.bob().set(Attributes.POOL, 20);
        t.carol().set(Attributes.POOL, 20);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.carol().set(Attributes.MASTER_ACTIONS, 1);
        t.game().view().setPriorityPlayer(t.alice().id());
        return t.enterMinionPhase(t.alice());
    }

    private static MinionView addVampire(
            CardTestHarness t,
            PlayerView owner,
            int blood,
            int capacity,
            Map<String, DisciplineLevel> disciplines,
            String clan,
            Region region) {
        Entity.Builder builder = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, blood)
                .attribute(Attributes.CAPACITY, capacity)
                .attribute(Attributes.STRENGTH, 1)
                .attribute(Attributes.BLEED_AMOUNT, 1)
                .attribute(Attributes.LOCKED, false);
        for (Map.Entry<String, DisciplineLevel> e : disciplines.entrySet()) {
            builder.attribute(e.getKey(), e.getValue());
        }
        if (clan != null && !clan.isBlank()) {
            builder.attribute(Attributes.CLAN, clan);
        }
        Entity entity = builder.build();
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), MinionView.class);
    }

    @Test
    void all21CardsAreImplementedNotStubs() {
        Cards cards = CardTestHarness.twoPlayer().env().cards();
        List<String> batch1Ids = List.of(
                "100450", "100492", "101216", "101692", "102097",
                "101963", "100029", "100077", "100378", "100973",
                "101292", "101014", "100410", "100018", "100081",
                "100095", "100199", "101439", "101070", "102092", "102109");
        for (String id : batch1Ids) {
            Card card = cards.byId(id);
            assertThat(card.isImplemented()).as("Card %s (%s) should be implemented", id, card.name()).isTrue();
        }
        for (String batch2Id : List.of("100335", "102139", "102071", "100800")) {
            assertThat(cards.byId(batch2Id).isImplemented())
                    .as("Batch 2 %s", batch2Id).isTrue();
        }
    }

    @Test
    void crocodilesTongueSuperiorFailsBlockAndLocksOutController() {
        CardTestHarness t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 5, 6,
                Map.of(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR), "Toreador", Region.READY);
        MinionView bobBlocker = addVampire(t, t.bob(), 1, 4, Map.of(), "Ventrue", Region.READY);
        CardView ctCard = t.spawnHandCard(t.alice(), "100450");

        ActionView action = t.declareBleed(t.alice(), aliceActor);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobBlocker)
                .passActionImpulse(t.bob())
                .playCardAction(t.alice(), ctCard, 1, aliceActor);

        assertThat(action.state()).isNotEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobBlocker.blood()).isEqualTo(1);
        assertThat(action.canPlayerDeclareBlock(t.bob().id())).isFalse();
    }

    @Test
    void daringTheDawnForbidsVampiresAndDealsAggravatedDamage() {
        CardTestHarness t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 4, 5,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR), "Ventrue", Region.READY);
        MinionView bobVamp = addVampire(t, t.bob(), 4, 5, Map.of(), "Toreador", Region.READY);
        CardView dtdCard = t.spawnHandCard(t.alice(), "100492");

        t.declareBleed(t.alice(), aliceActor);
        t.playCardAction(t.alice(), dtdCard, 1, aliceActor);

        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobVamp)).isFalse();

        t.resolveCurrentActionUnblocked();

        assertThat(aliceActor.blood()).isEqualTo(3);
        assertThat(aliceActor.region()).isEqualTo(Region.TORPOR);
        assertThat(t.bob().pool()).isEqualTo(19);
    }

    @Test
    void daringTheDawnCannotBePlayedAfterBlocksAreDeclined() {
        CardTestHarness t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 4, 5,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR), "Ventrue", Region.READY);
        MinionView aliceActor2 = addVampire(t, t.alice(), 4, 5,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR), "Ventrue", Region.READY);
        MinionView bobVamp = addVampire(t, t.bob(), 4, 5, Map.of(), "Toreador", Region.READY);
        CardView dtdCard = t.spawnHandCard(t.alice(), "100492");

        // 1. AS_THE_ACTION_IS_ANNOUNCED -> usable
        t.declareBleed(t.alice(), aliceActor);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(t.game().gameActionDefinitions().byId("100492").isUsable(t.game(), aliceActor)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("100492_2").isUsable(t.game(), aliceActor)).isTrue();

        // 2. Bob declines -> Tier-2 SELECT_BLOCKERS with Alice holding impulse -> still usable
        t.passActionImpulse(t.alice())
                .declineBlocks(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(t.game().gameActionDefinitions().byId("100492").isUsable(t.game(), aliceActor)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("100492_2").isUsable(t.game(), aliceActor)).isTrue();

        // 3. Advance to BLOCKS_DECLINED with Alice holding impulse -> neither [for] nor [FOR] is usable
        while (t.currentAction().state() != ActionState.BLOCKS_DECLINED) {
            t.passActionImpulse(t.game().view().player(t.currentAction().impulsePlayerId().orElseThrow()));
        }
        assertThat(t.currentAction().state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(t.currentAction().impulsePlayerId()).contains(t.alice().id());
        assertThat(t.game().gameActionDefinitions().byId("100492").isUsable(t.game(), aliceActor)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("100492_2").isUsable(t.game(), aliceActor)).isFalse();
        assertThat(dtdCard.region()).isEqualTo(Region.HAND);
        t.resolveCurrentActionUnblocked();

        // 4. During BLOCK_ATTEMPT with Alice holding impulse -> still usable
        t.declareBleed(t.alice(), aliceActor2);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobVamp)
                .passActionImpulse(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(t.game().gameActionDefinitions().byId("100492").isUsable(t.game(), aliceActor2)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("100492_2").isUsable(t.game(), aliceActor2)).isTrue();
    }

    @Test
    void mindTricksSuperiorStealthAndCarryoverManeuver() {
        CardTestHarness t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR), "Malkavian", Region.READY);
        MinionView bobBlocker = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);
        bobBlocker.set(Attributes.INTERCEPT, 2);
        CardView mtCard = t.spawnHandCard(t.alice(), "101216");

        t.declareBleed(t.alice(), aliceActor);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobBlocker)
                .passActionImpulse(t.bob())
                .playCardAction(t.alice(), mtCard, 1, aliceActor);

        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(t.currentAction().stealth()).isEqualTo(1);

        t.declareBlocked(t.alice())
                .passActionImpulse(t.bob());

        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        t.maneuver(t.alice(), combat.availableManeuverGrants(aliceActor.id()).getFirst().sourceId(),
                "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void scornOfAdonisOnlyPoliticalAndBurnsPoolForAgainstVoters() {
        CardTestHarness t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
        CardView scorn = t.spawnHandCard(t.alice(), "101692");
        CardView polCard = t.spawnHandCard(t.alice(), "100411");

        t.declareBleed(t.alice(), aliceActor);
        assertThat(CardRequirements.isPoliticalAction().test(t.game(), aliceActor)).isFalse();
        t.resolveCurrentActionUnblocked();

        MinionView alicePol = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
        t.playCardAction(t.alice(), polCard, 0, alicePol)
                .resolveCurrentActionUnblocked()
                .provideArg(t.alice(), Attributes.CLAN, "Brujah");

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.playCardAction(t.alice(), scorn, 0, alicePol);
        t.passReferendumImpulse(t.alice());
        ref.castDirectVotes(t.bob().id(), t.bob().id(), VoteSide.AGAINST, 1);
        t.resolveReferendum(null, null, VoteSide.FOR, 0);

        assertThat(t.bob().pool()).isEqualTo(18);
        assertThat(t.carol().pool()).isEqualTo(20);
    }

    @Test
    void veilTheLegionsGrantsStealthToFutureActions() {
        CardTestHarness t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 4, 5, Map.of(), "Nosferatu", Region.READY);
        MinionView aliceHelper = addVampire(t, t.alice(), 4, 5,
                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Nosferatu", Region.READY);
        MinionView bobBlocker = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);
        CardView veil = t.spawnHandCard(t.alice(), "102097");

        t.declareBleed(t.alice(), aliceActor);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobBlocker)
                .passActionImpulse(t.bob())
                .playCardAction(t.alice(), veil, 1, aliceHelper, Arg.of(Attributes.AMOUNT, "2"));

        assertThat(aliceHelper.blood()).isEqualTo(2);
        assertThat(t.alice().optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0)).isEqualTo(2);
        assertThat(t.currentAction().stealth()).isEqualTo(1);

        t.resolveCurrentActionUnblocked();
        t.declareBleed(t.alice(), aliceHelper);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.alice().optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0)).isEqualTo(1);
    }

    @Test
    void thadiusZhoBurnBloodActionAndCombat() {
        CardTestHarness t = createTable();
        MinionView bobVamp = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);
        CardView bobBow = t.attachInPlayCard(t.bob(), bobVamp, "101014");
        CardView thadius = t.spawnAlly(t.alice(), "101963", 3);

        t.playAction(t.alice(), "101963:burn_blood", thadius, thadius, Arg.of(Attributes.TARGET_MINION, bobVamp))
                .resolveCurrentActionUnblocked();

        assertThat(bobVamp.blood()).isEqualTo(3);

        thadius.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), thadius);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobVamp)
                .passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passActionImpulse(t.bob());

        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        var thadiusManeuver = combat.availableManeuverGrants(thadius.id()).getFirst();
        t.maneuver(t.alice(), thadiusManeuver.sourceId(), thadiusManeuver.grant().grantId(), CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseCardStrike(t.alice(), StrikeKind.SPECIAL, thadius, null)
                .chooseWeaponStrike(t.bob(), bobBow);

        while (t.game().view().currentCombat().isPresent()
                && combat.step() != CombatStep.PRESS
                && combat.step() != CombatStep.END_OF_ROUND) {
            t.passCombatStep();
        }
        assertThat(bobVamp.blood()).isEqualTo(1);
    }

    @Test
    void comaStunCounterSkipsUnlock() {
        CardTestHarness t = createTable();
        MinionView actor = addVampire(t, t.alice(), 4, 5, Map.of(), "Malkavian", Region.READY);
        actor.set(Attributes.LOCKED, true);
        actor.set(Attributes.STUN_COUNTERS, 1);

        t.pushAndHandle(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(actor.optionalInteger(Attributes.STUN_COUNTERS, 0)).isEqualTo(0);

        t.pushAndHandle(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void bloodDollMultipleCopiesEachOncePerMasterPhase() {
        CardTestHarness t = createTable();
        t.enterMasterPhase(t.alice(), 3);
        MinionView host = addVampire(t, t.alice(), 4, 6, Map.of(), "Ventrue", Region.READY);
        CardView bd1 = t.spawnHandCard(t.alice(), "100199");
        CardView bd2 = t.spawnHandCard(t.alice(), "100199");

        t.playCardAction(t.alice(), bd1, 0, t.alice(), Arg.of(Attributes.TARGET_MINION, host))
                .playCardAction(t.alice(), bd2, 0, t.alice(), Arg.of(Attributes.TARGET_MINION, host))
                .playAction(t.alice(), "100199:blood_to_pool", host, bd1)
                .playAction(t.alice(), "100199:blood_to_pool", host, bd2);

        assertThat(host.blood()).isEqualTo(2);
        assertThat(t.alice().pool()).isEqualTo(22);
        assertThat(bd1.isUsedThisTurn()).isTrue();
        assertThat(bd2.isUsedThisTurn()).isTrue();
        assertThat(bd1.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bd2.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void arcaneLibraryArtMuseumPowerbaseMontrealAndVentrueHeadquarters() {
        CardTestHarness t = createTable();
        MinionView tremereUnc = addVampire(t, t.alice(), 1, 5, Map.of(), "Tremere", Region.UNCONTROLLED);
        MinionView toreadorUnc = addVampire(t, t.alice(), 1, 5, Map.of(), "Toreador", Region.UNCONTROLLED);
        CardView library = t.spawnInPlayCard(t.alice(), "100081");
        CardView museum = t.spawnInPlayCard(t.alice(), "100095");
        CardView montreal = t.spawnInPlayCard(t.alice(), "101439");

        t.enterPhase(t.alice(), Phase.INFLUENCE)
                .playAction(t.alice(), "100081:use", t.alice(), library, Arg.of(Attributes.TARGET_MINION, tremereUnc))
                .playAction(t.alice(), "100095:use", t.alice(), museum, Arg.of(Attributes.TARGET_MINION, toreadorUnc))
                .playAction(t.alice(), "101439:use", t.alice(), montreal, Arg.of(Attributes.TARGET_MINION, tremereUnc));

        assertThat(tremereUnc.blood()).isEqualTo(3);
        assertThat(toreadorUnc.blood()).isEqualTo(2);
        assertThat(library.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(museum.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Powerbase: Montreal (101439) does not lock when placing blood during influence phase
        assertThat(montreal.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        CardView hq = t.spawnInPlayCard(t.alice(), "102109");
        MinionView caller = addVampire(t, t.alice(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView polCard = t.spawnHandCard(t.alice(), "100411");
        t.enterMinionPhase(t.alice())
                .playCardAction(t.alice(), polCard, 0, caller)
                .resolveCurrentActionUnblocked()
                .provideArg(t.alice(), Attributes.CLAN, "Brujah");

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.playAction(t.alice(), "102109:use", t.alice(), hq, Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        assertThat(ref.castVotesFor()).isEqualTo(3);
        assertThat(hq.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveReferendum(null, null, VoteSide.FOR, 0);
    }

    @Test
    void achingBeautyLabyrinthVastWealthIvoryBowAndCombatCards() {
        CardTestHarness t = createTable();
        MinionView toreador = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
        t.attachInPlayCard(t.alice(), toreador, "100018");
        MinionView bobBlocker = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);

        t.declareBleed(t.alice(), toreador);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobBlocker)
                .passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passActionImpulse(t.bob());
        assertThat(t.bob().pool()).isEqualTo(19);

        CardView bow = t.attachInPlayCard(t.alice(), toreador, "101014");
        assertThat(bow.card().isUnique()).isTrue();
        assertThat(bow.card().weaponDefinition().orElseThrow().strike().id()).isEqualTo("101014:strike");
        assertThat(t.env().combatEffectDefinitions().findById("100029:inf")).isPresent();
        assertThat(t.env().cards().byId("100077").definedCombatEffectDefinitions()).isNotEmpty();
        assertThat(t.env().cards().byId("100973").definedCombatEffectDefinitions()).isNotEmpty();
        assertThat(t.env().combatEffectDefinitions().findById("101292:inf")).isPresent();

        CardView lab = t.spawnInPlayCard(t.alice(), "101070");
        CardView vw = t.spawnInPlayCard(t.alice(), "102092");
        assertThat(lab.card().isLocation()).isTrue();
        assertThat(vw.card().providedGameActions(t.game()).anyMatch(g -> "102092:equip".equals(g.id()))).isTrue();
    }

    @Test
    void consanguineousBoonPassesAndGrantsPoolPerReadyVampireOfChosenClan() {
        CardTestHarness t = createTable();
        MinionView caller = addVampire(t, t.alice(), 5, 5, Map.of(), "Ventrue", Region.READY);
        addVampire(t, t.alice(), 4, 4, Map.of(), "Ventrue", Region.READY);
        addVampire(t, t.bob(), 4, 4, Map.of(), "Ventrue", Region.READY);
        CardView boon = t.spawnHandCard(t.alice(), "100410");

        t.playCardAction(t.alice(), boon, 0, caller)
                .resolveCurrentActionUnblocked()
                .provideArg(t.alice(), Attributes.CLAN, "Ventrue")
                .passCancelWindow();

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        ref.castDirectVotes(t.alice().id(), t.alice().id(), VoteSide.FOR, 1);
        t.resolveReferendum(null, null, VoteSide.FOR, 0);

        assertThat(t.alice().pool()).isEqualTo(22);
        assertThat(t.bob().pool()).isEqualTo(21);
    }
}
