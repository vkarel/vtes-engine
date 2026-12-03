package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * End-to-end integration tests for Combat Batch C3 cards in {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerCombatBatchC3Test {

    private record Fixture(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId) {
    }

    private Fixture createStandardFixture() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExtId = UUID.randomUUID();
        UUID bobExtId = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExtId);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExtId);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);

        for (int i = 0; i < 6; i++) {
            addLibraryCard(game, alice.id(), "100567", i);
            addLibraryCard(game, bob.id(), "100567", i);
        }
        game.reconcile();
        return new Fixture(env, game, alice, aliceExtId, bob, bobExtId);
    }

    private static MinionView addVampire(
            Game game,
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
        game.registerEntity(entity);
        game.reconcile();
        return game.getView(entity.id(), MinionView.class);
    }

    private static View addHandCard(Game game, PlayerView controller, String cardId, int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(card);
        game.reconcile();
        return game.getView(card.id());
    }

    private static void addLibraryCard(Game game, UUID ownerId, String cardId, int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, ownerId)
                .attribute(Attributes.CONTROLLER, ownerId)
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.LIBRARY)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(card);
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // Drain all queued events
        }
    }

    private static void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayer));
            drainEvents(game);
        }
    }

    private static UUID extIdFor(Fixture f, UUID playerId) {
        return f.alice().id().equals(playerId) ? f.aliceExtId() : f.bobExtId();
    }

    private static CombatView startRushCombat(Fixture f, MinionView actor, MinionView defender, int handIndex) {
        View bumsRush = addHandCard(f.game(), f.alice(), "100266", handIndex);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId("100266")
                .subjectId(actor.id())
                .providerId(bumsRush.id())
                .build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(defender.id().toString())
                .build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainEvents(f.game());
        return f.game().view().currentCombat().orElseThrow();
    }

    private static void passCombatImpulse(Fixture f, CombatView combat) {
        UUID holder = combat.impulsePlayerId().orElseThrow();
        f.game().input().receive(extIdFor(f, holder), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(holder)
                .build());
        drainEvents(f.game());
    }

    private static void passBothCombatImpulses(Fixture f, CombatView combat) {
        passCombatImpulse(f, combat);
        passCombatImpulse(f, combat);
    }

    private static void ensureImpulse(Fixture f, CombatView combat, UUID targetPlayerId) {
        if (!targetPlayerId.equals(combat.impulsePlayerId().orElse(null))) {
            passCombatImpulse(f, combat);
        }
    }

    private static void playCombatCard(
            Fixture f,
            PlayerView player,
            MinionView combatant,
            View handCard,
            String actionId) {
        f.game().input().receive(extIdFor(f, player.id()), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(combatant.id())
                .providerId(handCard.id())
                .build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());
    }

    @Test
    void rageOfApedemakGrantsHandSizeAndHandStrikeDamageAndRestoresAtCombatEnd() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, "Caine", Map.of(
                Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of());

        View rage1 = addHandCard(f.game(), f.alice(), "102336", 0);
        View rage2 = addHandCard(f.game(), f.alice(), "102336", 1);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 2);
        assertThat(f.alice().handSize()).isEqualTo(7);

        // Play [POT] Rage of Apedemak -> hand size +1 (8), hand strikes +2 damage (1 + 2 = 3N)
        playCombatCard(f, f.alice(), aliceActor, rage1, "102336_2");
        assertThat(f.alice().handSize()).isEqualTo(8);
        assertThat(combat.handStrikeDamageBonus(aliceActor.id())).isEqualTo(2);

        // Only one Rage of Apedemak per combat
        ensureImpulse(f, combat, f.alice().id()); // Bob passed -> consecutivePasses = 1
        assertThatThrownBy(() -> playCombatCard(f, f.alice(), aliceActor, rage2, "102336_2"))
                .isInstanceOf(EngineInvalidArgumentException.class);

        passCombatImpulse(f, combat); // -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // -> CHOOSE_STRIKES

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        passBothCombatImpulses(f, combat); // -> GAIN_ADDITIONAL_STRIKE
        assertThat(bobDefender.blood()).isEqualTo(2); // 5 - (1 + 2)

        passBothCombatImpulses(f, combat); // -> PRESS
        passBothCombatImpulses(f, combat); // -> END_OF_ROUND
        passBothCombatImpulses(f, combat); // -> END_OF_COMBAT
        passBothCombatImpulses(f, combat); // -> combat ends -> hand size restored to 7
        assertThat(f.alice().handSize()).isEqualTo(7);
    }

    @Test
    void tranquilityShieldCancelsAndBlocksFrenzyAndPreventsDamageEachRound() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, "Salubri", "Caine", Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR,
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of());

        View rage = addHandCard(f.game(), f.alice(), "102336", 0);
        View shield = addHandCard(f.game(), f.alice(), "102362", 1);
        View rageAfter = addHandCard(f.game(), f.alice(), "102336", 2);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 3);
        playCombatCard(f, f.alice(), aliceActor, rage, "102336");
        assertThat(combat.handStrikeDamageBonus(aliceActor.id())).isEqualTo(1);
        assertThat(f.alice().handSize()).isEqualTo(8);

        // Play [FOR] Tranquility Shield (costs 1 blood -> 4 left) -> cancels Rage of Apedemak & blocks further frenzy
        ensureImpulse(f, combat, f.alice().id()); // consecutivePasses = 1
        playCombatCard(f, f.alice(), aliceActor, shield, "102362_2"); // resets consecutivePasses to 0
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(combat.isFrenzyBlocked(aliceActor.id())).isTrue();
        assertThat(combat.handStrikeDamageBonus(aliceActor.id())).isEqualTo(0);
        assertThat(f.alice().handSize()).isEqualTo(7);

        ensureImpulse(f, combat, f.alice().id()); // consecutivePasses = 1
        assertThatThrownBy(() -> playCombatCard(f, f.alice(), aliceActor, rageAfter, "102336"))
                .isInstanceOf(EngineInvalidArgumentException.class);

        passCombatImpulse(f, combat); // -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // -> CHOOSE_STRIKES

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        CombatEffectView shieldEffect = combat.attachedEffects().stream()
                .filter(e -> "102362_2".equals(e.definitionId())).findFirst().orElseThrow();
        int packetId = combat.pendingDamagePackets().stream()
                .filter(p -> aliceActor.id().equals(p.targetMinionId())).findFirst().orElseThrow().packetId();
        f.game().input().receive(f.aliceExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(shieldEffect.id()).grantId("prevent").packetId(packetId).amount(1).build());
        drainEvents(f.game());
        assertThat(aliceActor.blood()).isEqualTo(4);
    }

    @Test
    void morbidityMovesBloodReturnsAfterCombatAndIncreasesOpposingCombatCardCostAtSuperior() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, "Death and the Soul", Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR));

        View morbidity = addHandCard(f.game(), f.alice(), "102332", 0);
        View skinOfSteel = addHandCard(f.game(), f.bob(), "101792", 0); // normally 1 blood -> 2 blood under [THA] Morbidity

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        playCombatCard(f, f.alice(), aliceActor, morbidity, "102332_2");

        // Moved 2 blood from Bob (5 -> 3) onto Morbidity in play
        assertThat(bobDefender.blood()).isEqualTo(3);
        assertThat(morbidity.region()).isEqualTo(Region.IN_PLAY);
        assertThat(morbidity.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        passBothCombatImpulses(f, combat); // -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // -> CHOOSE_STRIKES

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        // Bob plays Skin of Steel (1 base + 1 Morbidity surcharge = 2 blood: 3 -> 1)
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        ensureImpulse(f, combat, f.bob().id());
        playCombatCard(f, f.bob(), bobDefender, skinOfSteel, "101792");
        assertThat(bobDefender.blood()).isEqualTo(1);

        passBothCombatImpulses(f, combat); // -> GAIN_ADDITIONAL_STRIKE (Bob takes 1N -> 0 blood)
        assertThat(bobDefender.blood()).isEqualTo(0);

        passBothCombatImpulses(f, combat); // -> PRESS
        passBothCombatImpulses(f, combat); // -> END_OF_ROUND
        passBothCombatImpulses(f, combat); // -> END_OF_COMBAT
        passBothCombatImpulses(f, combat); // -> combat ends: Morbidity returns 2 blood to Bob (0 -> 2) and burns
        assertThat(bobDefender.blood()).isEqualTo(2);
        assertThat(morbidity.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void wallOfFilthAttachesAndBurnsToPreventDamage() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, "Caine", Map.of(
                Disciplines.PROTEAN, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of(
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));

        View wall = addHandCard(f.game(), f.alice(), "102347", 0);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        playCombatCard(f, f.alice(), aliceActor, wall, "102347_2");
        assertThat(wall.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceActor.attachedViews()).extracting(View::id).contains(wall.id());

        passBothCombatImpulses(f, combat); // -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // -> CHOOSE_STRIKES

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        // Burn Wall of Filth to attach prevention effect, then prevent 1 damage
        playCombatCard(f, f.alice(), aliceActor, wall, "102347:burn");
        assertThat(wall.region()).isEqualTo(Region.ASH_HEAP);
        CombatEffectView wallPrevent = combat.attachedEffects().stream()
                .filter(e -> "102347:prevent_sup".equals(e.definitionId())).findFirst().orElseThrow();
        int packetId = combat.pendingDamagePackets().stream()
                .filter(p -> aliceActor.id().equals(p.targetMinionId())).findFirst().orElseThrow().packetId();
        ensureImpulse(f, combat, f.alice().id());
        f.game().input().receive(f.aliceExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(wallPrevent.id()).grantId("prevent").packetId(packetId).amount(1).build());
        drainEvents(f.game());
        assertThat(aliceActor.blood()).isEqualTo(5);
    }

    @Test
    void pulledFangsAttachesAtEndOfRoundInflictsOneDamageBlocksHuntAndBurnsAfterTwoActions() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, null, Map.of(
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of());
        MinionView bobHelper = addVampire(f.game(), f.bob(), 5, 4, null, null, Map.of());

        View pulledFangs = addHandCard(f.game(), f.alice(), "101515", 0);
        View tornSignpost = addHandCard(f.game(), f.alice(), "101993", 1);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 2);
        passBothCombatImpulses(f, combat); // -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // -> BEFORE_STRIKES
        playCombatCard(f, f.alice(), aliceActor, tornSignpost, "101993"); // +1 strength -> 2N vs Bob's 1N
        passBothCombatImpulses(f, combat); // -> CHOOSE_STRIKES

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        passBothCombatImpulses(f, combat); // -> GAIN_ADDITIONAL_STRIKE (Bob took 2 damage -> 3 blood)
        passBothCombatImpulses(f, combat); // -> PRESS
        passBothCombatImpulses(f, combat); // -> END_OF_ROUND

        // Play Pulled Fangs at END_OF_ROUND: attaches to Bob and inflicts 1 damage (3 -> 2)
        playCombatCard(f, f.alice(), aliceActor, pulledFangs, "101515");
        assertThat(pulledFangs.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobDefender.attachedViews()).extracting(View::id).contains(pulledFangs.id());
        assertThat(bobDefender.blood()).isEqualTo(2);

        passBothCombatImpulses(f, combat); // -> END_OF_COMBAT
        passBothCombatImpulses(f, combat); // -> combat finishes
        drainEvents(f.game());

        // Attached vampire cannot hunt
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                    .gameId(f.game().id()).playerId(f.bob().id())
                    .actionId(StandardGameActions.HUNT).subjectId(bobDefender.id()).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);

        // Two +1 stealth actions burn Pulled Fangs (first by bobDefender, second by bobHelper)
        for (MinionView actor : new MinionView[] { bobDefender, bobHelper }) {
            f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                    .gameId(f.game().id()).playerId(f.bob().id())
                    .actionId("101515:burn").subjectId(actor.id()).providerId(pulledFangs.id()).build());
            drainEvents(f.game());
            passAllCancelPriority(f.game());
            f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drainEvents(f.game());
            f.game().input().receive(f.aliceExtId(), DeclineBlocks.builder()
                    .gameId(f.game().id()).playerId(f.alice().id()).build());
            drainEvents(f.game());
            f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drainEvents(f.game());
            f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(f.alice().id()).build());
            drainEvents(f.game());
        }
        assertThat(pulledFangs.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void martyrsResiliencePreventsDamageFromNonCombatantAndScalesWithBurnedBloodAtSuperior() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, null, Map.of());
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of());
        MinionView bobSupporter = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of(
                Disciplines.AUSPEX, DisciplineLevel.SUPERIOR,
                Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR));

        View martyrs = addHandCard(f.game(), f.bob(), "101175", 0);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 0);
        passBothCombatImpulses(f, combat); // -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // -> CHOOSE_STRIKES

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        ensureImpulse(f, combat, f.bob().id());

        // Unlocked non-combatant bobSupporter plays [AUS][FOR] Martyr's Resilience, burns 0 blood -> prevents 1 damage
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("101175_2").subjectId(bobSupporter.id()).providerId(martyrs.id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.BLOOD_TO_BURN).value("0").build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());

        assertThat(bobDefender.blood()).isEqualTo(5); // 1N completely prevented
    }

    @Test
    void contrabandEquipsNonUniqueEquipmentAndAllowsHalfBloodPaymentAtSuperior() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, "Ravnos", null, Map.of(
                Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of());

        View contraband = addHandCard(f.game(), f.alice(), "102352", 0);
        View magnum = addHandCard(f.game(), f.alice(), "100001", 1); // .44 Magnum: poolCost 2, non-unique

        startRushCombat(f, aliceActor, bobDefender, 2);

        // [OBF] Contraband equips .44 Magnum (poolCost 2) and pays 1 with blood (half rounded down) + 1 pool
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("102352_2").subjectId(aliceActor.id()).providerId(contraband.id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.EQUIPMENT_CARD).value(magnum.id().toString()).build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.BLOOD_TO_BURN).value("1").build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());

        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceActor.attachedViews()).extracting(View::id).contains(magnum.id());
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(f.alice().pool()).isEqualTo(19);
    }
}
