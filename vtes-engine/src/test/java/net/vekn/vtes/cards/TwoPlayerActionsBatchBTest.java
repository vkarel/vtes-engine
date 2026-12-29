package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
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
 * End-to-end tests for Batch B of the 2-Player allowed Action cards.
 */
class TwoPlayerActionsBatchBTest {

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
                "100515", // Deep Song
                "100726", // Fiendish Tongue
                "101495", // Propaganda
                "101984", // Tier of Souls
                "102213", // Creeping Sabotage
                "102293", // Bone Shambler (Ally)
                "102309", // Abuse of Power
                "102310", // Augury of Doom
                "102333", // Pillars Fall
                "102356", // Hunting the Beast
                "102358", // Phantasmagoria
                "200022", // Agrippina (Nosferatu)
                "200100", // Ankla Hotep (Ravnos, PRE)
                "201512", // America Johnson (Tzimisce, Sabbat)
                "201576", // Aline Gadeke (Anarch Brujah)
                "201635", // Adelino Da Silva (pre)
                "201663", // Abaddon (Salubri, AUS)
                "201702", // Marcos Belegrad (Prince, PRE)
                "201711", // Braden White
                "201733", // Aaradhya (ANI, PRE)
                "201738", // Algirdas (Path of Caine, ANI)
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
        if (region == Region.HAND) {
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

    private void passAllActionImpulse(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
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
            } else if (current.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT && current.blockingMinionId().isPresent()) {
                if (impulse.equals(current.actingPlayerId()) && current.intercept() >= current.stealth()) {
                    game.input().receive(ext, net.vekn.vtes.messages.DeclareBlocked.builder()
                            .gameId(game.id()).playerId(impulse).build());
                } else if (current.canPlayerCeaseBlock(impulse)) {
                    game.input().receive(ext, net.vekn.vtes.messages.CeaseBlock.builder()
                            .gameId(game.id()).playerId(impulse).build());
                } else {
                    game.input().receive(ext, PassActionImpulse.builder()
                            .gameId(game.id()).playerId(impulse).build());
                }
            } else {
                game.input().receive(ext, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(impulse).build());
            }
            drain(game);
        }
    }

    private List<GameActionDefinition> usableDefinitions(Game game, View provider, View subject) {
        return provider.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> card.gameActions(game)
                        .filter(def -> def.isAssignable(game, subject) && def.isUsable(game, provider, subject))
                        .toList())
                .orElse(List.of());
    }

    @Test
    void deepSongBleedsAtInferiorAndLocksTargetAsActingMinionAtSuperior() {
        TwoPlayerFixture f = createFixture("201738", "201711"); // Algirdas (ANI)
        View ds1 = createCard(f.game(), f.alice(), "100515", Region.HAND);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), ds1, f.aliceVamp());
        assertThat(defs).hasSize(2);

        // [ani]: bleed +1 (total 2)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(0).id())
                .subjectId(f.aliceVamp().id()).providerId(ds1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);

        // [ANI]: enter combat with and lock bobVamp, bobVamp is actingMinion in combat
        f.aliceVamp().set(Attributes.LOCKED, false);
        View ds2 = createCard(f.game(), f.alice(), "100515", Region.HAND);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), ds2, f.aliceVamp()).get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(ds2.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        CombatView combat = f.game().view().currentCombat().orElseThrow();
        assertThat(combat.actingMinionId()).isEqualTo(f.bobVamp().id());
        assertThat(combat.defendingMinionId()).isEqualTo(f.aliceVamp().id());
    }

    @Test
    void fiendishTongueReducesAnarchInterceptAndLetsTzimisceUnlockInDiscardPhase() {
        TwoPlayerFixture f = createFixture("201512", "201576"); // America Johnson (Tzimisce, Sabbat), Aline (Anarch)
        f.aliceVamp().set(Attributes.STEALTH, 1);
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        View ft = createCard(f.game(), f.alice(), "100726", Region.HAND);

        List<GameActionDefinition> defs = usableDefinitions(f.game(), ft, f.aliceVamp());
        assertThat(defs).hasSize(1);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(ft.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Anarch declares block, but Anarch gets -1 intercept (1 - 1 = 0)
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.intercept()).isEqualTo(0);

        // Block fails when impulse passes -> bleed resolves for 2 pool
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
        assertThat(f.aliceVamp().optionalBoolean(Attributes.FIENDISH_TONGUE_UNLOCK_READY, false)).isTrue();
        assertThat(f.aliceVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Enter DISCARD phase -> Tzimisce burns 1 blood to unlock
        f.game().view().set(Attributes.PHASE, Phase.DISCARD);
        f.game().view().set(Attributes.GAME_WINDOW, GameWindow.DISCARD_PHASE);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.FIENDISH_TONGUE_UNLOCK)
                .subjectId(f.aliceVamp().id()).build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void propagandaForbidsTitledBlockersAndSuperiorPromptsTargetToLockMinion() {
        TwoPlayerFixture f = createFixture("201702", "201702"); // Marcos (PRE, Prince)
        View bobUntiled = createMinion(f.game(), f.bob(), "201711", Region.READY, 4);
        View prop = createCard(f.game(), f.alice(), "101495", Region.HAND);

        List<GameActionDefinition> defs = usableDefinitions(f.game(), prop, f.aliceVamp());
        assertThat(defs).hasSize(2);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(prop.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Bob passes Alice's impulse, then tries to block with titled bobVamp -> rejected
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);

        // Pass impulses -> Propaganda resolves: 2 bleed + prompt Bob to lock a ready unlocked minion
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
        assertThat(f.game().view().currentGameAction()).isPresent();
        assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.PROPAGANDA_LOCK_MINION);

        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(bobUntiled.id().toString()).build());
        drain(f.game());

        assertThat(bobUntiled.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().view().currentGameAction()).isEmpty();
        assertThat(f.game().view().currentAction()).isEmpty();
    }

    @Test
    void tierOfSoulsStealsBloodOrLifeAndAttachesForPlusOneBleedVsPrey() {
        TwoPlayerFixture f = createFixture("201733", "201711"); // Aaradhya (ANI, cap 10)
        f.aliceVamp().set(Attributes.BLOOD, 4);
        View tos = createCard(f.game(), f.alice(), "101984", Region.HAND);

        List<GameActionDefinition> defs = usableDefinitions(f.game(), tos, f.aliceVamp());
        assertThat(defs).hasSize(2);

        // [ANI]: steal 1 blood from bobVamp and attach Tier of Souls
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(tos.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(tos.region()).isEqualTo(Region.IN_PLAY);
        assertThat(tos.attachedToId()).contains(f.aliceVamp().id());

        // Bleed prey with +1 bleed from Tier of Souls (Aaradhya has 2 base bleed -> total 3)
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(27);
    }

    @Test
    void creepingSabotageCostsXBloodAndBurnsPreyPoolInUnlock() {
        TwoPlayerFixture f = createFixture("200022", "201711"); // Agrippina (Nosferatu)
        View cs1 = createCard(f.game(), f.alice(), "102213", Region.HAND);

        // First copy costs X = 0 blood
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), cs1, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(cs1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(cs1.region()).isEqualTo(Region.IN_PLAY);

        // Second copy costs X = 1 blood
        f.aliceVamp().set(Attributes.LOCKED, false);
        View cs2 = createCard(f.game(), f.alice(), "102213", Region.HAND);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), cs2, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(cs2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // UNLOCK phase for Alice -> 2 mandatory Creeping Sabotage actions burn 1 pool each from Bob (30 -> 28)
        f.game().view().setActivePlayer(f.alice().id());
        f.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drain(f.game());
        assertThat(f.game().view().canEndCurrentPhase()).isFalse();
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("102213:unlock_burn")
                .subjectId(f.alice().id()).providerId(cs1.id()).build());
        drain(f.game());
        assertThat(f.game().view().canEndCurrentPhase()).isFalse();
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("102213:unlock_burn")
                .subjectId(f.alice().id()).providerId(cs2.id()).build());
        drain(f.game());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
        assertThat(f.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void abuseOfPowerBurnsOpposingControllerPoolWhenOnlyOneCombatantIsReady() {
        TwoPlayerFixture f = createFixture("201738", "201711"); // Algirdas (Path of Caine)
        View aop = createCard(f.game(), f.alice(), "102309", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), aop, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(aop.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        f.bobVamp().moveTo(Region.TORPOR);
        f.game().queue().push(Events.resumeActionAfterCombat(combat.id(), null));
        drain(f.game());

        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(29);
    }

    @Test
    void auguryOfDoomBurnsPoolPerTorporVampireAndBurnsWhenPreyHasNone() {
        TwoPlayerFixture f = createFixture("201738", "201711"); // Algirdas (Path of Caine)
        View bobTorpor = createMinion(f.game(), f.bob(), "201635", Region.TORPOR, 0);
        View augury = createCard(f.game(), f.alice(), "102310", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), augury, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(augury.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(augury.region()).isEqualTo(Region.IN_PLAY);

        // Bob's unlock phase -> mandatory Augury of Doom action burns 1 pool for bobTorpor
        f.game().view().setActivePlayer(f.bob().id());
        f.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drain(f.game());
        assertThat(f.game().view().canEndCurrentPhase()).isFalse();
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("102310:prey_unlock_burn")
                .subjectId(f.bob().id()).providerId(augury.id()).build());
        drain(f.game());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(29);
        assertThat(f.game().view().canEndCurrentPhase()).isTrue();
        assertThat(augury.region()).isEqualTo(Region.IN_PLAY);

        // Once Bob has no vampires in torpor, checkGameState burns Augury of Doom
        bobTorpor.moveTo(Region.READY);
        f.game().queue().push(Events.checkGameState());
        drain(f.game());
        assertThat(augury.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void pillarsFallAttachesAtCombatEndWhenOpposingVampireNotReady() {
        TwoPlayerFixture f = createFixture("201738", "201711"); // Algirdas (Path of Caine)
        View pf = createCard(f.game(), f.alice(), "102333", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), pf, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(pf.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        f.bobVamp().moveTo(Region.TORPOR);
        f.game().queue().push(Events.resumeActionAfterCombat(combat.id(), null));
        drain(f.game());
        // Pillars Fall offers an optional post-combat follow-up prompt to attach.
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.OPTION).value("ATTACH").build());
        drain(f.game());

        assertThat(pf.region()).isEqualTo(Region.IN_PLAY);
        assertThat(pf.attachedToId()).contains(f.aliceVamp().id());
        assertThat(f.aliceVamp().integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
    }

    @Test
    void huntingTheBeastSuperiorPromptsToAddTwoBloodToUncontrolledSalubri() {
        TwoPlayerFixture f = createFixture("201663", "201711"); // Abaddon (Salubri, AUS)
        View uncontrolledSalubri = createMinion(f.game(), f.alice(), "201663", Region.UNCONTROLLED, 1);
        View htb = createCard(f.game(), f.alice(), "102356", Region.HAND);

        List<GameActionDefinition> defs = usableDefinitions(f.game(), htb, f.aliceVamp());
        assertThat(defs).hasSize(2);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(htb.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        f.bobVamp().moveTo(Region.TORPOR);
        f.game().queue().push(Events.resumeActionAfterCombat(combat.id(), null));
        drain(f.game());

        assertThat(f.game().view().currentGameAction()).isPresent();
        assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.HUNTING_THE_BEAST_ADD_BLOOD);

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(uncontrolledSalubri.id().toString()).build());
        drain(f.game());

        assertThat(uncontrolledSalubri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void phantasmagoriaGivesMinusOneStealthAndSuperiorBurnsBloodWhenBlocked() {
        TwoPlayerFixture f = createFixture("200100", "201711"); // Ankla Hotep (Ravnos, PRE)
        View ph = createCard(f.game(), f.alice(), "102358", Region.HAND);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), ph, f.aliceVamp());
        assertThat(defs).hasSize(2);

        // [PRE]: attach to bobVamp
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(ph.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(ph.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ph.attachedToId()).contains(f.bobVamp().id());
        assertThat(f.bobVamp().integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        // Bob's turn: bobVamp bleeds and Alice blocks with aliceVamp -> bobVamp burns 1 blood before combat
        f.game().view().setActivePlayer(f.bob().id());
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.bobVamp().set(Attributes.BLOOD, 4);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.bobVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).minionId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.bob(), f.alice());

        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.game().view().currentCombat()).isPresent();
    }
}
