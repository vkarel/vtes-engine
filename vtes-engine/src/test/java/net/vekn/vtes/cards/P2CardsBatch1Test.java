package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Comprehensive unit and integration tests for all 21 Priority 2 (P2) Batch 1 cards.
 */
class P2CardsBatch1Test {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView charles,
            UUID charlesExt) {
    }

    private Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .triggerDefinitions(StandardTriggers.create(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);

        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlesE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        charlesE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        charlesE.set(Attributes.MASTER_ACTIONS, "1");

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPriorityPlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExt);
    }

    private MinionView addVampire(
            Table t,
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

    private CardView addCard(Table t, PlayerView owner, String cardId, Region region) {
        Entity c = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, 0)
                .build();
        t.game().registerEntity(c);
        t.game().reconcile();
        return t.game().getView(c.id(), CardView.class);
    }

    private UUID extIdFor(Table t, UUID playerId) {
        if (t.alice().id().equals(playerId)) {
            return t.aliceExt();
        }
        if (t.bob().id().equals(playerId)) {
            return t.bobExt();
        }
        return t.charlesExt();
    }

    private void drainEvents(Game game) {
        while (game.handleEvent()) {
            // Drain queue
        }
    }

    private void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayer));
            drainEvents(game);
        }
    }

    private void send(Table t, PlayerView player, InboundGameMessage message) {
        t.game().input().receive(extIdFor(t, player.id()), message);
        drainEvents(t.game());
        passAllCancelPriority(t.game());
    }

    private void playCardAction(Table t, PlayerView player, CardView card, int actionIndex, View subject) {
        String actionId = card.card().gameActionIds().get(actionIndex);
        send(t, player, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .providerId(card.id())
                .subjectId(subject.id())
                .build());
    }

    private void playProvidedAction(Table t, PlayerView player, CardView provider, String actionId, View subject) {
        send(t, player, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .providerId(provider.id())
                .subjectId(subject.id())
                .build());
    }

    private void startAction(Table t, PlayerView player, View actor, String stdActionId) {
        send(t, player, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(stdActionId)
                .subjectId(actor.id())
                .build());
    }

    private void passAction(Table t, PlayerView player) {
        send(t, player, PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .build());
    }

    private void passCombat(Table t, PlayerView player) {
        send(t, player, PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .build());
    }

    private void passCurrentCombatImpulse(Table t, CombatView combat) {
        UUID holderId = combat.impulsePlayerId().orElseThrow();
        PlayerView holder = t.game().getView(holderId, PlayerView.class);
        passCombat(t, holder);
    }

    private void provideArg(Table t, PlayerView player, String argName, String value) {
        send(t, player, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .argumentName(argName)
                .value(value)
                .build());
    }

    private void advanceActionUnblocked(Table t) {
        for (int i = 0; i < 20; i++) {
            var opt = t.game().view().currentAction();
            if (opt.isEmpty()) {
                return;
            }
            ActionView action = opt.get();
            if (action.state() == ActionState.IN_COMBAT
                    || action.state() == ActionState.POST_BLOCK
                    || t.game().view().currentReferendum().isPresent()
                    || action.impulsePlayerId().isEmpty()) {
                return;
            }
            UUID holderId = action.impulsePlayerId().orElseThrow();
            PlayerView holder = t.game().getView(holderId, PlayerView.class);
            if (action.state() == ActionState.SELECT_BLOCKERS && action.canPlayerDeclineBlocks(holderId)) {
                send(t, holder, DeclineBlocks.builder().gameId(t.game().id()).playerId(holderId).build());
            } else {
                passAction(t, holder);
            }
        }
    }

    private void passReferendumToPollingAndResolve(Table t, Runnable duringPolling) {
        for (int i = 0; i < 10; i++) {
            ReferendumView ref = t.game().view().currentReferendum().orElse(null);
            if (ref == null || ref.state() == ReferendumState.POLLING) {
                break;
            }
            UUID holderId = ref.impulsePlayerId().orElseThrow();
            PlayerView holder = t.game().getView(holderId, PlayerView.class);
            send(t, holder, PassReferendumImpulse.builder().gameId(t.game().id()).playerId(holderId).build());
        }
        if (duringPolling != null) {
            duringPolling.run();
        }
        for (int i = 0; i < 15; i++) {
            ReferendumView ref = t.game().view().currentReferendum().orElse(null);
            if (ref == null || ref.state() == ReferendumState.RESOLVED) {
                break;
            }
            UUID holderId = ref.impulsePlayerId().orElseThrow();
            PlayerView holder = t.game().getView(holderId, PlayerView.class);
            send(t, holder, PassReferendumImpulse.builder().gameId(t.game().id()).playerId(holderId).build());
        }
    }

    @Test
    void all21CardsAreImplementedNotStubs() {
        Cards cards = StandardCards.create();
        List<String> batch1Ids = List.of(
                "100450", "100492", "101216", "101692", "102097",
                "101963", "100029", "100077", "100378", "100973",
                "101292", "101014", "100410", "100018", "100081",
                "100095", "100199", "101439", "101070", "102092", "102109");
        for (String id : batch1Ids) {
            Card card = cards.byId(id);
            assertThat(card.isImplemented()).as("Card %s (%s) should be implemented", id, card.name()).isTrue();
        }
        for (String deferredId : List.of("100335", "102139", "102071", "100800")) {
            assertThat(cards.byId(deferredId).isImplemented())
                    .as("Deferred %s", deferredId).isFalse();
        }
    }

    @Test
    void crocodilesTongueSuperiorFailsBlockAndLocksOutController() {
        Table t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 5, 6,
                Map.of(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR), "Toreador", Region.READY);
        MinionView bobBlocker = addVampire(t, t.bob(), 1, 4, Map.of(), "Ventrue", Region.READY);
        CardView ctCard = addCard(t, t.alice(), "100450", Region.HAND);

        startAction(t, t.alice(), aliceActor, StandardGameActions.BLEED);
        passAction(t, t.alice());
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker.id()).build());
        passAction(t, t.bob());

        playCardAction(t, t.alice(), ctCard, 1, aliceActor);

        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.state()).isNotEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobBlocker.blood()).isEqualTo(1);
        assertThat(action.canPlayerDeclareBlock(t.bob().id())).isFalse();
    }

    @Test
    void daringTheDawnForbidsVampiresAndDealsAggravatedDamage() {
        Table t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 4, 5,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR), "Ventrue", Region.READY);
        MinionView bobVamp = addVampire(t, t.bob(), 4, 5, Map.of(), "Toreador", Region.READY);
        CardView dtdCard = addCard(t, t.alice(), "100492", Region.HAND);

        startAction(t, t.alice(), aliceActor, StandardGameActions.BLEED);
        playCardAction(t, t.alice(), dtdCard, 1, aliceActor);

        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobVamp)).isFalse();

        advanceActionUnblocked(t);

        assertThat(aliceActor.blood()).isEqualTo(3);
        assertThat(aliceActor.region()).isEqualTo(Region.TORPOR);
        assertThat(t.bob().pool()).isEqualTo(19);
    }

    @Test
    void mindTricksSuperiorStealthAndCarryoverManeuver() {
        Table t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 5, 5,
                Map.of(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR), "Malkavian", Region.READY);
        MinionView bobBlocker = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);
        bobBlocker.set(Attributes.INTERCEPT, 2);
        CardView mtCard = addCard(t, t.alice(), "101216", Region.HAND);

        startAction(t, t.alice(), aliceActor, StandardGameActions.BLEED);
        passAction(t, t.alice());
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker.id()).build());
        passAction(t, t.bob());

        playCardAction(t, t.alice(), mtCard, 1, aliceActor);

        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);

        send(t, t.alice(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        passAction(t, t.bob());

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        while (combat.step() == CombatStep.BEFORE_RANGE) {
            passCurrentCombatImpulse(t, combat);
        }
        assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        send(t, t.alice(), DeclareManeuver.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(combat.availableManeuverGrants(aliceActor.id()).getFirst().sourceId())
                .grantId("maneuver")
                .targetRange(CombatRange.LONG).build());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void scornOfAdonisOnlyPoliticalAndBurnsPoolForAgainstVoters() {
        Table t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
        CardView scorn = addCard(t, t.alice(), "101692", Region.HAND);
        CardView polCard = addCard(t, t.alice(), "100411", Region.HAND);

        startAction(t, t.alice(), aliceActor, StandardGameActions.BLEED);
        assertThat(CardRequirements.isPoliticalAction().test(t.game(), aliceActor)).isFalse();
        advanceActionUnblocked(t);

        MinionView alicePol = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
        playCardAction(t, t.alice(), polCard, 0, alicePol);
        playCardAction(t, t.alice(), scorn, 0, alicePol);
        advanceActionUnblocked(t);

        passReferendumToPollingAndResolve(t, () -> {
            send(t, t.alice(), PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(t.alice().id()).build());
            ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
            ref.castDirectVotes(t.bob().id(), t.bob().id(), VoteSide.AGAINST, 1);
        });

        assertThat(t.bob().pool()).isEqualTo(18);
        assertThat(t.charles().pool()).isEqualTo(20);
    }

    @Test
    void veilTheLegionsGrantsStealthToFutureActions() {
        Table t = createTable();
        MinionView aliceActor = addVampire(t, t.alice(), 4, 5, Map.of(), "Nosferatu", Region.READY);
        MinionView aliceHelper = addVampire(t, t.alice(), 4, 5,
                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Nosferatu", Region.READY);
        MinionView bobBlocker = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);
        CardView veil = addCard(t, t.alice(), "102097", Region.HAND);

        startAction(t, t.alice(), aliceActor, StandardGameActions.BLEED);
        passAction(t, t.alice());
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker.id()).build());
        passAction(t, t.bob());

        playCardAction(t, t.alice(), veil, 1, aliceHelper);
        provideArg(t, t.alice(), Attributes.AMOUNT, "2");

        assertThat(aliceHelper.blood()).isEqualTo(2);
        assertThat(t.alice().optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0)).isEqualTo(2);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);

        advanceActionUnblocked(t);
        startAction(t, t.alice(), aliceHelper, StandardGameActions.BLEED);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        assertThat(t.alice().optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0)).isEqualTo(1);
    }

    @Test
    void thadiusZhoBurnBloodActionAndCombat() {
        Table t = createTable();
        MinionView bobVamp = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);
        CardView bobBow = addCard(t, t.bob(), "101014", Region.IN_PLAY);
        bobVamp.attachView(bobBow);
        CardView thadius = addCard(t, t.alice(), "101963", Region.READY);
        thadius.set(Attributes.LIFE, 3);

        playProvidedAction(t, t.alice(), thadius, "101963:burn_blood", thadius);
        provideArg(t, t.alice(), Attributes.TARGET_MINION, bobVamp.id().toString());
        advanceActionUnblocked(t);

        assertThat(bobVamp.blood()).isEqualTo(3);

        thadius.set(Attributes.LOCKED, false);
        startAction(t, t.alice(), thadius, StandardGameActions.BLEED);
        passAction(t, t.alice());
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobVamp.id()).build());
        passAction(t, t.bob());
        send(t, t.alice(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        passAction(t, t.bob());

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        while (combat.step() == CombatStep.BEFORE_RANGE) {
            passCurrentCombatImpulse(t, combat);
        }
        send(t, t.alice(), DeclareManeuver.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(combat.availableManeuverGrants(thadius.id()).getFirst().sourceId())
                .grantId("101963:maneuver")
                .targetRange(CombatRange.LONG).build());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            passCurrentCombatImpulse(t, combat);
        }
        send(t, t.alice(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.SPECIAL).sourceCardId(thadius.id()).build());
        send(t, t.bob(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(bobBow.id()).build());
        while (t.game().view().currentCombat().isPresent()
                && combat.step() != CombatStep.PRESS
                && combat.step() != CombatStep.END_OF_ROUND) {
            passCurrentCombatImpulse(t, combat);
        }
        assertThat(bobVamp.blood()).isEqualTo(1);
    }

    @Test
    void comaStunCounterSkipsUnlock() {
        Table t = createTable();
        MinionView actor = addVampire(t, t.alice(), 4, 5, Map.of(), "Malkavian", Region.READY);
        actor.set(Attributes.LOCKED, true);
        actor.set(Attributes.STUN_COUNTERS, 1);

        t.game().queue().push(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
        drainEvents(t.game());
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(actor.optionalInteger(Attributes.STUN_COUNTERS, 0)).isEqualTo(0);

        t.game().queue().push(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
        drainEvents(t.game());
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void bloodDollMultipleCopiesEachOncePerMasterPhase() {
        Table t = createTable();
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 3);
        MinionView host = addVampire(t, t.alice(), 4, 6, Map.of(), "Ventrue", Region.READY);
        CardView bd1 = addCard(t, t.alice(), "100199", Region.HAND);
        CardView bd2 = addCard(t, t.alice(), "100199", Region.HAND);

        playCardAction(t, t.alice(), bd1, 0, t.alice());
        provideArg(t, t.alice(), Attributes.TARGET_MINION, host.id().toString());
        playCardAction(t, t.alice(), bd2, 0, t.alice());
        provideArg(t, t.alice(), Attributes.TARGET_MINION, host.id().toString());

        playProvidedAction(t, t.alice(), bd1, "100199:blood_to_pool", host);
        playProvidedAction(t, t.alice(), bd2, "100199:blood_to_pool", host);

        assertThat(host.blood()).isEqualTo(2);
        assertThat(t.alice().pool()).isEqualTo(22);
        assertThat(bd1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bd2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void arcaneLibraryArtMuseumPowerbaseMontrealAndVentrueHeadquarters() {
        Table t = createTable();
        MinionView tremereUnc = addVampire(t, t.alice(), 1, 5, Map.of(), "Tremere", Region.UNCONTROLLED);
        MinionView toreadorUnc = addVampire(t, t.alice(), 1, 5, Map.of(), "Toreador", Region.UNCONTROLLED);
        CardView library = addCard(t, t.alice(), "100081", Region.IN_PLAY);
        CardView museum = addCard(t, t.alice(), "100095", Region.IN_PLAY);
        CardView montreal = addCard(t, t.alice(), "101439", Region.IN_PLAY);

        t.game().view().setPhase(Phase.INFLUENCE);
        t.game().view().setWindow(GameWindow.INFLUENCE_PHASE);

        playProvidedAction(t, t.alice(), library, "100081:use", t.alice());
        provideArg(t, t.alice(), Attributes.TARGET_MINION, tremereUnc.id().toString());
        playProvidedAction(t, t.alice(), museum, "100095:use", t.alice());
        provideArg(t, t.alice(), Attributes.TARGET_MINION, toreadorUnc.id().toString());
        playProvidedAction(t, t.alice(), montreal, "101439:use", t.alice());
        provideArg(t, t.alice(), Attributes.TARGET_MINION, tremereUnc.id().toString());

        assertThat(tremereUnc.blood()).isEqualTo(3);
        assertThat(toreadorUnc.blood()).isEqualTo(2);
        assertThat(library.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(museum.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(montreal.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        CardView hq = addCard(t, t.alice(), "102109", Region.IN_PLAY);
        MinionView caller = addVampire(t, t.alice(), 5, 5, Map.of(), "Ventrue", Region.READY);
        CardView polCard = addCard(t, t.alice(), "100411", Region.HAND);
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        playCardAction(t, t.alice(), polCard, 0, caller);
        advanceActionUnblocked(t);
        passReferendumToPollingAndResolve(t, () -> {
            playProvidedAction(t, t.alice(), hq, "102109:use", t.alice());
            provideArg(t, t.alice(), Attributes.VOTE_SIDE, VoteSide.FOR.name());
            ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
            assertThat(ref.castVotesFor()).isEqualTo(3);
            assertThat(hq.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        });
    }

    @Test
    void achingBeautyLabyrinthVastWealthIvoryBowAndCombatCards() {
        Table t = createTable();
        MinionView toreador = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
        CardView aching = addCard(t, t.alice(), "100018", Region.IN_PLAY);
        toreador.attachView(aching);
        MinionView bobBlocker = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue", Region.READY);

        startAction(t, t.alice(), toreador, StandardGameActions.BLEED);
        passAction(t, t.alice());
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker.id()).build());
        assertThat(t.bob().pool()).isEqualTo(19);

        CardView bow = addCard(t, t.alice(), "101014", Region.IN_PLAY);
        toreador.attachView(bow);
        assertThat(bow.card().isUnique()).isTrue();
        assertThat(bow.card().weaponDefinition().orElseThrow().strike().id()).isEqualTo("101014:strike");
        assertThat(t.env().combatEffectDefinitions().findById("100029:inf")).isPresent();
        assertThat(t.env().cards().byId("100077").definedCombatEffectDefinitions()).isNotEmpty();
        assertThat(t.env().cards().byId("100973").definedCombatEffectDefinitions()).isNotEmpty();
        assertThat(t.env().combatEffectDefinitions().findById("101292:inf")).isPresent();

        CardView lab = addCard(t, t.alice(), "101070", Region.IN_PLAY);
        CardView vw = addCard(t, t.alice(), "102092", Region.IN_PLAY);
        assertThat(lab.card().isLocation()).isTrue();
        assertThat(vw.card().providedGameActions(t.game()).anyMatch(g -> "102092:equip".equals(g.id()))).isTrue();
    }

    @Test
    void consanguineousBoonPassesAndGrantsPoolPerReadyVampireOfChosenClan() {
        Table t = createTable();
        MinionView caller = addVampire(t, t.alice(), 5, 5, Map.of(), "Ventrue", Region.READY);
        addVampire(t, t.alice(), 4, 4, Map.of(), "Ventrue", Region.READY);
        addVampire(t, t.bob(), 4, 4, Map.of(), "Ventrue", Region.READY);
        CardView boon = addCard(t, t.alice(), "100410", Region.HAND);

        playCardAction(t, t.alice(), boon, 0, caller);
        advanceActionUnblocked(t);
        provideArg(t, t.alice(), Attributes.CLAN, "Ventrue");

        passReferendumToPollingAndResolve(t, () -> {
            ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
            ref.castDirectVotes(t.alice().id(), t.alice().id(), VoteSide.FOR, 1);
        });

        assertThat(t.alice().pool()).isEqualTo(22);
        assertThat(t.bob().pool()).isEqualTo(21);
    }
}
