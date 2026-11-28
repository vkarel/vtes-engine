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
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardCardsReactionsTest {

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
        charlesE.set(Attributes.POOL, "10");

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
        game.handleAllEvents();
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

    private ActionView startBleed(Table t, View actor, UUID actorExt, UUID targetPlayerId) {
        t.game().input().receive(actorExt, net.vekn.vtes.messages.ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(actor.controllerId())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor.id())
                .build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.targetPlayerId()).contains(targetPlayerId);
        return action;
    }

    private ActionView startHunt(Table t, View actor, UUID actorExt) {
        t.game().input().receive(actorExt, net.vekn.vtes.messages.ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(actor.controllerId())
                .actionId(StandardGameActions.HUNT)
                .subjectId(actor.id())
                .build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        return t.game().view().currentAction().orElseThrow();
    }

    private void declareBlockWithStealth(Table t, ActionView action, int stealth, View blocker) {
        action.set(Attributes.STEALTH, stealth);
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        drainQueue(t.game());
    }

    private void passTierTwoIfOpen(Table t, UUID actorExt, UUID actorId) {
        while (t.game().view().currentAction()
                .map(a -> a.state() == ActionState.SELECT_BLOCKERS)
                .orElse(false)) {
            UUID impulse = t.game().view().currentAction().orElseThrow().impulsePlayerId().orElseThrow();
            UUID extId = impulse.equals(actorId) ? actorExt
                    : impulse.equals(t.bob().id()) ? t.bobExt() : t.charlesExt();
            t.game().input().receive(extId, net.vekn.vtes.messages.PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(impulse).build());
            drainQueue(t.game());
        }
    }

    private void enterBlocksDeclinedBobImpulse(Table t, UUID actorExt, UUID actorId) {
        t.game().input().receive(actorExt, net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(actorId).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        passTierTwoIfOpen(t, actorExt, actorId);
        t.game().input().receive(actorExt, net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(actorId).build());
        drainQueue(t.game());
    }

    private void playReactionNoArgs(Table t, View reactor, String actionDefId, Entity cardEntity) {
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId(actionDefId)
                .providerId(cardEntity.id())
                .subjectId(reactor.id())
                .build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
    }

    private void playRedirectReaction(Table t, View reactor, String actionDefId, Entity cardEntity, UUID targetPlayerId) {
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId(actionDefId)
                .providerId(cardEntity.id())
                .subjectId(reactor.id())
                .build());
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .argumentName(Attributes.TARGET_PLAYER)
                .value(targetPlayerId.toString())
                .build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
    }

    @Test
    void shouldPlayInterceptReactionsWithStealthAndConditionChecks() {
        Table t = createTable();
        // Actors
        View aabbt = addReadyVampire(t.game(), t.alice(), "200001", 5); // Independent, untitled, no cel
        View aisling = addReadyVampire(t.game(), t.alice(), "201788", 5); // Camarilla Primogen (titled), cel
        View adana = addReadyVampire(t.game(), t.alice(), "200011", 6); // Camarilla Inner Circle, CEL

        // Reactors for Bob
        View abaddon = addReadyVampire(t.game(), t.bob(), "201663", 5); // AUS, DOM, FOR
        View aisha = addReadyVampire(t.game(), t.bob(), "200030", 5); // Anarch, AUS, CEL, PRE
        View accorri = addReadyVampire(t.game(), t.bob(), "200010", 5); // Giovanni
        View agrippina = addReadyVampire(t.game(), t.bob(), "200022", 5); // Nosferatu untitled
        View alonso = addReadyVampire(t.game(), t.bob(), "200060", 6); // Nosferatu Justicar (titled)
        View alMuntathir = addReadyVampire(t.game(), t.bob(), "200038", 5); // Black Hand, AUS
        View flier = addReadyVampire(t.game(), t.bob(), "200002", 4);
        flier.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR.name());

        Entity enhancedInf = addCardToHand(t.game(), t.bob(), "100644", 0);
        Entity enhancedSup = addCardToHand(t.game(), t.bob(), "100644", 1);
        Entity patrolCard = addCardToHand(t.game(), t.bob(), "101374", 2);
        Entity protRacketUnt = addCardToHand(t.game(), t.bob(), "101501", 3);
        Entity protRacketTit = addCardToHand(t.game(), t.bob(), "101501", 4);
        Entity rooftopInf = addCardToHand(t.game(), t.bob(), "101651", 5);
        Entity rooftopSup = addCardToHand(t.game(), t.bob(), "101651", 6);
        Entity steadInf = addCardToHand(t.game(), t.bob(), "101864", 7);
        Entity venetianCard = addCardToHand(t.game(), t.bob(), "102105", 8);
        Entity warrensUnt = addCardToHand(t.game(), t.bob(), "102216", 9);
        Entity warrensTit = addCardToHand(t.game(), t.bob(), "102216", 10);
        Entity watchCmdCard = addCardToHand(t.game(), t.bob(), "102154", 11);
        Entity telMisInfCard = addCardToHand(t.game(), t.bob(), "101949", 12);
        Entity myEnemyInfCard = addCardToHand(t.game(), t.bob(), "101259", 13);

        // 1. Enhanced Senses (100644 / 100644_2), Rooftop Shadow [cel], Venetian Conference invalid vs Independent
        ActionView bleedAabbt = startBleed(t, aabbt, t.aliceExt(), t.bob().id());
        // Cannot gain intercept without blocker when stealth == intercept
        assertThat(t.defs().byId("100644").isUsable(t.game(), abaddon)).isFalse();
        declareBlockWithStealth(t, bleedAabbt, 3, abaddon);
        assertThat(t.defs().byId("102105").isUsable(t.game(), accorri)).isFalse(); // accorri isn't blocking, and actor is Independent
        playReactionNoArgs(t, abaddon, "100644_2", enhancedSup);
        assertThat(bleedAabbt.intercept()).isEqualTo(2); // 2 < 3 -> can still gain intercept
        bleedAabbt.fail();
        drainQueue(t.game());

        // Enhanced Senses [aus] (+1) raises intercept 1 == stealth 1 -> afterwards canGainIntercept() is false
        aabbt.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedAabbt2 = startBleed(t, aabbt, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedAabbt2, 1, abaddon);
        playReactionNoArgs(t, abaddon, "100644", enhancedInf);
        assertThat(bleedAabbt2.intercept()).isEqualTo(1);
        assertThat(t.defs().byId("101949").isUsable(t.game(), abaddon)).isFalse(); // intercept == stealth
        bleedAabbt2.fail();
        drainQueue(t.game());

        // 2. Patrol (101374), Protection Racket (101501 untitled vs titled), Telepathic Misdirection [aus], My Enemy's Enemy [aus]
        aabbt.set(Attributes.LOCKED, false);
        ActionView bleedFlier = startBleed(t, aabbt, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedFlier, 1, flier);
        playReactionNoArgs(t, flier, "101374", patrolCard);
        assertThat(bleedFlier.intercept()).isEqualTo(1);
        bleedFlier.fail();
        drainQueue(t.game());

        aabbt.set(Attributes.LOCKED, false);
        ActionView bleedProtUnt = startBleed(t, aabbt, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedProtUnt, 1, aisha);
        playReactionNoArgs(t, aisha, "101501", protRacketUnt);
        assertThat(bleedProtUnt.intercept()).isEqualTo(1); // actor untitled -> +1
        bleedProtUnt.fail();
        drainQueue(t.game());

        aisha.set(Attributes.LOCKED, false);
        ActionView bleedProtTit = startBleed(t, aisling, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedProtTit, 3, aisha);
        playReactionNoArgs(t, aisha, "101501", protRacketTit);
        assertThat(bleedProtTit.intercept()).isEqualTo(2); // actor titled (Primogen) -> +2
        // With intercept 2 < stealth 3, Watch Commander [blkhnd] wouldn't match Aisha; check Telepathic Misdirection [aus]
        assertThat(t.defs().byId("101651").isUsable(t.game(), aisha)).isFalse(); // aisling has [cel]
        assertThat(t.defs().byId("101651_2").isUsable(t.game(), aisha)).isTrue(); // aisling lacks [CEL]
        playReactionNoArgs(t, aisha, "101949", telMisInfCard);
        assertThat(bleedProtTit.intercept()).isEqualTo(3);
        assertThat(aisha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        bleedProtTit.fail();
        drainQueue(t.game());

        // 3. Rooftop Shadow [cel] & [CEL], Venetian Conference, Watch Commander, My Enemy's Enemy [aus]
        aabbt.set(Attributes.LOCKED, false);
        aisha.set(Attributes.LOCKED, false);
        ActionView bleedRooftopInf = startBleed(t, aabbt, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedRooftopInf, 1, aisha); // aabbt lacks cel
        assertThat(t.defs().byId("101651").isUsable(t.game(), aisha)).isTrue();
        playReactionNoArgs(t, aisha, "101651", rooftopInf);
        assertThat(bleedRooftopInf.intercept()).isEqualTo(1);
        assertThat(aisha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        bleedRooftopInf.fail();
        drainQueue(t.game());

        // Adana (Camarilla, CEL): Venetian Conference works, Rooftop Shadow [CEL] rejected, My Enemy's Enemy [aus] works
        ActionView bleedAdana = startBleed(t, adana, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedAdana, 3, accorri);
        assertThat(t.defs().byId("102105").isUsable(t.game(), accorri)).isTrue();
        playReactionNoArgs(t, accorri, "102105", venetianCard);
        assertThat(bleedAdana.intercept()).isEqualTo(2);
        assertThat(accorri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        bleedAdana.fail();
        drainQueue(t.game());

        adana.set(Attributes.LOCKED, false);
        aisha.set(Attributes.LOCKED, false);
        ActionView bleedAdanaRooftop = startBleed(t, adana, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedAdanaRooftop, 2, aisha);
        assertThat(t.defs().byId("101651_2").isUsable(t.game(), aisha)).isFalse(); // Adana has CEL
        assertThat(t.defs().byId("101949").isUsable(t.game(), aisha)).isTrue();
        bleedAdanaRooftop.fail();
        drainQueue(t.game());

        aisling.set(Attributes.LOCKED, false);
        aisha.set(Attributes.LOCKED, false);
        ActionView bleedAislingRooftop = startBleed(t, aisling, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedAislingRooftop, 2, aisha);
        assertThat(t.defs().byId("101651_2").isUsable(t.game(), aisha)).isTrue(); // Aisling has cel, not CEL
        playReactionNoArgs(t, aisha, "101651_2", rooftopSup);
        assertThat(bleedAislingRooftop.intercept()).isEqualTo(1);
        bleedAislingRooftop.fail();
        drainQueue(t.game());

        adana.set(Attributes.LOCKED, false);
        ActionView bleedWatch = startBleed(t, adana, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedWatch, 3, alMuntathir);
        assertThat(t.defs().byId("102154").isUsable(t.game(), alMuntathir)).isTrue();
        playReactionNoArgs(t, alMuntathir, "102154", watchCmdCard);
        assertThat(bleedWatch.intercept()).isEqualTo(1);
        playReactionNoArgs(t, alMuntathir, "101259", myEnemyInfCard);
        assertThat(bleedWatch.intercept()).isEqualTo(2);
        bleedWatch.fail();
        drainQueue(t.game());

        // Undirected Hunt: Steadfastness [for] & Watch Commander & The Warrens are NOT usable
        adana.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        alMuntathir.set(Attributes.LOCKED, false);
        ActionView huntUndir = startHunt(t, adana, t.aliceExt());
        declareBlockWithStealth(t, huntUndir, 2, agrippina);
        assertThat(t.defs().byId("102216").isUsable(t.game(), agrippina)).isFalse();
        assertThat(t.defs().byId("101864").isUsable(t.game(), agrippina)).isFalse();
        huntUndir.fail();
        drainQueue(t.game());

        // Directed bleed: The Warrens untitled (+2) vs titled (+3) and Steadfastness [for] (+1)
        adana.set(Attributes.LOCKED, false);
        agrippina.set(Attributes.LOCKED, false);
        ActionView bleedWarrensUnt = startBleed(t, adana, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedWarrensUnt, 3, agrippina);
        playReactionNoArgs(t, agrippina, "102216", warrensUnt);
        assertThat(bleedWarrensUnt.intercept()).isEqualTo(2);
        assertThat(agrippina.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        bleedWarrensUnt.fail();
        drainQueue(t.game());

        adana.set(Attributes.LOCKED, false);
        ActionView bleedWarrensTit = startBleed(t, adana, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedWarrensTit, 4, alonso);
        playReactionNoArgs(t, alonso, "102216", warrensTit);
        assertThat(bleedWarrensTit.intercept()).isEqualTo(3);
        assertThat(alonso.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        bleedWarrensTit.fail();
        drainQueue(t.game());

        adana.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedSteadInf = startBleed(t, adana, t.aliceExt(), t.bob().id());
        declareBlockWithStealth(t, bleedSteadInf, 2, abaddon);
        assertThat(t.defs().byId("101864").isUsable(t.game(), abaddon)).isTrue();
        playReactionNoArgs(t, abaddon, "101864", steadInf);
        assertThat(bleedSteadInf.intercept()).isEqualTo(1);
        bleedSteadInf.fail();
        drainQueue(t.game());
    }

    @Test
    void shouldPlayBleedReductionReactionsWithSectAndTraitRestrictions() {
        Table t = createTable();
        View adana = addReadyVampire(t.game(), t.alice(), "200011", 6); // Camarilla, +2 bleed (base 3)
        View aabbt = addReadyVampire(t.game(), t.alice(), "200001", 4); // Independent, base 1
        View appius = addReadyVampire(t.game(), t.alice(), "200124", 5); // Sabbat Black Hand, base 1

        View abaddon = addReadyVampire(t.game(), t.bob(), "201663", 5); // Independent, AUS FOR
        View alMuntathir = addReadyVampire(t.game(), t.bob(), "200038", 5); // Black Hand, AUS

        Entity counterInf = addCardToHand(t.game(), t.bob(), "101948", 0);
        Entity counterSup = addCardToHand(t.game(), t.bob(), "101948", 1);
        Entity steadSup = addCardToHand(t.game(), t.bob(), "101864", 2);
        Entity bannerCard = addCardToHand(t.game(), t.bob(), "100132", 3);
        Entity truthCard = addCardToHand(t.game(), t.bob(), "102043", 4);

        // 1. Camarilla Adana bleeds Bob (base bleed 3): Telepathic Counter [AUS] (-2), Banner (-1) -> 0
        ActionView bleedAdana = startBleed(t, adana, t.aliceExt(), t.bob().id());
        assertThat(bleedAdana.bleedAmount()).isEqualTo(3);
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());

        playReactionNoArgs(t, abaddon, "101948_2", counterSup); // -2
        assertThat(bleedAdana.bleedAmount()).isEqualTo(1);
        playReactionNoArgs(t, abaddon, "100132", bannerCard); // -1 (Adana is Camarilla)
        assertThat(bleedAdana.bleedAmount()).isZero();
        // Truth in Ink (-2) floors at 0
        assertThat(t.defs().byId("102043").isUsable(t.game(), alMuntathir)).isTrue(); // Adana not Black Hand
        playReactionNoArgs(t, alMuntathir, "102043", truthCard);
        assertThat(bleedAdana.bleedAmount()).isZero();
        bleedAdana.fail();
        drainQueue(t.game());

        // 2. Independent Aabbt bleeds Bob: Banner of Neutrality is NOT usable vs Independent
        ActionView bleedAabbt = startBleed(t, aabbt, t.aliceExt(), t.bob().id());
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());
        assertThat(t.defs().byId("100132").isUsable(t.game(), abaddon)).isFalse();
        assertThat(t.defs().byId("101864_2").isUsable(t.game(), abaddon)).isTrue();
        playReactionNoArgs(t, abaddon, "101864_2", steadSup); // -1 -> bleed drops 1 -> 0
        assertThat(bleedAabbt.bleedAmount()).isZero();
        bleedAabbt.fail();
        drainQueue(t.game());

        // 3. Black Hand Appius bleeds Bob: Truth in Ink is NOT usable vs Black Hand; Telepathic Counter [aus] & Banner work
        ActionView bleedAppius = startBleed(t, appius, t.aliceExt(), t.bob().id());
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());
        assertThat(t.defs().byId("102043").isUsable(t.game(), alMuntathir)).isFalse();
        assertThat(t.defs().byId("100132").isUsable(t.game(), abaddon)).isTrue();
        playReactionNoArgs(t, alMuntathir, "101948", counterInf); // -1 -> bleed drops 1 -> 0
        assertThat(bleedAppius.bleedAmount()).isZero();
        bleedAppius.fail();
        drainQueue(t.game());
    }

    @Test
    void shouldRedirectBleedsInBlocksDeclinedAndEnforceTwoPlayerAndPredatorRules() {
        Table t = createTable();
        // Alice controls Lucian (cap 11, +3 bleed -> 4) & Aabbt (cap 4, base bleed 1)
        View lucian = addReadyVampire(t.game(), t.alice(), "200871", 6);
        View aabbt = addReadyVampire(t.game(), t.alice(), "200001", 4);
        // Bob controls Abaddon (cap 8, AUS DOM)
        View abaddon = addReadyVampire(t.game(), t.bob(), "201663", 8);

        Entity deflectInfCard = addCardToHand(t.game(), t.bob(), "100518", 0);
        Entity deflectSupCard = addCardToHand(t.game(), t.bob(), "100518", 1);
        Entity redirectInfCard = addCardToHand(t.game(), t.bob(), "101578", 2);
        Entity redirectSupCard = addCardToHand(t.game(), t.bob(), "101578", 3);
        Entity telMisSupCard = addCardToHand(t.game(), t.bob(), "101949", 4);
        Entity myEnemySupCard = addCardToHand(t.game(), t.bob(), "101259", 5);

        // 1. Deflection [DOM] (100518_2): unusable in SELECT_BLOCKERS; in BLOCKS_DECLINED, rejects Alice/Bob, pays 1 blood,
        //    does NOT lock Abaddon, redirects bleed Alice -> Charles, and resets to SELECT_BLOCKERS
        ActionView bleed1 = startBleed(t, lucian, t.aliceExt(), t.bob().id());
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        assertThat(t.defs().byId("100518_2").isUsable(t.game(), abaddon)).isFalse(); // SELECT_BLOCKERS

        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        passTierTwoIfOpen(t, t.aliceExt(), t.alice().id());
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        assertThat(bleed1.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(t.defs().byId("100518_2").isUsable(t.game(), abaddon)).isTrue();

        // Validator rejects acting player (Alice) and self (Bob), then accepts Charles
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("100518_2").providerId(deflectSupCard.id()).subjectId(abaddon.id()).build());
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.alice().id().toString()).build());
        assertThatThrownBy(() -> drainQueue(t.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(bleed1.targetPlayerId()).contains(t.bob().id());

        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.charles().id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(bleed1.targetPlayerId()).contains(t.charles().id());
        assertThat(bleed1.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleed1.blockingOrder()).containsExactly(t.charles().id());
        assertThat(abaddon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isFalse(); // [DOM] does not lock
        bleed1.fail();
        drainQueue(t.game());

        // 2. Deflection [dom] (100518): locks Abaddon and pays 1 blood
        lucian.set(Attributes.LOCKED, false);
        ActionView bleed2 = startBleed(t, lucian, t.aliceExt(), t.bob().id());
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());
        assertThat(t.defs().byId("101578").isUsable(t.game(), abaddon)).isFalse(); // Lucian (11) >= Abaddon (8)
        assertThat(t.defs().byId("101578_2").isUsable(t.game(), abaddon)).isTrue(); // Redirection [DOM] ignores capacity
        playRedirectReaction(t, abaddon, "100518", deflectInfCard, t.charles().id());
        assertThat(bleed2.targetPlayerId()).contains(t.charles().id());
        assertThat(abaddon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        bleed2.fail();
        drainQueue(t.game());

        // 3. Redirection [dom] (101578) vs younger Aabbt (cap 4 < 8) & Redirection [DOM] (101578_2) vs older Lucian (cap 11)
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedYoung = startBleed(t, aabbt, t.aliceExt(), t.bob().id());
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());
        assertThat(t.defs().byId("101578").isUsable(t.game(), abaddon)).isTrue();
        playRedirectReaction(t, abaddon, "101578", redirectInfCard, t.charles().id());
        assertThat(bleedYoung.targetPlayerId()).contains(t.charles().id());
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        bleedYoung.fail();
        drainQueue(t.game());

        lucian.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedOlder = startBleed(t, lucian, t.aliceExt(), t.bob().id());
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());
        playRedirectReaction(t, abaddon, "101578_2", redirectSupCard, t.charles().id());
        assertThat(bleedOlder.targetPlayerId()).contains(t.charles().id());
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        bleedOlder.fail();
        drainQueue(t.game());

        // 4. Telepathic Misdirection [AUS] (101949_2): locks & pays 1 blood in BLOCKS_DECLINED
        lucian.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedTelMis = startBleed(t, lucian, t.aliceExt(), t.bob().id());
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        assertThat(t.defs().byId("101949_2").isUsable(t.game(), abaddon)).isFalse(); // SELECT_BLOCKERS
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        passTierTwoIfOpen(t, t.aliceExt(), t.alice().id());
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        assertThat(t.defs().byId("101949_2").isUsable(t.game(), abaddon)).isTrue();
        playRedirectReaction(t, abaddon, "101949_2", telMisSupCard, t.charles().id());
        assertThat(bleedTelMis.targetPlayerId()).contains(t.charles().id());
        assertThat(abaddon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        bleedTelMis.fail();
        drainQueue(t.game());

        // 5. My Enemy's Enemy [AUS] (101259_2): redirects Alice's bleed on Bob to Alice's predator (Charles)
        //    and locks Abaddon without requiring TARGET_PLAYER argument
        lucian.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedEnemy = startBleed(t, lucian, t.aliceExt(), t.bob().id());
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());
        assertThat(t.defs().byId("101259_2").isUsable(t.game(), abaddon)).isTrue();
        playReactionNoArgs(t, abaddon, "101259_2", myEnemySupCard);
        assertThat(bleedEnemy.targetPlayerId()).contains(t.charles().id());
        assertThat(bleedEnemy.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        bleedEnemy.fail();
        drainQueue(t.game());

        // 6. Unusable when acting player is NOT Bob's predator or when only 2 Methuselahs remain
        abaddon.set(Attributes.LOCKED, false);
        t.game().view().oustPlayer(t.charles());
        drainQueue(t.game());

        lucian.set(Attributes.LOCKED, false);
        ActionView bleedTwoPlayer = startBleed(t, lucian, t.aliceExt(), t.bob().id());
        enterBlocksDeclinedBobImpulse(t, t.aliceExt(), t.alice().id());
        for (String redirectId : List.of("100518", "100518_2", "101578", "101578_2", "101949_2", "101259_2")) {
            assertThat(t.defs().byId(redirectId).isUsable(t.game(), abaddon)).isFalse();
        }
        bleedTwoPlayer.fail();
        drainQueue(t.game());
    }
}
