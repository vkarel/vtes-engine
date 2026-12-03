package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end tests for Batch A of the 2-Player allowed Action cards.
 */
class TwoPlayerActionsBatchATest {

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
                "100135", // The Barrens (Location)
                "100652", // Entrancement
                "100703", // Far Mastery
                "100727", // Fifth Tradition: Hospitality
                "100747", // Fleetness
                "100782", // Fourth Tradition: The Accounting
                "101613", // Restoration
                "101632", // Rewilding
                "102229", // Line Brawl
                "102293", // Bone Shambler (Ally)
                "102306", // Umbrous Clutch
                "102360", // Szlachta Assistant (Retainer)
                "200001", // Aabbt Kindred (pre, cap 4)
                "200015", // Adri, The Seeker (for, cap 2)
                "200077", // Anastasia Grey (Gangrel, cap 3)
                "201576", // Aline Gadeke (Anarch Brujah, cel/POT/PRE, cap 7)
                "201635", // Adelino Da Silva (cel/pot/pre, cap 5)
                "201702", // Marcos Belegrad (Prince, CEL/PRE, cap 8)
                "201710", // Azucena (DOM/OBL, cap 5)
                "201711", // Braden White (dom/obl/pot, cap 4)
                "201725", // Mother Anja Giovanni (dom/OBL/FOR, cap 8)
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
            if (impulse.equals(first.id())) {
                game.input().receive(firstExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(first.id()).build());
            } else {
                game.input().receive(secondExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(second.id()).build());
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
    void entrancementBleedsAtInferiorAndStealsAllyAtSuperior() {
        TwoPlayerFixture f = createFixture("201635", "201711"); // Adelino (pre)
        View entrancement1 = createCard(f.game(), f.alice(), "100652", Region.HAND);

        // Inferior [pre]: bleed with +1 bleed (total 2)
        List<GameActionDefinition> infDefs = usableDefinitions(f.game(), entrancement1, f.aliceVamp());
        assertThat(infDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(infDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(entrancement1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);

        // Superior [PRE]: unlock & switch to Marcos Belegrad (PRE), steal Bob's ally
        f.aliceVamp().set(Attributes.LOCKED, false);
        View marcos = createMinion(f.game(), f.alice(), "201702", Region.READY, 4);
        View bobAlly = createCard(f.game(), f.bob(), "102293", Region.READY);
        bobAlly.set(Attributes.LIFE, 3);
        View entrancement2 = createCard(f.game(), f.alice(), "100652", Region.HAND);

        List<GameActionDefinition> supDefs = usableDefinitions(f.game(), entrancement2, marcos);
        assertThat(supDefs).hasSize(2);
        GameActionDefinition supDef = supDefs.get(1);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(supDef.id())
                .subjectId(marcos.id()).providerId(entrancement2.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobAlly.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.isDirected()).isTrue();
        assertThat(action.stealth()).isEqualTo(1);

        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(bobAlly.controllerId()).isEqualTo(f.alice().id());
        assertThat(bobAlly.region()).isEqualTo(Region.READY);
        assertThat(bobAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }

    @Test
    void farMasteryStealsRetainerDirectedOrUndirectedAndStealsAllyAtSuperior() {
        TwoPlayerFixture f = createFixture("201711", "201710"); // Braden (dom), Azucena (DOM)

        // 1) Own other vampire has a retainer -> [dom] is UNDIRECTED
        View aliceOtherVamp = createMinion(f.game(), f.alice(), "201725", Region.READY, 4);
        View ownRetainer = createCard(f.game(), f.alice(), "102360", Region.IN_PLAY);
        ownRetainer.set(Attributes.LIFE, 2);
        aliceOtherVamp.attachView(ownRetainer);

        View fm1 = createCard(f.game(), f.alice(), "100703", Region.HAND);
        List<GameActionDefinition> infDefs = usableDefinitions(f.game(), fm1, f.aliceVamp());
        assertThat(infDefs).hasSize(1);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(infDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(fm1.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(ownRetainer.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView action1 = f.game().view().currentAction().orElseThrow();
        assertThat(action1.isDirected()).isFalse();
        assertThat(action1.stealth()).isEqualTo(1);
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(ownRetainer.attachedToId()).contains(f.aliceVamp().id());
        assertThat(ownRetainer.controllerId()).isEqualTo(f.alice().id());

        // 2) Opponent vampire has a retainer -> [dom] is DIRECTED
        View bobRetainer = createCard(f.game(), f.bob(), "102360", Region.IN_PLAY);
        bobRetainer.set(Attributes.LIFE, 2);
        f.bobVamp().attachView(bobRetainer);
        f.aliceVamp().set(Attributes.LOCKED, false);
        View fm2 = createCard(f.game(), f.alice(), "100703", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), fm2, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(fm2.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(bobRetainer.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView action2 = f.game().view().currentAction().orElseThrow();
        assertThat(action2.isDirected()).isTrue();
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(bobRetainer.attachedToId()).contains(f.aliceVamp().id());
        assertThat(bobRetainer.controllerId()).isEqualTo(f.alice().id());

        // 3) Superior [DOM] steals Bob's ally
        View aliceDomSup = createMinion(f.game(), f.alice(), "201710", Region.READY, 4);
        View bobAlly = createCard(f.game(), f.bob(), "102293", Region.READY);
        View fm3 = createCard(f.game(), f.alice(), "100703", Region.HAND);
        List<GameActionDefinition> supDefs = usableDefinitions(f.game(), fm3, aliceDomSup);
        assertThat(supDefs).hasSize(2);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(supDefs.get(1).id())
                .subjectId(aliceDomSup.id()).providerId(fm3.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobAlly.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(bobAlly.controllerId()).isEqualTo(f.alice().id());
    }

    @Test
    void fifthTraditionHospitalityAddsFourBloodCappedAtCapacityToReadyOrTorporVampire() {
        TwoPlayerFixture f = createFixture("201702", "201711"); // Marcos (Prince), Braden (cap 4)
        View nonPrince = createMinion(f.game(), f.alice(), "201711", Region.READY, 4);
        View hosp = createCard(f.game(), f.alice(), "100727", Region.HAND);

        assertThat(usableDefinitions(f.game(), hosp, nonPrince)).isEmpty();
        List<GameActionDefinition> defs = usableDefinitions(f.game(), hosp, f.aliceVamp());
        assertThat(defs).hasSize(1);

        f.bobVamp().moveTo(Region.TORPOR);
        f.bobVamp().set(Attributes.BLOOD, 2); // cap 4 -> gains 2, capped at 4

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(hosp.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.isDirected()).isFalse();
        assertThat(action.stealth()).isEqualTo(1);
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void fleetnessBleedsAtInferiorAndEntersCombatWithLockedMinionAndManeuverAtSuperior() {
        TwoPlayerFixture f = createFixture("201635", "201711"); // Adelino (cel)
        View fl1 = createCard(f.game(), f.alice(), "100747", Region.HAND);

        List<GameActionDefinition> infDefs = usableDefinitions(f.game(), fl1, f.aliceVamp());
        assertThat(infDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(infDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(fl1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView bleedAction = f.game().view().currentAction().orElseThrow();
        assertThat(bleedAction.stealth()).isEqualTo(1);
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(29);

        // Superior [CEL]: requires locked target, grants maneuver carryover
        View marcos = createMinion(f.game(), f.alice(), "201702", Region.READY, 4);
        View fl2 = createCard(f.game(), f.alice(), "100747", Region.HAND);
        GameActionDefinition supDef = usableDefinitions(f.game(), fl2, marcos).get(1);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(supDef.id())
                .subjectId(marcos.id()).providerId(fl2.id()).build());
        drain(f.game());

        // Unlocked bobVamp must be rejected
        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);

        f.bobVamp().set(Attributes.LOCKED, true);
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.game().view().currentCombat()).isPresent();
        assertThat(f.game().view().currentCombat().orElseThrow().attachedEffects())
                .anyMatch(e -> "100747:maneuver".equals(e.definitionId()));
    }

    @Test
    void fourthTraditionAccountingAddsThreeBloodToYoungerUncontrolledVampire() {
        TwoPlayerFixture f = createFixture("201702", "201711"); // Marcos (Prince, cap 8)
        View younger = createMinion(f.game(), f.alice(), "200015", Region.UNCONTROLLED, 0);
        View fourth = createCard(f.game(), f.alice(), "100782", Region.HAND);

        List<GameActionDefinition> defs = usableDefinitions(f.game(), fourth, f.aliceVamp());
        assertThat(defs).hasSize(1);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(fourth.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(younger.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.isDirected()).isFalse();
        assertThat(action.stealth()).isEqualTo(1);
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(younger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void restorationGainsTwoOrThreeBloodCappedAtCapacity() {
        TwoPlayerFixture f = createFixture("200015", "201711"); // Adri (for, cap 2)
        f.aliceVamp().set(Attributes.BLOOD, 1);
        View r1 = createCard(f.game(), f.alice(), "101613", Region.HAND);

        List<GameActionDefinition> infDefs = usableDefinitions(f.game(), r1, f.aliceVamp());
        assertThat(infDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(infDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(r1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        View anja = createMinion(f.game(), f.alice(), "201725", Region.READY, 1); // FOR, cap 8
        View r2 = createCard(f.game(), f.alice(), "101613", Region.HAND);
        List<GameActionDefinition> supDefs = usableDefinitions(f.game(), r2, anja);
        assertThat(supDefs).hasSize(2);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(supDefs.get(1).id())
                .subjectId(anja.id()).providerId(r2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(anja.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void rewildingBurnsOpponentLocationAndTwoPool() {
        TwoPlayerFixture f = createFixture("200077", "201711"); // Anastasia Grey (Gangrel)
        View aliceLoc = createCard(f.game(), f.alice(), "100135", Region.IN_PLAY);
        View bobLoc = createCard(f.game(), f.bob(), "100135", Region.IN_PLAY);
        View rewilding = createCard(f.game(), f.alice(), "101632", Region.HAND);

        assertThat(usableDefinitions(f.game(), rewilding, f.bobVamp())).isEmpty();
        List<GameActionDefinition> defs = usableDefinitions(f.game(), rewilding, f.aliceVamp());
        assertThat(defs).hasSize(1);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(rewilding.id()).build());
        drain(f.game());

        // Own location must be rejected
        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .argumentName(Attributes.TARGET_CARD).value(aliceLoc.id().toString()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(bobLoc.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
    }

    @Test
    void lineBrawlStealsPoolEntersCombatAndBleedsForAnarch() {
        TwoPlayerFixture f = createFixture("201576", "201711"); // Aline Gadeke (Anarch, cel/POT/PRE)
        View nonAnarch = createMinion(f.game(), f.alice(), "201635", Region.READY, 4);
        View lb1 = createCard(f.game(), f.alice(), "102229", Region.HAND);

        assertThat(usableDefinitions(f.game(), lb1, nonAnarch)).isEmpty();
        List<GameActionDefinition> defs = usableDefinitions(f.game(), lb1, f.aliceVamp());
        assertThat(defs).hasSize(3);

        // [cel]: steal 1 pool from Bob
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(0).id())
                .subjectId(f.aliceVamp().id()).providerId(lb1.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(f.bob().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(29);
        assertThat(f.alice().optionalInteger(Attributes.POOL, 0)).isEqualTo(31);

        // [pre]: bleed with +1 bleed (total 2)
        f.aliceVamp().set(Attributes.LOCKED, false);
        View lb2 = createCard(f.game(), f.alice(), "102229", Region.HAND);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), lb2, f.aliceVamp()).get(2).id())
                .subjectId(f.aliceVamp().id()).providerId(lb2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(27);

        // [pot]: enter combat with bobVamp
        f.aliceVamp().set(Attributes.LOCKED, false);
        View lb3 = createCard(f.game(), f.alice(), "102229", Region.HAND);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), lb3, f.aliceVamp()).get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(lb3.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.game().view().currentCombat()).isPresent();
    }

    @Test
    void umbrousClutchEntersCombatAtInferiorAndGrantsManeuverAtSuperior() {
        TwoPlayerFixture f = createFixture("201711", "201710"); // Braden (obl), Azucena (OBL)
        View uc1 = createCard(f.game(), f.alice(), "102306", Region.HAND);

        List<GameActionDefinition> infDefs = usableDefinitions(f.game(), uc1, f.aliceVamp());
        assertThat(infDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(infDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(uc1.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView action1 = f.game().view().currentAction().orElseThrow();
        assertThat(action1.stealth()).isEqualTo(1);
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.game().view().currentCombat()).isPresent();
        assertThat(f.game().view().currentCombat().orElseThrow().attachedEffects())
                .noneMatch(e -> "102306:maneuver".equals(e.definitionId()));

        // Superior [OBL]: enters combat with 1 optional maneuver carryover
        TwoPlayerFixture f2 = createFixture("201710", "201710");
        View uc2 = createCard(f2.game(), f2.alice(), "102306", Region.HAND);
        List<GameActionDefinition> supDefs = usableDefinitions(f2.game(), uc2, f2.aliceVamp());
        assertThat(supDefs).hasSize(2);

        f2.game().input().receive(f2.aliceExtId(), ChooseGameAction.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .actionId(supDefs.get(1).id())
                .subjectId(f2.aliceVamp().id()).providerId(uc2.id()).build());
        drain(f2.game());
        f2.game().input().receive(f2.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f2.bobVamp().id().toString()).build());
        drain(f2.game());
        passAllCancel(f2.game());
        drain(f2.game());
        passAllActionImpulse(f2.game(), f2.alice(), f2.bob());

        assertThat(f2.game().view().currentCombat()).isPresent();
        assertThat(f2.game().view().currentCombat().orElseThrow().attachedEffects())
                .anyMatch(e -> "102306:maneuver".equals(e.definitionId()));
    }
}
