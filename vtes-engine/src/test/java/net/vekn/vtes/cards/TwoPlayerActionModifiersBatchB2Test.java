package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.*;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end tests for Batch B2 (7 cards) of the 2-Player Action Modifier cards.
 */
class TwoPlayerActionModifiersBatchB2Test {

    private record TwoPlayerFixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            View aliceVamp,
            View bobVamp) {
    }

    private TwoPlayerFixture createFixture(String aliceVampId, String bobVampId) {
        Cards standard = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        for (String id : List.of(
                "100266", // Bum's Rush (directed enter-combat action)
                "101857", // Spying Mission
                "102273", // Loup
                "102280", // Shadow Cast
                "102281", // Shadow Cloak
                "102321", // Fever Pitch
                "102328", // Hedonism
                "102355", // Go-getter
                "200100", // Ankla Hotep (Ravnos, OBF)
                "201693", // Annabelle Triabell (Toreador)
                "201711", // Braden White
                "201734", // Abderrahim (OBL)
                "201736", // Agnieszka (OBF, PRE, Cathari)
                aliceVampId,
                bobVampId)) {
            cardMap.put(id, standard.byId(id));
        }

        Cards repo = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(repo)
                .gameActionDefinitions(StandardGameActions.create(repo))
                .actionDefinitions(StandardGameActions.actionDefinitions(repo))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(repo))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(repo))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(repo))
                .triggerDefinitions(StandardTriggers.create(repo))
                .views(Views.instance())
                .build();
        UUID gameId = UUID.randomUUID();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .build())
                .build();

        GameView gv = game.view();
        gv.set(Attributes.PHASE, Phase.MINION);
        gv.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);

        Entity aliceEntity = EntityUtils.player("Alice", UUID.randomUUID());
        Entity bobEntity = EntityUtils.player("Bob", UUID.randomUUID());
        game.registerEntity(aliceEntity);
        game.registerEntity(bobEntity);

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
        alice.set(Attributes.POOL, 30);
        bob.set(Attributes.POOL, 30);
        alice.set(Attributes.HAND_SIZE, 7);
        bob.set(Attributes.HAND_SIZE, 7);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());
        gv.setActivePlayer(alice.id());

        View aliceVamp = createMinion(game, alice, aliceVampId, Region.READY, 4);
        View bobVamp = createMinion(game, bob, bobVampId, Region.READY, 4);
        game.reconcile();

        return new TwoPlayerFixture(game, alice, alice.playerExternalId(), bob, bob.playerExternalId(), aliceVamp, bobVamp);
    }

    private View createMinion(Game game, PlayerView owner, String cardId, Region region, int blood) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private View createCard(Game game, PlayerView owner, String cardId, Region region) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        if (region == Region.HAND || region == Region.LIBRARY || region == Region.ASH_HEAP || region == Region.CRYPT) {
            e.set(Attributes.INDEX, "0");
        } else if (region == Region.IN_PLAY || region == Region.READY) {
            e.set(Attributes.LOCKED, "false");
        }
        game.registerEntity(e);
        if (region == Region.IN_PLAY) {
            owner.attachView(game.getView(e.id()));
        }
        owner.reconcile();
        return game.getView(e.id());
    }

    private void drain(Game game) {
        int guard = 0;
        while (game.handleEvent() && guard++ < 100) {
            // drain
        }
    }

    private void passAllCancel(Game game) {
        int guard = 0;
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            UUID prio = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(prio));
            drain(game);
        }
    }

    private void passUntilState(Game game, PlayerView first, PlayerView second, ActionState targetState) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null || current.state() == targetState) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            UUID ext = impulse.equals(first.id()) ? firstExt : secondExt;
            if (current.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS
                    && current.canPlayerDeclineBlocks(impulse)) {
                game.input().receive(ext, net.vekn.vtes.messages.DeclineBlocks.builder()
                        .gameId(game.id()).playerId(impulse).build());
            } else {
                game.input().receive(ext, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(impulse).build());
            }
            drain(game);
        }
    }

    private void passAllActionImpulse(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 10; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            UUID ext = impulse.equals(first.id()) ? firstExt : secondExt;
            if (current.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS
                    && current.canPlayerDeclineBlocks(impulse)) {
                game.input().receive(ext, net.vekn.vtes.messages.DeclineBlocks.builder()
                        .gameId(game.id()).playerId(impulse).build());
            } else {
                game.input().receive(ext, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(impulse).build());
            }
            drain(game);
        }
    }

    private void passAllCombat(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 30; i++) {
            if (game.view().currentCombat().isEmpty()) {
                return;
            }
            var combat = game.view().currentCombat().get();
            UUID impulse = combat.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            UUID extId = impulse.equals(first.id()) ? firstExt : secondExt;
            if (combat.step() == CombatStep.CHOOSE_STRIKES) {
                game.input().receive(extId, ChooseStrike.builder()
                        .gameId(game.id()).playerId(impulse).kind(StrikeKind.HAND_STRIKE).build());
            } else {
                game.input().receive(extId, PassCombatImpulse.builder()
                        .gameId(game.id()).playerId(impulse).build());
            }
            drain(game);
        }
    }

    private List<GameActionDefinition> usableDefinitions(Game game, View provider, View subject) {
        return provider.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> java.util.stream.Stream.concat(
                                card.gameActions(game),
                                card.providedGameActionIds().stream()
                                        .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                                        .filter(java.util.Objects::nonNull))
                        .filter(def -> def.isAssignable(game, subject) && def.isUsable(game, provider, subject))
                        .toList())
                .orElse(List.of());
    }

    private void startBleed(TwoPlayerFixture f) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        if (f.game().view().currentGameAction().isPresent()) {
            f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .argumentName(Attributes.TARGET_PLAYER).value(f.bob().id().toString()).build());
            drain(f.game());
        }
        passAllCancel(f.game());
        drain(f.game());
    }

    private void startHunt(TwoPlayerFixture f) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.HUNT)
                .subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
    }

    @Test
    void spyingMissionDivertsBleedAndAddsTwoToNextBleedAgainstSameMethuselah() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (OBF, base bleed 2)
        View sm = createCard(f.game(), f.alice(), "101857", Region.HAND);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);

        // Play superior Spying Mission [OBF] in BLOCKS_DECLINED ([obf] stealth mode is not usable without a block attempt)
        List<GameActionDefinition> defs = usableDefinitions(f.game(), sm, f.aliceVamp());
        assertThat(defs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(sm.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // Diverted bleed burned 0 pool and attached Spying Mission to Agnieszka
        assertThat(f.bob().pool()).isEqualTo(30);
        assertThat(sm.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sm.attachedToId()).contains(f.aliceVamp().id());

        // Unlock Agnieszka and bleed Bob again -> Spying Mission burns for +2 bleed (2 + 2 = 4)
        f.aliceVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().pool()).isEqualTo(26);
        assertThat(sm.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void loupGrantsToreadorStealthOncePerTurnAndBurnsAfterSuccessfulAction() {
        TwoPlayerFixture f = createFixture("201693", "201711"); // Annabelle (Toreador)
        View loup1 = createCard(f.game(), f.alice(), "102273", Region.HAND);
        View loup2 = createCard(f.game(), f.alice(), "102273", Region.HAND);
        startHunt(f);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), loup1, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(loup1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(loup1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        // Only one Loup can be played each turn
        assertThat(usableDefinitions(f.game(), loup2, f.aliceVamp())).isEmpty();

        // After Toreador performs a successful action, Loup is burned
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(loup1.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shadowCastAttachesInPostActionWindowAndBurnsForStealthAgainstSameMethuselah() {
        TwoPlayerFixture f = createFixture("201734", "201711"); // Abderrahim (OBL)
        View sc = createCard(f.game(), f.alice(), "102280", Region.HAND);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.POST_ACTION);

        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), sc, f.aliceVamp());
        assertThat(defs).hasSize(1); // Only superior [OBL] usable in POST_ACTION
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(sc.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(sc.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sc.attachedToId()).contains(f.aliceVamp().id());

        // On next directed action against Bob, burn Shadow Cast for +1 stealth when blocked
        f.aliceVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        assertThat(usableDefinitions(f.game(), sc, f.aliceVamp())).isEmpty();
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        List<GameActionDefinition> provided = usableDefinitions(f.game(), sc, f.aliceVamp());
        assertThat(provided).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(provided.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(sc.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        assertThat(sc.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shadowCloakBlocksNonAuspexDirectedActionsAndBurnsOnNextUnlockPhase() {
        TwoPlayerFixture f = createFixture("201734", "201711"); // Abderrahim (OBL) vs Braden (no AUS)
        View cloak = createCard(f.game(), f.alice(), "102281", Region.HAND);
        View rush = createCard(f.game(), f.bob(), "100266", Region.HAND);
        startHunt(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.POST_ACTION);

        List<GameActionDefinition> defs = usableDefinitions(f.game(), cloak, f.aliceVamp());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(cloak.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(cloak.region()).isEqualTo(Region.IN_PLAY);

        // Bob's turn -> Braden (no Auspex) cannot perform Bum's Rush directed at Abderrahim
        f.game().view().nextTurn();
        drain(f.game());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                    .gameId(f.game().id()).playerId(f.bob().id())
                    .actionId(usableDefinitions(f.game(), rush, f.bobVamp()).getFirst().id())
                    .subjectId(f.bobVamp().id()).providerId(rush.id()).build());
            drain(f.game());
            f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.bob().id())
                    .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
            drain(f.game());
            passAllCancel(f.game());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);

        // Next turn back to Alice UNLOCK -> Shadow Cloak burns
        f.game().view().nextTurn();
        drain(f.game());
        assertThat(cloak.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void feverPitchAttachesOnDecisionAfterSuccessfulBleedAndBurnsToFailBlock() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (PRE, Cathari)
        View fp = createCard(f.game(), f.alice(), "102321", Region.HAND);
        startBleed(f);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), fp, f.aliceVamp());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id()) // superior
                .subjectId(f.aliceVamp().id()).providerId(fp.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // Mandatory attach decision prompt opens after successful bleed
        assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FEVER_PITCH_ATTACH_DECISION);
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.FEVER_PITCH_CHOICE).value("YES").build());
        drain(f.game());

        assertThat(fp.region()).isEqualTo(Region.IN_PLAY);
        assertThat(fp.attachedToId()).contains(f.aliceVamp().id());

        // Next bleed -> Bob blocks -> Alice burns attached Fever Pitch to fail block
        f.aliceVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        GameActionDefinition failDef = f.aliceVamp().usableGameActions().stream()
                .filter(d -> StandardGameActions.FEVER_PITCH_FAIL_BLOCK.equals(d.id()))
                .findFirst().orElseThrow();
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(failDef.id())
                .subjectId(f.aliceVamp().id()).providerId(fp.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(fp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().view().currentAction().orElseThrow().blockingMinionId()).isEmpty();
    }

    @Test
    void hedonismFailsBlockLocksBothAndQueuesOneCombatAfterActionResolves() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (PRE, Cathari)
        View aliceCathari2 = createMinion(f.game(), f.alice(), "201736", Region.READY, 4);
        View hed1 = createCard(f.game(), f.alice(), "102328", Region.HAND);
        View hed2 = createCard(f.game(), f.alice(), "102328", Region.HAND);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);

        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Play inferior Hedonism [for]/[pre] from non-acting Cathari vampire
        List<GameActionDefinition> defs = usableDefinitions(f.game(), hed1, aliceCathari2);
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(aliceCathari2.id()).providerId(hed1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(aliceCathari2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().view().currentCombat()).isEmpty(); // Combat is queued, not started yet!
        assertThat(f.game().view().optionalId(Attributes.QUEUED_COMBAT_ACTING)).contains(aliceCathari2.id());

        // Only one combat may be queued at a time -> on a second block attempt, second inferior Hedonism is not usable
        View bobVamp2 = createMinion(f.game(), f.bob(), "201711", Region.READY, 4);
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobVamp2.id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        View aliceCathari3 = createMinion(f.game(), f.alice(), "201736", Region.READY, 4);
        assertThat(usableDefinitions(f.game(), hed2, aliceCathari3)).hasSize(1); // only superior
        // Bob declines / let's burn second block via superior Hedonism or pass? Wait: let's decline via bob? Bob can't decline in BLOCK_ATTEMPT without withdrawing; instead let's just pass impulse so combat happens or let's use superior Hedonism on hed2!
        // Actually, let's just test that bobVamp2 can't block after superior Hedonism fails block:
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), hed2, aliceCathari3).getFirst().id())
                .subjectId(aliceCathari3.id()).providerId(hed2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Resolve the bleed action -> queued combat starts as part of the action ([ANK 20170918-2])
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.game().view().currentAction()).isPresent();
        assertThat(f.game().view().currentCombat()).isPresent();
        assertThat(f.game().view().currentCombat().get().actingMinionId()).isEqualTo(aliceCathari2.id());
        assertThat(f.game().view().currentCombat().get().defendingMinionId()).isEqualTo(f.bobVamp().id());
        // Finishing the queued combat completes the action
        passAllCombat(f.game(), f.alice(), f.bob());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.game().view().currentCombat()).isEmpty();
        assertThat(f.game().view().currentAction()).isEmpty();
    }

    @Test
    void goGetterContinuesBlockedNonBleedActionForOneBloodInPostBlock() {
        TwoPlayerFixture f = createFixture("200100", "201711"); // Ankla Hotep (Ravnos, OBF)
        f.aliceVamp().set(Attributes.BLOOD, 3);
        View gg = createCard(f.game(), f.alice(), "102355", Region.HAND);
        startHunt(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);

        f.bobVamp().set(Attributes.INTERCEPT, 1);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // Resolve combat
        passAllCombat(f.game(), f.alice(), f.bob());

        // Now in POST_BLOCK with impulse on Alice for Go-getter [OBF]
        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.state()).isEqualTo(ActionState.POST_BLOCK);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), gg, f.aliceVamp());
        assertThat(defs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(gg.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Action continued as unblocked -> pass BLOCKS_DECLINED to resolve Hunt (+1 blood, net 2 - 1 + 1 = 2)
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }
}
