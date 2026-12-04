package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for Batch V5LG (completing V5 Lasombra and V5 Gangrel preconstructed decks):
 * 101430 Power Structure, 100145 Bear's Skin, 100356 Claws of the Dead, 102225 Form of the Wolf.
 */
class V5LasombraGangrelTest {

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

    private static CombatView enterCombatBeforeRange(Table t, CardView actor, CardView opp) {
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor.id())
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
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        for (int i = 0; i < 6 && t.game().view().currentCombat().isEmpty(); i++) {
            ActionView cur = t.game().view().currentAction().orElse(null);
            if (cur == null) {
                break;
            }
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        return t.game().view().currentCombat().orElseThrow();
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
    void powerStructureEntersPlayAndGrantsEachControlledLasombraOneVoteInPolling() {
        Table t = createThreePlayerTable();
        CardView lasombra1 = spawnMinion(t, t.alice(), "201800", 6);
        lasombra1.set(Attributes.CLAN, "Lasombra");
        CardView lasombra2 = spawnMinion(t, t.alice(), "201803", 5);
        lasombra2.set(Attributes.CLAN, "Lasombra");
        CardView nonLasombra = spawnMinion(t, t.alice(), "201803", 5);
        CardView ps = spawnHandCard(t, t.alice(), "101430");

        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101430")
                .subjectId(t.alice().id())
                .providerId(ps.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(ps.isInPlay()).isTrue();

        // Call a political action (Expulsion, requires Prince/Primogen) and pass into POLLING state
        lasombra1.set(Attributes.TITLE, "PRINCE");
        CardView expulsion = spawnHandCard(t, t.alice(), "102276");
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102276")
                .subjectId(lasombra1.id())
                .providerId(expulsion.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        for (int i = 0; i < 12; i++) {
            ActionView cur = t.game().view().currentAction().orElse(null);
            if (cur == null || t.game().view().currentGameAction().isPresent()) {
                break;
            }
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINIONS)
                .value(lasombra2.id().toString())
                .build());
        t.game().handleAllEvents();
        for (int i = 0; i < 4; i++) {
            ReferendumView cur = t.game().view().currentReferendum().orElse(null);
            if (cur == null || cur.state() != ReferendumState.PRE_POLLING) {
                break;
            }
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        int l1Before = ref.availableVotesForMinion(lasombra1);
        int l2Before = ref.availableVotesForMinion(lasombra2);
        int nonBefore = ref.availableVotesForMinion(nonLasombra);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101430:use")
                .subjectId(t.alice().id())
                .providerId(ps.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(ps.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.availableVotesForMinion(lasombra1)).isEqualTo(l1Before + 1);
        assertThat(ref.availableVotesForMinion(lasombra2)).isEqualTo(l2Before + 1);
        assertThat(ref.availableVotesForMinion(nonLasombra)).isEqualTo(nonBefore);
    }

    @Test
    void bearsSkinGrantsStrengthAndDamagePreventionAndIsOncePerCombat() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 6);
        actor.set(Disciplines.ANIMALISM, "SUPERIOR");
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView skin1 = spawnHandCard(t, t.alice(), "100145");
        CardView skin2 = spawnHandCard(t, t.alice(), "100145");

        CombatView combat = enterCombatBeforeRange(t, actor, opp);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        int baseStr = combat.effectiveStrength(actor.id());

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100145_2")
                .subjectId(actor.id())
                .providerId(skin1.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(combat.effectiveStrength(actor.id())).isEqualTo(baseStr + 1);
        assertThat(combat.attachedEffects())
                .anyMatch(e -> !e.definition().preventionSpecs().isEmpty());

        // Second Bear's Skin cannot be played in the same combat
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100145")
                .subjectId(actor.id())
                .providerId(skin2.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void clawsOfTheDeadMakesHandStrikesAggravatedAndSuperiorGrantsManeuver() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 6);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView clawsInf = spawnHandCard(t, t.alice(), "100356");
        CardView clawsSup = spawnHandCard(t, t.alice(), "100356");

        CombatView combat = enterCombatBeforeRange(t, actor, opp);

        // [PRO] grants maneuver before range
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100356_2")
                .subjectId(actor.id())
                .providerId(clawsSup.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(combat.attachedEffects())
                .anyMatch(e -> !e.definition().maneuverGrants().isEmpty());

        // Bob passes impulse back to Alice before Alice plays Claws [pro]
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // [pro] makes hand strikes aggravated
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100356")
                .subjectId(actor.id())
                .providerId(clawsInf.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(combat.handStrikeDamageType(actor.id())).isEqualTo(DamageType.AGGRAVATED);
        assertThat(actor.blood()).isEqualTo(4);

        // Advance to CHOOSE_STRIKES and resolve hand strike -> opp goes to torpor on aggravated damage
        passAllCombatImpulse(t);
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.DODGE).build());
        t.game().handleAllEvents();
        // Verify with non-dodge: test on a fresh combat or check damageType directly (already verified above)
        assertThat(combat.handStrikeDamageType(actor.id())).isEqualTo(DamageType.AGGRAVATED);

        // Also verify playing Claws [pro] during DAMAGE_RESOLUTION upgrades pending hand-strike damage to AGGRAVATED
        Table tDmg = createThreePlayerTable();
        CardView a2 = spawnMinion(tDmg, tDmg.alice(), "201800", 6);
        a2.set(Disciplines.PROTEAN, "INFERIOR");
        CardView o2 = spawnMinion(tDmg, tDmg.bob(), "201803", 5);
        CardView clawsDmg = spawnHandCard(tDmg, tDmg.alice(), "100356");

        CombatView c2 = enterCombatBeforeRange(tDmg, a2, o2);
        passAllCombatImpulse(tDmg);
        tDmg.game().input().receive(tDmg.aliceExt(), ChooseStrike.builder()
                .gameId(tDmg.game().id()).playerId(tDmg.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        tDmg.game().handleAllEvents();
        tDmg.game().input().receive(tDmg.bobExt(), ChooseStrike.builder()
                .gameId(tDmg.game().id()).playerId(tDmg.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        tDmg.game().handleAllEvents();
        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(c2.pendingDamagePackets())
                .anyMatch(p -> a2.id().equals(p.sourceEntityId()) && p.damageType() == DamageType.NORMAL);

        if (!tDmg.alice().id().equals(c2.impulsePlayerId().orElse(null))) {
            UUID imp = c2.impulsePlayerId().orElseThrow();
            tDmg.game().input().receive(extFor(tDmg, imp), PassCombatImpulse.builder()
                    .gameId(tDmg.game().id()).playerId(imp).build());
            tDmg.game().handleAllEvents();
        }
        tDmg.game().input().receive(tDmg.aliceExt(), ChooseGameAction.builder()
                .gameId(tDmg.game().id())
                .playerId(tDmg.alice().id())
                .actionId("100356")
                .subjectId(a2.id())
                .providerId(clawsDmg.id())
                .build());
        tDmg.game().handleAllEvents();
        passCancelWindow(tDmg);
        assertThat(c2.pendingDamagePackets())
                .anyMatch(p -> a2.id().equals(p.sourceEntityId()) && p.damageType() == DamageType.AGGRAVATED);
        assertThat(c2.pendingDamagePackets())
                .noneMatch(p -> a2.id().equals(p.sourceEntityId()) && p.damageType() == DamageType.NORMAL);
    }

    @Test
    void formOfTheWolfGrantsStrengthAndPressAtSuperiorAndIsOncePerCombat() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 6);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView wolf1 = spawnHandCard(t, t.alice(), "102225");
        CardView wolf2 = spawnHandCard(t, t.alice(), "102225");

        CombatView combat = enterCombatBeforeRange(t, actor, opp);
        int baseStr = combat.effectiveStrength(actor.id());

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102225_2")
                .subjectId(actor.id())
                .providerId(wolf1.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(combat.effectiveStrength(actor.id())).isEqualTo(baseStr + 1);
        assertThat(combat.attachedEffects())
                .anyMatch(e -> !e.definition().pressGrants().isEmpty());

        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102225")
                .subjectId(actor.id())
                .providerId(wolf2.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }
}
