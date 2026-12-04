package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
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
 * Integration tests for Batch V5Rav-1 (Ravnos preconstructed deck):
 * 102249 Feral Hound, 101342 Pack Alpha, 102015 Treasured Samadji.
 */
class V5RavnosTest {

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
        if (playerId.equals(t.bob().id())) {
            return t.bobExt();
        }
        return t.carolExt();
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
        for (int i = 0; i < 12 && t.game().view().currentCombat().isPresent(); i++) {
            CombatView cv = t.game().view().currentCombat().orElse(null);
            if (cv == null || cv.step() == CombatStep.CHOOSE_STRIKES) {
                break;
            }
            UUID imp = cv.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void feralHoundEmploysAtInferiorAndSuperiorAndLocksForIntercept() {
        Table t = createThreePlayerTable();
        CardView ravnosInf = spawnMinion(t, t.alice(), "201800", 4);
        ravnosInf.set(Attributes.CLAN, "Ravnos");
        ravnosInf.set(Disciplines.ANIMALISM, "INFERIOR");

        CardView ravnosSup = spawnMinion(t, t.alice(), "201801", 4);
        ravnosSup.set(Attributes.CLAN, "Ravnos");
        ravnosSup.set(Disciplines.ANIMALISM, "SUPERIOR");

        CardView opp = spawnMinion(t, t.carol(), "201803", 4);
        CardView hound1 = spawnHandCard(t, t.alice(), "102249");
        CardView hound2 = spawnHandCard(t, t.alice(), "102249");

        // [ani] employs Feral Hound; employer stays locked until discard phase
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102249")
                .subjectId(ravnosInf.id())
                .providerId(hound1.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(hound1.isInPlay()).isTrue();
        assertThat(hound1.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(ravnosInf.attachedViews()).contains(hound1);
        assertThat(ravnosInf.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Entering DISCARD phase unlocks ravnosInf
        t.game().view().setPhase(Phase.DISCARD);
        assertThat(ravnosInf.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // [ANI] employs Feral Hound and immediately unlocks after action resolution
        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102249_2")
                .subjectId(ravnosSup.id())
                .providerId(hound2.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(hound2.isInPlay()).isTrue();
        assertThat(ravnosSup.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // When Carol bleeds Alice and ravnosInf attempts to block, locking hound1 gives +1 intercept
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.carol().id());
        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.carolExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.carol().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(opp.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.carolExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.carol().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).minionId(ravnosInf.id()).build());
        t.game().handleAllEvents();

        ActionView bleedAction = t.game().view().currentAction().orElseThrow();
        int interceptBefore = bleedAction.optionalInteger(Attributes.INTERCEPT, 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102249:intercept")
                .subjectId(t.alice().id())
                .providerId(hound1.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(hound1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleedAction.optionalInteger(Attributes.INTERCEPT, 0)).isEqualTo(interceptBefore + 1);
    }

    @Test
    void packAlphaEmploysAnimalRetainerBeforeRangeAndBurnsRetainerForStrength() {
        Table t = createThreePlayerTable();
        CardView ravnos = spawnMinion(t, t.alice(), "201800", 6);
        ravnos.set(Attributes.CLAN, "Ravnos");
        ravnos.set(Disciplines.ANIMALISM, "SUPERIOR");
        ravnos.set(Attributes.STRENGTH, 1);

        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView houndInHand = spawnHandCard(t, t.alice(), "102249");
        CardView packAlpha1 = spawnHandCard(t, t.alice(), "101342");
        CardView packAlpha2 = spawnHandCard(t, t.alice(), "101342");
        CardView packAlpha3 = spawnHandCard(t, t.alice(), "101342");

        // Start combat via Alice bleeding Bob and Bob blocking
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(ravnos.id())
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

        // [ani] in BEFORE_RANGE employs Feral Hound from hand onto ravnos
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101342")
                .subjectId(ravnos.id())
                .providerId(packAlpha1.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(houndInHand.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(houndInHand.isInPlay()).isTrue();
        assertThat(ravnos.attachedViews()).contains(houndInHand);
        assertThat(packAlpha1.region()).isEqualTo(Region.ASH_HEAP);

        // Second Pack Alpha in the same combat round is forbidden
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101342_2")
                .subjectId(ravnos.id())
                .providerId(packAlpha2.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Advance combat to round 2 (via press or simple round advance)
        combat.set(Attributes.COMBAT_ROUND, combat.round() + 1);
        combat.setImpulsePlayer(t.alice().id());
        t.game().view().setWindow(combat.step().window());
        int strengthBefore = ravnos.integerValue(Attributes.STRENGTH, 0).value();

        // [ANI] burns attached Feral Hound and attaches Pack Alpha to ravnos for +1 strength
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101342_2")
                .subjectId(ravnos.id())
                .providerId(packAlpha2.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(houndInHand.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(houndInHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(packAlpha2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ravnos.attachedViews()).contains(packAlpha2);
        assertThat(ravnos.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(strengthBefore + 1);

        // Cannot attach a second Pack Alpha even in another round
        combat.set(Attributes.COMBAT_ROUND, combat.round() + 1);
        combat.setImpulsePlayer(t.alice().id());
        t.game().view().setWindow(combat.step().window());
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101342_2")
                .subjectId(ravnos.id())
                .providerId(packAlpha3.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void treasuredSamadjiGrantsBleedAndOncePerCombatDodge() {
        Table t = createThreePlayerTable();
        CardView ravnos = spawnMinion(t, t.alice(), "201800", 5);
        ravnos.set(Attributes.CLAN, "Ravnos");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        opp.set(Attributes.STRENGTH, 2);

        CardView samadji = spawnHandCard(t, t.alice(), "102015");

        int alicePoolBefore = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102015")
                .subjectId(ravnos.id())
                .providerId(samadji.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(samadji.isInPlay()).isTrue();
        assertThat(ravnos.attachedViews()).contains(samadji);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(ravnos.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // Unlock ravnos and bleed Bob -> Bob blocks -> combat starts
        ravnos.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(ravnos.id())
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
        passAllCombatImpulse(t);
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        // Alice uses Treasured Samadji once-per-combat strike: dodge
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102015:dodge")
                .subjectId(ravnos.id())
                .providerId(samadji.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(combat.declaredStrike(ravnos.id())).isPresent();
        assertThat(combat.declaredStrike(ravnos.id()).get().kind()).isEqualTo(StrikeKind.DODGE);

        // Bob chooses hand strike (2 damage), which is dodged
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        for (int i = 0; i < 6 && combat.step() == CombatStep.DAMAGE_RESOLUTION; i++) {
            UUID imp = combat.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        assertThat(ravnos.blood()).isEqualTo(5);

        // Cannot use Treasured Samadji's dodge a second time in the same combat
        combat.setStep(CombatStep.CHOOSE_STRIKES);
        combat.clearDeclaredStrikes();
        combat.setImpulsePlayer(t.alice().id());
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102015:dodge")
                .subjectId(ravnos.id())
                .providerId(samadji.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void fortuneTellerShopLocksToGiveRavnosPlusOneStealth() {
        Table t = createThreePlayerTable();
        CardView ravnos = spawnMinion(t, t.alice(), "201800", 5);
        ravnos.set(Attributes.CLAN, "Ravnos");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView shop = spawnHandCard(t, t.alice(), "100777");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        int poolBefore = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100777")
                .subjectId(t.alice().id())
                .providerId(shop.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(shop.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);

        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(ravnos.id())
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

        ActionView action = t.game().view().currentAction().orElseThrow();
        int stealthBefore = action.stealth();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100777:use")
                .subjectId(ravnos.id())
                .providerId(shop.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(shop.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.stealth()).isEqualTo(stealthBefore + 1);

        // Cannot use again while locked
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100777:use")
                .subjectId(ravnos.id())
                .providerId(shop.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void clubIllusionAllowsAnarchToBurnBloodOnceForPlusOneBleed() {
        Table t = createThreePlayerTable();
        CardView anarch = spawnMinion(t, t.alice(), "201800", 5);
        anarch.set(Attributes.SECT, Sect.ANARCH.name());
        CardView club = spawnHandCard(t, t.alice(), "100366");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        int poolBefore = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100366")
                .subjectId(t.alice().id())
                .providerId(club.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(club.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(anarch.id())
                .build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        int bleedBefore = action.bleedAmount();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100366:bleed")
                .subjectId(anarch.id())
                .providerId(club.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(anarch.blood()).isEqualTo(4);
        assertThat(action.bleedAmount()).isEqualTo(bleedBefore + 1);

        // Once per bleed action
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100366:bleed")
                .subjectId(anarch.id())
                .providerId(club.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void visionsOfGehennaPreventsAllyBlocksAndAddsLimitedBleedAtSuperior() {
        Table t = createThreePlayerTable();
        CardView ravnos = spawnMinion(t, t.alice(), "201800", 5);
        ravnos.set(Attributes.CLAN, "Ravnos");
        ravnos.set(Disciplines.PRESENCE, "SUPERIOR");

        CardView ally = spawnMinion(t, t.bob(), "102322", 0);
        ally.set(Attributes.LIFE, 1);

        CardView visions1 = spawnHandCard(t, t.alice(), "102264");
        CardView visions2 = spawnHandCard(t, t.alice(), "102264");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(ravnos.id())
                .build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        int bleedBefore = action.bleedAmount();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102264_2")
                .subjectId(ravnos.id())
                .providerId(visions1.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(action.bleedAmount()).isEqualTo(bleedBefore + 2);

        // Second limited bleed modifier cannot be played on this action
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102264_2")
                .subjectId(ravnos.id())
                .providerId(visions2.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Pass acting impulse so Bob can attempt to block -> ally cannot block
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        assertThatThrownBy(() -> t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .minionId(ally.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void nightTerrorsReducesStealthToZeroAndGrantsRoundOneCombatEndsOnBlock() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 5);
        CardView reactor = spawnMinion(t, t.bob(), "201803", 5);
        reactor.set(Attributes.CLAN, "Ravnos");
        reactor.set(Disciplines.OBFUSCATE, "SUPERIOR");
        reactor.set(Disciplines.PRESENCE, "SUPERIOR");

        CardView nightTerrors = spawnHandCard(t, t.bob(), "102254");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor.id())
                .build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        action.set(Attributes.STEALTH, 2);
        assertThat(action.stealth()).isEqualTo(2);

        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Bob's Ravnos plays Night Terrors [OBF][PRE] -> stealth drops to 0
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("102254_2")
                .subjectId(reactor.id())
                .providerId(nightTerrors.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(reactor.blood()).isEqualTo(4);
        assertThat(action.stealth()).isEqualTo(0);

        // Reactor blocks -> combat begins with round-1 COMBAT_ENDS strike available
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(reactor.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        passAllActionImpulse(t);

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        passAllCombatImpulse(t);
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        // Alice chooses hand strike; Bob chooses COMBAT_ENDS from Night Terrors
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .kind(StrikeKind.COMBAT_ENDS)
                .strikeDefinitionId("102254:sce_strike")
                .build());
        t.game().handleAllEvents();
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
    }

    @Test
    void archonInvestigationBurnsActingMinionAndFailsBleedOfFourOrMore() {
        Table t = createThreePlayerTable();
        CardView bleeder = spawnMinion(t, t.alice(), "201800", 5);
        CardView archon = spawnHandCard(t, t.bob(), "100085");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(bleeder.id())
                .build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        action.set(Attributes.BLEED_AMOUNT, 4);

        // Pass impulses / decline blocks until BLOCKS_DECLINED
        for (int i = 0; i < 8 && action.state() != net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED; i++) {
            UUID imp = action.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (!imp.equals(t.alice().id())
                    && action.currentBlockingPlayerId().map(imp::equals).orElse(false)) {
                t.game().input().receive(extFor(t, imp), net.vekn.vtes.messages.DeclineBlocks.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            } else {
                t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            }
            t.game().handleAllEvents();
        }
        assertThat(action.state()).isEqualTo(net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED);

        // Bob plays Archon Investigation (out-of-turn master, 3 pool)
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        int bobPoolBefore = t.bob().pool();
        t.game().view().set(Attributes.PRIORITY_PLAYER, t.bob().id());
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100085")
                .subjectId(t.bob().id())
                .providerId(archon.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(bleeder.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
    }

    @Test
    void garibaldiMeucciMuseumExchangesAnarchCardAndEndsAnarchCombat() {
        Table t = createThreePlayerTable();
        CardView anarch1 = spawnMinion(t, t.alice(), "201800", 5);
        anarch1.set(Attributes.SECT, Sect.ANARCH.name());
        CardView anarch2 = spawnMinion(t, t.bob(), "201803", 5);
        anarch2.set(Attributes.SECT, Sect.ANARCH.name());

        CardView museum = spawnHandCard(t, t.alice(), "100809");
        CardView handCard = spawnHandCard(t, t.alice(), "100366");
        // Put an Anarch-requiring card (100051 Anarch Convert / 100366 Club Illusion / etc.) in ash heap
        Entity ashE = EntityUtils.card("100051", Region.ASH_HEAP, t.alice().id(), t.alice().id());
        ashE.set(Attributes.INDEX, "0");
        t.game().registerEntity(ashE);
        t.game().reconcile();
        CardView ashAnarchCard = t.game().getView(ashE.id(), CardView.class);

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100809")
                .subjectId(t.alice().id())
                .providerId(museum.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(museum.isInPlay()).isTrue();

        // Unlock phase: lock museum & pay 1 pool to exchange handCard for ashAnarchCard
        t.game().view().setPhase(Phase.UNLOCK);
        int poolBefore = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100809:exchange")
                .subjectId(t.alice().id())
                .providerId(museum.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.SOURCE_CARD).value(handCard.id().toString()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(ashAnarchCard.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(museum.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(handCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashAnarchCard.region()).isEqualTo(Region.HAND);

        // Unlock museum and start combat between two Anarchs -> lock museum before range to end combat
        museum.set(Attributes.LOCKED, false);
        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(anarch1.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(anarch2.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        passAllActionImpulse(t);

        assertThat(t.game().view().currentCombat()).isPresent();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100809:end_combat")
                .subjectId(t.alice().id())
                .providerId(museum.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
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

        assertThat(museum.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void powerbaseLosAngelesGrantsDiscardActionUnlocksAnarchAndCanBeStolen() {
        Table t = createThreePlayerTable();
        CardView aliceAnarch = spawnMinion(t, t.alice(), "201800", 5);
        aliceAnarch.set(Attributes.SECT, Sect.ANARCH.name());
        aliceAnarch.set(Attributes.LOCKED, true);

        CardView bobAnarch = spawnMinion(t, t.bob(), "201803", 5);
        bobAnarch.set(Attributes.SECT, Sect.ANARCH.name());

        CardView pbla = spawnHandCard(t, t.alice(), "101435");
        CardView anarchConvert = spawnHandCard(t, t.alice(), "100051");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101435")
                .subjectId(t.alice().id())
                .providerId(pbla.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(pbla.isInPlay()).isTrue();

        // Discard phase: lock PBLA for +1 discard phase action, discard Anarch Convert, then unlock aliceAnarch
        t.game().view().setPhase(Phase.DISCARD);
        t.alice().set(Attributes.DISCARD_ACTIONS, 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101435:discard_action")
                .subjectId(t.alice().id())
                .providerId(pbla.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(pbla.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().discardActions()).isEqualTo(1);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.DISCARD_CARD)
                .subjectId(t.alice().id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(anarchConvert.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(anarchConvert.region()).isEqualTo(Region.ASH_HEAP);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101435:unlock_anarch")
                .subjectId(t.alice().id())
                .providerId(pbla.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(aliceAnarch.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(aliceAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Bob's Anarch can steal PBLA as a directed action
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("101435:steal")
                .subjectId(bobAnarch.id())
                .providerId(pbla.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(pbla.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void weekOfNightmaresBuffsRavnosReplacesHuntAndBurnsOnZeroCounters() {
        Table t = createThreePlayerTable();
        CardView ravnos1 = spawnMinion(t, t.alice(), "201800", 2);
        ravnos1.set(Attributes.CLAN, "Ravnos");
        ravnos1.set(Attributes.STRENGTH, 1);

        CardView ravnos2 = spawnMinion(t, t.bob(), "201803", 2);
        ravnos2.set(Attributes.CLAN, "Ravnos");

        CardView week1 = spawnHandCard(t, t.alice(), "102166");
        CardView week2 = spawnHandCard(t, t.alice(), "102166");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 2);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102166")
                .subjectId(t.alice().id())
                .providerId(week1.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(week1.isInPlay()).isTrue();
        assertThat(week1.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0)).isEqualTo(10);

        // Only one Week of Nightmares can be played in a game
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102166")
                .subjectId(t.alice().id())
                .providerId(week2.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Ravnos get +1 bleed, +1 strength, and cannot hunt normally
        assertThat(ravnos1.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(ravnos1.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(2);
        t.game().view().setPhase(Phase.MINION);
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.HUNT)
                .subjectId(ravnos1.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Instead, Ravnos can steal 1 blood from another Ravnos via 102166:hunt
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102166:hunt")
                .subjectId(ravnos1.id())
                .providerId(week1.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(ravnos2.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(ravnos1.blood()).isEqualTo(3);
        assertThat(ravnos2.blood()).isEqualTo(1);

        // When Week of Nightmares drops to 0 counters during unlock phase:
        // ravnos1 (3 blood, 2 counters) pays 2 blood; ravnos2 (1 blood, 2 counters) burns!
        week1.set(Attributes.NIGHTMARE_COUNTERS, 1);
        ravnos1.set(Attributes.NIGHTMARE_COUNTERS, 2);
        ravnos2.set(Attributes.NIGHTMARE_COUNTERS, 1);
        t.game().view().setPhase(Phase.UNLOCK);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102166:move_counter")
                .subjectId(t.alice().id())
                .providerId(week1.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(ravnos2.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(week1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ravnos1.blood()).isEqualTo(1);
        assertThat(ravnos1.region()).isEqualTo(Region.READY);
        assertThat(ravnos2.region()).isEqualTo(Region.ASH_HEAP);
    }
}
