package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit and integration tests for Batch V-3 (12 Crypt Vampires from {@code two-player-allowed-cards.txt}).
 */
class TwoPlayerVampiresBatch3Test {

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

    private static void chooseAction(Table t, UUID extId, PlayerView player, String actionId, UUID subjectId, UUID providerId) {
        ChooseGameAction.Builder builder = ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(subjectId);
        if (providerId != null) {
            builder.providerId(providerId);
        }
        t.game().input().receive(extId, builder.build());
        t.game().handleAllEvents();
    }

    private static void provideArg(Table t, UUID extId, PlayerView player, String argName, String value) {
        UUID gaId = t.game().view().currentGameAction().orElseThrow().id();
        t.game().input().receive(extId, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .gameActionId(gaId)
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
            chooseAction(t, ext, pv, StandardGameActions.PASS_CANCEL_PRIORITY, prio, null);
        }
    }

    private static void passAllActionImpulses(Table t) {
        int guard = 0;
        while (t.game().view().currentAction().isPresent() && guard++ < 10) {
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
    void larissaMoreiraAndMailaBoostBleedAndStealthOncePerWindow() {
        Table t = createTable();
        CardView larissa = spawnMinion(t, t.alice(), "201553", Region.READY, 6);
        CardView maila = spawnMinion(t, t.alice(), "201633", Region.READY, 6);
        CardView deepSong = spawnLibraryCard(t, t.alice(), "100515", Region.HAND, 0);
        CardView krc = spawnLibraryCard(t, t.alice(), "101056", Region.HAND, 1);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, larissa.id(), null);

        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.bleedAmount()).isEqualTo(1);
        assertThat(action.stealth()).isEqualTo(0);

        chooseAction(t, t.aliceExt(), t.alice(), "201553:bleed_boost", t.alice().id(), larissa.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, deepSong.id().toString());

        assertThat(deepSong.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(action.bleedAmount()).isEqualTo(2);
        assertThat(t.alice().usableGameActions().stream()
                .anyMatch(ga -> "201553:bleed_boost".equals(ga.id()))).isFalse();

        // Maila stealth boost requires BLOCK_ATTEMPT where intercept >= stealth
        CardView bobBlocker = spawnMinion(t, t.bob(), "201553", Region.READY, 4);
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        chooseAction(t, t.aliceExt(), t.alice(), "201633:stealth_boost", t.alice().id(), maila.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, krc.id().toString());

        assertThat(krc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(t.alice().usableGameActions().stream()
                .anyMatch(ga -> "201633:stealth_boost".equals(ga.id()))).isFalse();

        passAllActionImpulses(t);
        assertThat(t.bob().pool()).isEqualTo(18);
    }

    @Test
    void kalindaAndNikolausBurnEdgeForUnlockAndUncontrolledBlood() {
        Table t = createTable();
        CardView kalinda = spawnMinion(t, t.alice(), "201596", Region.READY, 6);
        kalinda.set(Attributes.LOCKED, true);
        t.game().view().setEdgeHolder(t.alice().id());

        chooseAction(t, t.aliceExt(), t.alice(), "201596:burn_edge_unlock", t.alice().id(), kalinda.id());

        assertThat(kalinda.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(t.game().view().hasEdge(t.alice().id())).isFalse();

        CardView nikolaus = spawnMinion(t, t.alice(), "201705", Region.TORPOR, 4);
        CardView okulos = spawnMinion(t, t.alice(), "201618", Region.UNCONTROLLED, 1);
        t.game().view().setPhase(Phase.INFLUENCE);
        t.game().view().setWindow(GameWindow.INFLUENCE_PHASE);
        t.game().view().setEdgeHolder(t.alice().id());

        chooseAction(t, t.aliceExt(), t.alice(), "201705:burn_edge_influence", t.alice().id(), nikolaus.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, okulos.id().toString());

        assertThat(okulos.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(t.game().view().hasEdge(t.alice().id())).isFalse();
        assertThat(nikolaus.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void gathiiRevealsTopLibraryCardMasterBurnsBloodElseStealth() {
        Table t = createTable();
        CardView gathii = spawnMinion(t, t.alice(), "201672", Region.READY, 5);
        CardView bob1 = spawnMinion(t, t.bob(), "201553", Region.READY, 4);
        spawnLibraryCard(t, t.alice(), "100199", Region.LIBRARY, 0);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, gathii.id(), null);
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bob1.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        ActionView action1 = t.game().view().currentAction().orElseThrow();
        chooseAction(t, t.aliceExt(), t.alice(), "201672:reveal_top", t.alice().id(), gathii.id());

        assertThat(gathii.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(action1.stealth()).isEqualTo(0);

        Table t2 = createTable();
        CardView gathii2 = spawnMinion(t2, t2.alice(), "201672", Region.READY, 5);
        CardView bob2 = spawnMinion(t2, t2.bob(), "201553", Region.READY, 4);
        spawnLibraryCard(t2, t2.alice(), "100515", Region.LIBRARY, 0);

        chooseAction(t2, t2.aliceExt(), t2.alice(), StandardGameActions.BLEED, gathii2.id(), null);
        t2.game().input().receive(t2.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), net.vekn.vtes.messages.DeclareBlock.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).minionId(bob2.id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).build());
        t2.game().handleAllEvents();
        ActionView action2 = t2.game().view().currentAction().orElseThrow();
        chooseAction(t2, t2.aliceExt(), t2.alice(), "201672:reveal_top", t2.alice().id(), gathii2.id());

        assertThat(gathii2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(action2.stealth()).isEqualTo(1);
    }

    @Test
    void lucianoCarvalhoSakharAndSeraphinaResolveAbilities() {
        Table t = createTable();
        CardView luciano = spawnMinion(t, t.alice(), "201675", Region.TORPOR, 4);
        CardView sakhar = spawnMinion(t, t.alice(), "201685", Region.READY, 6);
        CardView seraphina = spawnMinion(t, t.alice(), "201686", Region.READY, 8);
        CardView ravenSpy = spawnMinion(t, t.alice(), "101550", Region.IN_PLAY, 1);
        sakhar.attachView(ravenSpy);
        t.game().reconcile();

        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setWindow(GameWindow.DISCARD_PHASE);
        chooseAction(t, t.aliceExt(), t.alice(), "201675:move_animal_retainer", t.alice().id(), luciano.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, ravenSpy.id().toString());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, seraphina.id().toString());

        assertThat(ravenSpy.optionalId(Attributes.ATTACHED_TO)).contains(seraphina.id());
        assertThat(seraphina.attachedViews()).extracting(v -> v.id()).contains(ravenSpy.id());
        assertThat(sakhar.attachedViews()).extracting(v -> v.id()).doesNotContain(ravenSpy.id());
        assertThat(luciano.region()).isEqualTo(Region.TORPOR);

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        CardView laptop = spawnLibraryCard(t, t.alice(), "101073", Region.LIBRARY, 0);
        chooseAction(t, t.aliceExt(), t.alice(), "201685:search_equipment", sakhar.id(), sakhar.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, laptop.id().toString());
        passCancelWindow(t);

        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulses(t);
        assertThat(laptop.region()).isEqualTo(Region.HAND);

        CardView doubleDeuce = spawnMinion(t, t.alice(), "102220", Region.READY, 2);
        chooseAction(t, t.aliceExt(), t.alice(), "201686:add_blood_or_life", seraphina.id(), seraphina.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, doubleDeuce.id().toString());
        passCancelWindow(t);

        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulses(t);
        assertThat(doubleDeuce.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }

    @Test
    void helBlaReanimatesAllyAndRogerDeCamdenReducesCostAndGrantsManeuver() {
        Table t = createTable();
        CardView helBla = spawnMinion(t, t.alice(), "201731", Region.READY, 9);
        CardView shambler = spawnLibraryCard(t, t.alice(), "102293", Region.ASH_HEAP, 0);

        chooseAction(t, t.aliceExt(), t.alice(), "201731:reanimate_ally", helBla.id(), helBla.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, shambler.id().toString());
        passCancelWindow(t);

        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulses(t);
        assertThat(helBla.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8);
        assertThat(shambler.region()).isEqualTo(Region.READY);
        assertThat(shambler.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(shambler.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        CardView roger = spawnMinion(t, t.alice(), "201732", Region.READY, 10);
        CardView shadowSentinel = spawnLibraryCard(t, t.alice(), "102294", Region.HAND, 0);
        var shadowCard = t.env().cards().byId("102294");
        var ctx = new CostModifier.CostContext(
                t.game(), shadowCard, shadowSentinel, GameActionType.REACTION, roger, t.alice(), null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(ctx).bloodCost()).isEqualTo(0);

        CardView defender = spawnMinion(t, t.bob(), "201553", Region.READY, 6);
        CombatView combat = CombatView.createStandalone(t.game(), shambler.id(), defender.id());
        combat.setStep(CombatStep.DETERMINE_RANGE);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_DETERMINE_RANGE);

        chooseAction(t, t.aliceExt(), t.alice(), "201732:grant_maneuver", t.alice().id(), roger.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, shadowSentinel.id().toString());

        assertThat(shadowSentinel.region()).isEqualTo(Region.ASH_HEAP);
        var options = combat.availableManeuverGrants(shambler.id());
        assertThat(options).isNotEmpty();
        t.game().input().receive(t.aliceExt(), DeclareManeuver.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .sourceId(options.getFirst().sourceId())
                .grantId(options.getFirst().grant().grantId())
                .targetRange(CombatRange.LONG)
                .build());
        t.game().handleAllEvents();
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void gostosoAndVenceslavaGainBloodAndPoolAfterSuccessfulAction() {
        Table t = createTable();
        CardView gostoso = spawnMinion(t, t.alice(), "201754", Region.READY, 3);
        CardView venceslava = spawnMinion(t, t.alice(), "201776", Region.READY, 9);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, gostoso.id(), null);
        passAllActionImpulses(t);

        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(gostoso.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, venceslava.id(), null);
        passAllActionImpulses(t);

        assertThat(t.bob().pool()).isEqualTo(18);
        assertThat(t.alice().pool()).isEqualTo(21);
    }
}
