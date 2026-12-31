package net.vekn.vtes.cards.library.event;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.List;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Wave 4 Event card implementations (final 7 rule-bending Event cards):
 * {@code 100011}, {@code 100217}, {@code 100612}, {@code 101614}, {@code 101639},
 * {@code 101640}, and {@code 102095}.
 */
final class EventCardsWave4 {

    private EventCardsWave4() {
    }

    /**
     * Builds {@code Absimiliard's Army} ({@code 100011}):
     * {@code Gehenna. Requires 1 or more other Gehenna events in play. Do not replace until a
     * Methuselah is ousted. During each Methuselah's unlock phase, that Methuselah can put the
     * top card of their library in play (face up); it becomes a nameless, textless ghoul ally
     * with 2 life, 2 strength and 1 bleed. After that ally is burned or this event leaves play,
     * remove that ally from the game. After a Methuselah is ousted, burn this card.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder absimiliardsArmy(String id) {
        return CardBuilder.create(id)
                .name("Absimiliard's Army")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":spawn_ghoul")
                        .name("Absimiliard's Army: Put Top Library Card in Play as Ghoul Ally")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.UNLOCK).test(game, p)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && !p.library().isEmpty())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            if (provider == null || !provider.isActiveInPlay()
                                    || player == null || player.library().isEmpty()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            CardView top = player.library().getFirst();
                            top.set(Attributes.CONTROLLER, player.id());
                            top.set(Attributes.ABSIMILIARD_GHOUL, true);
                            top.set(Attributes.LIFE, 2);
                            top.set(Attributes.STARTING_LIFE, 2);
                            top.set(Attributes.STRENGTH, 2);
                            top.set(Card.SUBTYPE, CardSubtypes.GHOUL);
                            top.set(Attributes.LOCKED, false);
                            top.moveTo(Region.READY);
                            top.syncProvidedGameActions();
                            game.view().fireTriggersNow(
                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, top.id()));
                            player.reconcile();
                            game.reconcile();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "put top library card in play as a 2-life, 2-strength, 1-bleed ghoul ally");
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":ghoul_bleed")
                        .name("Bleed")
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable((game, subject) -> subject != null
                                && subject.optionalBoolean(Attributes.ABSIMILIARD_GHOUL, false))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && subject.optionalBoolean(Attributes.ABSIMILIARD_GHOUL, false)))
                        .usable((game, provider, subject) -> provider != null && provider.isActiveInPlay()))
                .trigger(TriggerDefinitionBuilder.create(id + ":remove_burned_ghoul")
                        .name("Absimiliard's Army: Remove Burned Ghoul from Game")
                        .onCardBurned()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> {
                            UUID burnedId = context.subjectId();
                            if (burnedId == null || !game.hasView(burnedId)) {
                                return;
                            }
                            View burned = game.getView(burnedId);
                            if (burned.optionalBoolean(Attributes.ABSIMILIARD_GHOUL, false)) {
                                clearGhoulAttributesAndRemove(game, burned);
                            }
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":remove_ghouls_on_leave")
                        .name("Absimiliard's Army: Remove Ghouls When Event Leaves Play")
                        .onCardLeavePlay()
                        .subjectScope(net.vekn.vtes.triggers.TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> {
                            // [LSJ 20090920]: remove without burning (does not trigger Tension in the Ranks)
                            List<View> ghouls = game.views()
                                    .filter(v -> v.isInPlay()
                                            && v.optionalBoolean(Attributes.ABSIMILIARD_GHOUL, false))
                                    .toList();
                            for (View ghoul : ghouls) {
                                clearGhoulAttributesAndRemove(game, ghoul);
                            }
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_oust")
                        .name("Absimiliard's Army: Burn After Methuselah Is Ousted")
                        .type(TriggerType.PLAYER_OUSTED)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .ifPresent(card -> {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.reconcile();
                                })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_OUST)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(1)));
    }

    /**
     * Builds {@code Blood Weakens} ({@code 100217}):
     * {@code Gehenna. Do not replace until a vampire commits diablerie. During an action, cards
     * minions play requiring 1 or more Disciplines are not replaced until the end of that action
     * or until a Methuselah's hand is empty (whichever comes first). Vampires who commit
     * diablerie ignore this effect until a Gehenna event is played.}
     * <p>
     * Delayed replacement and hand-empty release are enforced in {@link GameActionView}.
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder bloodWeakens(String id) {
        return CardBuilder.create(id)
                .name("Blood Weakens")
                .type(CardTypes.EVENT)
                .gehenna()
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_DIABLERIE)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Edge Explosion} ({@code 100612}) [BANNED]:
     * {@code Gehenna. Requires at least one other Gehenna card in play. Each imbued can have
     * (and use) one power card for which he or she doesn't meet the requirements. An imbued who
     * performs a successful action may gain 1 conviction from his or her ash heap. An imbued can
     * only gain 1 conviction this way each turn.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder edgeExplosion(String id) {
        return CardBuilder.create(id)
                .name("Edge Explosion")
                .type(CardTypes.EVENT)
                .gehenna()
                .banned()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_conviction")
                        .name("Edge Explosion: Gain 1 Conviction from Ash Heap")
                        .use()
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isActiveInPlay()
                                    || subject == null || !subject.isInReadyRegion()
                                    || !isImbued().test(game, subject)
                                    || StandardGameActions.convictionCount(subject)
                                    >= StandardGameActions.MAX_IMBUED_CONVICTIONS
                                    || subject.isUsedThisTurn("100612:conviction")
                                    || !subject.optionalBoolean(Attributes.EDGE_EXPLOSION_CONVICTION_READY, false)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            return ctrl != null
                                    && ctrl.ashHeap().stream()
                                    .anyMatch(c -> c.optionalCard()
                                            .map(EventCardHelpers::isConvictionCard)
                                            .orElse(false));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Conviction card from your ash heap to put on this imbued")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    if (p == null) {
                                        return List.of();
                                    }
                                    return p.ashHeap().stream()
                                            .filter(c -> c.optionalCard()
                                                    .map(EventCardHelpers::isConvictionCard)
                                                    .orElse(false))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View imbued = av.subject().orElse(null);
                            View conv = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (imbued == null || !imbued.isInReadyRegion()
                                    || conv == null || !conv.isInRegion(Region.ASH_HEAP)) {
                                return;
                            }
                            imbued.markUsedThisTurn("100612:conviction");
                            imbued.set(Attributes.EDGE_EXPLOSION_CONVICTION_READY, (String) null);
                            conv.set(Attributes.CONTROLLER, imbued.controllerId());
                            conv.moveTo(Region.IN_PLAY);
                            imbued.attachView(conv);
                            conv.syncProvidedGameActions();
                            game.reconcile();
                            String convName = conv.optionalCard().map(Card::name).orElse("Conviction");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "gained " + convName + " from ash heap");
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(1)));
    }

    /**
     * Builds {@code Restricted Vitae} ({@code 101614}):
     * {@code Gehenna. Do not replace until a vampire successfully hunts. Vampires cannot hunt
     * unless they must hunt. Vampires who must hunt can steal 1 blood from a younger vampire as
     * a (D) hunt action.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder restrictedVitae(String id) {
        return CardBuilder.create(id)
                .name("Restricted Vitae")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal_hunt")
                        .name("Restricted Vitae: Steal Blood from Younger Vampire (Hunt)")
                        .mandatory()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .directed(true)
                                .resolveAction(EventCardsWave4::resolveRestrictedVitaeHunt))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger ready vampire to steal blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return youngerReadyVampires(av.game(), actor);
                                })
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && subject != null
                                && isReadyAndUnlocked().test(game, subject)
                                && EventCardHelpers.mustVampireHunt(subject)
                                && !subject.isUsedThisTurn("101614:steal_hunt")
                                && !youngerReadyVampires(game, subject).isEmpty()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_HUNT)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Rise of the Nephtali} ({@code 101639}):
     * {@code Gehenna. Requires 1 or more other Gehenna events in play. Do not replace until a
     * vampire becomes a liaison. Independent vampires can receive the unique Independent title of
     * Liaison (worth 4 votes) as an action. If this title would be contested with a younger
     * vampire, the younger vampire immediately yields instead of contesting.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder riseOfTheNephtali(String id) {
        return CardBuilder.create(id)
                .name("Rise of the Nephtali")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":become_liaison")
                        .name("Rise of the Nephtali: Become Liaison (4 Votes)")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor == null || !actor.isInReadyRegion()) {
                                        return;
                                    }
                                    actor.set(Attributes.TITLE, Title.LIAISON.name());
                                    game.checkTitleContest(actor);
                                    EventCardHelpers.releaseConditionalReplacementForAllPlayers(
                                            game, EventCardHelpers.COND_LIAISON);
                                    String name = actor.optionalCard().map(Card::name).orElse("Vampire");
                                    game.view().appendCurrentActionLogDetail(name + " became Liaison (4 votes)");
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), hasSect(Sect.INDEPENDENT)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && subject != null
                                && isReadyAndUnlocked().test(game, subject)
                                && hasSect(Sect.INDEPENDENT).test(game, subject)
                                && subject.enumValue(Attributes.TITLE, Title.class, null).value()
                                != Title.LIAISON))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_LIAISON)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(1)));
    }

    /**
     * Builds {@code The Rising} ({@code 101640}):
     * {@code Gehenna. Requires at least 2 other Gehenna events in play. Do not replace until your
     * prey is ousted. A Methuselah cannot gain pool during their own turn unless they have the
     * Edge or at least 1 victory point (instead, any pool they would gain goes to the blood bank).}
     * <p>
     * Enforced directly in {@link View#set(String, String)} and {@link GameView#oustPlayer}.
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder theRising(String id) {
        return CardBuilder.create(id)
                .name("The Rising")
                .type(CardTypes.EVENT)
                .gehenna()
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_PREY_OUST)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(2)));
    }

    /**
     * Builds {@code Veil of Darkness} ({@code 102095}):
     * {@code Gehenna. Do not replace as long as this card is in play. Each turn, when a vampire
     * plays his or her first card that turn that requires any Disciplines, that vampire's
     * controller reveals the top card of his or her library (before drawing to replace). If it is
     * a master card, the original card has no effect (no cost is paid), and in addition, if the
     * original card required Obtenebration [obt], the vampire burns 2 blood.}
     * <p>
     * Enforced directly in {@link GameActionView#initGameAction()}.
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder veilOfDarkness(String id) {
        return CardBuilder.create(id)
                .name("Veil of Darkness")
                .type(CardTypes.EVENT)
                .gehenna()
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_WHILE_IN_PLAY)
                        .assignable(isPlayer()));
    }

    // -------------------------------------------------------------------------
    // Internal Helpers
    // -------------------------------------------------------------------------

    private static void clearGhoulAttributesAndRemove(Game game, View ghoul) {
        ghoul.set(Attributes.ABSIMILIARD_GHOUL, (String) null);
        ghoul.set(Attributes.LIFE, (String) null);
        ghoul.set(Attributes.STARTING_LIFE, (String) null);
        ghoul.set(Attributes.STRENGTH, (String) null);
        ghoul.set(Attributes.BLEED_AMOUNT, (String) null);
        ghoul.set(Card.SUBTYPE, (String) null);
        ghoul.set(Attributes.LOCKED, false);
        ghoul.revokeProvidedGameActions();
        ghoul.moveTo(Region.REMOVED);
    }

    private static List<UUID> youngerReadyVampires(Game game, View actor) {
        int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> !v.id().equals(actor.id())
                        && v.isInReadyRegion()
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                .map(View::id)
                .toList();
    }

    private static void resolveRestrictedVitaeHunt(Game game, ActionView action) {
        View actor = action.actingMinion();
        View target = action.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView).map(game::getView).orElse(null);
        if (actor == null || !actor.isInReadyRegion()) {
            return;
        }
        actor.markUsedThisTurn("101614:steal_hunt");
        // [RTR 20180511]: affected by hunt amount; [LSJ 20050720-2]: 0 blood stolen = unsuccessful hunt
        int huntValue = Math.max(0, action.huntAmount());
        int stolen = target != null && target.isInReadyRegion()
                ? Math.min(target.optionalInteger(Attributes.BLOOD, 0), huntValue)
                : 0;
        if (stolen > 0) {
            StandardGameActions.payBlood(target, stolen);
            String targetName = target.optionalCard().map(Card::name).orElse("Vampire");
            game.view().appendCurrentActionLogDetail("stole " + stolen + " blood from " + targetName);
        }
        StandardMinionLifecycleActions.resolveHuntBloodGain(game, action, stolen);
    }
}
