package net.vekn.vtes;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitions;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitions;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.CeaseBlock;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionMultiPlayerBlockingTest {

    private record FourPlayerTable(
            Game game,
            Environment env,
            Cards cards,
            GameActionDefinitions defs,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            PlayerView charles,
            UUID charlesExtId,
            PlayerView dave,
            UUID daveExtId) {

        UUID externalIdFor(UUID playerId) {
            if (alice.id().equals(playerId)) {
                return aliceExtId;
            }
            if (bob.id().equals(playerId)) {
                return bobExtId;
            }
            if (charles.id().equals(playerId)) {
                return charlesExtId;
            }
            if (dave.id().equals(playerId)) {
                return daveExtId;
            }
            throw new IllegalArgumentException("Unknown player ID: " + playerId);
        }
    }

    private FourPlayerTable createFourPlayerTable() {
        Cards cards = StandardCards.create();
        GameActionDefinitions defs = StandardGameActions.create(cards);
        ActionDefinitions actionDefs = StandardGameActions.actionDefinitions(cards);
        ActionEffectDefinitions stdEffectDefs = StandardGameActions.actionEffectDefinitions(cards);

        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(defs)
                .actionDefinitions(actionDefs)
                .actionEffectDefinitions(stdEffectDefs)
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();
        UUID daveExt = UUID.randomUUID();

        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
        Entity daveE = EntityUtils.player("Dave", gameId, daveExt);
        for (Entity p : List.of(aliceE, bobE, charlesE, daveE)) {
            p.set(Attributes.POOL, "20");
        }

        // Seating order: Alice -> Bob -> Charles -> Dave -> Alice
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, daveE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());
        charlesE.set(Attributes.PREY, daveE.id().toString());
        daveE.set(Attributes.PREDATOR, charlesE.id().toString());
        daveE.set(Attributes.PREY, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .entity(daveE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.handleAllEvents();
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new FourPlayerTable(
                game,
                env,
                cards,
                env.gameActionDefinitions(),
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExt,
                game.getView(daveE.id(), PlayerView.class),
                daveExt);
    }

    private static View addVampire(Game game, PlayerView owner, String cardId, Region region, int blood, boolean locked) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, blood)
                .attribute(Attributes.LOCKED, locked)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private static View addAlly(Game game, PlayerView owner, String cardId) {
        Entity e = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.LOCKED, false)
                .build();
        game.registerEntity(e);
        owner.reconcile();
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
            // drain queued events
        }
    }

    private static void drainUntilCancelWindow(Game game) {
        while (game.handleEvent() && game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            // advance argument resolution until cancel window opens
        }
    }

    private static void passImpulseForCurrentHolder(FourPlayerTable t) {
        UUID impulse = t.game().view().currentAction()
                .flatMap(ActionView::impulsePlayerId)
                .orElseThrow();
        t.game().input().receive(t.externalIdFor(impulse), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(impulse).build());
        drainQueue(t.game());
    }

    private static void passImpulseUntilHolder(FourPlayerTable t, UUID desiredPlayerId) {
        int guard = 10;
        while (guard-- > 0) {
            UUID current = t.game().view().currentAction()
                    .flatMap(ActionView::impulsePlayerId)
                    .orElseThrow();
            if (current.equals(desiredPlayerId)) {
                return;
            }
            passImpulseForCurrentHolder(t);
        }
        throw new AssertionError("Did not reach impulse holder " + desiredPlayerId);
    }

    private static ActionView startBleed(FourPlayerTable t, View actor, UUID expectedTargetPlayerId) {
        t.game().input().receive(t.aliceExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(actor.id()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.targetPlayerId()).contains(expectedTargetPlayerId);
        return action;
    }

    @Test
    void shouldEnforceDirectedPermanentAndUndirectedFixedOrderWithDeclineFinalityAndBounceReset() {
        FourPlayerTable t = createFourPlayerTable();
        View actor = addVampire(t.game(), t.alice(), "201557", Region.READY, 6, false);
        View charlesTorpor = addVampire(t.game(), t.charles(), "200001", Region.TORPOR, 2, true);
        View bobBlocker1 = addVampire(t.game(), t.bob(), "200002", Region.READY, 4, false);
        View bobDeflector = addVampire(t.game(), t.bob(), "201663", Region.READY, 4, false);
        View charlesBlocker = addVampire(t.game(), t.charles(), "201663", Region.READY, 7, false);
        View daveBlocker = addVampire(t.game(), t.dave(), "200003", Region.READY, 2, false);
        Entity deflectCard = addCardToHand(t.game(), t.bob(), "100518", 0);

        // 1. Undirected HUNT: fixed order is prey (Bob), then predator (Dave), leaving Charles for Tier 2
        t.game().input().receive(t.aliceExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(actor.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        ActionView hunt = t.game().view().currentAction().orElseThrow();
        assertThat(hunt.isDirected()).isFalse();
        assertThat(hunt.blockingOrder()).containsExactly(t.bob().id(), t.dave().id());
        assertThat(hunt.currentBlockingPlayerId()).contains(t.bob().id());

        // Charles cannot block during Bob's Tier-1 window; Charles passing completes full-table pass -> Bob auto-declines and predator Dave becomes current blocker
        passImpulseUntilHolder(t, t.charles().id());
        assertThatThrownBy(() -> t.game().input().receive(t.charlesExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).minionId(charlesBlocker.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        passImpulseForCurrentHolder(t); // 4th consecutive pass declines Bob and advances to predator Dave
        assertThat(hunt.hasDeclinedBlocks(t.bob().id())).isTrue();
        assertThat(hunt.currentBlockingPlayerId()).contains(t.dave().id());

        // Dave declines -> Tier 2 opens exclusively for Charles (Bob and Dave already declined)
        passImpulseUntilHolder(t, t.dave().id());
        t.game().input().receive(t.daveExtId(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.dave().id()).build());
        drainQueue(t.game());
        assertThat(hunt.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(hunt.isCrossTableBlockWindowOpen()).isTrue();
        assertThat(hunt.canPlayerDeclareBlock(t.bob().id())).isFalse();
        assertThat(hunt.canPlayerDeclareBlock(t.dave().id())).isFalse();
        assertThat(hunt.canPlayerDeclareBlock(t.charles().id())).isTrue();
        hunt.fail();
        drainQueue(t.game());

        // 2. Directed DIABLERIE on Charles's torpor vampire: only Charles is in Tier 1, then Bob & Dave in Tier 2
        actor.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.DIABLERIE).subjectId(actor.id()).build());
        t.game().input().receive(t.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(charlesTorpor.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        ActionView diablerie = t.game().view().currentAction().orElseThrow();
        assertThat(diablerie.isDirected()).isTrue();
        assertThat(diablerie.effectiveTargetPlayerId()).contains(t.charles().id());
        assertThat(diablerie.blockingOrder()).containsExactly(t.charles().id());
        assertThat(diablerie.currentBlockingPlayerId()).contains(t.charles().id());
        assertThat(CardRequirements.isDirectedAtController().test(t.game(), t.charles())).isTrue();
        assertThat(CardRequirements.isDirectedAtController().test(t.game(), t.bob())).isFalse();
        diablerie.fail();
        drainQueue(t.game());

        // 3. Bleed Alice -> Bob: B1 fails block -> Bob declines -> Tier 2 passes -> BLOCKS_DECLINED ->
        //    Deflection [DOM] bounces to Charles -> all block declines RESET, while ATTEMPTED_BLOCKERS keeps B1 barred!
        actor.set(Attributes.LOCKED, false);
        ActionView bleed = startBleed(t, actor, t.bob().id());
        bleed.set(Attributes.STEALTH, 1);
        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker1.id()).build());
        drainQueue(t.game());
        // B1 ceases losing block (intercept 0 < stealth 1) -> B1 recorded in ATTEMPTED_BLOCKERS
        t.game().input().receive(t.bobExtId(), CeaseBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());

        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        assertThat(bleed.hasDeclinedBlocks(t.bob().id())).isTrue();

        // Pass Tier 2 (Alice, Bob, Charles, Dave) into BLOCKS_DECLINED
        while (bleed.state() == ActionState.SELECT_BLOCKERS) {
            passImpulseForCurrentHolder(t);
        }
        assertThat(bleed.state()).isEqualTo(ActionState.BLOCKS_DECLINED);

        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("100518_2").providerId(deflectCard.id()).subjectId(bobDeflector.id())
                .build());
        t.game().input().receive(t.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.charles().id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(bleed.targetPlayerId()).contains(t.charles().id());
        assertThat(bleed.declinedBlockPlayerIds()).isEmpty(); // bounce cleared all block declines!
        assertThat(bleed.attemptedBlockerIds()).containsExactly(bobBlocker1.id()); // previous attempted blocker stays barred!

        // Redirect back to Bob to confirm Bob can decline/block again, while B1 is still barred in ATTEMPTED_BLOCKERS
        bleed.changeTargetPlayer(t.bob().id());
        assertThat(bleed.canPlayerDeclareBlock(t.bob().id())).isTrue();
        passImpulseUntilHolder(t, t.bob().id());
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobBlocker1)).isFalse();
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), daveBlocker)).isFalse();
        bleed.fail();
        drainQueue(t.game());
    }

    @Test
    void shouldStartBlockAttemptWithBlockingPlayerAndAllowNonInvolvedWakePlusTourettesVoice() {
        FourPlayerTable t = createFourPlayerTable();
        View actor = addVampire(t.game(), t.alice(), "201557", Region.READY, 6, false);
        View bobBlocker = addVampire(t.game(), t.bob(), "200001", Region.READY, 4, false);
        View bobMelVampire = addVampire(t.game(), t.bob(), "200091", Region.READY, 5, false); // MEL
        View charlesLockedMel = addVampire(t.game(), t.charles(), "200091", Region.READY, 5, true); // locked MEL

        Entity quiViveCard = addCardToHand(t.game(), t.charles(), "101321", 0);
        Entity touretteCharles = addCardToHand(t.game(), t.charles(), "102000", 1);
        Entity touretteBob = addCardToHand(t.game(), t.bob(), "102000", 0);

        ActionView bleed = startBleed(t, actor, t.bob().id());

        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker.id()).build());
        drainQueue(t.game());

        // BLOCK_ATTEMPT always starts with the blocking player holding impulse
        assertThat(bleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(bleed.impulsePlayerId()).contains(t.bob().id());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);
        assertThat(bleed.impulseOrder()).containsExactly(t.bob().id(), t.alice().id(), t.charles().id(), t.dave().id());

        // Bob passes (0 intercept >= 0 stealth) -> Alice gets impulse, raises stealth to 1, and passes -> Charles (non-involved!) gets REACTION_WINDOW impulse
        passImpulseForCurrentHolder(t); // Bob -> Alice
        assertThat(bleed.impulsePlayerId()).contains(t.alice().id());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);

        bleed.set(Attributes.STEALTH, 1);
        passImpulseForCurrentHolder(t); // Alice -> Charles
        assertThat(bleed.impulsePlayerId()).contains(t.charles().id());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);

        // Charles's locked MEL vampire plays On the Qui Vive -> remains physically LOCKED while awake for action
        assertThat(t.defs().byId("101321").isUsable(t.game(), charlesLockedMel)).isTrue();
        assertThat(t.defs().byId("102000_3").isUsable(t.game(), charlesLockedMel)).isFalse(); // locked before wake
        t.game().input().receive(t.charlesExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("101321").providerId(quiViveCard.id()).subjectId(charlesLockedMel.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(charlesLockedMel.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.isAwakeForAction(charlesLockedMel.id())).isTrue();
        assertThat(bleed.impulsePlayerId()).contains(t.charles().id());
        assertThat(bleed.consecutivePasses()).isZero();
        assertThat(t.game().getView(quiViveCard.id()).region()).isEqualTo(Region.ASH_HEAP);

        // Now Charles's awake vampire can play Tourette's Voice [MEL] on Bob's blocker,
        // while [mel] (102000_2) is unusable because Charles does not control bobBlocker!
        assertThat(t.defs().byId("102000_2").isUsable(t.game(), charlesLockedMel)).isFalse();
        assertThat(t.defs().byId("102000_3").isUsable(t.game(), charlesLockedMel)).isTrue();

        t.game().input().receive(t.charlesExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("102000_3").providerId(touretteCharles.id()).subjectId(charlesLockedMel.id()).build());
        t.game().input().receive(t.charlesExtId(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .argumentName(Attributes.TARGET_MINION).value(bobBlocker.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(bleed.intercept()).isEqualTo(1);
        assertThat(t.game().getView(touretteCharles.id()).region()).isEqualTo(Region.ASH_HEAP);

        // Increase stealth to 2 so intercept < stealth -> verify Bob's own minion can play [mel] (102000_2) targeting bobBlocker
        bleed.set(Attributes.STEALTH, 2);
        passImpulseUntilHolder(t, t.bob().id());
        assertThat(t.defs().byId("102000_2").isUsable(t.game(), bobMelVampire)).isTrue();
        t.game().input().receive(t.bobExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102000_2").providerId(touretteBob.id()).subjectId(bobMelVampire.id()).build());
        t.game().input().receive(t.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(bobBlocker.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(bleed.intercept()).isEqualTo(2);

        // Bob passes -> Alice declares blocked! -> Bob passes final impulse
        passImpulseUntilHolder(t, t.alice().id());
        t.game().input().receive(t.aliceExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.bob().pool()).isEqualTo(20);
    }

    @Test
    void shouldRestrictEaglesSightAndFalconsEyeOutsideNormalBlocksAndHandleForcedAwakeningBloodBurn() {
        FourPlayerTable t = createFourPlayerTable();
        View actor = addVampire(t.game(), t.alice(), "201557", Region.READY, 6, false);
        View bobAus = addVampire(t.game(), t.bob(), "201663", Region.READY, 6, false); // AUS
        View charlesAusLocked = addVampire(t.game(), t.charles(), "201663", Region.READY, 6, true); // AUS locked
        View daveSpiUnlocked = addVampire(t.game(), t.dave(), "200306", Region.READY, 6, false); // ani SPI
        View daveAniHelper = addVampire(t.game(), t.dave(), "200306", Region.READY, 6, false); // ani SPI
        View charlesForcedLocked = addVampire(t.game(), t.charles(), "200001", Region.READY, 5, true);

        Entity eagleBob = addCardToHand(t.game(), t.bob(), "100598", 0);
        Entity wakeCharles = addCardToHand(t.game(), t.charles(), "102137", 0);
        Entity eagleCharles = addCardToHand(t.game(), t.charles(), "100598", 1);
        Entity forcedCharles1 = addCardToHand(t.game(), t.charles(), "100760", 2);
        Entity forcedCharles2 = addCardToHand(t.game(), t.charles(), "100760", 3);
        Entity falconBob = addCardToHand(t.game(), t.bob(), "100694", 1);
        Entity falconDave1 = addCardToHand(t.game(), t.dave(), "100694", 0);
        Entity falconDave2 = addCardToHand(t.game(), t.dave(), "100694", 1);

        // 1. Bleed Alice -> Bob: Eagle's Sight [AUS] & Falcon's Eye [SPI] are strictly forbidden for normal blocker Bob and in Tier 1
        ActionView bleed1 = startBleed(t, actor, t.bob().id());
        passImpulseUntilHolder(t, t.bob().id());
        assertThat(t.defs().byId("100598_2").isUsable(t.game(), bobAus)).isFalse();
        assertThat(t.defs().byId("100694_3").isUsable(t.game(), daveSpiUnlocked)).isFalse();

        // Bob declines -> Tier 2 opens; Bob STILL cannot use Eagle's Sight [AUS] (normal blocker!)
        t.game().input().receive(t.bobExtId(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        assertThat(bleed1.isCrossTableBlockWindowOpen()).isTrue();
        passImpulseUntilHolder(t, t.bob().id());
        assertThat(t.defs().byId("100598_2").isUsable(t.game(), bobAus)).isFalse();

        // During Tier 1 earlier check (also confirm Dave cannot use [SPI] while Charles would be next if Bob hadn't declined; tested on bleed1 Tier 2)
        // Advance Tier 2 impulse to Charles -> Charles wakes with Wake with Evening's Freshness and plays Eagle's Sight [AUS]
        passImpulseUntilHolder(t, t.charles().id());
        assertThat(t.defs().byId("100598_2").isUsable(t.game(), charlesAusLocked)).isFalse(); // locked before wake
        t.game().input().receive(t.charlesExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("102137").providerId(wakeCharles.id()).subjectId(charlesAusLocked.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(charlesAusLocked.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        assertThat(t.defs().byId("100598_2").isUsable(t.game(), charlesAusLocked)).isTrue();
        t.game().input().receive(t.charlesExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("100598_2").providerId(eagleCharles.id()).subjectId(charlesAusLocked.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        // Eagle's Sight [AUS] grants 0 intercept! Enters BLOCK_ATTEMPT with impulse on Charles
        assertThat(bleed1.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(bleed1.blockingMinionId()).contains(charlesAusLocked.id());
        assertThat(bleed1.currentBlockingPlayerId()).contains(t.charles().id());
        assertThat(bleed1.impulsePlayerId()).contains(t.charles().id());
        assertThat(bleed1.intercept()).isZero();

        // At 0 intercept >= 0 stealth, Charles cannot cease block; raise stealth to 1 so Charles can cease
        assertThatThrownBy(() -> t.game().input().receive(t.charlesExtId(), CeaseBlock.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        bleed1.set(Attributes.STEALTH, 1);
        t.game().input().receive(t.charlesExtId(), CeaseBlock.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        assertThat(bleed1.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleed1.currentBlockingPlayerId()).isEmpty();
        assertThat(bleed1.hasAttemptedBlock(charlesAusLocked.id())).isTrue();

        // Dave plays Falcon's Eye [SPI] in Tier 2 -> blocks cross-table with 0 intercept against 1 stealth
        passImpulseUntilHolder(t, t.dave().id());
        assertThat(t.defs().byId("100694_3").isUsable(t.game(), daveSpiUnlocked)).isTrue();
        t.game().input().receive(t.daveExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.dave().id())
                .actionId("100694_3").providerId(falconDave1.id()).subjectId(daveSpiUnlocked.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(bleed1.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(bleed1.blockingMinionId()).contains(daveSpiUnlocked.id());
        assertThat(bleed1.intercept()).isZero(); // [SPI] itself adds no intercept
        // Same minion cannot play another copy of Falcon's Eye in the same action
        assertThat(t.defs().byId("100694").isUsable(t.game(), daveSpiUnlocked)).isFalse();
        assertThat(t.defs().byId("100694_2").isUsable(t.game(), daveSpiUnlocked)).isFalse();
        // A different minion controlled by Dave cannot gain intercept for daveSpiUnlocked via self-only [ani] Falcon's Eye (canGainIntercept requires isBlockingMinion)
        assertThat(t.defs().byId("100694").isUsable(t.game(), daveAniHelper)).isFalse();
        bleed1.set(Attributes.STEALTH, 0);
        passImpulseUntilHolder(t, t.alice().id());
        t.game().input().receive(t.aliceExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.daveExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.dave().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());

        // Verify [ani] Falcon's Eye (100694) pays 1 blood for +1 intercept when blocking undirected HUNT (base stealth=1)
        actor.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(actor.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        ActionView hunt = t.game().view().currentAction().orElseThrow();
        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        assertThat(hunt.currentBlockingPlayerId()).contains(t.dave().id());
        passImpulseUntilHolder(t, t.dave().id());
        assertThat(t.defs().byId("100694_3").isUsable(t.game(), daveAniHelper)).isFalse();
        t.game().input().receive(t.daveExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.dave().id()).minionId(daveAniHelper.id()).build());
        drainQueue(t.game());
        assertThat(t.defs().byId("100694").isUsable(t.game(), daveAniHelper)).isTrue();
        t.game().input().receive(t.daveExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.dave().id())
                .actionId("100694").providerId(falconDave2.id()).subjectId(daveAniHelper.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(hunt.intercept()).isEqualTo(1);
        assertThat(daveAniHelper.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        passImpulseUntilHolder(t, t.alice().id());
        t.game().input().receive(t.aliceExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.daveExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.dave().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());

        // 2. Forced Awakening: burns 1 blood if subject did NOT successfully block, burns 0 blood if subject DID block
        actor.set(Attributes.LOCKED, false);
        ActionView bleed2 = startBleed(t, actor, t.bob().id());
        passImpulseUntilHolder(t, t.charles().id());
        t.game().input().receive(t.charlesExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("100760").providerId(forcedCharles1.id()).subjectId(charlesForcedLocked.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        // Let bleed2 resolve unblocked -> charlesForcedLocked did not block -> burns 1 blood (5 -> 4)
        while (t.game().view().currentAction().isPresent()) {
            ActionView a = t.game().view().currentAction().orElseThrow();
            UUID imp = a.impulsePlayerId().orElseThrow();
            if (a.state() == ActionState.SELECT_BLOCKERS && java.util.Optional.of(imp).equals(a.currentBlockingPlayerId())) {
                t.game().input().receive(t.externalIdFor(imp), DeclineBlocks.builder()
                        .gameId(t.game().id()).playerId(imp).build());
                drainQueue(t.game());
            } else {
                passImpulseForCurrentHolder(t);
            }
        }
        assertThat(charlesForcedLocked.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.bob().pool()).isEqualTo(19);

        // Bob bleeds his prey Charles: charlesForcedLocked wakes with Forced Awakening and blocks -> burns 0 blood!
        View bobAttacker = addVampire(t.game(), t.bob(), "200001", Region.READY, 4, false);
        t.game().view().setActivePlayer(t.bob().id());
        t.game().input().receive(t.bobExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId(StandardGameActions.BLEED).subjectId(bobAttacker.id()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        passImpulseUntilHolder(t, t.charles().id());
        t.game().input().receive(t.charlesExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("100760").providerId(forcedCharles2.id()).subjectId(charlesForcedLocked.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).minionId(charlesForcedLocked.id()).build());
        drainQueue(t.game());
        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());
        assertThat(charlesForcedLocked.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // blocked -> 0 blood burned!

        // Confirm Bob's [aus] Eagle's Sight (100598) works normally in BLOCK_ATTEMPT
        t.game().view().setActivePlayer(t.alice().id());
        actor.set(Attributes.LOCKED, false);
        ActionView bleed3 = startBleed(t, actor, t.bob().id());
        bleed3.set(Attributes.STEALTH, 2);
        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobAus.id()).build());
        drainQueue(t.game());
        assertThat(t.defs().byId("100598").isUsable(t.game(), bobAus)).isTrue();
        t.game().input().receive(t.bobExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("100598").providerId(eagleBob.id()).subjectId(bobAus.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(bleed3.intercept()).isEqualTo(1);
        bleed3.fail();
        drainQueue(t.game());
        assertThat(t.game().getView(falconBob.id()).region()).isEqualTo(Region.HAND);
    }

    @Test
    void shouldSupportAnnekePassiveCrossTableSecondTraditionOrganizedResistanceAndJsonReload() {
        FourPlayerTable t = createFourPlayerTable();
        View aliceVampire = addVampire(t.game(), t.alice(), "201557", Region.READY, 6, false);
        View aliceAlly = addAlly(t.game(), t.alice(), "102217");
        View bobLockedPrince = addVampire(t.game(), t.bob(), "200107", Region.READY, 6, true); // Anson (Prince)
        View bobLockedBaron = addVampire(t.game(), t.bob(), "201664", Region.READY, 6, true); // Adrino (Anarch Baron)
        View bobLockedAnarch = addVampire(t.game(), t.bob(), "201661", Region.READY, 3, true); // Coach Tyrone (Anarch)
        View charlesAnneke = addVampire(t.game(), t.charles(), "200106", Region.READY, 6, false); // Anneke

        Entity secondTrad = addCardToHand(t.game(), t.bob(), "101706", 0);
        Entity orgResBlock = addCardToHand(t.game(), t.bob(), "102230", 1);
        Entity orgResIntercept = addCardToHand(t.game(), t.bob(), "102230", 2);
        Entity quiViveBob = addCardToHand(t.game(), t.bob(), "101321", 3);
        Entity quiViveCharles = addCardToHand(t.game(), t.charles(), "101321", 0);

        // 1. Anneke blocks Vampire bleed in Tier 2 passively via DeclareBlock, then fails against Ally action
        ActionView vampBleed = startBleed(t, aliceVampire, t.bob().id());
        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        assertThat(vampBleed.isCrossTableBlockWindowOpen()).isTrue();

        // Save and reload mid-Tier-2 while Bob declined, check quiViveCharles usability & DECLINED_BLOCK_PLAYERS
        t.game().input().receive(t.aliceExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        assertThat(vampBleed.impulsePlayerId()).contains(t.charles().id());

        String savedJson = t.game().toJson();
        Game reloaded = new Game.Builder().environment(t.env()).fromJson(savedJson).build();
        reloaded.reconcile();
        ActionView rBleed = reloaded.view().currentAction().orElseThrow();
        assertThat(rBleed.isCrossTableBlockWindowOpen()).isTrue();
        assertThat(rBleed.hasDeclinedBlocks(t.bob().id())).isTrue();
        assertThat(rBleed.impulsePlayerId()).contains(t.charles().id());
        assertThat(CardRequirements.canDeclareBlock().test(reloaded, reloaded.getView(charlesAnneke.id()))).isTrue();
        assertThat(CardRequirements.canDeclareBlock().test(reloaded, reloaded.getView(bobLockedPrince.id()))).isFalse();

        // Anneke declares passive cross-table block cleanly on original game
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), charlesAnneke)).isTrue();
        t.game().input().receive(t.charlesExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).minionId(charlesAnneke.id()).build());
        drainQueue(t.game());
        assertThat(vampBleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(vampBleed.blockingMinionId()).contains(charlesAnneke.id());
        passImpulseUntilHolder(t, t.alice().id());
        t.game().input().receive(t.aliceExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());

        // Anneke locked + woken via On the Qui Vive can STILL passively block Vampire,
        // but CANNOT passively block Ally action!
        aliceVampire.set(Attributes.LOCKED, false);
        charlesAnneke.set(Attributes.LOCKED, true);
        t.game().input().receive(t.aliceExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(aliceAlly.id()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        ActionView allyBleed = t.game().view().currentAction().orElseThrow();
        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        passImpulseUntilHolder(t, t.charles().id());
        t.game().input().receive(t.charlesExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("101321").providerId(quiViveCharles.id()).subjectId(charlesAnneke.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), charlesAnneke)).isFalse();
        assertThatThrownBy(() -> t.game().input().receive(t.charlesExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).minionId(charlesAnneke.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        allyBleed.fail();
        drainQueue(t.game());

        // 2. Second Tradition: Domain [locked Prince mode 2] pays 1 blood, unlocks, declares block with +2 intercept
        ActionView secTradBleed = startBleed(t, aliceVampire, t.bob().id());
        secTradBleed.set(Attributes.STEALTH, 2);
        passImpulseUntilHolder(t, t.bob().id());
        assertThat(t.defs().byId("101706_2").isUsable(t.game(), bobLockedPrince)).isTrue();
        t.game().input().receive(t.bobExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101706_2").providerId(secondTrad.id()).subjectId(bobLockedPrince.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(bobLockedPrince.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobLockedPrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(secTradBleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(secTradBleed.blockingMinionId()).contains(bobLockedPrince.id());
        assertThat(secTradBleed.intercept()).isEqualTo(2);
        passImpulseUntilHolder(t, t.alice().id());
        t.game().input().receive(t.aliceExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());

        // 3. Organized Resistance (102230):
        //    Mode 2: locked Baron unlocks another Anarch (Coach Tyrone) -> +1 intercept & blocks
        aliceVampire.set(Attributes.LOCKED, false);
        ActionView orgResBleed = startBleed(t, aliceVampire, t.bob().id());
        orgResBleed.set(Attributes.STEALTH, 1);
        passImpulseUntilHolder(t, t.bob().id());
        assertThat(t.defs().byId("102230_2").isUsable(t.game(), bobLockedBaron)).isTrue();
        t.game().input().receive(t.bobExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102230_2").providerId(orgResBlock.id()).subjectId(bobLockedBaron.id()).build());
        t.game().input().receive(t.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(bobLockedAnarch.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(bobLockedBaron.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobLockedAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(orgResBleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(orgResBleed.blockingMinionId()).contains(bobLockedAnarch.id());
        assertThat(orgResBleed.intercept()).isEqualTo(1);
        // Organized Resistance forces the unlocked Anarch to block: Bob cannot cease or decline while intercept (1) >= stealth (1)
        assertThat(orgResBleed.canPlayerCeaseBlock(t.bob().id())).isFalse();
        assertThat(orgResBleed.canPlayerDeclineBlocks(t.bob().id())).isFalse();
        assertThatThrownBy(() -> t.game().input().receive(t.bobExtId(), CeaseBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.game().input().receive(t.bobExtId(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        passImpulseUntilHolder(t, t.alice().id());
        // Acting player cannot pass impulse when stealth (1) <= intercept (1) — must add stealth or DeclareBlocked
        assertThat(orgResBleed.canPlayerPassImpulse(t.alice().id())).isFalse();
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.game().input().receive(t.aliceExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());

        //    Mode 1: on a new bleed where Coach Tyrone blocks, locked Baron plays Mode 1 to give Coach Tyrone +1 intercept
        aliceVampire.set(Attributes.LOCKED, false);
        bobLockedAnarch.set(Attributes.LOCKED, false);
        ActionView orgResInterceptBleed = startBleed(t, aliceVampire, t.bob().id());
        orgResInterceptBleed.set(Attributes.STEALTH, 1);
        passImpulseUntilHolder(t, t.bob().id());
        t.game().input().receive(t.bobExtId(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobLockedAnarch.id()).build());
        drainQueue(t.game());
        assertThat(t.defs().byId("102230").isUsable(t.game(), bobLockedBaron)).isTrue();
        t.game().input().receive(t.bobExtId(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102230").providerId(orgResIntercept.id()).subjectId(bobLockedBaron.id()).build());
        t.game().input().receive(t.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(bobLockedAnarch.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(orgResInterceptBleed.intercept()).isEqualTo(1);
        passImpulseUntilHolder(t, t.alice().id());
        t.game().input().receive(t.aliceExtId(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExtId(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());

        // Sanity check Bob's On the Qui Vive card
        assertThat(t.defs().byId("101321").isAssignable(t.game(), bobLockedBaron)).isTrue();
        assertThat(t.game().getView(quiViveBob.id()).region()).isEqualTo(Region.HAND);
    }

    private static void finishCombatNoDamage(Game game) {
        CombatView combat = game.view().currentCombat().orElseThrow();
        for (int s = 0; s < 3; s++) {
            for (int p = 0; p < 2; p++) {
                game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
                drainQueue(game);
            }
        }
        game.queue().push(Events.chooseStrike(
                combat.actingPlayerId(), StrikeKind.COMBAT_ENDS, null, null, null, false, false));
        game.queue().push(Events.chooseStrike(
                combat.defendingPlayerId(), StrikeKind.HAND_STRIKE, null, null, null, false, false));
        drainQueue(game);
        for (int p = 0; p < 2; p++) {
            game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
            drainQueue(game);
        }
    }
}
