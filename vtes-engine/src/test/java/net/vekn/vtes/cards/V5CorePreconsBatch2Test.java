package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests for Batch V5-1B (the 11 remaining Master cards from the Core V5 precon decks).
 */
class V5CorePreconsBatch2Test {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
    }

    private static Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.ROUND, "1");
        gameE.set(Attributes.PHASE, Phase.MASTER.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MASTER_PHASE.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "10");
        bobE.set(Attributes.MASTER_ACTIONS, "10");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, Region region, int bloodOrLife) {
        Card card = t.env().cards().byId(cardId);
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        if (card.isVampire()) {
            entity.set(Attributes.BLOOD, Integer.toString(bloodOrLife));
        } else {
            entity.set(Attributes.LIFE, Integer.toString(bloodOrLife));
        }
        entity.set(Attributes.LOCKED, "false");
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnLibraryCard(Table t, PlayerView owner, String cardId, Region region, int index) {
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        entity.set(Attributes.INDEX, Integer.toString(index));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static void chooseAction(Table t, UUID ext, PlayerView subject, String actionId, UUID providerId) {
        t.game().input().receive(ext, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(subject.id())
                .actionId(actionId)
                .subjectId(subject.id())
                .providerId(providerId)
                .build());
        t.game().handleAllEvents();
    }

    private static void provideArg(Table t, UUID ext, PlayerView player, String argName, String value) {
        t.game().input().receive(ext, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .argumentName(argName)
                .value(value)
                .build());
        t.game().handleAllEvents();
    }

    private static void passCancelWindow(Table t) {
        int guard = 0;
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            UUID prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElseThrow();
            UUID ext = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            PlayerView pv = prio.equals(t.alice().id()) ? t.alice() : t.bob();
            chooseAction(t, ext, pv, StandardGameActions.PASS_CANCEL_PRIORITY, null);
        }
        if (t.game().view().currentWindow() == GameWindow.PAY_COST) {
            UUID active = t.game().view().activePlayerId();
            UUID ext = active.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            PlayerView pv = active.equals(t.alice().id()) ? t.alice() : t.bob();
            chooseAction(t, ext, pv, StandardGameActions.PAY_REMAINING_COST, null);
        }
    }

    private static void passAllActionImpulses(Table t) {
        int guard = 0;
        while (t.game().view().currentAction()
                .filter(a -> a.state() != net.vekn.vtes.enums.ActionState.IN_COMBAT
                        && a.state() != net.vekn.vtes.enums.ActionState.POST_ACTION
                        && a.state() != net.vekn.vtes.enums.ActionState.REFERENDUM)
                .isPresent()
                && t.game().view().currentWindow() != GameWindow.POST_ACTION
                && t.game().view().currentWindow() != GameWindow.REFERENDUM_TERMS
                && guard++ < 10) {
            if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                passCancelWindow(t);
                continue;
            }
            ActionView act = t.game().view().currentAction().orElseThrow();
            UUID impulse = act.impulsePlayerId().orElse(null);
            if (impulse == null) {
                break;
            }
            UUID ext = impulse.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            if (act.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS
                    && act.canPlayerDeclineBlocks(impulse)) {
                t.game().input().receive(ext, net.vekn.vtes.messages.DeclineBlocks.builder()
                        .gameId(t.game().id())
                        .playerId(impulse)
                        .build());
            } else {
                t.game().input().receive(ext, PassActionImpulse.builder()
                        .gameId(t.game().id())
                        .playerId(impulse)
                        .build());
            }
            t.game().handleAllEvents();
        }
    }

    @Test
    void anarchTroublemakerDreamsOfTheSphinxAndVersaillesResolve() {
        Table t = createTable();
        CardView bobV1 = spawnMinion(t, t.bob(), "201633", Region.READY, 6);
        CardView bobV2 = spawnMinion(t, t.bob(), "201706", Region.READY, 4);
        CardView troublemaker = spawnLibraryCard(t, t.alice(), "100058", Region.HAND, 0);
        String tmAction = t.env().cards().byId("100058").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), tmAction, troublemaker.id());
        passCancelWindow(t);
        assertThat(troublemaker.region()).isEqualTo(Region.IN_PLAY);

        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        chooseAction(t, t.aliceExt(), t.alice(), "100058:lock_vampires", troublemaker.id());
        var tmSpec = (net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec)
                t.game().view().currentGameAction().orElseThrow().argumentPromptSpec().orElseThrow();
        assertThat(tmSpec.minSelections()).isZero();
        assertThat(tmSpec.maxSelections()).isEqualTo(2);
        assertThat(tmSpec.candidateIds()).containsExactlyInAnyOrder(bobV1.id(), bobV2.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, bobV1.id() + "," + bobV2.id());
        assertThat(bobV1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobV2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Per KRCG text, Anarch Troublemaker does not lock when used; it simply passes control to prey
        assertThat(troublemaker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(troublemaker.controllerId()).isEqualTo(t.bob().id());

        // Previous controller can no longer use it; new controller can use it during their unlock phase
        var tmLockDef = t.game().gameActionDefinitions().byId("100058:lock_vampires");
        assertThat(tmLockDef.isUsable(t.game(), troublemaker, t.alice())).isFalse();
        t.game().view().setActivePlayer(t.bob().id());
        assertThat(tmLockDef.isUsable(t.game(), troublemaker, t.bob())).isTrue();
        t.game().view().setActivePlayer(t.alice().id());

        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        CardView dreams = spawnLibraryCard(t, t.alice(), "100588", Region.HAND, 1);
        CardView unctrl = spawnMinion(t, t.alice(), "201567", Region.UNCONTROLLED, 1);
        String dreamsAction = t.env().cards().byId("100588").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), dreamsAction, dreams.id());
        passCancelWindow(t);
        assertThat(t.alice().pool()).isEqualTo(19);

        chooseAction(t, t.aliceExt(), t.alice(), "100588:hand_size", dreams.id());
        assertThat(t.alice().handSize()).isEqualTo(9);
        assertThat(dreams.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(dreams.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        dreams.set(Attributes.LOCKED, false);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        chooseAction(t, t.aliceExt(), t.alice(), "100588:gain_pool", dreams.id());
        assertThat(t.alice().pool()).isEqualTo(20);
        assertThat(dreams.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        dreams.set(Attributes.LOCKED, false);
        chooseAction(t, t.aliceExt(), t.alice(), "100588:add_blood", dreams.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, unctrl.id().toString());
        assertThat(unctrl.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(dreams.region()).isEqualTo(Region.ASH_HEAP);

        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        CardView maila = spawnMinion(t, t.alice(), "201633", Region.READY, 6);
        maila.set(Attributes.TITLE, Title.PRINCE.name());
        CardView versailles = spawnLibraryCard(t, t.alice(), "100632", Region.HAND, 2);
        String verAction = t.env().cards().byId("100632").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), verAction, versailles.id());
        passCancelWindow(t);
        assertThat(versailles.region()).isEqualTo(Region.IN_PLAY);

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        CardView krc = spawnLibraryCard(t, t.alice(), "101056", Region.HAND, 3);
        String krcId = t.env().cards().byId("101056").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), krcId, maila.id(), krc.id());
        passCancelWindow(t);
        passAllActionImpulses(t);
        provideArg(t, t.aliceExt(), t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        assertThat(ref.state()).isEqualTo(ReferendumState.PRE_POLLING);
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassReferendumImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.PassReferendumImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);
        int baseVotes = ref.availableVotesForMinion(maila);
        chooseAction(t, t.aliceExt(), t.alice(), "100632:votes", versailles.id());
        assertThat(ref.availableVotesForMinion(maila)).isEqualTo(baseVotes + 1);
    }

    @Test
    void guardianAngelHavenUncoveredInfoHighwayAndPentexResolve() {
        Table t = createTable();
        CardView maila = spawnMinion(t, t.alice(), "201633", Region.READY, 6);
        CardView bobV = spawnMinion(t, t.bob(), "201553", Region.READY, 6);

        CardView info = spawnLibraryCard(t, t.alice(), "100984", Region.HAND, 0);
        String infoId = t.env().cards().byId("100984").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), infoId, info.id());
        passCancelWindow(t);
        assertThat(info.region()).isEqualTo(Region.IN_PLAY);
        t.game().view().setPhase(Phase.INFLUENCE);
        t.game().handleAllEvents();
        assertThat(t.alice().transfers()).isGreaterThanOrEqualTo(3);

        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        CardView angel = spawnLibraryCard(t, t.alice(), "100866", Region.HAND, 1);
        String angelId = t.env().cards().byId("100866").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), angelId, angel.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, maila.id().toString());
        passCancelWindow(t);
        assertThat(angel.region()).isEqualTo(Region.IN_PLAY);
        assertThat(angel.attachedToId()).contains(maila.id());

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        chooseAction(t, t.bobExt(), t.bob(), StandardGameActions.BLEED, bobV.id(), null);
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).minionId(maila.id()).build());
        t.game().handleAllEvents();
        assertThat(t.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        maila.set(Attributes.LOCKED, false);

        CombatView combat = CombatView.createStandalone(t.game(), bobV.id(), maila.id());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        combat.addPendingDamagePacket(new DamagePacket(
                55, maila.id(), DamageSourceKind.MINION, bobV.id(), null,
                DamageType.NORMAL, 2, 0, false, false));
        chooseAction(t, t.aliceExt(), t.alice(), "100866:prevent_damage", angel.id());
        assertThat(combat.pendingDamagePackets().getFirst().remaining()).isEqualTo(1);
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());

        t.game().queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                maila.id(), Region.TORPOR, net.vekn.vtes.enums.RegionChangeCause.UNMENDED_DAMAGE));
        t.game().handleAllEvents();
        assertThat(angel.region()).isEqualTo(Region.ASH_HEAP);

        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.alice().set(Attributes.MASTER_ACTIONS, "10");
        CardView silvian = spawnMinion(t, t.alice(), "201706", Region.READY, 4);
        CardView haven = spawnLibraryCard(t, t.alice(), "100897", Region.HAND, 2);
        String havenId = t.env().cards().byId("100897").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), havenId, haven.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, bobV.id().toString());
        passCancelWindow(t);
        assertThat(haven.attachedToId()).contains(bobV.id());

        CardView pentex = spawnLibraryCard(t, t.alice(), "101384", Region.HAND, 3);
        String pentexId = t.env().cards().byId("101384").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), pentexId, pentex.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, bobV.id().toString());
        passCancelWindow(t);
        assertThat(pentex.attachedToId()).contains(bobV.id());

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, silvian.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        assertThatThrownBy(() -> {
            t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                    .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobV.id()).build());
            t.game().handleAllEvents();
        }).isInstanceOf(RuntimeException.class);
        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        silvian.set(Attributes.LOCKED, false);

        assertThat(silvian.usableGameActions().stream().map(a -> a.id()))
                .contains("100897:enter_combat", "101384:burn");
        chooseAction(t, t.aliceExt(), t.alice(), "101384:burn", silvian.id(), pentex.id());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(pentex.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void smilingJackGrandBallCapuchinAndWarsawStationResolve() {
        Table t = createTable();
        CardView sj = spawnLibraryCard(t, t.alice(), "101811", Region.HAND, 0);
        String sjId = t.env().cards().byId("101811").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), sjId, sj.id());
        passCancelWindow(t);
        assertThat(sj.region()).isEqualTo(Region.IN_PLAY);

        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        t.game().handleAllEvents();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        chooseAction(t, t.aliceExt(), t.alice(), "101811:unlock_counter", sj.id());
        assertThat(sj.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        t.game().view().setPhase(Phase.MASTER);
        t.game().handleAllEvents();
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        t.game().handleAllEvents();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        chooseAction(t, t.bobExt(), t.bob(), "101811:pay_pool", sj.id());
        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.alice().set(Attributes.MASTER_ACTIONS, "10");

        CardView tor1 = spawnMinion(t, t.alice(), "201633", Region.READY, 6);
        CardView tor2 = spawnMinion(t, t.alice(), "201706", Region.READY, 4);
        CardView gb = spawnLibraryCard(t, t.alice(), "101989", Region.HAND, 1);
        String gbId = t.env().cards().byId("101989").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), gbId, gb.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, tor1.id().toString());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION_2, tor2.id().toString());
        passCancelWindow(t);
        assertThat(tor1.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        t.game().handleAllEvents();
        assertThat(tor1.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        CardView bobV = spawnMinion(t, t.bob(), "201553", Region.READY, 6);
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.HUNT, tor2.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        assertThatThrownBy(() -> {
            t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                    .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobV.id()).build());
            t.game().handleAllEvents();
        }).isInstanceOf(RuntimeException.class);
        passAllActionImpulses(t);

        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        chooseAction(t, t.bobExt(), t.bob(), "101989:burn", bobV.id(), gb.id());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().optionalInteger(Attributes.STEALTH, 0)).isEqualTo(-1);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(-1);
        passAllActionImpulses(t);
        assertThat(gb.region()).isEqualTo(Region.ASH_HEAP);

        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, "10");
        t.alice().set(Attributes.HAND_SIZE, "1");
        CardView lib1 = spawnLibraryCard(t, t.alice(), "100001", Region.LIBRARY, 0);
        CardView lib2 = spawnLibraryCard(t, t.alice(), "100001", Region.LIBRARY, 1);
        CardView dummy1 = spawnLibraryCard(t, t.alice(), "100001", Region.HAND, 2);
        spawnLibraryCard(t, t.alice(), "100001", Region.HAND, 3);
        spawnLibraryCard(t, t.alice(), "100001", Region.HAND, 4);
        spawnLibraryCard(t, t.alice(), "100001", Region.HAND, 5);
        CardView cap = spawnLibraryCard(t, t.alice(), "102126", Region.HAND, 6);
        String capId = t.env().cards().byId("102126").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), capId, cap.id());
        passCancelWindow(t);
        assertThat(cap.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cap.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);
        assertThat(t.alice().handSize()).isEqualTo(5);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(lib2.region()).isEqualTo(Region.LIBRARY);

        dummy1.moveTo(Region.ASH_HEAP);
        t.alice().reconcile();
        t.alice().enqueueDrawContext(net.vekn.vtes.effects.DrawContext.cardPlayReplacement(
                dummy1.id(), "100001", null, null));
        t.game().queue().push(net.vekn.vtes.events.Events.drawToHandsize(t.alice().id()));
        t.game().handleAllEvents();
        assertThat(cap.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        assertThat(lib2.region()).isEqualTo(Region.LIBRARY);

        CardView larissa = spawnMinion(t, t.alice(), "201553", Region.READY, 6);
        CardView larissaTorpor = spawnMinion(t, t.alice(), "201553", Region.TORPOR, 3);
        CardView warsaw = spawnLibraryCard(t, t.alice(), "102149", Region.HAND, 3);
        String wsId = t.env().cards().byId("102149").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), wsId, warsaw.id());
        passCancelWindow(t);
        assertThat(warsaw.region()).isEqualTo(Region.IN_PLAY);

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.HUNT, larissa.id(), null);
        chooseAction(t, t.aliceExt(), t.alice(), "102149:unlock_nosferatu", warsaw.id());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(warsaw.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(larissa.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        chooseAction(t, t.aliceExt(), t.alice(), "102149:rescue_torpor", warsaw.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, larissaTorpor.id().toString());
        assertThat(warsaw.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(larissaTorpor.region()).isEqualTo(Region.READY);
    }

    private static void chooseAction(Table t, UUID ext, PlayerView subject, String actionId,
                                     UUID subjectOrNull, UUID providerId) {
        t.game().input().receive(ext, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(subject.id())
                .actionId(actionId)
                .subjectId(subjectOrNull != null ? subjectOrNull : subject.id())
                .providerId(providerId)
                .build());
        t.game().handleAllEvents();
    }
}
