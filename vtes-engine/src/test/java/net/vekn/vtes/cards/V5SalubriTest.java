package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for Batch V5Sal (completing V5 Salubri preconstructed deck):
 * 102248 Feast of the Soul's Secrets, 102263 Unleashing the Bestial Soul,
 * 102261 Sword of the Archangel.
 */
class V5SalubriTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView carol,
            UUID carolExt) {
    }

    private static Table createThreePlayerTable() {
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
        UUID carolExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity carolE = EntityUtils.player("Carol", gameId, carolExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        carolE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        carolE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, carolE.id().toString());
        bobE.set(Attributes.PREY, carolE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        carolE.set(Attributes.PREY, aliceE.id().toString());
        carolE.set(Attributes.PREDATOR, bobE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(carolE)
                .build();
        game.reconcile();

        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(carolE.id(), PlayerView.class),
                carolExt);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, int blood) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        e.set(Attributes.LOCKED, "false");
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private static CardView spawnHandCard(Table t, PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.HAND, owner.id(), owner.id());
        e.set(Attributes.INDEX, "0");
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private static UUID extFor(Table t, UUID playerId) {
        if (playerId.equals(t.alice().id())) {
            return t.aliceExt();
        }
        return playerId.equals(t.bob().id()) ? t.bobExt() : t.carolExt();
    }

    private static void passCancelWindow(Table t) {
        int guard = 0;
        while ((t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                || t.game().view().currentWindow() == GameWindow.PAY_COST)
                && guard++ < 12) {
            if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                UUID prio = t.game().view().priorityPlayerId().orElse(null);
                if (prio == null) {
                    break;
                }
                t.game().queue().push(Events.passCancelPriority(prio));
                t.game().handleAllEvents();
            } else if (t.game().view().currentWindow() == GameWindow.PAY_COST) {
                UUID prio = t.game().view().priorityPlayerId().orElse(t.alice().id());
                t.game().input().receive(extFor(t, prio), ChooseGameAction.builder()
                        .gameId(t.game().id())
                        .playerId(prio)
                        .actionId(StandardGameActions.PAY_REMAINING_COST)
                        .subjectId(prio)
                        .build());
                t.game().handleAllEvents();
            }
        }
    }

    private static void passAllActionImpulse(Table t) {
        for (int i = 0; i < 12; i++) {
            ActionView current = t.game().view().currentAction().orElse(null);
            if (current == null || t.game().view().currentGameAction().isPresent()) {
                return;
            }
            UUID imp = current.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    private static void passAllCombatImpulse(Table t) {
        for (int i = 0; i < 6; i++) {
            CombatView c = t.game().view().currentCombat().orElse(null);
            if (c == null) {
                return;
            }
            UUID imp = c.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void feastOfTheSoulsSecretsBleedsAndAddsBloodToYoungerVampire() {
        Table t = createThreePlayerTable();
        CardView salubri = spawnMinion(t, t.alice(), "201800", 7);
        salubri.set(Attributes.CLAN, "Salubri");
        salubri.set(Attributes.CAPACITY, 7);
        salubri.set(Disciplines.DOMINATE, "SUPERIOR");

        Entity youngerUnctrl = EntityUtils.card("201803", Region.UNCONTROLLED, t.alice().id(), t.alice().id());
        youngerUnctrl.set(Attributes.BLOOD, "1");
        youngerUnctrl.set(Attributes.CAPACITY, "5");
        youngerUnctrl.set(Attributes.INDEX, "0");
        t.game().registerEntity(youngerUnctrl);
        t.game().reconcile();
        CardView younger = t.game().getView(youngerUnctrl.id(), CardView.class);

        CardView feast = spawnHandCard(t, t.alice(), "102248");
        int bobPoolBefore = t.bob().pool();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102248_2")
                .subjectId(salubri.id())
                .providerId(feast.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(younger.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(salubri.blood()).isEqualTo(6);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(younger.blood()).isEqualTo(3);
    }

    @Test
    void unleashingTheBestialSoulBlocksTargetReactionsAndIncreasesNextReactionCost() {
        Table t = createThreePlayerTable();
        CardView salubri = spawnMinion(t, t.alice(), "201800", 6);
        salubri.set(Attributes.CLAN, "Salubri");
        salubri.set(Attributes.STEALTH, "1");
        salubri.set(Disciplines.DOMINATE, "SUPERIOR");

        CardView forbidden = spawnMinion(t, t.bob(), "201803", 5);
        forbidden.set(Disciplines.AUSPEX, "INFERIOR");
        CardView reactor = spawnMinion(t, t.bob(), "201803", 5);
        reactor.set(Disciplines.AUSPEX, "INFERIOR");

        CardView unleash = spawnHandCard(t, t.alice(), "102263");
        CardView enhanced1 = spawnHandCard(t, t.bob(), "100644");
        CardView enhanced2 = spawnHandCard(t, t.bob(), "100644");

        // Alice bleeds Bob
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(salubri.id())
                .build());
        t.game().handleAllEvents();

        // Play Unleashing the Bestial Soul [DOM] targeting `forbidden`
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102263_2")
                .subjectId(salubri.id())
                .providerId(unleash.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(forbidden.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(TimedMinionRestrictions.hasRestriction(forbidden, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isTrue();

        // Next reaction card played costs +1 blood
        var costBefore = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.env().cards().byId("100644"), enhanced1, GameActionType.REACTION,
                reactor, t.bob(), "100644", 0, 0, 0, 0));
        assertThat(costBefore.bloodCost()).isEqualTo(1);

        // Pass to Bob, declare block with reactor, and play Enhanced Senses (+1 blood paid)
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(reactor.id()).build());
        t.game().handleAllEvents();

        // `forbidden` cannot play reaction cards
        assertThatThrownBy(() -> t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100644")
                .subjectId(forbidden.id())
                .providerId(enhanced1.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100644")
                .subjectId(reactor.id())
                .providerId(enhanced1.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(reactor.blood()).isEqualTo(4);

        // Second reaction card in the same action does NOT get +1 blood cost
        var costAfter = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.env().cards().byId("100644"), enhanced2, GameActionType.REACTION,
                reactor, t.bob(), "100644", 0, 0, 0, 0));
        assertThat(costAfter.bloodCost()).isEqualTo(0);

        // When action ends, restriction expires
        t.game().view().clearCurrentAction();
        assertThat(TimedMinionRestrictions.hasRestriction(forbidden, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isFalse();
    }

    @Test
    void swordOfTheArchangelStrikesAggravatedCancelsGrappleAndUnlocksOnBurn() {
        Table t = createThreePlayerTable();
        CardView salubri = spawnMinion(t, t.alice(), "201800", 6);
        salubri.set(Attributes.CLAN, "Salubri");
        salubri.set(Attributes.STRENGTH, 1);
        CardView opp = spawnMinion(t, t.bob(), "201803", 0); // 0 blood -> 1st agg sends to torpor, 2nd agg burns opp
        opp.set(Disciplines.POTENCE, "INFERIOR");

        CardView sword = spawnHandCard(t, t.alice(), "102261");
        CardView grapple = spawnHandCard(t, t.bob(), "100959");

        // Equip Sword of the Archangel
        int alicePoolBefore = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102261")
                .subjectId(salubri.id())
                .providerId(sword.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(sword.isInPlay()).isTrue();
        assertThat(salubri.attachedViews()).contains(sword);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 2);

        // Unlock salubri and bleed Bob -> Bob blocks with opp -> combat starts
        salubri.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(salubri.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(opp.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        passAllActionImpulse(t);

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);

        // Simulate opposing minion playing Immortal Grapple (100959) opening CANCEL_WINDOW
        Entity grappleGa = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.GAME_ACTION_ID, "100959")
                .attribute(Attributes.OWNER, t.bob().id())
                .attribute(Attributes.CONTROLLER, t.bob().id())
                .attribute(Attributes.SUBJECT, opp.id())
                .attribute(Attributes.PROVIDER, grapple.id())
                .build();
        t.game().registerEntity(grappleGa);
        t.game().view().set(Attributes.GAME_ACTION, grappleGa.id());
        t.game().view().set(Attributes.PRIORITY_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        t.game().reconcile();

        // Alice burns 1 blood on Salubri to cancel Immortal Grapple via Sword of the Archangel
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102261:cancel_grapple_or_aim")
                .subjectId(salubri.id())
                .providerId(sword.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(salubri.blood()).isEqualTo(5);
        assertThat(combat.attachedEffects()).isEmpty();

        // Restore combat window and advance to CHOOSE_STRIKES -> strike with Sword of the Archangel (strength 1 + 1 = 2 agg) -> opp burns -> salubri unlocks at end of combat
        t.game().view().setWindow(combat.step().window());
        passAllCombatImpulse(t);
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .kind(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(sword.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        // Pass DAMAGE_RESOLUTION / GAIN_ADDITIONAL_STRIKE / PRESS to end combat
        for (int i = 0; i < 12 && t.game().view().currentCombat().isPresent(); i++) {
            CombatView cur = t.game().view().currentCombat().orElse(null);
            if (cur == null) {
                break;
            }
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        passAllActionImpulse(t);

        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(opp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(salubri.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void meditativeGroveGrantsSalubriBloodInUnlockAndCancelsFrenzyCard() {
        Table t = createThreePlayerTable();
        CardView salubri = spawnMinion(t, t.alice(), "201663", 3); // Abaddon (Salubri, G7)
        CardView nonSalubri = spawnMinion(t, t.alice(), "201587", 3); // Farah Sarroub (Banu Haqim)
        CardView opp = spawnMinion(t, t.bob(), "201579", 5); // Brujah with pot/ani
        CardView grove = spawnHandCard(t, t.alice(), "102252");

        assertThat(grove.card().isImplemented()).isTrue();
        assertThat(grove.card().isUnique()).isTrue();
        assertThat(grove.card().isLocation()).isTrue();
        assertThat(grove.card().isHuntingGround()).isTrue();

        // Play Meditative Grove in Master phase (costs 2 pool, requires ready Salubri)
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102252")
                .subjectId(t.alice().id())
                .providerId(grove.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(grove.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(18);

        // Unlock phase: Salubri gains 1 blood; non-Salubri is NOT a valid target
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102252_2")
                .subjectId(t.alice().id())
                .providerId(grove.id())
                .build());
        t.game().handleAllEvents();

        assertThatThrownBy(() -> {
            t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .argumentName(Attributes.TARGET_MINION)
                    .value(nonSalubri.id().toString())
                    .build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);

        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(salubri.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(salubri.blood()).isEqualTo(4);

        // Combat: Bob plays frenzy card Rage of Apedemak (102336) against Alice's Salubri
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();

        CombatView combat = CombatView.createStandalone(t.game(), opp.id(), salubri.id());
        CardView rage = spawnHandCard(t, t.bob(), "102336");
        assertThat(rage.card().isFrenzy()).isTrue();

        Entity frenzyGa = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.GAME_ACTION_ID, "102336")
                .attribute(Attributes.OWNER, t.bob().id())
                .attribute(Attributes.CONTROLLER, t.bob().id())
                .attribute(Attributes.SUBJECT, opp.id())
                .attribute(Attributes.PROVIDER, rage.id())
                .build();
        t.game().registerEntity(frenzyGa);
        t.game().view().set(Attributes.GAME_ACTION, frenzyGa.id());
        t.game().view().set(Attributes.PRIORITY_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        t.game().reconcile();

        // Alice locks Meditative Grove to cancel the frenzy card
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102252:cancel_frenzy")
                .subjectId(t.alice().id())
                .providerId(grove.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(grove.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.attachedEffects()).isEmpty();
    }
}
