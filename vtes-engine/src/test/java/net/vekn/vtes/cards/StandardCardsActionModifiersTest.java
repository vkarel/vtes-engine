package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.CeaseBlock;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardCardsActionModifiersTest {

    private record Table(
            Game game,
            GameActionDefinitions defs,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView charles,
            UUID charlesExt) {
    }

    private Table createTable() {
        Cards cards = StandardCards.create();
        GameActionDefinitions defs = StandardGameActions.create(cards);
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(defs)
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
        aliceE.set(Attributes.POOL, "10");
        bobE.set(Attributes.POOL, "10");
        charlesE.set(Attributes.POOL, "9");

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Table(
                game,
                defs,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExt);
    }

    private static View addReadyVampire(Game game, PlayerView owner, String cardId, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        return game.getView(e.id());
    }

    private static Entity addCardToHand(Game game, PlayerView owner, String cardId, int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(card);
        owner.reconcile();
        return card;
    }

    private static void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayerId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayerId));
            game.handleEvent();
        }
    }

    private static void drainQueue(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static void drainUntilCancelWindow(Game game) {
        while (game.handleEvent() && game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            // advance until cancel window opens
        }
    }

    private ActionView startBleed(Table t, View actor, UUID actorExt) {
        t.game().input().receive(actorExt, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(actor.controllerId())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor.id())
                .build());
        t.game().input().receive(actorExt, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(actor.controllerId())
                .argumentName(Attributes.TARGET_PLAYER)
                .value(t.bob().id().toString())
                .build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        return t.game().view().currentAction().orElseThrow();
    }

    private ActionView startHunt(Table t, View actor, UUID actorExt) {
        t.game().input().receive(actorExt, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(actor.controllerId())
                .actionId(StandardGameActions.HUNT)
                .subjectId(actor.id())
                .build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        return t.game().view().currentAction().orElseThrow();
    }

    private void declareBlockWithIntercept(Table t, View blocker, int intercept) {
        blocker.set(Attributes.INTERCEPT, intercept);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
    }

    private void playModifier(Table t, View actor, String actionDefId, Entity cardEntity) {
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(actionDefId)
                .providerId(cardEntity.id())
                .subjectId(actor.id())
                .build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
    }

    @Test
    void shouldPlayPureStealthModifiersWithActionConditionsAndBloodCosts() {
        Table t = createTable();
        View adrino = addReadyVampire(t.game(), t.alice(), "201664", 5); // PRO, DOM
        View appius = addReadyVampire(t.game(), t.alice(), "200124", 5); // OBT, DOM, +1 stealth
        View abraham = addReadyVampire(t.game(), t.alice(), "201634", 5); // OBF, DOM
        View flier = addReadyVampire(t.game(), t.alice(), "200001", 4);
        flier.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR.name());
        View bobBlocker = addReadyVampire(t.game(), t.bob(), "200002", 4);

        Entity earthControlCard = addCardToHand(t.game(), t.alice(), "100600", 0);
        Entity earthControlSupCard = addCardToHand(t.game(), t.alice(), "100600", 1);
        Entity shadowPlayCard = addCardToHand(t.game(), t.alice(), "101743", 2);
        Entity shroudBleedSupCard = addCardToHand(t.game(), t.alice(), "101775", 3);

        // 1. Earth Control (100600 / 100600_2) requires active blocker with intercept >= stealth and pays 1 blood
        ActionView bleed1 = startBleed(t, adrino, t.aliceExt());
        assertThat(t.defs().byId("100600").isUsable(t.game(), adrino)).isFalse();
        assertThat(t.defs().byId("100600_2").isUsable(t.game(), adrino)).isFalse();

        declareBlockWithIntercept(t, bobBlocker, 2); // intercept 2 >= stealth 0 -> Alice impulse
        assertThat(t.defs().byId("100600").isUsable(t.game(), adrino)).isTrue();
        assertThat(t.defs().byId("100600_2").isUsable(t.game(), adrino)).isTrue();

        playModifier(t, adrino, "100600_2", earthControlSupCard);
        assertThat(bleed1.stealth()).isEqualTo(2);
        assertThat(adrino.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        // Stealth (2) == intercept (2) -> still usable at inf? No, 100600 is same cardId so already played,
        // and card mechanics match intercept >= stealth. Fail out of bleed1 cleanly.
        assertThat(t.defs().byId("100600").isUsable(t.game(), adrino)).isFalse();
        bleed1.fail();
        drainQueue(t.game());

        // Also test inferior Earth Control (+1 stealth) on a fresh bleed
        adrino.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView bleed1b = startBleed(t, adrino, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 0);
        playModifier(t, adrino, "100600", earthControlCard);
        assertThat(bleed1b.stealth()).isEqualTo(1);
        assertThat(adrino.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        bleed1b.fail();
        drainQueue(t.game());

        // 2. Shroud of Night (101775 [obt] not bleed vs 101775_2 [OBT] allowed on bleed) & Soar unusable on bleed
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView bleed2 = startBleed(t, appius, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 1); // Appius has +1 innate stealth -> 1 == intercept 1
        assertThat(t.defs().byId("101775").isUsable(t.game(), appius)).isFalse();
        assertThat(t.defs().byId("101775_2").isUsable(t.game(), appius)).isTrue();
        assertThat(t.defs().byId("100769").isUsable(t.game(), abraham)).isFalse();
        assertThat(t.defs().byId("101818").isUsable(t.game(), flier)).isFalse();

        playModifier(t, appius, "101775_2", shroudBleedSupCard);
        assertThat(bleed2.stealth()).isEqualTo(2); // 1 innate + 1 Shroud
        assertThat(appius.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // 0 blood cost
        bleed2.fail();
        drainQueue(t.game());

        // 3. Shadow Play (101743_2) on Hunt (+2 stealth, -1 blood)
        appius.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView hunt1 = startHunt(t, appius, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 2); // hunt 1 + Appius 1 = 2 == intercept 2
        assertThat(t.defs().byId("101775").isUsable(t.game(), appius)).isTrue(); // inferior works on non-bleed
        playModifier(t, appius, "101743_2", shadowPlayCard);
        assertThat(hunt1.stealth()).isEqualTo(4); // 1 hunt + 1 Appius + 2 Shadow Play
        assertThat(appius.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.defs().byId("101775").isUsable(t.game(), appius)).isFalse();
        assertThat(t.defs().byId("101775_2").isUsable(t.game(), appius)).isFalse();
        hunt1.fail();
        drainQueue(t.game());
    }

    @Test
    void shouldTestNonBleedAndUndirectedStealthModifiersOnHunt() {
        Table t = createTable();
        View appius = addReadyVampire(t.game(), t.alice(), "200124", 5); // OBT, +1 stealth
        View abraham = addReadyVampire(t.game(), t.alice(), "201634", 5); // OBF
        View flier = addReadyVampire(t.game(), t.alice(), "200001", 4);
        flier.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR.name());
        View bobBlocker = addReadyVampire(t.game(), t.bob(), "200002", 4);

        Entity forgottenHuntCard = addCardToHand(t.game(), t.alice(), "100769", 0);
        Entity shroudHuntInfCard = addCardToHand(t.game(), t.alice(), "101775", 1);
        Entity shadowInfCard = addCardToHand(t.game(), t.alice(), "101743", 2);
        Entity soarHuntCard = addCardToHand(t.game(), t.alice(), "101818", 3);

        // Forgotten Labyrinth (100769_2) on Hunt (+3 stealth, -1 blood), rejected on bleed
        ActionView bleedCheck = startBleed(t, abraham, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 2);
        assertThat(t.defs().byId("100769").isUsable(t.game(), abraham)).isFalse();
        assertThat(t.defs().byId("100769_2").isUsable(t.game(), abraham)).isFalse();
        bleedCheck.fail();
        drainQueue(t.game());

        abraham.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView huntAbraham = startHunt(t, abraham, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 1); // hunt 1 == intercept 1
        assertThat(t.defs().byId("100769_2").isUsable(t.game(), abraham)).isTrue();
        playModifier(t, abraham, "100769_2", forgottenHuntCard);
        assertThat(huntAbraham.stealth()).isEqualTo(4); // 1 hunt + 3 Forgotten Labyrinth
        assertThat(abraham.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        huntAbraham.fail();
        drainQueue(t.game());

        // Shroud of Night [obt] (101775) & Shadow Play [obt] (101743) on Appius Hunt
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView huntAppius = startHunt(t, appius, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 2); // hunt 1 + Appius 1 == 2
        assertThat(t.defs().byId("101775").isUsable(t.game(), appius)).isTrue();
        playModifier(t, appius, "101775", shroudHuntInfCard);
        assertThat(huntAppius.stealth()).isEqualTo(3);
        // Stealth (3) > intercept (2) -> Shadow Play unusable until blocker raises intercept
        assertThat(t.defs().byId("101743").isUsable(t.game(), appius)).isFalse();
        bobBlocker.set(Attributes.INTERCEPT, 3);
        assertThat(t.defs().byId("101743").isUsable(t.game(), appius)).isTrue();
        playModifier(t, appius, "101743", shadowInfCard);
        assertThat(huntAppius.stealth()).isEqualTo(4);
        assertThat(appius.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        huntAppius.fail();
        drainQueue(t.game());

        // Soar (101818) unusable on directed bleed, usable on undirected Hunt (+1 stealth)
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView bleedFlier = startBleed(t, flier, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 1);
        assertThat(t.defs().byId("101818").isUsable(t.game(), flier)).isFalse();
        bleedFlier.fail();
        drainQueue(t.game());

        flier.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView huntFlier = startHunt(t, flier, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 1);
        assertThat(t.defs().byId("101818").isUsable(t.game(), flier)).isTrue();
        playModifier(t, flier, "101818", soarHuntCard);
        assertThat(huntFlier.stealth()).isEqualTo(2); // 1 hunt + 1 Soar
        huntFlier.fail();
        drainQueue(t.game());
    }

    @Test
    void shouldEnforceBlockRestrictionsAndInterceptPenalties() {
        Table t = createTable();
        View alexis = addReadyVampire(t.game(), t.alice(), "200050", 6); // Ravnos, cap 8, OBF, PRO
        View abaddon = addReadyVampire(t.game(), t.alice(), "201663", 5); // Salubri, cap 8, DOM
        View aaradhya = addReadyVampire(t.game(), t.alice(), "201733", 5); // Power & Inner Voice, cap 10, DOM FOR POT PRE
        View agaitas = addReadyVampire(t.game(), t.alice(), "200019", 5); // Harbinger of Skulls, cap 6

        View bobYounger = addReadyVampire(t.game(), t.bob(), "200001", 4); // cap 4, for/pre/ser
        View bobObt = addReadyVampire(t.game(), t.bob(), "200003", 4); // cap 2, obt
        View bobCap8 = addReadyVampire(t.game(), t.bob(), "200030", 6); // cap 9, obf/qui/AUS/CEL/PRE

        // 1. Mantle of the Moon (101162) at action announcement: 4 blood cost, forbids all blockers
        Entity mantleCard = addCardToHand(t.game(), t.alice(), "101162", 0);
        ActionView bleedMantle = startBleed(t, alexis, t.aliceExt());
        assertThat(t.defs().byId("101162").isUsable(t.game(), alexis)).isTrue();
        playModifier(t, alexis, "101162", mantleCard);
        assertThat(alexis.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(bleedMantle.isBlockingForbidden(bobYounger)).isTrue();
        assertThat(bleedMantle.isBlockingForbidden(bobObt)).isTrue();
        bleedMantle.fail();
        drainQueue(t.game());

        // 2. Elder Impersonation (100617_2) during BLOCK_ATTEMPT: ceases block, forbids re-block, pays 1 blood;
        //    also verifies asActionIsAnnounced() is false after a block attempt occurred
        alexis.set(Attributes.LOCKED, false);
        alexis.set(Attributes.BLOOD, 6);
        Entity elderImpCard = addCardToHand(t.game(), t.alice(), "100617", 1);
        ActionView bleedElder = startBleed(t, alexis, t.aliceExt());
        assertThat(CardRequirements.asActionIsAnnounced().test(t.game(), alexis)).isTrue();
        declareBlockWithIntercept(t, bobYounger, 1);
        assertThat(t.defs().byId("101162").isUsable(t.game(), alexis)).isFalse(); // blockAttempt > 0
        playModifier(t, alexis, "100617_2", elderImpCard);
        assertThat(alexis.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(bleedElder.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleedElder.blockingMinionId()).isEmpty();
        assertThat(bleedElder.hasAttemptedBlock(bobYounger.id())).isTrue();
        assertThat(bleedElder.isBlockingForbidden(bobYounger)).isTrue();
        assertThat(CardRequirements.asActionIsAnnounced().test(t.game(), alexis)).isFalse();
        bleedElder.fail();
        drainQueue(t.game());

        // 3. Forced Confessional (102250 [dom] -1 intercept vs 102250_2 [DOM] fail & forbid) + Seduction (101712 / 101712_2)
        bobYounger.set(Attributes.LOCKED, false);
        bobObt.set(Attributes.LOCKED, false);
        Entity seduceInfCard = addCardToHand(t.game(), t.alice(), "101712", 2);
        Entity seduceSupCard = addCardToHand(t.game(), t.alice(), "101712", 3);
        Entity confInfCard = addCardToHand(t.game(), t.alice(), "102250", 4);
        Entity confSupCard = addCardToHand(t.game(), t.alice(), "102250", 5);

        ActionView bleedSalubri = startBleed(t, abaddon, t.aliceExt()); // cap 8
        // Seduction [dom] rejects older target (bobCap8 has cap 9) and keeps GATHERING_ARGUMENTS, then accepts bobYounger (cap 4)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101712").providerId(seduceInfCard.id()).subjectId(abaddon.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobCap8.id().toString()).build());
        drainQueue(t.game());
        assertThat(bleedSalubri.isBlockingForbidden(bobCap8)).isFalse();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobYounger.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(bleedSalubri.isBlockingForbidden(bobYounger)).isTrue();

        // bobObt blocks with intercept 2 -> Forced Confessional [dom] reduces intercept 2 -> 1
        declareBlockWithIntercept(t, bobObt, 2);
        playModifier(t, abaddon, "102250", confInfCard);
        assertThat(bleedSalubri.intercept()).isEqualTo(1);
        // bobObt ceases, another ready blocker bobAlt declares block attempt 2 -> Confessional attempt-1 penalty does NOT leak
        View bobAlt = addReadyVampire(t.game(), t.bob(), "200002", 4);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), CeaseBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        bobAlt.set(Attributes.INTERCEPT, 2);
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobAlt.id()).build());
        drainQueue(t.game());
        assertThat(bleedSalubri.intercept()).isEqualTo(2);
        bleedSalubri.fail();
        drainQueue(t.game());

        // On a new action, Seduction [DOM] accepts older vampire (bobCap8, cap 9 > Abaddon cap 8)
        // and Forced Confessional [DOM] fails attempt 1 and forbids bobAlt from re-blocking
        abaddon.set(Attributes.LOCKED, false);
        bobAlt.set(Attributes.LOCKED, false);
        ActionView bleedSalubriSup = startBleed(t, abaddon, t.aliceExt());
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101712_2").providerId(seduceSupCard.id()).subjectId(abaddon.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobCap8.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(bleedSalubriSup.isBlockingForbidden(bobCap8)).isTrue();

        declareBlockWithIntercept(t, bobAlt, 2);
        playModifier(t, abaddon, "102250_2", confSupCard);
        assertThat(bleedSalubriSup.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleedSalubriSup.isBlockingForbidden(bobAlt)).isTrue();
        bleedSalubriSup.fail();
        drainQueue(t.game());

        // 4. Relentlessness (102337 / 102337_2) & Dominant Personality (102316 / 102316_2) with Aaradhya
        bobAlt.set(Attributes.LOCKED, false);
        Entity domPersSupCard = addCardToHand(t.game(), t.alice(), "102316", 6);
        Entity domPersInfCard = addCardToHand(t.game(), t.alice(), "102316", 7);
        Entity relentSupCard = addCardToHand(t.game(), t.alice(), "102337", 8);
        Entity relentInfCard = addCardToHand(t.game(), t.alice(), "102337", 9);

        ActionView bleedAaradhya = startBleed(t, aaradhya, t.aliceExt());
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102316_2").providerId(domPersSupCard.id()).subjectId(aaradhya.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobCap8.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(bleedAaradhya.isBlockingForbidden(bobCap8)).isTrue();

        declareBlockWithIntercept(t, bobAlt, 2);
        playModifier(t, aaradhya, "102337_2", relentSupCard);
        assertThat(aaradhya.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(bleedAaradhya.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleedAaradhya.isBlockingForbidden(bobAlt)).isTrue();
        bleedAaradhya.fail();
        drainQueue(t.game());

        // Inferior Dominant Personality (-1 intercept) + Relentlessness (+1 stealth) on a second action
        aaradhya.set(Attributes.LOCKED, false);
        bobAlt.set(Attributes.LOCKED, false);
        ActionView bleedAaradhyaInf = startBleed(t, aaradhya, t.aliceExt());
        declareBlockWithIntercept(t, bobAlt, 2);
        playModifier(t, aaradhya, "102316", domPersInfCard);
        assertThat(bleedAaradhyaInf.intercept()).isEqualTo(1);
        playModifier(t, aaradhya, "102337", relentInfCard);
        assertThat(aaradhya.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(bleedAaradhyaInf.stealth()).isEqualTo(1);
        bleedAaradhyaInf.fail();
        drainQueue(t.game());

        // 5. Acheron Vortex (100016): -1 intercept for blocker without [nec]/[obt], 0 penalty for blocker with [obt]
        bobYounger.set(Attributes.LOCKED, false);
        bobObt.set(Attributes.LOCKED, false);
        Entity acheronCard = addCardToHand(t.game(), t.alice(), "100016", 10);
        ActionView bleedAgaitas = startBleed(t, agaitas, t.aliceExt());
        playModifier(t, agaitas, "100016", acheronCard);
        bobYounger.set(Attributes.INTERCEPT, 1); // lacks nec/obt -> 1 - 1 = 0
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobYounger.id()).build());
        drainQueue(t.game());
        assertThat(bleedAgaitas.intercept()).isZero();
        t.game().input().receive(t.bobExt(), CeaseBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        bobObt.set(Attributes.INTERCEPT, 1);
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobObt.id()).build());
        drainQueue(t.game());
        assertThat(bleedAgaitas.intercept()).isEqualTo(1); // has obt -> no penalty
    }

    @Test
    void shouldEnforceLimitedAndConditionalBleedModifiersAndPayPoolHelper() {
        Table t = createTable();
        View abraham = addReadyVampire(t.game(), t.alice(), "201634", 5); // DOM, OBF (Malkavian)
        View aleister = addReadyVampire(t.game(), t.alice(), "200043", 5); // DEM, PRE (Malkavian)
        View aisha = addReadyVampire(t.game(), t.alice(), "200030", 5); // PRE (Toreador)
        View adhiambo = addReadyVampire(t.game(), t.alice(), "200013", 5); // VIC (Tzimisce)
        View bobBlocker = addReadyVampire(t.game(), t.bob(), "200002", 4);

        Entity condCard = addCardToHand(t.game(), t.alice(), "100401", 0);
        Entity threatsCard = addCardToHand(t.game(), t.alice(), "101978", 1);
        Entity cmdBeastSupCard = addCardToHand(t.game(), t.alice(), "100381", 2);
        Entity bondingSupCard = addCardToHand(t.game(), t.alice(), "100236", 3);
        Entity confusionSupCard = addCardToHand(t.game(), t.alice(), "100405", 4);
        Entity eyesOfChaosCard = addCardToHand(t.game(), t.alice(), "100682", 5);
        Entity aireMalkCard = addCardToHand(t.game(), t.alice(), "100031", 6);
        Entity aireTorSupCard = addCardToHand(t.game(), t.alice(), "100031", 7);
        Entity aireTorInfCard = addCardToHand(t.game(), t.alice(), "100031", 8);
        Entity foreshadowCard = addCardToHand(t.game(), t.alice(), "100765", 9);
        Entity changelingInfCard = addCardToHand(t.game(), t.alice(), "100324", 10);
        Entity changelingSupCard = addCardToHand(t.game(), t.alice(), "100324", 11);

        // 1. Conditioning [DOM] (100401_2) grants +3 bleed, deducts 1 blood, blocks other limited bleed cards,
        //    while Command of the Beast [DOM] (100381_2) still stacks +1 (total 1 + 3 + 1 = 5)
        ActionView bleedDom = startBleed(t, abraham, t.aliceExt());
        playModifier(t, abraham, "100401_2", condCard);
        assertThat(abraham.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(bleedDom.bleedAmount()).isEqualTo(4);
        assertThat(bleedDom.hasPlayedLimitedBleedModifier()).isTrue();
        for (String blockedLimitedId : List.of("101978", "101978_2", "100236", "100236_2", "100381", "100765", "100765_2")) {
            assertThat(t.defs().byId(blockedLimitedId).isUsable(t.game(), abraham)).isFalse();
        }
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101978").providerId(threatsCard.id()).subjectId(abraham.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(t.defs().byId("100381_2").isUsable(t.game(), abraham)).isTrue();
        playModifier(t, abraham, "100381_2", cmdBeastSupCard);
        assertThat(bleedDom.bleedAmount()).isEqualTo(5);
        bleedDom.fail();
        drainQueue(t.game());

        // 2. Bonding [DOM] (100236_2) & Foreshadowing Destruction [DOM] (100765_2) target-pool reactivity
        abraham.set(Attributes.LOCKED, false);
        ActionView bleedForeshadow = startBleed(t, abraham, t.aliceExt()); // Bob has pool == 10
        assertThat(bleedForeshadow.blockingMinionId()).isEmpty();
        playModifier(t, abraham, "100765_2", foreshadowCard);
        assertThat(bleedForeshadow.bleedAmount()).isEqualTo(1); // +0 since Bob has 10 pool
        bleedForeshadow.changeTargetPlayer(t.charles().id()); // Charles has 9 pool
        assertThat(bleedForeshadow.bleedAmount()).isEqualTo(4); // 1 + 3
        bleedForeshadow.changeTargetPlayer(t.bob().id()); // back to Bob (10 pool)
        assertThat(bleedForeshadow.bleedAmount()).isEqualTo(1);
        bleedForeshadow.fail();
        drainQueue(t.game());

        abraham.set(Attributes.LOCKED, false);
        ActionView bleedBonding = startBleed(t, abraham, t.aliceExt());
        assertThat(t.defs().byId("100236_2").isUsable(t.game(), abraham)).isTrue();
        playModifier(t, abraham, "100236_2", bondingSupCard);
        assertThat(bleedBonding.stealth()).isEqualTo(1);
        assertThat(bleedBonding.bleedAmount()).isEqualTo(2);
        bleedBonding.fail();
        drainQueue(t.game());

        // 3. Confusion [DEM] (100405_2) (+1 stealth, +1 bleed without blocker) + Aire of Elation non-Toreador vs Toreador
        ActionView bleedAleister = startBleed(t, aleister, t.aliceExt());
        assertThat(t.defs().byId("100405_2").isUsable(t.game(), aleister)).isTrue();
        playModifier(t, aleister, "100405_2", confusionSupCard);
        assertThat(bleedAleister.stealth()).isEqualTo(1);
        assertThat(bleedAleister.bleedAmount()).isEqualTo(2);
        assertThat(t.defs().byId("100682_2").isUsable(t.game(), aleister)).isFalse(); // limited already used
        assertThat(t.defs().byId("100031_2").isUsable(t.game(), aleister)).isFalse();
        bleedAleister.fail();
        drainQueue(t.game());

        aleister.set(Attributes.LOCKED, false);
        ActionView bleedAireMalk = startBleed(t, aleister, t.aliceExt());
        playModifier(t, aleister, "100031_2", aireMalkCard);
        assertThat(aleister.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(bleedAireMalk.bleedAmount()).isEqualTo(3); // 1 base + 2 [PRE] + 0 non-Toreador
        bleedAireMalk.fail();
        drainQueue(t.game());

        ActionView bleedAishaSup = startBleed(t, aisha, t.aliceExt());
        playModifier(t, aisha, "100031_2", aireTorSupCard);
        assertThat(aisha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(bleedAishaSup.bleedAmount()).isEqualTo(5); // 2 base (+1 innate) + 2 [PRE] + 1 Toreador
        bleedAishaSup.fail();
        drainQueue(t.game());

        aisha.set(Attributes.LOCKED, false);
        ActionView bleedAishaInf = startBleed(t, aisha, t.aliceExt());
        playModifier(t, aisha, "100031", aireTorInfCard);
        assertThat(bleedAishaInf.bleedAmount()).isEqualTo(4); // 2 base (+1 innate) + 1 [pre] + 1 Toreador
        bleedAishaInf.fail();
        drainQueue(t.game());

        // 4. Eyes of Chaos [DEM] & Changeling ([vic] limited bleed + [VIC] unlimited stealth)
        aleister.set(Attributes.LOCKED, false);
        ActionView bleedEyes = startBleed(t, aleister, t.aliceExt());
        playModifier(t, aleister, "100682_2", eyesOfChaosCard);
        assertThat(bleedEyes.bleedAmount()).isEqualTo(3);
        bleedEyes.fail();
        drainQueue(t.game());

        ActionView bleedChangeling = startBleed(t, adhiambo, t.aliceExt());
        playModifier(t, adhiambo, "100324", changelingInfCard);
        assertThat(bleedChangeling.bleedAmount()).isEqualTo(2);
        assertThat(t.defs().byId("100324_2").isUsable(t.game(), adhiambo)).isFalse();
        bleedChangeling.fail();
        drainQueue(t.game());

        adhiambo.set(Attributes.LOCKED, false);
        ActionView bleedChangelingSup = startBleed(t, adhiambo, t.aliceExt());
        declareBlockWithIntercept(t, bobBlocker, 0);
        playModifier(t, adhiambo, "100324_2", changelingSupCard);
        assertThat(bleedChangelingSup.stealth()).isEqualTo(1);
        bleedChangelingSup.fail();
        drainQueue(t.game());

        // 5. StandardGameActions payment helpers edge & oust coverage
        StandardGameActions.payBlood(null, 1);
        StandardGameActions.payBlood(adhiambo, 0);
        StandardGameActions.paySubjectBlood(null, 1);
        StandardGameActions.payPool(t.game(), null, 1);
        StandardGameActions.payPool(t.game(), t.bob(), 0);
        StandardGameActions.payPool(t.game(), t.charles(), 4); // 9 -> 5
        assertThat(t.charles().pool()).isEqualTo(5);
        assertThat(t.charles().isOusted()).isFalse();
        StandardGameActions.payPool(t.game(), t.charles(), 5); // 5 -> 0 -> deferred to CheckGameStateEvent
        assertThat(t.charles().pool()).isZero();
        assertThat(t.charles().isOusted()).isFalse();
        t.game().queue().push(Events.checkGameState());
        drainQueue(t.game());
        assertThat(t.charles().isOusted()).isTrue();
    }
}
