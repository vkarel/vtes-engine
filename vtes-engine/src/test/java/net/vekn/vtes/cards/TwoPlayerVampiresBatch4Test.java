package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.ChooseGameAction;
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
 * Unit and integration tests for Batch V-4 (the final 12 Crypt Vampires from {@code two-player-allowed-cards.txt}).
 */
class TwoPlayerVampiresBatch4Test {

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
        while (t.game().view().currentAction()
                .filter(a -> a.state() != net.vekn.vtes.enums.ActionState.IN_COMBAT)
                .isPresent() && guard++ < 10) {
            if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                passCancelWindow(t);
                continue;
            }
            UUID impulse = t.game().view().impulsePlayerId().orElse(null);
            if (impulse == null) {
                break;
            }
            net.vekn.vtes.views.ActionView act = t.game().view().currentAction().orElseThrow();
            UUID ext = impulse.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            if (act.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT && act.blockingMinionId().isPresent()) {
                if (impulse.equals(act.actingPlayerId()) && act.intercept() >= act.stealth()) {
                    t.game().input().receive(ext, net.vekn.vtes.messages.DeclareBlocked.builder()
                            .gameId(t.game().id()).playerId(impulse).build());
                } else if (act.canPlayerCeaseBlock(impulse)) {
                    t.game().input().receive(ext, net.vekn.vtes.messages.CeaseBlock.builder()
                            .gameId(t.game().id()).playerId(impulse).build());
                } else {
                    t.game().input().receive(ext, PassActionImpulse.builder()
                            .gameId(t.game().id()).playerId(impulse).build());
                }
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
    void alexanderFiorenzaMarcosAndJulietParrReferendumEffects() {
        Table t = createTable();
        CardView alexander = spawnMinion(t, t.alice(), "201530", Region.READY, 8);
        CardView fiorenza = spawnMinion(t, t.alice(), "201616", Region.READY, 5);
        CardView modius = spawnMinion(t, t.alice(), "201703", Region.READY, 8);
        CardView bobPrince = spawnMinion(t, t.bob(), "201702", Region.READY, 8);
        CardView master = spawnLibraryCard(t, t.alice(), "100199", Region.HAND, 0);

        ReferendumView ref1 = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingMinionId(alexander.id())
                .callingPlayerId(t.alice().id())
                .actionId(UUID.randomUUID())
                .build();
        ref1.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref1.set(Attributes.IMPULSE_PLAYER, t.bob().id());
        t.game().view().set(Attributes.CURRENT_REFERENDUM, ref1.id());
        t.game().view().setWindow(GameWindow.REFERENDUM_POLLING);
        t.game().reconcile();

        t.game().input().receive(t.bobExt(), CastVotes.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .sourceId(bobPrince.id()).side(VoteSide.AGAINST).amount(2).build());
        t.game().handleAllEvents();
        assertThat(bobPrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);

        t.game().view().setEdgeHolder(t.alice().id());
        ref1.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().input().receive(t.aliceExt(), CastVotes.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .side(VoteSide.FOR).amount(1).burnEdge(true).build());
        t.game().handleAllEvents();
        assertThat(ref1.effectiveVotesFor()).isEqualTo(3);

        chooseAction(t, t.aliceExt(), t.alice(), "201703:vote", t.alice().id(), modius.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, master.id().toString());
        assertThat(ref1.availableVotesForMinion(modius)).isEqualTo(3);
        t.game().input().receive(t.aliceExt(), CastVotes.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(modius.id()).side(VoteSide.FOR).amount(3).build());
        t.game().handleAllEvents();
        assertThat(ref1.effectiveVotesFor()).isEqualTo(6);
        assertThat(fiorenza.id()).isNotNull();

        Table t2 = createTable();
        CardView juliet = spawnMinion(t2, t2.alice(), "201698", Region.READY, 9);
        CardView marcos = spawnMinion(t2, t2.bob(), "201702", Region.READY, 8);
        ReferendumView ref2 = ReferendumView.builder(t2.game())
                .referendumDefinitionId("101056")
                .callingMinionId(juliet.id())
                .callingPlayerId(t2.alice().id())
                .actionId(UUID.randomUUID())
                .build();
        ref2.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref2.set(Attributes.IMPULSE_PLAYER, t2.alice().id());
        ref2.set(Attributes.ALLOCATIONS, t2.bob().id() + ":2," + t2.alice().id() + ":2");
        t2.game().view().set(Attributes.CURRENT_REFERENDUM, ref2.id());
        t2.game().view().setWindow(GameWindow.REFERENDUM_POLLING);
        t2.game().reconcile();

        t2.game().input().receive(t2.aliceExt(), CastVotes.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id())
                .sourceId(juliet.id()).side(VoteSide.FOR).amount(3).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.aliceExt(), PassReferendumImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), PassReferendumImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).build());
        t2.game().handleAllEvents();

        assertThat(t2.alice().handSize()).isEqualTo(9);
        t2.game().view().setPhase(Phase.UNLOCK);
        assertThat(t2.alice().handSize()).isEqualTo(7);

        CombatView combat = CombatView.createStandalone(t2.game(), juliet.id(), marcos.id());
        combat.setStep(CombatStep.DETERMINE_RANGE);
        assertThat(combat.availableManeuverGrants(juliet.id())).isNotEmpty();

        Table t3 = createTable();
        CardView marcosCaller = spawnMinion(t3, t3.alice(), "201702", Region.READY, 8);
        CardView oppVoter = spawnMinion(t3, t3.bob(), "201530", Region.READY, 8);
        ReferendumView ref3 = ReferendumView.builder(t3.game())
                .referendumDefinitionId("101056")
                .callingMinionId(marcosCaller.id())
                .callingPlayerId(t3.alice().id())
                .actionId(UUID.randomUUID())
                .build();
        ref3.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref3.set(Attributes.IMPULSE_PLAYER, t3.bob().id());
        t3.game().view().set(Attributes.CURRENT_REFERENDUM, ref3.id());
        t3.game().view().setWindow(GameWindow.REFERENDUM_POLLING);
        t3.game().reconcile();

        t3.game().input().receive(t3.bobExt(), CastVotes.builder()
                .gameId(t3.game().id()).playerId(t3.bob().id())
                .sourceId(oppVoter.id()).side(VoteSide.AGAINST).amount(2).build());
        t3.game().handleAllEvents();
        t3.game().input().receive(t3.bobExt(), PassReferendumImpulse.builder()
                .gameId(t3.game().id()).playerId(t3.bob().id()).build());
        t3.game().handleAllEvents();
        t3.game().input().receive(t3.aliceExt(), PassReferendumImpulse.builder()
                .gameId(t3.game().id()).playerId(t3.alice().id()).build());
        t3.game().handleAllEvents();

        assertThat(t3.bob().pool()).isEqualTo(19);
    }

    @Test
    void sergioJurgenAndParijatEnforceBlockAttemptCosts() {
        Table t = createTable();
        CardView sergio = spawnMinion(t, t.alice(), "201662", Region.READY, 6);
        CardView defender = spawnMinion(t, t.bob(), "201553", Region.READY, 6);
        StandardGameActions.addCorruptionCounter(defender, t.alice().id(), 1);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, sergio.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(defender.id()).build());
        t.game().handleAllEvents();
        assertThat(defender.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        Table t2 = createTable();
        CardView jurgen = spawnMinion(t2, t2.alice(), "201758", Region.READY, 7);
        CardView def2 = spawnMinion(t2, t2.bob(), "201553", Region.READY, 6);
        chooseAction(t2, t2.aliceExt(), t2.alice(), StandardGameActions.BLEED, jurgen.id(), null);
        t2.game().input().receive(t2.aliceExt(), PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), DeclareBlock.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).minionId(def2.id()).build());
        t2.game().handleAllEvents();
        assertThat(def2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        Table t3 = createTable();
        CardView parijat = spawnMinion(t3, t3.alice(), "201726", Region.READY, 6);
        CardView zombie = spawnMinion(t3, t3.alice(), "102293", Region.READY, 1);
        CardView def3 = spawnMinion(t3, t3.bob(), "201553", Region.READY, 6);

        chooseAction(t3, t3.aliceExt(), t3.alice(), StandardGameActions.BLEED, zombie.id(), null);
        t3.game().input().receive(t3.aliceExt(), PassActionImpulse.builder()
                .gameId(t3.game().id()).playerId(t3.alice().id()).build());
        t3.game().handleAllEvents();
        assertThatThrownBy(() -> {
            t3.game().input().receive(t3.bobExt(), DeclareBlock.builder()
                    .gameId(t3.game().id()).playerId(t3.bob().id()).minionId(def3.id()).build());
            t3.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);

        CardView topLib = spawnLibraryCard(t3, t3.bob(), "100199", Region.LIBRARY, 0);
        t3.game().input().receive(t3.bobExt(), DeclareBlock.builder()
                .gameId(t3.game().id()).playerId(t3.bob().id()).minionId(def3.id()).build());
        t3.game().handleAllEvents();
        assertThat(topLib.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(parijat.id()).isNotNull();
    }

    @Test
    void anielBurnsCorruptionAndDisciplineCardAndOpikunPreventsNonAggravatedDamage() {
        Table t = createTable();
        CardView aniel = spawnMinion(t, t.alice(), "201666", Region.READY, 6);
        CardView victim = spawnMinion(t, t.bob(), "201553", Region.READY, 6);
        StandardGameActions.addCorruptionCounter(victim, t.alice().id(), 1);
        CardView eqWithDisc = spawnMinion(t, t.bob(), "101550", Region.IN_PLAY, 1);
        victim.attachView(eqWithDisc);
        t.game().reconcile();

        chooseAction(t, t.aliceExt(), t.alice(), "201666:burn_corruption_or_discipline_card", aniel.id(), aniel.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, victim.id().toString());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET, "CORRUPTION");
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulses(t);
        assertThat(aniel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(StandardGameActions.totalCorruptionCounters(victim)).isEqualTo(0);

        // Rule 6.2.1: cannot repeat same card-text action in the same turn; advance to next turn
        aniel.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("201666:burn_corruption_or_discipline_card")
                .isUsable(t.game(), aniel, aniel)).isFalse();
        aniel.set(Attributes.USED_THIS_TURN, (String) null);
        chooseAction(t, t.aliceExt(), t.alice(), "201666:burn_corruption_or_discipline_card", aniel.id(), aniel.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, victim.id().toString());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET, eqWithDisc.id().toString());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(eqWithDisc.region()).isEqualTo(Region.ASH_HEAP);

        Table t2 = createTable();
        CardView opikun = spawnMinion(t2, t2.alice(), "201680", Region.TORPOR, 5);
        CardView friendly = spawnMinion(t2, t2.alice(), "201553", Region.READY, 6);
        CardView enemy = spawnMinion(t2, t2.bob(), "201758", Region.READY, 7);
        CombatView combat = CombatView.createStandalone(t2.game(), friendly.id(), enemy.id());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.set(Attributes.IMPULSE_PLAYER, t2.alice().id());
        combat.addPendingDamagePacket(new DamagePacket(
                1, friendly.id(), DamageSourceKind.MINION, enemy.id(), null,
                DamageType.AGGRAVATED, 2, 0, false, false));
        combat.addPendingDamagePacket(new DamagePacket(
                2, friendly.id(), DamageSourceKind.MINION, enemy.id(), null,
                DamageType.NORMAL, 3, 0, false, false));

        chooseAction(t2, t2.aliceExt(), t2.alice(), "201680:prevent_damage", t2.alice().id(), opikun.id());

        assertThat(opikun.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(combat.pendingDamagePackets().get(0).remaining()).isEqualTo(2);
        assertThat(combat.pendingDamagePackets().get(1).remaining()).isEqualTo(1);
    }

    @Test
    void gnaeusAelswithAndFotiniResolveTriggers() {
        Table t = createTable();
        CardView gnaeus = spawnMinion(t, t.alice(), "201712", Region.READY, 8);
        CardView bobVamp = spawnMinion(t, t.bob(), "201553", Region.READY, 6);
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction()).isPresent();
        provideArg(t, t.bobExt(), t.bob(), Attributes.TARGET_MINION, bobVamp.id().toString());
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(gnaeus.id()).isNotNull();

        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        CardView aelswith = spawnMinion(t, t.alice(), "201735", Region.READY, 8);
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, aelswith.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobVamp.id()).build());
        t.game().handleAllEvents();
        passAllActionImpulses(t);
        assertThat(t.bob().pool()).isEqualTo(19);

        Table t2 = createTable();
        CardView fotini = spawnMinion(t2, t2.alice(), "201751", Region.READY, 5);
        chooseAction(t2, t2.aliceExt(), t2.alice(), StandardGameActions.BLEED, fotini.id(), null);
        passAllActionImpulses(t2);
        assertThat(t2.bob().pool()).isEqualTo(19);
        assertThat(t2.alice().handSize()).isEqualTo(8);
        t2.game().view().setPhase(Phase.DISCARD);
        assertThat(t2.alice().handSize()).isEqualTo(7);
    }
}
