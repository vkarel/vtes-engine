package net.vekn.vtes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.CheckGameStateEvent;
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
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionEndToEndTest {

    private record TableFixture(
            Game game,
            Environment env,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            PlayerView charles,
            UUID charlesExtId,
            View actor,
            View bobBlocker1,
            View bobBlocker2,
            View charlesVentrue) {
    }

    private TableFixture createThreePlayerFixture(List<String> effectLog) {
        Cards standard = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        for (String id : List.of("100001", "200001", "200002", "200003")) {
            cardMap.put(id, standard.byId(id));
        }

        // Custom Ventrue vampire for Charles
        cardMap.put("990300", CardBuilder.create("990300")
                .name("Ventrue Noble")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .build());

        // Conditional modifier: +2 bleed, plus +1 if target controls a ready Ventrue
        cardMap.put("990301", CardBuilder.create("990301")
                .name("Ventrue-Aware Conditioning")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed")
                                .conditionalDelta(
                                        Attributes.BLEED_AMOUNT,
                                        1,
                                        "+1 bleed vs Ventrue controller",
                                        (g, act, eff) -> act.targetPlayer()
                                                .map(tp -> controlsMinionMatching(allOf(isReady(), hasClan("Ventrue")))
                                                        .test(g, tp))
                                                .orElse(false)))
                        .usable(isVampire()))
                .build());

        // Deflection: redirect bleed target to another Methuselah
        cardMap.put("990302", CardBuilder.create("990302")
                .name("Deflection")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((g, act, eff) -> act.changeTargetPlayer(eff.mandatoryId(Attributes.TARGET_PLAYER))))
                        .usable(allOf(
                                isVampire(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController()))
                        .argumentValidator(Attributes.TARGET_PLAYER, (av, val) -> {
                            try {
                                UUID targetId = UUID.fromString(val.trim());
                                PlayerView target = av.game().getView(targetId, PlayerView.class);
                                return !target.isOusted() && !av.controllerId().equals(target.id());
                            } catch (RuntimeException e) {
                                return false;
                            }
                        }))
                .build());

        // Stealth modifiers (+1 and +2) using CardRequirements.canGainStealth()
        cardMap.put("990303", CardBuilder.create("990303")
                .name("Lost in Crowds")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth"))
                        .usable(CardRequirements.canGainStealth()))
                .build());
        cardMap.put("990304", CardBuilder.create("990304")
                .name("Mask Stealth")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth"))
                        .usable(CardRequirements.canGainStealth()))
                .build());

        // Intercept reactions (+1 and +3) using CardRequirements.canGainIntercept()
        cardMap.put("990305", CardBuilder.create("990305")
                .name("Enhanced Senses")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept"))
                        .usable(CardRequirements.canGainIntercept()))
                .build());
        cardMap.put("990306", CardBuilder.create("990306")
                .name("Precognition Intercept")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 3, "+3 intercept"))
                        .usable(CardRequirements.canGainIntercept()))
                .build());

        // Block-forbidding modifiers (*Seduction* / *Elder Impersonation*)
        cardMap.put("990310", CardBuilder.create("990310")
                .name("Seduction")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((g, act, eff, cand) -> eff.mandatoryId(Attributes.TARGET_MINION).equals(cand.id())))
                        .usable(isVampire())
                        .argumentValidator(Attributes.TARGET_MINION, (av, val) -> {
                            try {
                                View v = av.game().getView(UUID.fromString(val.trim()));
                                return CardRequirements.isMinion().test(av.game(), v);
                            } catch (RuntimeException e) {
                                return false;
                            }
                        }))
                .build());

        // Hand action card (Govern-style bleed card)
        cardMap.put("990320", CardBuilder.create("990320")
                .name("Card Bleed Action")
                .type("Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((g, act) -> effectLog.add("card_bleed_resolved")))
                        .assignable(CardRequirements.isCrypt())
                        .usable(allOf(CardRequirements.inPhase(Phase.MINION), CardRequirements.isReadyAndUnlocked()))
                        .argumentValidator(Attributes.TARGET_PLAYER, (av, val) -> true))
                .build());

        // Outcome-tracking modifier + fail-inducing reaction (*Obedience*-style)
        cardMap.put("990321", CardBuilder.create("990321")
                .name("Outcome Tracker Mod")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((g, a, e) -> effectLog.add("mod:on_success"))
                                .onFailure((g, a, e) -> effectLog.add("mod:on_failure"))
                                .onBlocked((g, a, e) -> effectLog.add("mod:on_blocked"))
                                .onFailedUnblocked((g, a, e) -> effectLog.add("mod:on_failed_unblocked"))
                                .onResolution((g, a, e) -> effectLog.add("mod:always")))
                        .usable(isVampire()))
                .build());

        cardMap.put("990322", CardBuilder.create("990322")
                .name("Obedience Fail Reaction")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((g, a, e) -> a.fail()))
                        .usable(allOf(isVampire(), isDirectedAtController())))
                .build());

        // Hunt bonus modifier (+1 huntAmount)
        cardMap.put("990323", CardBuilder.create("990323")
                .name("Hunt Bonus Mod")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.HUNT_AMOUNT, 1, "+1 hunt"))
                        .usable(allOf(isVampire(), CardRequirements.isHuntAction())))
                .build());

        // Paid modifier verifying evaluate runs BEFORE onAttach
        cardMap.put("990324", CardBuilder.create("990324")
                .name("Paid Stealth Mod")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth")
                                .onAttach((g, act, eff) -> effectLog.add("mod_blood_on_attach:"
                                        + eff.subject().map(s -> s.optionalInteger(Attributes.BLOOD, -1)).orElse(-1))))
                        .usable(allOf(isVampire(), CardRequirements.canPayBlood(1)))
                        .evaluate(av -> StandardGameActions.paySubjectBlood(av, 1)))
                .build());

        // Unlock + requiresBlock + +2 intercept reaction (*Second Tradition*-style)
        cardMap.put("990325", CardBuilder.create("990325")
                .name("Second Tradition Reaction")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept")
                                .requiresBlock()
                                .onAttach((g, act, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .usable(allOf(isVampire(), isReady(), CardRequirements.isLocked(),
                                inActionState(ActionState.SELECT_BLOCKERS))))
                .build());

        // Cancel event card (*Direct Intervention*-style)
        cardMap.put("990399", CardBuilder.create("990399")
                .name("Direct Cancel")
                .type("Master")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())
                        .usable(allOf(inWindow(GameWindow.CANCEL_WINDOW), CardRequirements.currentActionByOtherPlayer()))
                        .evaluate((g, av) -> {
                            av.cancelParent();
                            av.provider().ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                                    card.controller().reconcile();
                                }
                            });
                        }))
                .build());

        Cards cards = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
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

        Entity actorE = EntityUtils.card("200001", Region.READY, aliceE.id());
        actorE.set(Attributes.BLOOD, "2");
        actorE.set(Attributes.CAPACITY, "4");
        Entity b1E = EntityUtils.card("200002", Region.READY, bobE.id());
        b1E.set(Attributes.BLOOD, "3");
        b1E.set(Attributes.CAPACITY, "5");
        Entity b2E = EntityUtils.card("200003", Region.READY, bobE.id());
        b2E.set(Attributes.BLOOD, "3");
        b2E.set(Attributes.CAPACITY, "5");
        Entity cVentrueE = EntityUtils.card("990300", Region.READY, charlesE.id());
        cVentrueE.set(Attributes.BLOOD, "6");
        cVentrueE.set(Attributes.CAPACITY, "6");

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .entity(actorE)
                .entity(b1E)
                .entity(b2E)
                .entity(cVentrueE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.handleAllEvents();
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new TableFixture(
                game,
                env,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExt,
                game.getView(actorE.id()),
                game.getView(b1E.id()),
                game.getView(b2E.id()),
                game.getView(cVentrueE.id()));
    }

    private static Entity addCardToHand(Game game, PlayerView owner, String cardId, int index) {
        Entity card = Entity.builder()
                .type(net.vekn.vtes.enums.EntityType.CARD)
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
            // drain all queued events
        }
    }

    private void declareStandardBleed(TableFixture f, UUID expectedTargetPlayerId) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(f.actor().id())
                .build());
        drainQueueUntilCancelWindow(f.game());
        passAllCancelPriority(f.game());
        drainQueue(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().targetPlayerId())
                .contains(expectedTargetPlayerId);
    }

    private static void passCurrentImpulsePlayer(
            Game game,
            UUID aliceId,
            UUID aliceExtId,
            UUID bobId,
            UUID bobExtId,
            UUID charlesId,
            UUID charlesExtId) {
        UUID impulse = game.view().currentAction()
                .flatMap(ActionView::impulsePlayerId)
                .orElseThrow();
        UUID extId;
        if (impulse.equals(aliceId)) {
            extId = aliceExtId;
        } else if (impulse.equals(bobId)) {
            extId = bobExtId;
        } else if (impulse.equals(charlesId)) {
            extId = charlesExtId;
        } else {
            throw new IllegalStateException("Unexpected impulse player: " + impulse);
        }
        game.input().receive(extId, PassActionImpulse.builder()
                .gameId(game.id()).playerId(impulse).build());
        drainQueue(game);
    }

    private static void passBlocksDeclined(
            Game game,
            UUID aliceId,
            UUID aliceExtId,
            UUID bobId,
            UUID bobExtId,
            UUID charlesId,
            UUID charlesExtId) {
        while (game.view().currentAction()
                .map(a -> a.state() == ActionState.BLOCKS_DECLINED)
                .orElse(false)) {
            passCurrentImpulsePlayer(game, aliceId, aliceExtId, bobId, bobExtId, charlesId, charlesExtId);
        }
    }

    private static void drainQueueUntilCancelWindow(Game game) {
        while (game.handleEvent() && game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            // advance argument event until cancel window opens
        }
    }

    @Test
    void shouldExecuteFullBleedConditionalModifierJsonReloadDeflectionRedirectAndOust() {
        TableFixture f = createThreePlayerFixture(new ArrayList<>());
        f.charles().set(Attributes.POOL, 4);

        Entity modCard1E = addCardToHand(f.game(), f.alice(), "990301", 0);
        Entity modCard2E = addCardToHand(f.game(), f.alice(), "990301", 1);
        Entity deflectCardE = addCardToHand(f.game(), f.bob(), "990302", 0);

        // 1. Alice initiates built-in BLEED on Bob -> locks actor and creates ActionView
        declareStandardBleed(f, f.bob().id());
        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.actionKind()).isEqualTo(ActionKind.BLEED);
        assertThat(action.isDirected()).isTrue();
        assertThat(action.bleedAmount()).isEqualTo(1);
        assertThat(action.blockingOrder()).containsExactly(f.bob().id());
        assertThat(f.actor().optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 2. Alice plays M1 (+2 bleed, +1 if target controls ready Ventrue -> currently +2 since Bob has none)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId("990301")
                .providerId(modCard1E.id())
                .subjectId(f.actor().id())
                .build());
        assertThat(f.game().getView(modCard1E.id()).region()).isEqualTo(Region.AS_IS_PLAYED);
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        // Played action modifier moves to owner's ASH_HEAP immediately upon commit
        assertThat(f.game().getView(modCard1E.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.alice().ashHeap()).extracting(View::id).containsExactly(modCard1E.id());

        assertThat(action.bleedAmount()).isEqualTo(3);
        GameActionDefinition m1Def = f.env().gameActionDefinitions().byId("990301");
        assertThat(m1Def.isUsable(f.game(), f.actor())).isFalse();
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId("990301")
                .providerId(modCard2E.id())
                .subjectId(f.actor().id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("is not usable");

        // 3. Serialize & reload mid-action JSON state
        String json = f.game().toJson();
        Game reloaded = new Game.Builder()
                .environment(f.env())
                .fromJson(json)
                .build();
        reloaded.reconcile();

        ActionView reloadedAction = reloaded.view().currentAction().orElseThrow();
        PlayerView rAlice = reloaded.getView(f.alice().id(), PlayerView.class);
        PlayerView rBob = reloaded.getView(f.bob().id(), PlayerView.class);
        PlayerView rCharles = reloaded.getView(f.charles().id(), PlayerView.class);
        View rActor = reloaded.getView(f.actor().id());
        assertThat(reloadedAction.bleedAmount()).isEqualTo(3);
        assertThat(m1Def.isUsable(reloaded, rActor)).isFalse();

        // 4. Alice passes impulse -> Deflection is NOT usable yet in SELECT_BLOCKERS; Bob declines blocks ->
        // BLOCKS_DECLINED opens -> Alice passes impulse -> Bob's unlocked B1 plays Deflection targeting Charles
        reloaded.input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(reloaded.id())
                .playerId(rAlice.id())
                .build());
        drainQueue(reloaded);
        assertThat(reloadedAction.impulsePlayerId()).contains(rBob.id());
        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);
        GameActionDefinition deflectDef = f.env().gameActionDefinitions().byId("990302");
        assertThat(deflectDef.isUsable(reloaded, reloaded.getView(f.bobBlocker1().id()))).isFalse();

        reloaded.input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(reloaded.id())
                .playerId(rBob.id())
                .build());
        drainQueue(reloaded);
        assertThat(reloadedAction.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(reloadedAction.isCrossTableBlockWindowOpen()).isTrue();
        while (reloadedAction.state() == ActionState.SELECT_BLOCKERS) {
            passCurrentImpulsePlayer(
                    reloaded, rAlice.id(), f.aliceExtId(), rBob.id(), f.bobExtId(), rCharles.id(), f.charlesExtId());
        }
        assertThat(reloadedAction.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(reloadedAction.impulsePlayerId()).contains(rAlice.id());
        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);

        reloaded.input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(reloaded.id())
                .playerId(rAlice.id())
                .build());
        drainQueue(reloaded);
        assertThat(reloadedAction.impulsePlayerId()).contains(rBob.id());
        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);

        reloaded.input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(reloaded.id())
                .playerId(rBob.id())
                .actionId("990302")
                .providerId(deflectCardE.id())
                .subjectId(f.bobBlocker1().id())
                .build());
        reloaded.input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(reloaded.id())
                .playerId(rBob.id())
                .argumentName(Attributes.TARGET_PLAYER)
                .value(rCharles.id().toString())
                .build());
        drainQueueUntilCancelWindow(reloaded);
        passAllCancelPriority(reloaded);
        drainQueue(reloaded);

        // Deflection moves to Bob's ASH_HEAP immediately upon commit
        assertThat(reloaded.getView(deflectCardE.id()).region()).isEqualTo(Region.ASH_HEAP);

        // Conditional modifier dynamically re-evaluates against Charles (who controls ready Ventrue -> 1 + 2 + 1 = 4)
        assertThat(reloadedAction.targetPlayerId()).contains(rCharles.id());
        assertThat(reloadedAction.bleedAmount()).isEqualTo(4);
        assertThat(reloadedAction.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(reloadedAction.blockingOrder()).containsExactly(rCharles.id());
        assertThat(reloadedAction.currentBlockingPlayerId()).contains(rCharles.id());
        assertThat(reloadedAction.impulsePlayerId()).contains(rAlice.id());
        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);

        // 5. Alice, Charles & Bob pass in SELECT_BLOCKERS (Tier 1 & Tier 2) -> BLOCKS_DECLINED -> full-table pass -> ResolveActionEvent drains 4 pool -> Charles is ousted, Bob gains 1 VP
        while (reloadedAction.state() == ActionState.SELECT_BLOCKERS) {
            passCurrentImpulsePlayer(
                    reloaded, rAlice.id(), f.aliceExtId(), rBob.id(), f.bobExtId(), rCharles.id(), f.charlesExtId());
        }
        assertThat(reloadedAction.state()).isEqualTo(ActionState.BLOCKS_DECLINED);

        passBlocksDeclined(
                reloaded, rAlice.id(), f.aliceExtId(), rBob.id(), f.bobExtId(), rCharles.id(), f.charlesExtId());

        assertThat(rCharles.isOusted()).isTrue();
        assertThat(rBob.pool()).isEqualTo(10);
        assertThat(rBob.victoryPoints()).isEqualTo(1);
        assertThat(reloaded.view().currentAction()).isEmpty();
        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);

        assertThat(reloaded.getView(modCard1E.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(reloaded.getView(deflectCardE.id()).region()).isEqualTo(Region.ASH_HEAP);
        rAlice.reconcile();
        rBob.reconcile();
        assertThat(rAlice.ashHeap()).extracting(View::id).containsExactly(modCard1E.id());
        assertThat(rBob.ashHeap()).extracting(View::id).containsExactly(deflectCardE.id());
    }

    @Test
    void shouldEnforceStealthInterceptWarCeaseBlockSecondBlockerAndDeclareBlocked() {
        TableFixture f = createThreePlayerFixture(new ArrayList<>());
        Entity s1Card = addCardToHand(f.game(), f.alice(), "990303", 0);
        Entity s2Card = addCardToHand(f.game(), f.alice(), "990304", 1);
        Entity i1aCard = addCardToHand(f.game(), f.bob(), "990305", 0);
        Entity i1bCard = addCardToHand(f.game(), f.bob(), "990305", 1);
        Entity i2Card = addCardToHand(f.game(), f.bob(), "990306", 2);

        declareStandardBleed(f, f.bob().id());
        ActionView action = f.game().view().currentAction().orElseThrow();

        // Alice passes impulse -> Bob declares B1 as blocker
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker1().id()).build());
        drainQueue(f.game());

        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(action.blockAttempt()).isEqualTo(1);
        assertThat(action.impulsePlayerId()).contains(f.bob().id()); // BLOCK_ATTEMPT starts with blocking player
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        assertThat(action.impulsePlayerId()).contains(f.alice().id());
        assertThat(CardRequirements.canGainStealth().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.canGainIntercept().test(f.game(), f.bobBlocker1())).isFalse();

        // Alice plays +1 stealth -> stealth 1 > intercept 0
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990303").providerId(s1Card.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        assertThat(action.stealth()).isEqualTo(1);
        assertThat(CardRequirements.canGainStealth().test(f.game(), f.actor())).isFalse();
        assertThat(CardRequirements.canGainIntercept().test(f.game(), f.bobBlocker1())).isFalse(); // Bob lacks impulse

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.charlesExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.charles().id()).build());
        drainQueue(f.game());
        assertThat(CardRequirements.canGainIntercept().test(f.game(), f.bobBlocker1())).isTrue();

        // Bob's B1 plays +1 intercept -> intercept 1 == stealth 1 -> B1 cannot replay I1 or gain more intercept
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990305").providerId(i1aCard.id()).subjectId(f.bobBlocker1().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        assertThat(action.intercept()).isEqualTo(1);
        assertThat(CardRequirements.canGainIntercept().test(f.game(), f.bobBlocker1())).isFalse();
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990305").providerId(i1bCard.id()).subjectId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Bob passes impulse -> Alice plays +2 stealth (total stealth 3 > intercept 1) and passes
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990304").providerId(s2Card.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());
        assertThat(action.stealth()).isEqualTo(3);

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.charlesExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.charles().id()).build());
        drainQueue(f.game());

        // B1 ceases block (impulse returns to Alice); Alice passes -> Bob declares B2 -> blockAttempt 2 starts at intercept 0 (attempt 1 I1 does NOT leak)
        f.game().input().receive(f.bobExtId(), CeaseBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action.hasAttemptedBlock(f.bobBlocker1().id())).isTrue();
        assertThat(action.impulsePlayerId()).contains(f.alice().id());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        assertThat(action.impulsePlayerId()).contains(f.bob().id());

        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker2().id()).build());
        drainQueue(f.game());

        assertThat(action.blockAttempt()).isEqualTo(2);
        assertThat(action.blockingMinionId()).contains(f.bobBlocker2().id());
        assertThat(action.intercept()).isZero();
        assertThat(action.stealth()).isEqualTo(3);
        assertThat(action.impulsePlayerId()).contains(f.bob().id());

        // B2 plays +3 intercept -> intercept 3 == stealth 3 -> Bob passes -> Alice declares blocked
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990306").providerId(i2Card.id()).subjectId(f.bobBlocker2().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());
        assertThat(action.intercept()).isEqualTo(3);

        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        finishCombatNoDamage(f.game());

        assertThat(f.bob().pool()).isEqualTo(10); // bleed was blocked -> no pool burned
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.game().getView(s1Card.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().getView(i2Card.id()).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldForbidBlocksBeforeDeclarationAndForceCeaseDuringBlockAttempt() {
        TableFixture f = createThreePlayerFixture(new ArrayList<>());
        Entity seduceB1 = addCardToHand(f.game(), f.alice(), "990310", 0);

        declareStandardBleed(f, f.bob().id());
        ActionView action = f.game().view().currentAction().orElseThrow();

        // Alice forbids B1 before block declaration
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990310").providerId(seduceB1.id()).subjectId(f.actor().id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobBlocker1().id().toString()).build());
        drainQueueUntilCancelWindow(f.game());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());

        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cannot declare block");

        // Bob blocks with B2 instead -> BLOCK_ATTEMPT -> Alice plays forbidding effect targeting B2
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker2().id()).build());
        drainQueue(f.game());
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(action.impulsePlayerId()).contains(f.bob().id());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        assertThat(action.impulsePlayerId()).contains(f.alice().id());

        // Use an ad-hoc effect attached via direct ActionEffectView (or second definition ID) to test live cease enforcement
        ActionEffectView elderImpersonation = ActionEffectView.builder(f.game())
                .actionId(action.id())
                .actionEffectDefinitionId("990310")
                .cardId("990310")
                .subjectId(f.actor().id())
                .effectPlayerId(f.alice().id())
                .index(action.nextEffectSequence())
                .attribute(Attributes.TARGET_MINION, f.bobBlocker2().id())
                .build();
        action.onEffectAttached(elderImpersonation);

        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action.blockingMinionId()).isEmpty();
        assertThat(action.hasAttemptedBlock(f.bobBlocker2().id())).isTrue();
        assertThat(action.impulsePlayerId()).contains(f.alice().id());
    }

    @Test
    void shouldHandleHandActionCancelCleanupOverlappingActionGuardAndFailedTimings() {
        List<String> log = new ArrayList<>();
        TableFixture f = createThreePlayerFixture(log);
        Entity aliceActionCard = addCardToHand(f.game(), f.alice(), "990320", 0);
        Entity directCancelCard = addCardToHand(f.game(), f.bob(), "990399", 0);
        Entity trackerModCard = addCardToHand(f.game(), f.alice(), "990321", 1);
        Entity obedienceCard = addCardToHand(f.game(), f.bob(), "990322", 1);

        // Bob cannot play Alice's hand card via providerId
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990320").providerId(aliceActionCard.id()).subjectId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("provider card in hand");

        // Alice plays hand action card targeting Bob -> CANCEL_WINDOW opens -> Bob cancels it with Direct Intervention
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990320").providerId(aliceActionCard.id()).subjectId(f.actor().id()).build());
        assertThat(f.game().getView(aliceActionCard.id()).region()).isEqualTo(Region.AS_IS_PLAYED);
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(f.bob().id().toString()).build());
        drainQueueUntilCancelWindow(f.game());

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990399").providerId(directCancelCard.id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        assertThat(log).isEmpty();
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.actor().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.game().getView(aliceActionCard.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().getView(directCancelCard.id()).region()).isEqualTo(Region.ASH_HEAP);

        // Declare new hand action cleanly -> verify active action prevents overlapping ACTION
        Entity secondActionCard = addCardToHand(f.game(), f.alice(), "990320", 0);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990320").providerId(secondActionCard.id()).subjectId(f.actor().id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(f.bob().id().toString()).build());
        drainQueueUntilCancelWindow(f.game());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        assertThat(f.game().view().currentAction()).isPresent();
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(f.actor().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("while another action is active");

        // Play Outcome Tracker Mod, then pass impulse to Bob -> Bob plays Obedience reaction -> action.fail() -> FAILED
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990321").providerId(trackerModCard.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990322").providerId(obedienceCard.id()).subjectId(f.bobBlocker1().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        assertThat(log).containsExactly("mod:on_failure", "mod:on_failed_unblocked", "mod:always");
        assertThat(log).doesNotContain("card_bleed_resolved", "mod:on_success", "mod:on_blocked");
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.game().getView(secondActionCard.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().getView(trackerModCard.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().getView(obedienceCard.id()).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldExecuteBuiltInHuntRescueAndDiablerieEndToEnd() {
        TableFixture f = createThreePlayerFixture(new ArrayList<>());

        // 1. HUNT with +1 hunt modifier: undirected, baseStealth 1, blockingOrder [Bob, Charles]
        Entity huntMod = addCardToHand(f.game(), f.alice(), "990323", 0);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        ActionView hunt = f.game().view().currentAction().orElseThrow();
        assertThat(hunt.isDirected()).isFalse();
        assertThat(hunt.stealth()).isEqualTo(1);
        assertThat(hunt.blockingOrder()).containsExactly(f.bob().id(), f.charles().id());

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990323").providerId(huntMod.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());
        assertThat(hunt.huntAmount()).isEqualTo(2);

        // Bob & Charles decline blocks -> actor gains 2 blood (2 -> 4)
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.charlesExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.charles().id()).build());
        drainQueue(f.game());
        passBlocksDeclined(
                f.game(), f.alice().id(), f.aliceExtId(), f.bob().id(), f.bobExtId(), f.charles().id(), f.charlesExtId());

        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 2. RESCUE own vampire in TORPOR (undirected) and validate opponent target directedness
        f.actor().set(Attributes.LOCKED, false);
        Entity ownTorporE = EntityUtils.card("200002", Region.TORPOR, f.alice().id());
        ownTorporE.set(Attributes.BLOOD, "1");
        f.game().registerEntity(ownTorporE);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.RESCUE).subjectId(f.actor().id()).build());
        // Ready minion is invalid target for RESCUE
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobBlocker1().id().toString()).build());
        assertThatThrownBy(() -> drainQueue(f.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(f.game().view().currentGameAction().orElseThrow().state())
                .isEqualTo(net.vekn.vtes.enums.GameActionState.GATHERING_ARGUMENTS);

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(ownTorporE.id().toString()).build());
        drainQueueUntilCancelWindow(f.game());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        ActionView rescue = f.game().view().currentAction().orElseThrow();
        assertThat(rescue.isDirected()).isFalse();
        assertThat(rescue.blockingOrder()).containsExactly(f.bob().id(), f.charles().id());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.charlesExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.charles().id()).build());
        drainQueue(f.game());
        passBlocksDeclined(
                f.game(), f.alice().id(), f.aliceExtId(), f.bob().id(), f.bobExtId(), f.charles().id(), f.charlesExtId());

        assertThat(f.game().getView(ownTorporE.id()).region()).isEqualTo(Region.READY);

        // 3. DIABLERIE on Bob's older torpor vampire carrying an attached Equipment card -> directed at Bob,
        // drains victim's 2 blood to actor, burns equipment first then victim to Bob's ASH_HEAP
        f.actor().set(Attributes.LOCKED, false);
        f.bobBlocker1().set(Attributes.BLOOD, 2);
        f.bobBlocker1().moveTo(Region.TORPOR);
        Entity equipE = EntityUtils.card("100001", Region.IN_PLAY, f.bob().id());
        f.game().registerEntity(equipE);
        f.bobBlocker1().attachView(f.game().getView(equipE.id()));

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.DIABLERIE).subjectId(f.actor().id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobBlocker1().id().toString()).build());
        drainQueueUntilCancelWindow(f.game());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        ActionView diablerie = f.game().view().currentAction().orElseThrow();
        assertThat(diablerie.isDirected()).isTrue();
        assertThat(diablerie.blockingOrder()).containsExactly(f.bob().id());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        while (diablerie.state() == ActionState.SELECT_BLOCKERS) {
            passCurrentImpulsePlayer(
                    f.game(), f.alice().id(), f.aliceExtId(), f.bob().id(), f.bobExtId(), f.charles().id(), f.charlesExtId());
        }
        passBlocksDeclined(
                f.game(), f.alice().id(), f.aliceExtId(), f.bob().id(), f.bobExtId(), f.charles().id(), f.charlesExtId());

        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // 4 + 2 drained from victim
        assertThat(f.game().getView(equipE.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.bobBlocker1().region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.bobBlocker1().optionalInteger(Attributes.BLOOD, 0)).isZero();
        assertThat(f.bobBlocker1().attachedViews()).isEmpty();
        assertThat(f.bob().ashHeap()).extracting(View::id).containsExactlyInAnyOrder(equipE.id(), f.bobBlocker1().id());
    }

    @Test
    void shouldPayModifierCostBeforeOnAttachDiscardImmediatelyAndSupportUnlockInterceptBlockReaction() {
        List<String> log = new ArrayList<>();
        TableFixture f = createThreePlayerFixture(log);
        Entity paidModCard = addCardToHand(f.game(), f.alice(), "990324", 0);
        Entity reactBlockCard = addCardToHand(f.game(), f.bob(), "990325", 0);
        f.bobBlocker1().set(Attributes.LOCKED, true);

        declareStandardBleed(f, f.bob().id());
        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Alice plays paid +1 stealth modifier -> blood cost (2 -> 1) is deducted BEFORE onAttach runs
        // and card moves immediately to Alice's ASH_HEAP
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990324").providerId(paidModCard.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        assertThat(log).containsExactly("mod_blood_on_attach:1");
        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(f.game().getView(paidModCard.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(action.stealth()).isEqualTo(1);

        // Alice passes impulse -> Bob's locked B1 plays unlock + requiresBlock +2 intercept reaction
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990325").providerId(reactBlockCard.id()).subjectId(f.bobBlocker1().id()).build());
        passAllCancelPriority(f.game());
        drainQueue(f.game());

        assertThat(f.bobBlocker1().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.game().getView(reactBlockCard.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(action.blockAttempt()).isEqualTo(1);
        assertThat(action.blockingMinionId()).contains(f.bobBlocker1().id());
        assertThat(action.intercept()).isEqualTo(2);
        // BLOCK_ATTEMPT always starts with the blocking player (Bob)
        assertThat(action.impulsePlayerId()).contains(f.bob().id());

        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        assertThat(action.impulsePlayerId()).contains(f.alice().id());

        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        finishCombatNoDamage(f.game());

        assertThat(f.bob().pool()).isEqualTo(10);
        assertThat(f.game().view().currentAction()).isEmpty();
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

    @Test
    void shouldDeferOustCheckOnActionCommitAndOustAsynchronouslyAfterResolution() {
        List<String> log = new ArrayList<>();
        TableFixture f = createThreePlayerFixture(log);
        Entity modCard = addCardToHand(f.game(), f.alice(), "990321", 0);
        f.bob().set(Attributes.POOL, 1);

        // 1. Declaring & committing a BLEED (GameActionType.ACTION) does NOT enqueue CheckGameStateEvent
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.actor().id()).build());
        drainQueueUntilCancelWindow(f.game());
        passAllCancelPriority(f.game());
        assertThat(f.game().queue().stream().noneMatch(CheckGameStateEvent.class::isInstance)).isTrue();
        drainQueue(f.game());

        // 2. Playing a MODIFIER enqueues CheckGameStateEvent upon finalize
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990321").providerId(modCard.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());
        assertThat(f.game().handleEvent()).isTrue(); // GameActionFinalizeEvent for modifier
        assertThat(f.game().queue().peek()).isEqualTo(Events.checkGameState());
        drainQueue(f.game());

        // 3. Pass blockers (Tier 1 & Tier 2) & BLOCKS_DECLINED -> ResolveActionEvent reduces Bob's pool to 0 WITHOUT
        // inline oust, letting ON_SUCCESS / ALWAYS finish, then CheckGameStateEvent ousts Bob
        ActionView action = f.game().view().currentAction().orElseThrow();
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        while (action.state() == ActionState.SELECT_BLOCKERS) {
            passCurrentImpulsePlayer(
                    f.game(), f.alice().id(), f.aliceExtId(), f.bob().id(), f.bobExtId(), f.charles().id(), f.charlesExtId());
        }
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.charlesExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.charles().id()).build());
        assertThat(f.game().handleEvent()).isTrue(); // PassActionImpulse -> enters RESOLVING & pushes ResolveActionEvent
        assertThat(f.game().handleEvent()).isTrue(); // ResolveActionEvent -> drains 1 pool, runs mod callbacks, queues CheckGameStateEvent

        assertThat(log).containsExactly("mod:on_success", "mod:always");
        assertThat(f.bob().pool()).isZero();
        assertThat(f.bob().isOusted()).isFalse();
        assertThat(f.game().queue().peek()).isEqualTo(Events.checkGameState());

        drainQueue(f.game());
        assertThat(f.bob().isOusted()).isTrue();
        assertThat(f.alice().victoryPoints()).isEqualTo(1);
    }
}
