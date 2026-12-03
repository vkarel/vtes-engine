package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Tests for Batch V5-1C (Core V5 precon vampires: 201538, 201547, 201570,
 * and Hecata 201721, 201722, 201724, 201725, 201728).
 */
class V5CorePreconsBatch3Test {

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
        gameE.set(Attributes.PHASE, Phase.MINION.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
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

    private static void chooseAction(Table t, UUID ext, PlayerView player, String actionId,
            UUID subjectId, UUID providerId) {
        t.game().input().receive(ext, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(subjectId != null ? subjectId : player.id())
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
            chooseAction(t, ext, pv, StandardGameActions.PASS_CANCEL_PRIORITY, pv.id(), null);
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
            UUID impulse = t.game().view().impulsePlayerId().orElse(null);
            if (impulse == null) {
                break;
            }
            UUID ext = impulse.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(t.game().id())
                    .playerId(impulse)
                    .build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void bretStrykerFlavioAndSybrenResolve() {
        Table t = createTable();
        CardView titledActor = spawnMinion(t, t.alice(), "201540", Region.READY, 8);
        CardView untitledActor = spawnMinion(t, t.alice(), "201567", Region.READY, 3);
        CardView bret = spawnMinion(t, t.bob(), "201538", Region.READY, 4);
        bret.set(Attributes.INTERCEPT, "1");

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, titledActor.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bret.id()).build());
        t.game().handleAllEvents();
        assertThat(t.game().view().currentAction().orElseThrow().intercept()).isEqualTo(0);

        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        bret.set(Attributes.LOCKED, false);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, untitledActor.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bret.id()).build());
        t.game().handleAllEvents();
        assertThat(t.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        CardView flavio = spawnMinion(t, t.alice(), "201547", Region.READY, 7);
        CombatView combat = CombatView.createStandalone(t.game(), flavio.id(), bret.id());
        combat.setStep(CombatStep.CHOOSE_STRIKES);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);
        chooseAction(t, t.aliceExt(), t.alice(), "201547:dodge", flavio.id(), flavio.id());
        passCancelWindow(t);
        var strikes = combat.legalStrikeCandidates(flavio.id()).stream()
                .filter(c -> c.kind() == StrikeKind.DODGE)
                .toList();
        assertThat(strikes).isNotEmpty();
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.DODGE)
                .sourceCardId(strikes.getFirst().sourceCardId())
                .strikeDefinitionId(strikes.getFirst().strikeDefinitionId())
                .build());
        t.game().handleAllEvents();
        assertThat(flavio.optionalId(Attributes.FLAVIO_DODGE_COMBAT_ID)).contains(combat.id());

        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        CardView sybren = spawnMinion(t, t.alice(), "201570", Region.READY, 7);
        CardView krc = spawnLibraryCard(t, t.alice(), "101056", Region.HAND, 0);
        String krcId = t.env().cards().byId("101056").gameActions(t.game()).findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), krcId, sybren.id(), krc.id());
        passCancelWindow(t);
        passAllActionImpulses(t);
        provideArg(t, t.aliceExt(), t.alice(), Attributes.ALLOCATIONS,
                t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        t.game().input().receive(t.aliceExt(), PassReferendumImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassReferendumImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), CastVotes.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(sybren.id()).side(VoteSide.FOR).amount(2).build());
        t.game().handleAllEvents();
        int guard = 0;
        while (t.game().view().currentReferendum().isPresent() && guard++ < 10) {
            UUID imp = t.game().view().currentReferendum().orElseThrow().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            UUID ext = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        assertThat(sybren.optionalBoolean(Attributes.LOCKED, true)).isFalse();
    }

    @Test
    void hecataVampiresLenelleMarchesaMoraAnjaAndTommasoResolve() {
        Table t = createTable();
        CardView lenelle = spawnMinion(t, t.alice(), "201721", Region.READY, 6);
        CardView handCard = spawnLibraryCard(t, t.alice(), "100001", Region.HAND, 0);
        CardView ashCard = spawnLibraryCard(t, t.alice(), "100001", Region.ASH_HEAP, 0);
        t.alice().set(Attributes.HAND_SIZE, "0");

        chooseAction(t, t.aliceExt(), t.alice(), "201721:exchange", lenelle.id(), lenelle.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, handCard.id().toString());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD_2, ashCard.id().toString());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulses(t);
        assertThat(lenelle.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(handCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashCard.region()).isEqualTo(Region.HAND);

        CardView liliana = spawnMinion(t, t.alice(), "201722", Region.READY, 9);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 7; i++) {
            CardView c = spawnLibraryCard(t, t.alice(), "100001", Region.ASH_HEAP, i + 1);
            if (i > 0) {
                sb.append(",");
            }
            sb.append(c.id());
        }
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, liliana.id(), null);
        chooseAction(t, t.aliceExt(), t.alice(), "201722:bleed_bonus", liliana.id(), liliana.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, sb.toString());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(t.bob().pool()).isEqualTo(17);

        CardView mora = spawnMinion(t, t.alice(), "201724", Region.READY, 7);
        CardView topLib = spawnLibraryCard(t, t.alice(), "100001", Region.LIBRARY, 0);
        CardView ashLib = spawnLibraryCard(t, t.alice(), "100001", Region.ASH_HEAP, 10);
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setWindow(GameWindow.DISCARD_PHASE);
        chooseAction(t, t.aliceExt(), t.alice(), "201724:recycle", t.alice().id(), mora.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, ashLib.id().toString());
        assertThat(ashLib.region()).isEqualTo(Region.LIBRARY);
        assertThat(ashLib.optionalInteger(Attributes.INDEX, 0))
                .isGreaterThan(topLib.optionalInteger(Attributes.INDEX, 0));

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        CardView anja = spawnMinion(t, t.alice(), "201725", Region.READY, 8);
        CardView shroud = spawnLibraryCard(t, t.alice(), "102295", Region.HAND, 1);
        String shroudId = t.env().cards().byId("102295").gameActions(t.game()).findFirst().orElseThrow().id();
        lenelle.set(Attributes.LOCKED, false);
        chooseAction(t, t.aliceExt(), t.alice(), shroudId, lenelle.id(), shroud.id());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        chooseAction(t, t.aliceExt(), t.alice(), "201725:unlock_hecata", t.alice().id(), anja.id());
        assertThat(anja.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(lenelle.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        CardView tommaso = spawnMinion(t, t.alice(), "201728", Region.READY, 7);
        CardView zombie = spawnMinion(t, t.alice(), "102293", Region.READY, 2);
        CardView enemy = spawnMinion(t, t.bob(), "201538", Region.READY, 4);
        CombatView combat = CombatView.createStandalone(t.game(), zombie.id(), enemy.id());
        combat.setStep(CombatStep.BEFORE_RANGE);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        chooseAction(t, t.aliceExt(), t.alice(), "201728:end_combat", t.alice().id(), tommaso.id());
        assertThat(tommaso.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
    }
}
