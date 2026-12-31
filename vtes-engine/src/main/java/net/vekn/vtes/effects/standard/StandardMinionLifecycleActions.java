package net.vekn.vtes.effects.standard;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Minion lifecycle, influence, burn-option, Red List, vampire-merge, hunt, rescue, bleed,
 * and diablerie standard game actions extracted from {@link StandardGameActions}.
 */
public final class StandardMinionLifecycleActions {

    private StandardMinionLifecycleActions() {
    }

    static BiPredicate<Game, View> hasAnyVampireInTorpor() {
        return (game, subject) -> game != null && game.views()
                .anyMatch(v -> isVampire().test(game, v)
                        && inRegion(Region.TORPOR).test(game, v)
                        && !hasHostageCounters(v));
    }

    /**
     * Returns {@code true} if {@code actor} has already attempted a
     * {@link #DIABLERIE} action
     * targeting {@code targetId} during the current turn.
     *
     * @param actor    the acting vampire view, may be {@code null}
     * @param targetId the target torpor vampire UUID, may be {@code null}
     * @return {@code true} if {@code actor} already targeted {@code targetId} this
     * turn
     */
    public static boolean hasAttemptedDiablerieOnTargetThisTurn(View actor, UUID targetId) {
        if (actor == null || targetId == null) {
            return false;
        }
        String raw = actor.optionalString(Attributes.DIABLERIE_TARGETS_THIS_TURN).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String needle = targetId.toString();
        for (String token : raw.split(",")) {
            if (needle.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Records that {@code actor} has attempted a {@link #DIABLERIE} action
     * targeting
     * {@code targetId} during the current turn.
     *
     * @param actor    the acting vampire view, must not be {@code null}
     * @param targetId the target torpor vampire UUID, must not be {@code null}
     */
    public static void recordDiablerieTargetThisTurn(View actor, UUID targetId) {
        Objects.requireNonNull(actor, "actor is null");
        Objects.requireNonNull(targetId, "targetId is null");
        if (hasAttemptedDiablerieOnTargetThisTurn(actor, targetId)) {
            return;
        }
        String existing = actor.optionalString(Attributes.DIABLERIE_TARGETS_THIS_TURN).orElse("");
        String updated = existing.isBlank() ? targetId.toString() : existing + "," + targetId;
        actor.set(Attributes.DIABLERIE_TARGETS_THIS_TURN, updated);
    }

    /**
     * Returns a predicate testing whether at least one vampire in {@link Region#TORPOR} can
     * legally be targeted for diablerie by the subject vampire.
     *
     * @return diablerie-target availability predicate
     */
    public static BiPredicate<Game, View> hasEligibleDiablerieTargetInTorpor() {
        return (game, subject) -> game != null && game.views()
                .anyMatch(v -> isVampire().test(game, v)
                        && inRegion(Region.TORPOR).test(game, v)
                        && !hasHostageCounters(v)
                        && !hasAttemptedDiablerieOnTargetThisTurn(subject, v.id()));
    }

    static GameActionArgument diablerieTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose a vampire in torpor to diablerize")
                .entityTypes(EntityType.MINION)
                .regions(Region.TORPOR)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    View actor = actionView.subject().orElse(null);
                    return game.views()
                            .filter(v -> isVampire().test(game, v)
                                    && inRegion(Region.TORPOR).test(game, v)
                                    && !hasHostageCounters(v)
                                    && !hasAttemptedDiablerieOnTargetThisTurn(actor, v.id()))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    static BiPredicate<Game, View> hasTransfers(int minTransfers) {
        return (game, subject) -> {
            if (subject instanceof PlayerView player) {
                return player.transfers() >= minTransfers;
            }
            return subject != null
                    && subject.optionalControllerId().isPresent()
                    && subject.controller().as(PlayerView.class).transfers() >= minTransfers;
        };
    }

    private static BiPredicate<Game, View> hasDiscardActions(int minActions) {
        return (game, subject) -> subject instanceof PlayerView player
                && player.discardActions() >= minActions;
    }

    private static View requireUncontrolledSubject(GameActionView actionView, String actionName) {
        TraceContext actionContext = TraceContext.of(actionView, actionName);
        View card = actionView.subject()
                .orElseThrow(
                        () -> actionContext.noSuchElement("Subject is missing for " + actionName + " action").build());
        TraceContext cardContext = TraceContext.of(card, actionName);
        cardContext.require(() -> card.region() == Region.UNCONTROLLED,
                "Subject card must be in the uncontrolled region: ${this}");
        PlayerView player = actionView.controller().as(PlayerView.class);
        cardContext.require(() -> card.controllerId().equals(player.id()),
                "Subject card must be controlled by acting player: ${this}");
        return card;
    }

    /**
     * Creates the definition for the standard draw card game action.
     *
     * @return the {@link GameActionDefinition} for drawing a card
     */
    public static GameActionDefinition drawCard() {
        return GameActionDefinitionBuilder.create(DRAW_CARD)
                .name("Draw Card")
                .use()
                .standardDraw()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), hasCardsInLibrary()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.drawCard();
                })
                .build();
    }

    /**
     * Creates the internal prompt definition allowing a player to select among multiple
     * applicable draw replacement effects (or choose standard library draw for optional
     * replacements).
     *
     * @return the {@link GameActionDefinition} for choosing a draw replacement
     */
    public static GameActionDefinition chooseDrawReplacement() {
        return GameActionDefinitionBuilder.create(CHOOSE_DRAW_REPLACEMENT)
                .name("Choose Draw Replacement")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> subject instanceof PlayerView player
                        && player.optionalString(Attributes.PENDING_DRAW_REPLACEMENT_OPTIONS)
                        .filter(raw -> !raw.isBlank())
                        .isPresent())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose draw replacement effect")
                        .options(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            String raw = player.optionalString(Attributes.PENDING_DRAW_REPLACEMENT_OPTIONS)
                                    .orElse("");
                            if (raw.isBlank()) {
                                return List.of();
                            }
                            List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                            for (String entry : raw.split(";;")) {
                                String[] parts = entry.split("=", 2);
                                if (parts.length == 2 && !parts[0].isBlank()) {
                                    items.add(new ArgumentPromptSpec.OptionItem(parts[0], parts[1]));
                                }
                            }
                            return items;
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    String chosen = actionView.mandatoryString(Attributes.OPTION);
                    player.set(Attributes.PENDING_DRAW_REPLACEMENT_OPTIONS, (String) null);
                    player.set(Attributes.CHOSEN_DRAW_REPLACEMENT, chosen);
                })
                .build();
    }

    /**
     * Marks the currently executing optional draw replacement action as declined so the
     * pipeline preserves the active {@link DrawContext} and evaluates any remaining
     * replacement candidates or falls back to standard library draw.
     *
     * @param player     the drawing Methuselah, must not be null
     * @param actionView the currently executing replacement draw action, must not be null
     */
    public static void declineCurrentDrawReplacement(PlayerView player, GameActionView actionView) {
        Objects.requireNonNull(player, "Player is null");
        Objects.requireNonNull(actionView, "ActionView is null");
        UUID providerId = actionView.optionalId(Attributes.PROVIDER).orElse(null);
        String key = formatDrawReplacementKey(actionView.definition().id(), providerId);
        player.addDeclinedDrawReplacement(key);
        actionView.set(Attributes.DRAW_REPLACEMENT_DECLINED, true);
    }

    /**
     * Builds the canonical replacement key for a draw replacement action and optional provider.
     *
     * @param actionId   game action definition identifier, must not be null
     * @param providerId optional provider entity UUID
     * @return canonical replacement key
     */
    public static String formatDrawReplacementKey(String actionId, UUID providerId) {
        Objects.requireNonNull(actionId, "ActionId is null");
        return providerId != null ? actionId + "@" + providerId : actionId;
    }

    /**
     * Returns a reusable argument validator requiring a non-blank UUID referencing
     * a {@link EntityType#CARD} controlled by the acting player in
     * {@link Region#HAND}.
     *
     * @return action-aware hand-card argument validation predicate
     */
    public static BiPredicate<GameActionView, String> handCardArgumentValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID cardId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(cardId);
                return target.type() == EntityType.CARD
                        && target.isInRegion(Region.HAND)
                        && actionView.controllerId().equals(target.controllerId());
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Creates the definition for the standard discard card game action, usable by
     * the active
     * Methuselah during {@link Phase#DISCARD} while holding at least one discard
     * phase action and
     * at least one card in hand. Spends one discard phase action, moves the chosen
     * card from hand
     * to the ash heap, and immediately enqueues
     * {@link net.vekn.vtes.events.DrawToHandSizeEvent}.
     *
     * @return the {@link GameActionDefinition} for discarding a card from hand
     */
    public static GameActionDefinition discardCard() {
        return GameActionDefinitionBuilder.create(DISCARD_CARD)
                .name("Discard Card")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.DISCARD),
                        inWindow(GameWindow.DISCARD_PHASE),
                        isActivePlayer(),
                        hasDiscardActions(1),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView player
                                && !player.hand().isEmpty()
                                && player.pool() >= camarillaThreatDiscardPoolCost(game)))
                .argument(handCardArgument(Attributes.TARGET_CARD)
                        .withTargetActionLabel(
                                net.vekn.vtes.client.ClientLocalizedText.of("targetAction.discard", "Discard")))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int threatCost = camarillaThreatDiscardPoolCost(game);
                    if (threatCost > 0) {
                        payPool(game, player, threatCost);
                    }
                    if (player.discardActions() > 0) {
                        player.set(Attributes.DISCARD_ACTIONS, player.discardActions() - 1);
                    }
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    View discardedView = game.getView(cardId);
                    String discardedDefId = discardedView.optionalCardId().orElse(null);
                    int pblaUses = player.optionalInteger(Attributes.POWERBASE_LA_DISCARD_USES, 0);
                    if (pblaUses > 0) {
                        boolean anarchCard = isAnarchCard(discardedView);
                        // Prefer spending Powerbase: LA discard uses on Anarch cards when the
                        // player still has normal discard actions remaining for non-Anarch cards.
                        if (anarchCard || player.discardActions() < pblaUses) {
                            player.set(Attributes.POWERBASE_LA_DISCARD_USES, pblaUses - 1);
                            if (anarchCard) {
                                player.set(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                        player.optionalInteger(Attributes.POWERBASE_LA_UNLOCK_PENDING, 0) + 1);
                            }
                        }
                    }
                    player.discardCard(cardId);
                    if (net.vekn.vtes.cards.library.event.EventCardHelpers.isPortAuthorityInPlay(game)) {
                        // Port Authority (101420) [ANK 20200629-2]: replace at next unlock phase before unlocking.
                        player.addDelayedReplacement(
                                Phase.UNLOCK, DrawContext.discardReplacement(cardId, discardedDefId));
                    } else {
                        player.enqueueDrawContext(DrawContext.discardReplacement(cardId, discardedDefId));
                        GameEventHandler.enqueueDrawToHandSize(game, player.id());
                    }
                })
                .build();
    }

    /**
     * Returns whether the given card view requires an Anarch vampire (including cards requiring a
     * Baron, used by {@code Garibaldi-Meucci Museum}).
     *
     * @param cardView the candidate card view, may be null
     * @return {@code true} if the card requires an Anarch or Baron
     */
    public static boolean requiresAnarch(View cardView) {
        return cardView != null && cardView.optionalCard().map(Card::requiresAnarch).orElse(false);
    }

    /**
     * Returns whether the given card view requires an Anarch or makes a vampire Anarch
     * (used by {@code Powerbase: Los Angeles}).
     *
     * @param cardView the candidate card view, may be null
     * @return {@code true} if the card requires an Anarch/Baron or makes a vampire Anarch
     */
    public static boolean isAnarchCard(View cardView) {
        return cardView != null
                && cardView.optionalCard()
                .map(card -> card.requiresAnarch() || card.makesAnarch())
                .orElse(false);
    }

    /**
     * Creates a reusable {@link EntityChoiceArgument} selecting a hand card
     * controlled by the
     * acting player.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument handCardArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose a card from your hand")
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(actionView -> {
                    UUID controllerId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> v.type() == EntityType.CARD
                                    && v.isInRegion(Region.HAND)
                                    && controllerId.equals(v.controllerId()))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence to action, moving pool from
     * the player to an uncontrolled vampire at the cost of 1 transfer per pool.
     *
     * @return the {@link GameActionDefinition} for influence to
     */
    private static boolean hasActiveBrainwash(Game game, View uncontrolledVampire) {
        if (game == null || uncontrolledVampire == null) {
            return false;
        }
        return uncontrolledVampire.attachedViews().stream()
                .anyMatch(att -> att.isActiveInPlay()
                        && att.hasCardId("100245"));
    }

    private static boolean hasActiveKingsRising(Game game) {
        if (game == null) {
            return false;
        }
        return game.views().anyMatch(v -> v.isActiveInPlay()
                && v.hasCardId("101059"));
    }

    public static GameActionDefinition influenceTo() {
        return GameActionDefinitionBuilder.create(INFLUENCE_TO)
                .name("Influence To")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose number of transfers to move to this vampire")
                        .min(1)
                        .max(actionView -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            return Math.min(player.transfers(), player.pool());
                        })
                        .unit("transfers")
                        .build())
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        (game, subject) -> !hasActiveBrainwash(game, subject)
                                && !hasActiveKingsRising(game),
                        canPayPool(1),
                        hasTransfers(1)))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceTo");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount;
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    payPool(game, player, amount);
                    card.set(Attributes.BLOOD, card.optionalInteger(Attributes.BLOOD, 0) + amount);
                    // Tomb of Rameses III (101987): mirror blood transferred onto tracked uncontrolled vampire.
                    game.views()
                            .filter(v -> v.isActiveInPlay()
                                    && player.id().equals(v.optionalControllerId().orElse(null))
                                    && v.hasCardId("101987")
                                    && card.id().equals(v.optionalId(Attributes.TOMB_RAMESES_TARGET).orElse(null)))
                            .forEach(tomb -> tomb.set(
                                    Attributes.COUNTERS, tomb.optionalInteger(Attributes.COUNTERS, 0) + amount));
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence from action, moving blood
     * from
     * an uncontrolled vampire to player pool at the cost of 2 transfers per blood.
     *
     * @return the {@link GameActionDefinition} for influence from
     */
    public static GameActionDefinition influenceFrom() {
        return GameActionDefinitionBuilder.create(INFLUENCE_FROM)
                .name("Influence From")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose amount of blood to move back to your pool")
                        .min(1)
                        .max(actionView -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            int currentBlood = actionView.subject()
                                    .map(card -> card.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(player.transfers() / 2, currentBlood);
                        })
                        .unit("blood")
                        .build())
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        (game, subject) -> !hasActiveBrainwash(game, subject)
                                && !hasActiveKingsRising(game),
                        canPayBlood(1),
                        hasTransfers(2)))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceFrom");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount * 2;
                    int currentBlood = card.optionalInteger(Attributes.BLOOD, 0);
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    player.set(Attributes.POOL, player.pool() + amount);
                    card.set(Attributes.BLOOD, currentBlood - amount);
                })
                .build();
    }

    /**
     * Computes the extra pool cost imposed by the {@code Scarce} keyword when moving
     * {@code subject} from {@link Region#UNCONTROLLED} to {@link Region#READY}:
     * {@code 3} pool for each other in-play vampire of the same clan controlled by
     * the same Methuselah, or {@code 0} when {@code subject} is not scarce.
     *
     * @param game    the current game instance, may be null
     * @param subject the uncontrolled vampire being influenced out, may be null
     * @return additional pool cost due to the Scarce rule
     */
    public static int scarceInfluenceOutPoolCost(Game game, View subject) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(subject, "subject is null");
        if (!CardRequirements.isScarce().test(game, subject)) {
            return 0;
        }
        String clan = subject.optionalString(Attributes.CLAN)
                .or(() -> subject.optionalCard().map(c -> c.get(Card.CLAN)))
                .orElse(null);
        if (clan == null || clan.isBlank()) {
            return 0;
        }
        UUID controllerId = subject.optionalControllerId().orElse(null);
        if (controllerId == null) {
            return 0;
        }
        Clan parsedClan = Clan.fromName(clan).orElse(null);
        if (parsedClan == null) {
            return 0;
        }
        long otherSameClanInPlay = game.views()
                .filter(v -> v.isActiveInPlay()
                        && !v.id().equals(subject.id())
                        && controllerId.equals(v.optionalControllerId().orElse(null))
                        && isVampire().test(game, v)
                        && hasClan(parsedClan).test(game, v))
                .count();
        return (int) (otherSameClanInPlay * 3L);
    }

    private static int camarillaThreatDiscardPoolCost(Game game) {
        if (game == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isActiveInPlay()
                        && v.hasCardId("100285"))
                .count();
    }

    private static int masqueradeEnforcementInfluenceOutPoolCost(Game game) {
        if (game == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isActiveInPlay()
                        && v.hasCardId("101184"))
                .count();
    }

    /**
     * Creates the definition for the standard influence out game action, moving an
     * uncontrolled vampire
     * whose blood counters meet or exceed its capacity into the ready region.
     *
     * @return the {@link GameActionDefinition} for influence out
     */
    public static GameActionDefinition influenceOut() {
        return GameActionDefinitionBuilder.create(INFLUENCE_OUT)
                .name("Influence Out")
                .use()
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        (game, subject) -> {
                            int capacity = subject.optionalInteger(Attributes.CAPACITY, 0);
                            if (capacity <= 0 || subject.optionalInteger(Attributes.BLOOD, 0) < capacity) {
                                return false;
                            }
                            if (game.wouldSelfContest(subject.controllerId(), subject)
                                    && !canAnarchConvertEnterForImmediateRemoval(game, subject)) {
                                return false;
                            }
                            int totalPoolCost = scarceInfluenceOutPoolCost(game, subject)
                                    + masqueradeEnforcementInfluenceOutPoolCost(game);
                            return totalPoolCost <= 0 || canPayPool(totalPoolCost).test(game, subject);
                        }))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceOut");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int blood = card.optionalInteger(Attributes.BLOOD, 0);
                    int capacity = card.optionalInteger(Attributes.CAPACITY, 0);
                    int scarceCost = scarceInfluenceOutPoolCost(game, card);
                    int masqueradeCost = masqueradeEnforcementInfluenceOutPoolCost(game);
                    int totalPoolCost = scarceCost + masqueradeCost;
                    TraceContext.of(card, "influenceOut")
                            .argument("blood", blood)
                            .argument("capacity", capacity)
                            .argument("scarceCost", scarceCost)
                            .argument("masqueradeCost", masqueradeCost)
                            .require(() -> capacity > 0 && blood >= capacity,
                                    "Insufficient blood for influenceOut: blood=${blood}, capacity=${capacity}")
                            .require(() -> !game.wouldSelfContest(player.id(), card)
                                            || canAnarchConvertEnterForImmediateRemoval(game, card),
                                    "Cannot influence out a unique crypt card you already control")
                            .require(() -> totalPoolCost <= 0 || player.pool() >= totalPoolCost,
                                    "Insufficient pool for influenceOut: cost=${scarceCost}+${masqueradeCost}");
                    if (totalPoolCost > 0) {
                        payPool(game, player, totalPoolCost);
                    }
                    card.moveTo(Region.READY);
                    card.set(Attributes.INFLUENCE_READY_TURN, game.view().optionalInteger(Attributes.ROUND, 1));
                    card.set(Attributes.MOVED_TO_READY_INFLUENCE_TURN, game.view().turnNumber());
                    card.set(Attributes.INFLUENCE_READY_PLAYER, player.id());
                    game.view().set(Attributes.LAST_INFLUENCE_READY_VAMP, card.id());
                    game.view().set(Attributes.INFLUENCE_SCARCE_PAID, Math.max(0, scarceCost));
                    // Tomb of Rameses III (101987): burn if tracked vampire leaves uncontrolled region.
                    game.views()
                            .filter(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && v.hasCardId("101987")
                                    && card.id().equals(v.optionalId(Attributes.TOMB_RAMESES_TARGET).orElse(null)))
                            .toList()
                            .forEach(tomb -> StandardGameActions.burnPermanentToAshHeap(game, tomb));
                    // Cap blood immediately upon entering play to effective capacity (e.g., Tariq [ANK 20190522]);
                    // for Imbued, convert uncontrolled counters into starting life instead of blood.
                    int effectiveCap = card.integerValue(Attributes.CAPACITY, 0).value();
                    boolean enteringImbued = card.optionalCard().map(Card::isImbued).orElse(false);
                    if (enteringImbued) {
                        int startingLife = effectiveCap > 0 ? effectiveCap : Math.max(1, capacity);
                        card.set(Attributes.BLOOD, 0);
                        card.set(Attributes.LIFE, startingLife);
                        card.set(Attributes.STARTING_LIFE, startingLife);
                    } else if (effectiveCap > 0 && card.optionalInteger(Attributes.BLOOD, 0) > effectiveCap) {
                        card.set(Attributes.BLOOD, effectiveCap);
                    }
                    player.reconcile();
                    game.checkContest(card);
                    if (card.optionalCard().map(Card::isImbued).orElse(false)
                            && !card.booleanValue(Attributes.NO_ENTER_PLAY_CONVICTION, false).value()) {
                        CardView conviction = player.library().stream()
                                .filter(c -> c.optionalCard()
                                        .map(cc -> "Conviction".equalsIgnoreCase(cc.get(Card.TYPE)))
                                        .orElse(false))
                                .findFirst()
                                .or(() -> player.ashHeap().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(cc -> "Conviction".equalsIgnoreCase(cc.get(Card.TYPE)))
                                                .orElse(false))
                                        .findFirst())
                                .or(() -> player.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(cc -> "Conviction".equalsIgnoreCase(cc.get(Card.TYPE)))
                                                .orElse(false))
                                        .findFirst())
                                .orElse(null);
                        if (conviction != null) {
                            Region prevReg = conviction.optionalEnum(Attributes.REGION, Region.class, null);
                            conviction.moveTo(Region.IN_PLAY);
                            card.attachView(conviction);
                            player.reconcile();
                            if (prevReg == Region.LIBRARY) {
                                shuffleLibrary(player);
                            } else if (prevReg == Region.HAND) {
                                GameEventHandler.enqueueDrawToHandSize(game, player.id());
                            }
                            game.reconcile();
                        }
                    }
                    String vampName = card.optionalCard().map(Card::name).orElse("Vampire");
                    String detail = scarceCost > 0
                            ? vampName + " entered ready region (paid " + scarceCost + " pool for Scarce)"
                            : vampName + " entered ready region";
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            detail);
                })
                .build();
    }

    /**
     * Creates the definition for the standard unlock-phase action allowing the active
     * Methuselah to burn 1 pool to unlock a locked Infernal minion.
     *
     * @return the {@link GameActionDefinition} for unlocking an Infernal minion
     */
    public static GameActionDefinition infernalUnlock() {
        return GameActionDefinitionBuilder.create(INFERNAL_UNLOCK)
                .name("Infernal: Burn 1 Pool to Unlock")
                .use()
                .assignable(isMinion())
                .usable(allOf(
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        inRegion(Region.READY),
                        CardRequirements.isLocked(),
                        CardRequirements.isInfernal(),
                        canPayPool(1),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(INFERNAL_UNLOCK)))
                .evaluate((game, actionView) -> {
                    View minion = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "infernalUnlock")
                                    .noSuchElement("Subject minion is missing").build());
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    payPool(game, player, 1);
                    minion.set(Attributes.LOCKED, false);
                    minion.markUsedThisTurn(INFERNAL_UNLOCK);
                    String name = minion.optionalCard().map(Card::name).orElse("Minion");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Burned 1 pool to unlock Infernal " + name);
                })
                .build();
    }

    /**
     * Creates the definition for the standard unlock-phase recovery action allowing the active
     * Methuselah to burn 3 conviction from an incapacitated Imbued they control to move it back
     * to the ready region with full (starting) life.
     *
     * @return the {@link GameActionDefinition} for recovering an incapacitated Imbued
     */
    public static GameActionDefinition imbuedRecoverFromIncapacitated() {
        return GameActionDefinitionBuilder.create(IMBUED_RECOVER_FROM_INCAPACITATED)
                .name("Recover from Incapacitated (Burn 3 Conviction)")
                .use()
                .assignable(isImbued())
                .usable(allOf(
                        isImbued(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        inRegion(Region.INCAPACITATED),
                        (game, subject) -> game != null
                                && subject != null
                                && game.view().currentGameAction().isEmpty()
                                && !subject.isAnyContested()
                                && !hasHostageCounters(subject)
                                && convictionCount(subject) >= 3))
                .evaluate((game, actionView) -> {
                    View imbued = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "imbuedRecoverFromIncapacitated")
                                    .noSuchElement("Subject Imbued is missing").build());
                    TraceContext.of(imbued, "imbuedRecoverFromIncapacitated")
                            .require(() -> imbued.isInRegion(Region.INCAPACITATED),
                                    "Subject Imbued must be incapacitated: ${this}")
                            .require(() -> convictionCount(imbued) >= 3,
                                    "Insufficient conviction to recover from incapacitated: ${this}");
                    payConviction(imbued, 3);
                    int fullLife = resolveImbuedStartingLife(imbued);
                    if (fullLife > 0) {
                        imbued.set(Attributes.LIFE, fullLife);
                    }
                    imbued.moveTo(Region.READY);
                    imbued.optionalControllerId()
                            .map(game.view()::player)
                            .ifPresent(PlayerView::reconcile);
                    game.reconcile();
                    String name = imbued.optionalCard().map(Card::name).orElse("Imbued");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            name + " burned 3 conviction to recover to ready with " + fullLife + " life");
                })
                .build();
    }

    private static int resolveImbuedStartingLife(View imbued) {
        int explicit = imbued.optionalInteger(Attributes.STARTING_LIFE, 0);
        if (explicit > 0) {
            return explicit;
        }
        int printed = imbued.optionalCard()
                .map(c -> {
                    String raw = c.get(Card.LIFE);
                    if (raw == null || raw.isBlank()) {
                        raw = c.get(Card.CAPACITY);
                    }
                    if (raw == null || raw.isBlank()) {
                        return 0;
                    }
                    try {
                        return Integer.parseInt(raw.trim());
                    } catch (NumberFormatException ignored) {
                        return 0;
                    }
                })
                .orElse(0);
        if (printed > 0) {
            return printed;
        }
        return Math.max(0, imbued.integerValue(Attributes.CAPACITY, 0).value());
    }

    /**
     * Returns {@code true} when the controller of {@code cardView} controls no in-play
     * minion meeting the requirements of {@code cardView}, making the card eligible for
     * a {@code Burn Option} discard.
     *
     * @param game     the current game instance, may be null
     * @param cardView the Burn Option card view in hand, may be null
     * @return {@code true} if no controlled in-play minion satisfies the card's requirements
     */
    public static boolean hasNoEligibleMinionForBurnOption(Game game, View cardView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(cardView, "cardView is null");
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || !card.isBurnOption()) {
            return false;
        }
        UUID controllerId = cardView.optionalControllerId().orElse(null);
        if (controllerId == null) {
            return false;
        }
        // Transcendent Laibon (102009) [LSJ 20110611-2]: target-based Burn Option checks ALL ready minions table-wide.
        boolean tableWideBurnOption = "102009".equals(card.id());
        List<View> minions = game.views()
                .filter(v -> v.isInReadyRegion()
                        && !v.isAnyContested()
                        && (tableWideBurnOption || controllerId.equals(v.optionalControllerId().orElse(null)))
                        && isMinion().test(game, v))
                .toList();
        boolean sawMinionAction = false;
        for (String actionId : card.gameActionIds()) {
            if (BURN_OPTION_DISCARD.equals(actionId)) {
                continue;
            }
            GameActionDefinition def = game.gameActionDefinitions().byId(actionId);
            if (def == null || def.type() == GameActionType.MASTER) {
                continue;
            }
            sawMinionAction = true;
            for (View minion : minions) {
                if (def.isAssignable(game, minion)) {
                    return false;
                }
            }
        }
        if (sawMinionAction) {
            return true;
        }
        String clanReq = card.get(Card.CLAN);
        String sectReq = card.get(Card.SECT);
        String titleReq = card.get(Card.TITLE);
        boolean requiresSeraph = card.isWatchtower() || Boolean.parseBoolean(card.get(Card.SERAPH));
        boolean requiresBlackHand = Boolean.parseBoolean(card.get(Card.BLACK_HAND));
        boolean requiresInfernal = Boolean.parseBoolean(card.get(Card.INFERNAL));
        boolean requiresRedList = Boolean.parseBoolean(card.get(Card.RED_LIST));
        String requiredAttachments = card.get(Attributes.BURN_OPTION_REQUIRED_ATTACHMENTS);
        for (View minion : minions) {
            if (!minion.isInReadyRegion()) {
                continue;
            }
            boolean matches = true;
            if (clanReq != null && !clanReq.isBlank()
                    && !Clan.fromName(clanReq).map(c -> hasClan(c).test(game, minion)).orElse(false)) {
                matches = false;
            }
            if (matches && sectReq != null && !sectReq.isBlank()) {
                List<Sect> requiredSects = java.util.Arrays.stream(sectReq.split(","))
                        .map(String::trim)
                        .map(tok -> java.util.Arrays.stream(Sect.values())
                                .filter(s -> s.name().equalsIgnoreCase(tok) || s.toString().equalsIgnoreCase(tok))
                                .findFirst()
                                .orElse(null))
                        .filter(java.util.Objects::nonNull)
                        .toList();
                if (!requiredSects.isEmpty()
                        && requiredSects.stream().noneMatch(s -> hasSect(s).test(game, minion))) {
                    matches = false;
                }
            }
            if (matches && titleReq != null && !titleReq.isBlank()) {
                Title title = java.util.Arrays.stream(Title.values())
                        .filter(t -> t.name().equalsIgnoreCase(titleReq) || t.toString().equalsIgnoreCase(titleReq))
                        .findFirst()
                        .orElse(null);
                if (title != null && !CardRequirements.hasTitle(title).test(game, minion)) {
                    matches = false;
                }
            }
            if (matches && requiresSeraph && !CardRequirements.isSeraph().test(game, minion)) {
                matches = false;
            }
            if (matches && requiresBlackHand && !CardRequirements.isBlackHand().test(game, minion)) {
                matches = false;
            }
            if (matches && requiresInfernal && !CardRequirements.isInfernal().test(game, minion)) {
                matches = false;
            }
            if (matches && requiresRedList && !CardRequirements.isRedList().test(game, minion)) {
                matches = false;
            }
            if (matches && requiredAttachments != null && !requiredAttachments.isBlank()) {
                for (String token : requiredAttachments.split(",")) {
                    String[] parts = token.trim().split(":");
                    if (parts.length == 2) {
                        String reqCardId = parts[0].trim();
                        int minCount = Integer.parseInt(parts[1].trim());
                        long actual = minion.attachedViews().stream()
                                .filter(a -> a.isInPlay()
                                        && reqCardId.equals(a.optionalCardId().orElse(null)))
                                .count();
                        if (actual < minCount) {
                            matches = false;
                            break;
                        }
                    }
                }
            }
            if (matches) {
                return false;
            }
        }
        return true;
    }

    /**
     * Creates the definition for the standard Burn Option discard action, allowing any
     * Methuselah to discard and replace a Burn Option card from hand during any
     * Methuselah's unlock phase (once per unlock phase) when they control no minion
     * meeting the card's requirements.
     *
     * @return the {@link GameActionDefinition} for Burn Option discard
     */
    public static GameActionDefinition burnOptionDiscard() {
        return GameActionDefinitionBuilder.create(BURN_OPTION_DISCARD)
                .name("Burn Option: Discard and Replace")
                .use()
                .assignable((game, subject) -> subject != null
                        && subject.optionalCard().map(Card::isBurnOption).orElse(false))
                .usable(allOf(
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        inRegion(Region.HAND),
                        (game, subject) -> {
                            if (game == null || subject == null || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            UUID ctrlId = subject.optionalControllerId().orElse(null);
                            if (ctrlId == null) {
                                return false;
                            }
                            PlayerView player = game.view().player(ctrlId);
                            return !player.optionalBoolean(Attributes.BURN_OPTION_USED_UNLOCK, false)
                                    && hasNoEligibleMinionForBurnOption(game, subject);
                        }))
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "burnOptionDiscard")
                                    .noSuchElement("Subject card is missing").build());
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int nextAshHeapIndex = player.ashHeap().size();
                    card.set(Attributes.INDEX, nextAshHeapIndex);
                    card.moveTo(Region.ASH_HEAP);
                    player.reconcile();
                    List<CardView> remainingHand = player.hand();
                    for (int i = 0; i < remainingHand.size(); i++) {
                        remainingHand.get(i).set(Attributes.INDEX, i);
                    }
                    player.set(Attributes.BURN_OPTION_USED_UNLOCK, true);
                    GameEventHandler.enqueueDrawToHandSize(game, player.id());
                    String name = card.optionalCard().map(Card::name).orElse("Card");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Burn Option discarded " + name);
                })
                .build();
    }

    /**
     * Creates the definition for the Red List mark action provided by a ready Red
     * List minion during the active Methuselah's master phase (spends 1 master
     * phase action to mark the Red List minion for the current turn).
     *
     * @return the {@link GameActionDefinition} for marking a Red List minion
     */
    public static GameActionDefinition redListMark() {
        return GameActionDefinitionBuilder.create(RED_LIST_MARK)
                .name("Red List: Mark for Combat")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject instanceof PlayerView player
                        && provider.isInReadyRegion()
                        && !provider.isContested()
                        && CardRequirements.isRedList().test(game, provider)
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() == GameWindow.MASTER_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && player.id().equals(game.view().activePlayerId())
                        && player.masterActions() >= 1
                        && !Optional.of(player.id()).equals(provider.optionalId(Attributes.RED_LIST_MARKED_BY)))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View target = actionView.provider()
                            .orElseThrow(() -> TraceContext.of(actionView, "redListMark")
                                    .noSuchElement("Red List provider is missing").build());
                    player.set(Attributes.MASTER_ACTIONS, Math.max(0, player.masterActions() - 1));
                    target.set(Attributes.RED_LIST_MARKED_BY, player.id());
                    String name = target.optionalCard().map(Card::name).orElse("Minion");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Marked Red List " + name + " for combat this turn");
                })
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for entering combat with a marked
     * Red List minion ({@code +1} stealth directed action costing 1 blood on resolution).
     *
     * @return the Red List enter-combat {@link ActionDefinition}
     */
    public static ActionDefinition redListEnterCombatActionDefinition() {
        return ActionDefinition.builder(RED_LIST_ENTER_COMBAT)
                .baseStealth(1)
                .directed(true)
                .resolveAction((game, action) -> {
                    View actor = action.actingMinion();
                    View target = action.sourceCardId()
                            .map(game::getView)
                            .filter(v -> v.isInReadyRegion())
                            .orElse(null);
                    if (target == null) {
                        return;
                    }
                    if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    payBlood(actor, 1);
                    actor.markUsedThisTurn(RED_LIST_ENTER_COMBAT);
                    CombatView.createFromAction(game, action, target.id(), false);
                })
                .build();
    }

    /**
     * Creates the definition for the Red List enter-combat action provided by a
     * marked Red List minion: a {@code +1} stealth directed action costing 1 blood
     * (usable once per vampire per turn) to enter combat with that Red List minion.
     *
     * @return the {@link GameActionDefinition} for entering combat with a marked Red List minion
     */
    public static GameActionDefinition redListEnterCombat() {
        return GameActionDefinitionBuilder.create(RED_LIST_ENTER_COMBAT)
                .name("Red List: Enter Combat")
                .action(redListEnterCombatActionDefinition())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(RED_LIST_ENTER_COMBAT)))
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject != null
                        && !provider.id().equals(subject.id())
                        && provider.isInReadyRegion()
                        && !provider.isContested()
                        && CardRequirements.isRedList().test(game, provider)
                        && Optional.of(subject.controllerId())
                        .equals(provider.optionalId(Attributes.RED_LIST_MARKED_BY)))
                .build();
    }

    /**
     * Creates the definition for the {@code Slave} combat interception ability:
     * when a ready member of the slave's master clan controlled by the same
     * Methuselah is blocked, the controller may lock the ready unlocked slave
     * during {@link ActionState#ACTION_BLOCKED} to unlock the acting vampire and
     * have the slave enter combat with the blocker instead.
     *
     * @return the {@link GameActionDefinition} for Slave combat interception
     */
    public static GameActionDefinition slaveInterceptCombat() {
        return GameActionDefinitionBuilder.create(SLAVE_INTERCEPT_COMBAT)
                .name("Slave: Intercept Combat")
                .use()
                .assignable(CardRequirements.isSlave())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> {
                            if (game == null || subject == null || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.ACTION_BLOCKED
                                    || action.blockingMinionId().isEmpty()
                                    || action.optionalId(Attributes.SLAVE_INTERCEPTOR).isPresent()) {
                                return false;
                            }
                            UUID controllerId = subject.controllerId();
                            if (!controllerId.equals(action.actingPlayerId())
                                    || subject.id().equals(action.actingMinionId())
                                    || !Optional.of(controllerId).equals(action.impulsePlayerId())) {
                                return false;
                            }
                            return CardRequirements.slaveClanOf(subject)
                                    .flatMap(Clan::fromName)
                                    .map(c -> hasClan(c).test(game, action.actingMinion()))
                                    .orElse(false);
                        }))
                .evaluate((game, actionView) -> {
                    View slave = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "slaveInterceptCombat")
                                    .noSuchElement("Slave subject is missing").build());
                    ActionView action = game.view().mandatoryCurrentAction();
                    slave.set(Attributes.LOCKED, true);
                    game.getView(action.actingMinionId()).set(Attributes.LOCKED, false);
                    action.set(Attributes.SLAVE_INTERCEPTOR, slave.id());
                    String slaveName = slave.optionalCard().map(Card::name).orElse("Slave");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            slaveName + " locked to intercept combat for its master");
                })
                .build();
    }

    /**
     * Returns {@code true} if an Event card with {@code cardId} has already been
     * played earlier in this game (enforcing the once-per-game Event rule).
     *
     * @param game   the current game instance, may be null
     * @param cardId the Event card ID, may be null
     * @return {@code true} if already played this game
     */
    public static boolean hasEventBeenPlayedThisGame(Game game, String cardId) {
        Objects.requireNonNull(game, "game is null");
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        String raw = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            if (cardId.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Records {@code cardId} as having been played as an Event card in this game.
     *
     * @param game   the current game instance, may be null
     * @param cardId the Event card ID, may be null
     */
    public static void recordEventPlayedThisGame(Game game, String cardId) {
        Objects.requireNonNull(game, "game is null");
        if (cardId == null || cardId.isBlank() || hasEventBeenPlayedThisGame(game, cardId)) {
            return;
        }
        String existing = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        game.view().set(Attributes.EVENTS_PLAYED_THIS_GAME, existing.isBlank() ? cardId : existing + "," + cardId);
    }

    /**
     * Returns the number of {@code Gehenna} Event cards currently in play.
     *
     * @param game the current game instance, may be null
     * @return count of in-play Gehenna Event cards
     */
    public static int gehennaEventsInPlayCount(Game game) {
        Objects.requireNonNull(game, "game is null");
        return (int) game.views()
                .filter(v -> v.isInPlay() && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    /**
     * Applies a {@code Master: Discipline} skill card to {@code vampire}, granting
     * {@link DisciplineLevel#INFERIOR} if absent or upgrading {@code INFERIOR} to
     * {@link DisciplineLevel#SUPERIOR}, and attaching {@code masterCard} to {@code vampire}.
     * Returns {@code false} without modifying state if {@code vampire} already possesses
     * {@code discipline} at {@code SUPERIOR}.
     *
     * @param game       the current game instance, may be null
     * @param vampire    the target vampire view, may be null
     * @param masterCard the Master: Discipline card view to attach, may be null
     * @param discipline 3-letter code or full discipline name, may be null
     * @return {@code true} if the skill card was applied, {@code false} if rejected
     */
    public static boolean applyDisciplineMaster(Game game, View vampire, View masterCard, String discipline) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(vampire, "vampire is null");
        Objects.requireNonNull(masterCard, "masterCard is null");
        if (discipline == null || discipline.isBlank()) {
            return false;
        }
        if (!CardRequirements.canReceiveDisciplineMaster(discipline).test(game, vampire)) {
            return false;
        }
        String normalized = discipline.length() == 3 ? DisciplineHelper.toDiscipline(discipline) : discipline;
        DisciplineLevel current = vampire.enumValue(normalized, DisciplineLevel.class).value();
        boolean isIanForestal = !vampire.isContested()
                && vampire.hasCardId("200616");
        DisciplineLevel next = (current == DisciplineLevel.INFERIOR || isIanForestal)
                ? DisciplineLevel.SUPERIOR
                : DisciplineLevel.INFERIOR;
        vampire.set(normalized, next.toString());
        masterCard.moveTo(Region.IN_PLAY);
        vampire.attachView(masterCard);
        vampire.reconcile();
        masterCard.optionalControllerId()
                .map(game.view()::player)
                .ifPresent(PlayerView::reconcile);
        return true;
    }

    /**
     * Opens the optional {@link #RED_LIST_SEARCH_TROPHY} follow-up prompt when
     * {@code killer} (an in-play vampire) burns a {@code Red List} minion
     * {@code victim} and {@code killer}'s controller has at least one Master
     * {@code Trophy} card in their library, ash heap, or hand.
     *
     * @param game   the current game instance, must not be {@code null}
     * @param killer the vampire that burned the Red List minion, must not be {@code null}
     * @param victim the burned Red List minion, must not be {@code null}
     * @return {@code true} if the Trophy search prompt was opened
     */
    public static boolean openRedListTrophySearchIfApplicable(Game game, View killer, View victim) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(killer, "killer is null");
        Objects.requireNonNull(victim, "victim is null");
        if (game.view().currentGameAction().isPresent()
                || !isVampire().test(game, killer)
                || !killer.isInPlay()
                || !CardRequirements.isRedList().test(game, victim)) {
            return false;
        }
        UUID ctrlId = killer.controllerId();
        PlayerView controller = game.view().player(ctrlId);
        if (controller.isOusted()) {
            return false;
        }
        boolean hasTrophy = game.views().anyMatch(v -> isEligibleRedListTrophyCard(game, v, ctrlId, killer));
        if (!hasTrophy) {
            return false;
        }
        UUID promptId = UUID.randomUUID();
        Entity.Builder builder = Entity.builder()
                .id(promptId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, ctrlId)
                .attribute(Attributes.CONTROLLER, ctrlId)
                .attribute(Attributes.GAME_ACTION_ID, RED_LIST_SEARCH_TROPHY)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                .attribute(Attributes.RED_LIST_TROPHY_TARGET, killer.id());
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
        return true;
    }

    private static boolean isEligibleRedListTrophyCard(Game game, View v, UUID controllerId, View killer) {
        if (v == null || controllerId == null) {
            return false;
        }
        boolean isTrophy = v.optionalCard().map(Card::isTrophy).orElse(false)
                || v.booleanValue(Card.TROPHY, false).value();
        if (!isTrophy || v.optionalBoolean(Attributes.PROGENY_VAMPIRE, false)) {
            return false;
        }
        Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
        boolean eligibleZone;
        if (region == Region.LIBRARY || region == Region.ASH_HEAP || region == Region.HAND) {
            eligibleZone = controllerId.equals(v.optionalId(Attributes.OWNER).orElse(null));
        } else if (region == Region.IN_PLAY && !v.isAnyContested()) {
            // Any unattached Trophy currently in play (even another Methuselah's) may be moved.
            eligibleZone = v.attachedTo()
                    .map(host -> host.type() == EntityType.PLAYER)
                    .orElse(true);
        } else {
            eligibleZone = false;
        }
        if (!eligibleZone) {
            return false;
        }
        // Per-vampire Trophy limits: Trophy: Library (102033) max 2, Trophy: Revered (102037) max 1.
        if (killer != null) {
            String trophyCardId = v.optionalCardId().orElse(null);
            if ("102033".equals(trophyCardId)) {
                long existing = killer.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && att.hasCardId("102033"))
                        .count();
                if (existing >= 2) {
                    return false;
                }
            } else if ("102037".equals(trophyCardId)) {
                boolean hasOne = killer.attachedViews().stream()
                        .anyMatch(att -> att.isInPlay()
                                && att.hasCardId("102037"));
                if (hasOne) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for searching
     * library, ash heap, hand, or unattached in-play Trophies after burning a
     * Red List minion (accepting a Trophy card UUID or {@code "none"}/{@code "skip"}).
     *
     * @return the Red List Trophy search {@link GameActionDefinition}
     */
    public static GameActionDefinition redListSearchTrophy() {
        return GameActionDefinitionBuilder.create(RED_LIST_SEARCH_TROPHY)
                .name("Red List: Search for Trophy")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.LIBRARY, Region.ASH_HEAP, Region.IN_PLAY)
                        .selections(0, 1)
                        .candidates(actionView -> {
                            Game g = actionView.game();
                            UUID ctrlId = actionView.controllerId();
                            View killer = actionView.optionalId(Attributes.RED_LIST_TROPHY_TARGET)
                                    .filter(g::hasView).map(g::getView).orElse(null);
                            return g.views()
                                    .filter(v -> isEligibleRedListTrophyCard(g, v, ctrlId, killer))
                                    .map(View::id)
                                    .toList();
                        })
                        .build()
                        .withDescription("Choose a Trophy card from your hand, library, ash heap, or unattached in play (or leave empty to decline)"))
                .evaluate((game, actionView) -> {
                    UUID deferredBloodHuntVictimId = actionView.optionalId("deferredBloodHuntVictimId").orElse(null);
                    UUID killerId = actionView.optionalId(Attributes.RED_LIST_TROPHY_TARGET).orElse(null);
                    View killer = game.optionalView(killerId).orElse(null);
                    String raw = actionView.optionalString(Attributes.TARGET_CARD).orElse("").trim();
                    if (!raw.isEmpty() && !"none".equalsIgnoreCase(raw) && !"skip".equalsIgnoreCase(raw)) {
                        UUID cardId = UUID.fromString(raw);
                        if (game.hasView(cardId) && killer != null && killer.isInPlay()) {
                            View trophy = game.getView(cardId);
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            Region sourceRegion = trophy.optionalEnum(Attributes.REGION, Region.class, null);
                            UUID prevCtrlId = trophy.optionalControllerId().orElse(null);
                            trophy.attachedTo().ifPresent(prevHost -> prevHost.detachView(trophy));
                            trophy.set(Attributes.CONTROLLER, player.id());
                            boolean handledByReplacement = applyTrophyMovedToVampireHooks(
                                    game, trophy, killer, player, sourceRegion);
                            if (!handledByReplacement) {
                                trophy.moveTo(Region.IN_PLAY);
                                killer.attachView(trophy);
                                trophy.syncProvidedGameActions();
                                killer.reconcile();
                            }
                            player.reconcile();
                            if (prevCtrlId != null && !prevCtrlId.equals(player.id()) && game.hasView(prevCtrlId)) {
                                game.view().player(prevCtrlId).reconcile();
                            }
                            if (sourceRegion == Region.LIBRARY) {
                                shuffleLibrary(player);
                            } else if (sourceRegion == Region.HAND) {
                                GameEventHandler.enqueueDrawToHandSize(game, player.id());
                            }
                            String trophyName = trophy.optionalCard().map(Card::name).orElse("Trophy");
                            String killerName = killer.optionalCard().map(Card::name).orElse("Vampire");
                            game.view().appendActionLogDetail(
                                    actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "Attached Trophy " + trophyName + " to " + killerName);
                        }
                    }
                    // [LSJ 20050222]: Launch deferred Blood Hunt referendum after Trophy retrieval
                    // so Trophy: Diablerie protects the diablerist, then burn Trophy: Diablerie
                    // at the end of the diablerie action.
                    if (deferredBloodHuntVictimId != null
                            && killer != null
                            && killer.isInPlay()
                            && game.hasView(deferredBloodHuntVictimId)) {
                        startBloodHuntReferendum(game, killer, killer.controllerId(),
                                game.getView(deferredBloodHuntVictimId));
                        killer.attachedViews().stream()
                                .filter(att -> att.isInPlay()
                                        && !att.isAnyContested()
                                        && att.hasCardId("102029"))
                                .toList()
                                .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
                    }
                })
                .build();
    }

    /**
     * Dispatches Trophy-specific enter-play/move-to-vampire hooks when a Trophy card is placed on a
     * vampire via Red List burning. Returns {@code true} when the Trophy replaced its own attachment
     * (e.g. {@code Trophy: Progeny} becoming a ready vampire).
     */
    private static boolean applyTrophyMovedToVampireHooks(
            Game game, View trophy, View killer, PlayerView player, Region sourceRegion) {
        String cardId = trophy.optionalCardId().orElse(null);
        if ("102034".equals(cardId)) {
            // Trophy: No Questions: enters/moves to vampire with 2 counters.
            trophy.set(Attributes.COUNTERS, 2);
        } else if ("102039".equals(cardId)) {
            // Trophy: Wealth: put 5 counters on this card when placed on a vampire.
            trophy.set(Attributes.COUNTERS, 5);
        } else if ("102027".equals(cardId)) {
            // Trophy: Chosen: record whether killer was already Black Hand, open optional keep/burn prompt.
            trophy.set(Attributes.TROPHY_CHOSEN_WAS_BLACK_HAND,
                    CardRequirements.isBlackHand().test(game, killer));
            trophy.moveTo(Region.IN_PLAY);
            killer.attachView(trophy);
            trophy.syncProvidedGameActions();
            killer.reconcile();
            if (game.gameActionDefinitions().findById("102027:choose_effect").isPresent()) {
                StandardGameActions.openFollowUpPrompt(game, "102027:choose_effect", player.id(), trophy.id(), null);
            }
            return true;
        } else if ("102028".equals(cardId) && sourceRegion != Region.IN_PLAY) {
            // Trophy: Clan Respect entering play via Red List search: prompt clan choice.
            trophy.moveTo(Region.IN_PLAY);
            killer.attachView(trophy);
            trophy.syncProvidedGameActions();
            killer.reconcile();
            if (game.gameActionDefinitions().findById("102028:choose_clan").isPresent()) {
                StandardGameActions.openFollowUpPrompt(game, "102028:choose_clan", player.id(), trophy.id(), null);
            }
            return true;
        } else if ("102030".equals(cardId) && sourceRegion != Region.IN_PLAY) {
            // Trophy: Discipline entering play via Red List search: prompt discipline choice.
            trophy.moveTo(Region.IN_PLAY);
            killer.attachView(trophy);
            trophy.syncProvidedGameActions();
            killer.reconcile();
            if (game.gameActionDefinitions().findById("102030:choose_discipline").isPresent()) {
                StandardGameActions.openFollowUpPrompt(game, "102030:choose_discipline", player.id(), trophy.id(), null);
            }
            return true;
        } else if ("102035".equals(cardId)) {
            // Trophy: Progeny: if killer is not sterile, becomes a 2-cap non-unique vampire of same clan & sect.
            if (!CardRequirements.isSterile().test(game, killer)) {
                trophy.set(Attributes.BECAME_VAMPIRE, true);
                trophy.set(Attributes.PROGENY_VAMPIRE, true);
                trophy.set(Attributes.CAPACITY, 2);
                trophy.set(Attributes.BLOOD, 2);
                String killerClan = killer.optionalString(Card.CLAN)
                        .or(() -> killer.optionalCard().map(c -> c.get(Card.CLAN)))
                        .orElse(null);
                if (killerClan != null && !killerClan.isBlank()) {
                    trophy.set(Card.CLAN, killerClan);
                }
                Sect killerSect = killer.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                if (killerSect != null) {
                    trophy.set(Attributes.SECT, killerSect);
                }
                trophy.moveTo(Region.READY);
                trophy.syncProvidedGameActions();
                if (game.gameActionDefinitions().findById("102035:choose_discipline_card").isPresent()) {
                    StandardGameActions.openFollowUpPrompt(
                            game, "102035:choose_discipline_card", player.id(), trophy.id(), null);
                }
                return true;
            }
        }
        return false;
    }

    private static boolean canAnarchConvertEnterForImmediateRemoval(Game game, View subject) {
        if (game == null || subject == null
                || !subject.hasCardId("200076")) {
            return false;
        }
        UUID controllerId = subject.controllerId();
        return controllerId != null && game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && !v.id().equals(subject.id())
                && controllerId.equals(v.optionalControllerId().orElse(null))
                && isVampire().test(game, v)
                && !CardRequirements.hasAnyActualTitle().test(game, v));
    }

    private static String normalizedVampireBaseName(View vampire) {
        if (vampire == null) {
            return "";
        }
        return Game.normalizedUniqueVampireName(vampire.optionalCard().orElse(null));
    }

    private static boolean isMergePartnerPair(Game game, View incoming, View inPlay, Set<Region> allowedIncomingRegions) {
        if (game == null || incoming == null || inPlay == null || incoming.id().equals(inPlay.id())) {
            return false;
        }
        Region incomingRegion = incoming.optionalEnum(Attributes.REGION, Region.class, null);
        if (incomingRegion == null || !allowedIncomingRegions.contains(incomingRegion)) {
            return false;
        }
        Region inPlayRegion = inPlay.optionalEnum(Attributes.REGION, Region.class, null);
        if ((inPlayRegion != Region.READY && inPlayRegion != Region.TORPOR)
                || inPlay.isAnyContested()
                || inPlay.optionalBoolean(Attributes.MERGED, false)) {
            return false;
        }
        UUID ctrlId = inPlay.optionalControllerId().orElse(null);
        UUID incomingOwner = incoming.optionalId(Attributes.OWNER)
                .or(() -> incoming.optionalControllerId())
                .orElse(null);
        if (ctrlId == null || !ctrlId.equals(incomingOwner)) {
            return false;
        }
        if (!isVampire().test(game, incoming) || !isVampire().test(game, inPlay)) {
            return false;
        }
        boolean incAdv = CardRequirements.isAdvanced().test(game, incoming);
        boolean inPlayAdv = CardRequirements.isAdvanced().test(game, inPlay);
        if (incAdv == inPlayAdv) {
            return false;
        }
        String base1 = normalizedVampireBaseName(incoming);
        String base2 = normalizedVampireBaseName(inPlay);
        return !base1.isEmpty() && base1.equalsIgnoreCase(base2);
    }

    private static boolean isMergePartnerPair(Game game, View uncontrolled, View inPlay) {
        return isMergePartnerPair(game, uncontrolled, inPlay, Set.of(Region.UNCONTROLLED));
    }

    /**
     * Merges an in-play vampire {@code inPlay} with its base/advanced counterpart
     * {@code incoming} according to official VTES merging rules:
     * <ul>
     *   <li>The {@code Advanced} card always sits on top and applies in full (capacity,
     *       disciplines, clan, sect, title, traits, and abilities).</li>
     *   <li>The base card sits underneath ({@link Attributes#MERGED_CARD_ID} /
     *       {@link Attributes#MERGED_ENTITY_ID}) so its special text abilities still apply
     *       while its capacity, disciplines, sect, clan, and title are ignored.</li>
     *   <li>Blood counters on {@code incoming} are burned; existing blood on {@code inPlay}
     *       is retained (capped at the advanced card's capacity).</li>
     * </ul>
     *
     * @param game     the current game instance, must not be null
     * @param inPlay   the controlled in-play vampire view, must not be null
     * @param incoming the counterpart crypt card view being merged in, must not be null
     */
    public static void performVampireMerge(Game game, View inPlay, View incoming) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(inPlay, "inPlay vampire is null");
        Objects.requireNonNull(incoming, "incoming vampire is null");
        Card inPlayCard = inPlay.optionalCard().orElse(null);
        Card incomingCard = incoming.optionalCard().orElse(null);
        if (inPlayCard == null || incomingCard == null) {
            return;
        }
        boolean inPlayIsAdv = CardRequirements.isAdvanced().test(game, inPlay);
        Card advCard = inPlayIsAdv ? inPlayCard : incomingCard;
        Card baseCard = inPlayIsAdv ? incomingCard : inPlayCard;

        // Blood counters on the incoming card being merged are burned
        incoming.set(Attributes.BLOOD, 0);

        // Advanced card always applies in full on top; base card goes underneath
        if (!inPlayIsAdv) {
            String basePrintedSect = baseCard.get(Card.SECT);
            String advPrintedSect = advCard.get(Card.SECT);
            String entitySect = inPlay.get(Attributes.SECT);
            String basePrintedClan = baseCard.get(Card.CLAN);
            String advPrintedClan = advCard.get(Card.CLAN);
            String entityClan = inPlay.get(Attributes.CLAN);
            inPlay.set(Attributes.CARD_ID, advCard.id());
            incoming.set(Attributes.CARD_ID, baseCard.id());
            if (entitySect != null && advPrintedSect != null && !advPrintedSect.equalsIgnoreCase(basePrintedSect)) {
                inPlay.set(Attributes.SECT, (String) null);
            }
            if (advPrintedSect != null && !advPrintedSect.equalsIgnoreCase(basePrintedSect)) {
                // Sect changed on merge ([ANK 20180524]): burn attached Anarch-making cards if no longer Anarch
                // and strip sect-incompatible titles.
                Sect targetSect = null;
                try {
                    targetSect = Sect.valueOf(advPrintedSect.trim().toUpperCase(java.util.Locale.ROOT));
                } catch (IllegalArgumentException ignored) {
                    targetSect = null;
                }
                if (targetSect != null && targetSect != Sect.ANARCH) {
                    for (View attached : List.copyOf(inPlay.attachedViews())) {
                        if (attached.optionalCard().map(Card::makesAnarch).orElse(false)) {
                            attached.burn();
                        }
                    }
                }
                if (targetSect != null) {
                    net.vekn.vtes.enums.Title existingTitle = inPlay.optionalEnum(
                            Attributes.TITLE, net.vekn.vtes.enums.Title.class, null);
                    if (existingTitle != null && existingTitle.sect() != targetSect) {
                        inPlay.set(Attributes.TITLE, (String) null);
                        inPlay.set(Attributes.CITY, (String) null);
                    }
                }
            }
            if (entityClan != null && advPrintedClan != null && !advPrintedClan.equalsIgnoreCase(basePrintedClan)) {
                inPlay.set(Attributes.CLAN, (String) null);
            }
            int newCap = inPlay.integerValue(Attributes.CAPACITY, 0).value();
            if (newCap > 0 && inPlay.optionalInteger(Attributes.BLOOD, 0) > newCap) {
                inPlay.set(Attributes.BLOOD, newCap);
            }
        }
        inPlay.set(Attributes.MERGED, true);
        inPlay.set(Attributes.MERGED_CARD_ID, baseCard.id());
        inPlay.set(Attributes.MERGED_ENTITY_ID, incoming.id());
        // Tariq, The Silent (ADV) (201345) [MERGED]: becomes Independent and burns any Anarch status ([ANK 20180523]).
        if ("201345".equals(advCard.id())) {
            inPlay.set(Attributes.SECT, Sect.INDEPENDENT.name());
            net.vekn.vtes.enums.Title existingTitle = inPlay.optionalEnum(
                    Attributes.TITLE, net.vekn.vtes.enums.Title.class, null);
            if (existingTitle != null && existingTitle.sect() != Sect.INDEPENDENT) {
                inPlay.set(Attributes.TITLE, (String) null);
                inPlay.set(Attributes.CITY, (String) null);
            }
        }
        // Valerius Maior, Hell's Fool (ADV) (201422) [MERGED]: Independent, non-infernal, non-Red List, cap -2.
        if ("201422".equals(advCard.id())) {
            inPlay.set(Attributes.SECT, Sect.INDEPENDENT.name());
            inPlay.set(net.vekn.vtes.cards.Card.INFERNAL, false);
            inPlay.set(net.vekn.vtes.cards.Card.RED_LIST, false);
            net.vekn.vtes.enums.Title existingTitle = inPlay.optionalEnum(
                    Attributes.TITLE, net.vekn.vtes.enums.Title.class, null);
            if (existingTitle != null && existingTitle.sect() != Sect.INDEPENDENT) {
                inPlay.set(Attributes.TITLE, (String) null);
                inPlay.set(Attributes.CITY, (String) null);
            }
            int mergedCap = inPlay.integerValue(Attributes.CAPACITY, 0).value();
            if (mergedCap > 0 && inPlay.optionalInteger(Attributes.BLOOD, 0) > mergedCap) {
                inPlay.set(Attributes.BLOOD, mergedCap);
            }
        }
        // Yazid Tamari (ADV) (201486) [MERGED]: becomes Anarch and strips non-Anarch titles (keeps Black Hand & Seraph).
        if ("201486".equals(advCard.id())) {
            inPlay.set(Attributes.SECT, Sect.ANARCH.name());
            net.vekn.vtes.enums.Title existingTitle = inPlay.optionalEnum(
                    Attributes.TITLE, net.vekn.vtes.enums.Title.class, null);
            if (existingTitle != null && existingTitle.sect() != Sect.ANARCH) {
                inPlay.set(Attributes.TITLE, (String) null);
                inPlay.set(Attributes.CITY, (String) null);
            }
        }
        incoming.moveTo(Region.REMOVED);
        game.checkTitleContest(inPlay);
        inPlay.reconcile();
        inPlay.optionalControllerId()
                .map(game.view()::player)
                .ifPresent(PlayerView::reconcile);
    }

    private static void shuffleCrypt(PlayerView player) {
        if (player == null) {
            return;
        }
        player.reconcile();
        List<CardView> cryptCards = new ArrayList<>(player.crypt());
        if (cryptCards.size() > 1) {
            java.util.Collections.shuffle(cryptCards);
            for (int i = 0; i < cryptCards.size(); i++) {
                cryptCards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }

    /**
     * Resolves {@code Legacy} ({@code 101085}): unlocks the acting unmerged advanced
     * vampire, searches the acting Methuselah's crypt, uncontrolled region, and/or ash
     * heap for their base version, merges them if found, and shuffles the crypt afterward.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveLegacyAction(Game game, ActionView action) {
        resolveSearchAndMergeAction(game, action, Set.of(Region.CRYPT, Region.UNCONTROLLED, Region.ASH_HEAP));
    }

    /**
     * Resolves {@code Epiphany} ({@code 100655}): unlocks the acting unmerged base
     * vampire, searches the acting Methuselah's crypt, uncontrolled region, or ash
     * heap for their advanced version, merges them if found, and shuffles the crypt afterward.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveEpiphanyAction(Game game, ActionView action) {
        resolveSearchAndMergeAction(game, action, Set.of(Region.CRYPT, Region.UNCONTROLLED, Region.ASH_HEAP));
    }

    private static void resolveSearchAndMergeAction(Game game, ActionView action, Set<Region> searchRegions) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        View actor = action.actingMinion();
        PlayerView player = action.actingPlayer();
        if (actor == null) {
            return;
        }
        if (actor.isInPlay()) {
            actor.set(Attributes.LOCKED, false);
        }
        List<View> partners = game.views()
                .filter(v -> isMergePartnerPair(game, v, actor, searchRegions))
                .toList();
        if (partners.size() == 1) {
            performVampireMerge(game, actor, partners.getFirst());
            shuffleCrypt(player);
        } else if (partners.size() > 1
                && game.gameActionDefinitions() != null
                && game.gameActionDefinitions().findById("100655:choose_partner").isPresent()) {
            action.set(Attributes.MERGE_CANDIDATES, partners.stream()
                    .map(v -> v.id().toString())
                    .collect(java.util.stream.Collectors.joining(",")));
            openFollowUpPrompt(game, "100655:choose_partner",
                    action.actingPlayerId(), actor.id(), action.id());
        } else {
            shuffleCrypt(player);
        }
    }

    /**
     * Returns an argument definition selecting an unlocked, unmerged vampire controlled
     * by the active Methuselah (used by {@code Gift of Experience} {@code 100826}).
     *
     * @param argName argument key
     * @return entity choice argument
     */
    public static EntityChoiceArgument controlledUnlockedUnmergedVampireArgument(String argName) {
        return EntityChoiceArgument.builder(argName)
                .description("Choose an unlocked unmerged vampire you control")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.TORPOR)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID ctrlId = actionView.controllerId();
                    return game.views()
                            .filter(v -> {
                                Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                                return (r == Region.READY || r == Region.TORPOR)
                                        && !v.isAnyContested()
                                        && ctrlId.equals(v.optionalControllerId().orElse(null))
                                        && isVampire().test(game, v)
                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                        && !v.optionalBoolean(Attributes.MERGED, false);
                            })
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Resolves {@code Gift of Experience} ({@code 100826}): locks the chosen unlocked
     * unmerged vampire, searches the controller's crypt for its counterpart (advanced
     * if base chosen, or base if advanced chosen), merges them if found, and shuffles
     * the crypt afterward.
     *
     * @param game       the current game instance
     * @param actionView the resolving master game action view
     */
    public static void resolveGiftOfExperience(Game game, GameActionView actionView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actionView, "actionView is null");
        PlayerView player = actionView.controller().as(PlayerView.class);
        UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
        if (!game.hasView(targetId)) {
            return;
        }
        View target = game.getView(targetId);
        Region region = target.optionalEnum(Attributes.REGION, Region.class, null);
        if ((region != Region.READY && region != Region.TORPOR)
                || target.isAnyContested()
                || !player.id().equals(target.optionalControllerId().orElse(null))
                || !isVampire().test(game, target)
                || target.optionalBoolean(Attributes.LOCKED, false)
                || target.optionalBoolean(Attributes.MERGED, false)) {
            return;
        }
        target.set(Attributes.LOCKED, true);
        View partner = game.views()
                .filter(v -> isMergePartnerPair(game, v, target, Set.of(Region.CRYPT)))
                .findFirst()
                .orElse(null);
        if (partner != null) {
            performVampireMerge(game, target, partner);
        }
        shuffleCrypt(player);
    }

    /**
     * Creates the standard influence-phase {@link GameActionDefinition} for merging
     * a base and an {@code Advanced} version of the same vampire (one in play, one
     * in the uncontrolled region) at a cost of 4 transfers and 1 pool, placing the
     * advanced version on top, retaining the base version's special text, and burning
     * any blood on the uncontrolled copy.
     *
     * @return the vampire merge {@link GameActionDefinition}
     */
    public static GameActionDefinition mergeVampire() {
        return GameActionDefinitionBuilder.create(MERGE_VAMPIRE)
                .name("Merge Advanced Vampire")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        hasTransfers(4),
                        canPayPool(1),
                        (game, subject) -> game != null && subject != null
                                && game.views().anyMatch(v -> isMergePartnerPair(game, subject, v))))
                .evaluate((game, actionView) -> {
                    View uncontrolled = requireUncontrolledSubject(actionView, "mergeVampire");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View inPlay = game.views()
                            .filter(v -> isMergePartnerPair(game, uncontrolled, v))
                            .findFirst()
                            .orElseThrow(() -> TraceContext.of(uncontrolled, "mergeVampire")
                                    .noSuchElement("No matching in-play vampire to merge with").build());
                    TraceContext.of(uncontrolled, "mergeVampire")
                            .require(() -> player.transfers() >= 4, "Need 4 transfers to merge")
                            .require(() -> player.pool() >= 1, "Need 1 pool to merge");
                    player.set(Attributes.TRANSFERS, player.transfers() - 4);
                    payPool(game, player, 1);
                    performVampireMerge(game, inPlay, uncontrolled);
                    String name = inPlay.optionalCard().map(Card::name).orElse("Vampire");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Merged " + name + " (spent 4 transfers and 1 pool)");
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence-phase crypt draw action,
     * allowing the
     * active player to spend 4 transfers and 1 pool to draw one card from their
     * crypt into their
     * uncontrolled region.
     *
     * @return the {@link GameActionDefinition} for drawing a crypt card during
     * influence phase
     */
    public static GameActionDefinition influenceDrawCrypt() {
        return GameActionDefinitionBuilder.create(INFLUENCE_DRAW_CRYPT)
                .name("Draw Crypt Card")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        canPayPool(1),
                        hasTransfers(4),
                        (game, subject) -> subject instanceof PlayerView player && !player.crypt().isEmpty()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.TRANSFERS, player.transfers() - 4);
                    payPool(game, player, 1);
                    player.drawCryptCard();
                })
                .build();
    }

    /**
     * Creates the definition for the Sabbat influence-phase action allowing a
     * ready Sabbat vampire without a Path of Enlightenment to burn 1 blood and
     * choose one of the four Sabbat Paths.
     *
     * @return the {@link GameActionDefinition} for choosing a Sabbat path
     */
    public static GameActionDefinition influenceChoosePath() {
        return GameActionDefinitionBuilder.create(INFLUENCE_CHOOSE_PATH)
                .name("Choose Path")
                .use()
                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer(),
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null) {
                                return false;
                            }
                            String path = subject.value(Card.PATH).value();
                            return path == null || path.isBlank();
                        }))
                .argument(OptionChoiceArgument.builder(
                                Attributes.CHOSEN_PATH, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("Caine", "Path of Caine"),
                                new ArgumentPromptSpec.OptionItem("Cathari", "Path of Cathari"),
                                new ArgumentPromptSpec.OptionItem("Death and the Soul", "Path of Death and the Soul"),
                                new ArgumentPromptSpec.OptionItem(
                                        "Power and the Inner Voice", "Path of Power and the Inner Voice")))
                        .build())
                .evaluate((game, actionView) -> actionView.subject().ifPresent(subject -> {
                    String chosenPath = actionView.mandatoryString(Attributes.CHOSEN_PATH);
                    payBlood(subject, 1);
                    subject.set(Card.PATH, chosenPath);
                }))
                .build();
    }

    private static BiPredicate<GameActionView, String> torporVampireArgumentValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isVampire().test(actionView.game(), target)
                        && inRegion(Region.TORPOR).test(actionView.game(), target)
                        && !hasHostageCounters(target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns {@code true} if the entity referenced by {@code attributeName} on
     * {@code action} has a {@link Attributes#CONTROLLER} different from the acting
     * player's ID.
     *
     * @param game          the game instance, may be {@code null}
     * @param action        the action view, may be {@code null}
     * @param attributeName attribute holding the target entity UUID
     * @return {@code true} if the target is controlled by another player
     */
    public static boolean isTargetControlledByOtherPlayer(Game game, ActionView action, String attributeName) {
        if (game == null || action == null || attributeName == null) {
            return false;
        }
        UUID actorController = action.actingPlayerId();
        Optional<UUID> targetId = action.optionalId(attributeName);
        if (targetId.isEmpty()) {
            return false;
        }
        return game.views()
                .filter(v -> targetId.get().equals(v.id()))
                .findFirst()
                .flatMap(v -> v.optionalControllerId())
                .map(targetController -> !targetController.equals(actorController))
                .orElse(false);
    }

    /**
     * Resolves a standard or card-provided hunt action, honoring hunt amount modifiers, disease
     * counters, blood-gain prohibitions, skip-unlock-after-hunt flags, and hunt lifecycle triggers.
     *
     * @param game   current game instance, must not be null
     * @param action resolving hunt action view, must not be null
     */
    public static void resolveHuntAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        // Triole's Revenge (102025) [TOM 19951212-3]: if an attached Ventrue resolves a hunt while
        // already at full capacity (checked BEFORE hunt blood gain), burn the Ventrue.
        View actor = action.actingMinion();
        if (actor != null && actor.isInPlay() && !actor.isAnyContested()
                && CardRequirements.hasClan(Clan.VENTRUE).test(game, actor)) {
            boolean hasTrioles = actor.attachedViews().stream().anyMatch(att -> att.isActiveInPlay()
                    && att.hasCardId("102025"));
            int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
            if (hasTrioles && cap > 0 && actor.optionalInteger(Attributes.BLOOD, 0) >= cap) {
                game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                        actor.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                game.view().appendCurrentActionLogDetail("Triole's Revenge burned hunting Ventrue at full capacity");
                return;
            }
        }
        resolveHuntBloodGain(game, action, action.huntAmount());
    }

    /**
     * Applies hunt blood gain for {@code action} using {@code baseAmount} (adjusted by disease
     * counters, blood-gain prohibitions such as {@code Punish} per {@code [ANK 20221019-2]},
     * {@link Attributes#PREVENT_HUNT_BLOOD_GAIN}, skip-unlock-after-hunt flags, and hunt
     * lifecycle triggers).
     *
     * @param game       current game instance, must not be null
     * @param action     resolving hunt action view, must not be null
     * @param baseAmount requested hunt blood amount before disease/prohibition checks
     * @return actual blood counters gained ({@code 0} if prevented or capped)
     */
    public static int resolveHuntBloodGain(Game game, ActionView action, int baseAmount) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = action.actingMinion();
        int amount = (actor.optionalInteger(Attributes.DISEASE_COUNTERS, 0) > 0
                || action.optionalBoolean(Attributes.PREVENT_HUNT_BLOOD_GAIN, false))
                ? 0
                : Math.max(0, baseAmount);
        int gained = 0;
        if (amount > 0) {
            int bloodBefore = actor.optionalInteger(Attributes.BLOOD, 0);
            actor.set(Attributes.BLOOD, bloodBefore + amount);
            int bloodAfter = actor.optionalInteger(Attributes.BLOOD, 0);
            gained = Math.max(0, bloodAfter - bloodBefore);
            if (gained > 0) {
                String actorName = actor.optionalCard().map(Card::name).orElse("Minion");
                game.view().appendCurrentActionLogDetail(actorName + " gained " + gained + " blood (hunt)");
                if (CardRequirements.isVampire().test(game, actor)) {
                    game.view().set(Attributes.XTC_HUNT_WINDOW_VAMP, actor.id());
                    GameView.recordRecentSuccessfulHunt(game, actor.id());
                    // Restricted Vitae (101614): replace once a vampire successfully hunts.
                    net.vekn.vtes.cards.library.event.EventCardHelpers.releaseConditionalReplacementForAllPlayers(
                            game, net.vekn.vtes.cards.library.event.EventCardHelpers.COND_HUNT);
                }
                game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.huntBloodGained(
                        actor.id(), action.id(), gained));
            }
        }
        if (!actor.isContested()
                && actor.integerValue(Attributes.SKIP_UNLOCK_AFTER_HUNT, 0).value() > 0) {
            actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
        }
        game.view().fireTriggersNow(TriggerContext.huntResolved(actor.id(), action.id(), gained));
        return gained;
    }

    /**
     * Computes the effective blood cost to rescue {@code target} (performed by
     * {@code actor}),
     * starting from {@link #DEFAULT_RESCUE_BLOOD_COST} (2) and applying
     * {@link Attributes#RESCUE_COST_MODIFIER}
     * on {@code actor} and (if distinct) {@code target}, floored at {@code 0}.
     *
     * @param game   the current game instance
     * @param actor  the acting vampire view, may be {@code null}
     * @param target the rescued vampire view, may be {@code null}
     * @return non-negative effective blood cost
     */
    public static int effectiveRescueCost(Game game, View actor, View target) {
        int cost = DEFAULT_RESCUE_BLOOD_COST;
        if (actor != null) {
            cost += actor.integerValue(Attributes.RESCUE_COST_MODIFIER, 0).value();
        }
        if (target != null && (actor == null || !target.id().equals(actor.id()))) {
            cost += target.integerValue(Attributes.RESCUE_COST_MODIFIER, 0).value();
        }
        if (game != null) {
            for (View source : game.views().toList()) {
                if (!source.isActiveInPlay()) {
                    continue;
                }
                List<CostModifier.RescueCostModifier> modifiers = source.optionalCard()
                        .map(Card::rescueCostModifiers)
                        .orElse(List.of());
                for (CostModifier.RescueCostModifier modifier : modifiers) {
                    cost += modifier.bloodCostDelta(game, source, actor, target);
                }
                Optional<Card> mergedOpt = source.optionalMergedCard();
                if (mergedOpt.isPresent()
                        && source.optionalCard().map(c -> !mergedOpt.get().id().equals(c.id())).orElse(true)) {
                    for (CostModifier.RescueCostModifier modifier : mergedOpt.get().rescueCostModifiers()) {
                        cost += modifier.bloodCostDelta(game, source, actor, target);
                    }
                }
            }
        }
        return Math.max(0, cost);
    }

    /**
     * Returns {@code true} if {@code minion} has an uncontested
     * {@link Region#IN_PLAY} attached card matching {@code cardId}.
     *
     * @param minion the host view, may be {@code null}
     * @param cardId card ID to check, must not be null
     * @return {@code true} if such an attached card is present
     */
    public static boolean hasAttachedCard(View minion, String cardId) {
        if (minion == null || cardId == null || !minion.isInPlay()) {
            return false;
        }
        return minion.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && (minion.game() == null
                        || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(minion.game(), v))
                        && cardId.equals(v.optionalCardId().orElse(null)));
    }

    /**
     * Moves a rescued vampire from torpor to {@link Region#READY} and reconciles its controller.
     *
     * @param game   the current game instance
     * @param target the rescued vampire view
     */
    public static void moveRescuedVampireToReady(Game game, View target) {
        target.moveTo(Region.READY);
        target.optionalControllerId().ifPresent(ctrlId -> game.views()
                .filter(v -> ctrlId.equals(v.id()))
                .filter(PlayerView.class::isInstance)
                .findFirst()
                .ifPresent(View::reconcile));
    }

    /**
     * Completes a rescue of {@code target} from torpor to ready, applying {@code Saulot's Healing
     * Touch} and clearing {@link Attributes#CLOT_COUNTERS} when an older vampire rescues.
     *
     * @param game   the current game instance
     * @param actor  the rescuing vampire (may be {@code null} for self-rescue/non-minion)
     * @param target the rescued vampire moving to {@link Region#READY}
     */
    public static void completeRescueToReady(Game game, View actor, View target) {
        moveRescuedVampireToReady(game, target);
        if (actor != null
                && hasAttachedCard(actor, ARCHETYPE_SAULOTS_HEALING_TOUCH)
                && !hasClan(Clan.TREMERE).test(game, target)) {
            gainBloodCapped(target, 1);
        }
        if (actor != null && target != null
                && target.optionalInteger(Attributes.CLOT_COUNTERS, 0) > 0
                && actor.integerValue(Attributes.CAPACITY, 0).value()
                > target.integerValue(Attributes.CAPACITY, 0).value()) {
            target.set(Attributes.CLOT_COUNTERS, 0);
        }
        if (game != null && target != null) {
            String targetName = target.optionalCard().map(Card::name).orElse("Vampire");
            game.view().appendCurrentActionLogDetail(targetName + " rescued to ready");
        }
    }

    private static void resolveRescueAction(Game game, ActionView action) {
        View actor = action.actingMinion();
        Optional<View> targetOpt = action.targetMinion();
        if (targetOpt.isEmpty()) {
            return;
        }
        View target = targetOpt.get();
        if (!target.isInTorpor()) {
            return;
        }
        int cost = effectiveRescueCost(game, actor, target);
        if (cost == 0) {
            completeRescueToReady(game, actor, target);
            return;
        }
        int actorBlood = actor.optionalInteger(Attributes.BLOOD, 0);
        int targetBlood = target.optionalInteger(Attributes.BLOOD, 0);
        if (actorBlood + targetBlood < cost) {
            return;
        }
        int minActorPay = Math.max(0, cost - targetBlood);
        int maxActorPay = Math.min(cost, actorBlood);
        Optional<Integer> chosenActorPay = action.optionalInteger(Attributes.RESCUE_ACTOR_BLOOD);
        if (chosenActorPay.isPresent()) {
            int actorPay = Math.max(minActorPay, Math.min(maxActorPay, chosenActorPay.get()));
            int targetPay = cost - actorPay;
            if (actorPay > 0) {
                actor.set(Attributes.BLOOD, actorBlood - actorPay);
            }
            if (targetPay > 0) {
                target.set(Attributes.BLOOD, targetBlood - targetPay);
            }
            if (cost > 0) {
                action.set(Attributes.PAID_BLOOD_COST, action.optionalInteger(Attributes.PAID_BLOOD_COST, 0) + cost);
            }
            completeRescueToReady(game, actor, target);
            return;
        }
        if (minActorPay == maxActorPay) {
            int actorPay = minActorPay;
            int targetPay = cost - actorPay;
            if (actorPay > 0) {
                actor.set(Attributes.BLOOD, actorBlood - actorPay);
            }
            if (targetPay > 0) {
                target.set(Attributes.BLOOD, targetBlood - targetPay);
            }
            if (cost > 0) {
                action.set(Attributes.PAID_BLOOD_COST, action.optionalInteger(Attributes.PAID_BLOOD_COST, 0) + cost);
            }
            completeRescueToReady(game, actor, target);
            return;
        }

        UUID promptId = UUID.randomUUID();
        UUID actingPlayerId = action.actingPlayerId();
        Entity.Builder builder = Entity.builder()
                .id(promptId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, actingPlayerId)
                .attribute(Attributes.CONTROLLER, actingPlayerId)
                .attribute(Attributes.GAME_ACTION_ID, RESCUE_PAY_SPLIT)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                .attribute(Attributes.ACTION, action.id())
                .attribute(Attributes.ACTING_MINION, actor.id())
                .attribute(Attributes.TARGET_MINION, target.id())
                .attribute(Attributes.AMOUNT, Integer.toString(cost));
        game.view().optionalId(Attributes.GAME_ACTION)
                .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));
        game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
    }

    private static void resolveRescueSelfAction(Game game, ActionView action) {
        View actor = action.actingMinion();
        if (!actor.isInTorpor()) {
            return;
        }
        int cost = effectiveRescueCost(game, actor, actor);
        int blood = actor.optionalInteger(Attributes.BLOOD, 0);
        if (blood < cost) {
            return;
        }
        if (cost > 0) {
            actor.set(Attributes.BLOOD, blood - cost);
            action.set(Attributes.PAID_BLOOD_COST, action.optionalInteger(Attributes.PAID_BLOOD_COST, 0) + cost);
        }
        moveRescuedVampireToReady(game, actor);
    }

    /**
     * Handles post-block diablerie choice when a self-rescue from torpor is
     * blocked.
     *
     * @param game    the current game instance
     * @param action  the blocked self-rescue action
     * @param blocker the blocking minion view, may be {@code null}
     * @return {@code true} if an interactive diablerie choice prompt was opened for
     * the blocker's controller
     */
    public static boolean handleBlockedSelfRescue(Game game, ActionView action, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(blocker, "blocker is null");
        if (!isVampire().test(game, blocker)
                || CardRequirements.isBloodCursed().test(game, blocker)
                || net.vekn.vtes.effects.ActionModifier
                .actionDefinitionProhibitionReason(game, blocker, StandardGameActions.DIABLERIE)
                .isPresent()) {
            return false;
        }
        View victim = game.getView(action.actingMinionId());
        if (!isVampire().test(game, victim)
                || !victim.isInTorpor()) {
            return false;
        }
        UUID blockerControllerId = blocker.controllerId();
        UUID promptId = UUID.randomUUID();
        Entity.Builder builder = Entity.builder()
                .id(promptId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, blockerControllerId)
                .attribute(Attributes.CONTROLLER, blockerControllerId)
                .attribute(Attributes.GAME_ACTION_ID, SELF_RESCUE_BLOCKED_DIABLERIE)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                .attribute(Attributes.ACTION, action.id())
                .attribute(Attributes.ACTING_MINION, blocker.id())
                .attribute(Attributes.TARGET_MINION, victim.id());
        game.view().optionalId(Attributes.GAME_ACTION)
                .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));
        game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
        return true;
    }

    /**
     * Starts a standalone Blood Hunt referendum targeting {@code diablerist}.
     *
     * @param game            the current game instance
     * @param diablerist      the vampire who committed diablerie
     * @param callingPlayerId the controller of {@code diablerist} who holds initial
     *                        referendum impulse
     * @return the created {@link ReferendumView}
     */
    public static ReferendumView startBloodHuntReferendum(Game game, View diablerist, UUID callingPlayerId) {
        return startBloodHuntReferendum(game, diablerist, callingPlayerId, null);
    }

    /**
     * Attempts to start a Blood Hunt referendum targeting {@code diablerist} (optionally caused by
     * diablerizing {@code victim}), firing {@link net.vekn.vtes.triggers.TriggerType#BLOOD_HUNT_START}
     * triggers so card effects can cancel the Blood Hunt before it starts or attach initial votes
     * in favor / against or player bonus votes.
     *
     * @param game            the current game instance, must not be null
     * @param diablerist      the vampire targeted by the Blood Hunt, must not be null
     * @param callingPlayerId the controller of {@code diablerist} who holds initial referendum impulse
     * @param victim          optional diablerized victim vampire, may be null
     * @return the started {@link ReferendumView}, or {@code null} if blocked from starting
     */
    public static ReferendumView startBloodHuntReferendum(
            Game game, View diablerist, UUID callingPlayerId, View victim) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(diablerist, "Diablerist is null");
        Objects.requireNonNull(callingPlayerId, "CallingPlayerId is null");
        if (diablerist.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()) {
            return null;
        }
        if (net.vekn.vtes.cards.library.event.EventCardHelpers
                .isBloodHuntBlockedByFueledByHeartsBlood(game, diablerist, victim)) {
            return null;
        }
        ReferendumView referendum = ReferendumView.builder(game)
                .referendumDefinitionId(BLOOD_HUNT_REFERENDUM)
                .callingPlayerId(callingPlayerId)
                .callingMinionId(diablerist.id())
                .argument(Attributes.TARGET_MINION, diablerist.id().toString())
                .build();
        referendum.setBloodHunt(true);
        game.view().currentAction()
                .filter(a -> a.optionalBoolean(Attributes.STEALING_YEARS_ANARCH_BONUS_VOTE, false))
                .ifPresent(a -> referendum.set(Attributes.STEALING_YEARS_ANARCH_BONUS_VOTE, true));
        game.view().currentAction()
                .flatMap(a -> a.optionalString(Attributes.BLOOD_HUNT_FOR_VOTES_ALLOWED_CLANS))
                .filter(s -> !s.isBlank())
                .ifPresent(clans -> referendum.set(Attributes.BLOOD_HUNT_FOR_VOTES_ALLOWED_CLANS, clans));
        game.view().currentAction()
                .map(a -> a.optionalInteger(Attributes.BLOOD_HUNT_ACTOR_BONUS_VOTES, 0))
                .filter(bonus -> bonus > 0)
                .ifPresent(bonus -> {
                    String existing = referendum.optionalString(Attributes.MINION_BONUS_VOTES).orElse("");
                    String token = diablerist.id() + ":" + bonus;
                    referendum.set(Attributes.MINION_BONUS_VOTES,
                            existing.isBlank() ? token : existing + "," + token);
                });
        TriggerContext bhContext = TriggerContext.bloodHuntStart(
                referendum.id(), diablerist.id(), victim != null ? victim.id() : null);
        dispatchImmediateTriggers(game, bhContext);
        if (victim != null && !victim.isInPlay() && !victim.isContested()) {
            victim.optionalCard().ifPresent(card -> card.triggers(game)
                    .filter(def -> def.type() == TriggerType.BLOOD_HUNT_START)
                    .forEach(def -> {
                        Trigger synthetic = Trigger.create(
                                victim.id(), victim.id(), victim.optionalControllerId().orElse(null), def);
                        if (def.condition().test(game, synthetic)) {
                            def.effect().execute(game, synthetic, bhContext);
                        }
                    }));
        }
        if (referendum.isBloodHuntCanceled()) {
            game.removeEntity(referendum.id());
            return null;
        }
        game.view().set(Attributes.CURRENT_REFERENDUM, referendum.id());
        referendum.set(Attributes.REFERENDUM_STATE, ReferendumState.PRE_POLLING);
        referendum.set(Attributes.IMPULSE_PLAYER, callingPlayerId);
        referendum.set(Attributes.CONSECUTIVE_PASSES, 0);
        game.view().setWindow(GameWindow.REFERENDUM_PRE_POLLING);
        return referendum;
    }

    /**
     * Creates the {@link ReferendumDefinition} for a Blood Hunt referendum
     * triggered by diablerie.
     *
     * @return the Blood Hunt {@link ReferendumDefinition}
     */
    public static ReferendumDefinition bloodHuntReferendumDefinition() {
        return ReferendumDefinition.builder(BLOOD_HUNT_REFERENDUM)
                .resolvePassed((game, referendum) -> {
                    Objects.requireNonNull(game, "game is null");
                    Objects.requireNonNull(referendum, "referendum is null");
                    View diablerist = game.getView(referendum.mandatoryId(Attributes.TARGET_MINION));
                    resolveBloodHuntTargetBurn(game, referendum, diablerist);
                })
                .build();
    }

    /**
     * Resolves a passing Blood Hunt referendum against {@code target}, respecting
     * {@link Attributes#BLOOD_HUNT_TORPOR_INSTEAD_OF_BURN} and {@code Lay Low} ({@code 101075})
     * deferral before burning {@code target}.
     *
     * @param game       current game instance, must not be null
     * @param referendum passing Blood Hunt referendum, must not be null
     * @param target     target vampire view, must not be null
     */
    public static void resolveBloodHuntTargetBurn(Game game, ReferendumView referendum, View target) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(target, "target is null");
        if (!target.isInPlay()) {
            return;
        }
        PlayerView ctrl = game.view().player(target.controllerId());
        boolean deferForLayLow = hasSect(Sect.ANARCH).test(game, target)
                && target.optionalInteger(Attributes.BLOOD, 0) >= 1
                && !ctrl.isOusted()
                && ctrl.hand().stream().anyMatch(
                c -> c.hasCardId("101075"));
        boolean deferForAbsolution = game.view().players().stream()
                .filter(p -> !p.isOusted())
                .filter(p -> p.masterActions() > 0 || !p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false))
                .anyMatch(p -> p.hand().stream().anyMatch(
                        c -> c.hasCardId("100012")));
        boolean deferForRedline = game.view().players().stream()
                .filter(p -> !p.isOusted() && !p.id().equals(ctrl.id()))
                .filter(p -> p.masterActions() > 0 && !p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false))
                .anyMatch(p -> p.hand().stream().anyMatch(
                        c -> c.hasCardId("101580")));
        if (target.booleanValue(Attributes.BLOOD_HUNT_TORPOR_INSTEAD_OF_BURN, false).value()) {
            game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                    target.id(), Region.TORPOR,
                    net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        } else if (deferForLayLow || deferForAbsolution || deferForRedline) {
            if (deferForRedline) {
                game.view().set(Attributes.REDLINE_PENDING_VAMP, target.id());
            }
            referendum.set(Attributes.BLOOD_HUNT_BURN_PENDING, true);
        } else {
            target.burn(Region.ASH_HEAP);
        }
    }

    /**
     * Tests whether {@code cardView} represents a Discipline master card.
     *
     * @param cardView candidate card view, may be {@code null}
     * @return {@code true} if {@code cardView} is a Discipline master card
     */
    public static boolean isDisciplineCard(View cardView) {
        if (cardView == null || cardView.optionalBoolean(Attributes.SHOCK_TROOPS_VAMPIRE, false)) {
            return false;
        }
        return cardView.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.DISCIPLINE_CARD))
                        || (cardView.isInPlay() && Boolean.parseBoolean(c.get(Attributes.IN_PLAY_DISCIPLINE_CARD))))
                .orElse(false);
    }

    static void shuffleLibrary(PlayerView player) {
        Objects.requireNonNull(player, "player is null");
        List<CardView> remaining = new ArrayList<>(player.library());
        java.util.Collections.shuffle(remaining);
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
    }

    /**
     * Resolves an in-combat diablerie replacement effect (such as {@code Amaranth}),
     * canceling the victim's pending torpor transition, transferring its blood and
     * equipment to {@code diablerist}, burning {@code victim} to the Ash Heap, and
     * scheduling a Blood Hunt referendum on {@code diablerist} after combat ends.
     *
     * @param game       the current game instance, must not be {@code null}
     * @param combat     the active combat view, must not be {@code null}
     * @param diablerist the vampire committing diablerie, must not be {@code null}
     * @param victim     the opposing vampire going to torpor, must not be {@code null}
     */
    public static void performCombatDiablerie(Game game, CombatView combat, View diablerist, View victim) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(diablerist, "diablerist is null");
        Objects.requireNonNull(victim, "victim is null");
        if (!combat.isGoingToTorpor(victim.id())
                || hasHostageCounters(victim)
                || CardRequirements.isAlly().test(game, diablerist)
                || CardRequirements.isBloodCursed().test(game, diablerist)
                || net.vekn.vtes.effects.ActionModifier
                .actionDefinitionProhibitionReason(game, diablerist, StandardGameActions.DIABLERIE)
                .isPresent()) {
            return;
        }
        if (victim.interceptBurnReplacement(Region.ASH_HEAP)) {
            if (victim.optionalInteger(Attributes.BYZAR_BURN_COUNTERS, 0) >= 3) {
                combat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                        victim.id(), Region.REMOVED, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
            }
            return;
        }
        int victimCapacity = victim.integerValue(Attributes.CAPACITY, 0).value();
        int diableristCapacity = diablerist.integerValue(Attributes.CAPACITY, 0).value();
        if (victimCapacity > diableristCapacity
                && !combat.optionalBoolean(Attributes.DIABLERIE_DISCIPLINE_RESOLVED, false)) {
            PlayerView diableristCtrl = game.view().player(diablerist.controllerId());
            boolean hasDisciplineInLibrary = diableristCtrl != null
                    && diableristCtrl.library().stream().anyMatch(StandardGameActions::isDisciplineCard);
            if (hasDisciplineInLibrary) {
                UUID promptId = UUID.randomUUID();
                UUID ctrlId = diablerist.controllerId();
                Entity.Builder builder = Entity.builder()
                        .id(promptId)
                        .type(EntityType.GAME_ACTION)
                        .attribute(Attributes.OWNER, ctrlId)
                        .attribute(Attributes.CONTROLLER, ctrlId)
                        .attribute(Attributes.GAME_ACTION_ID, DIABLERIE_SEARCH_DISCIPLINE)
                        .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                        .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                        .attribute(Attributes.CURRENT_COMBAT, combat.id())
                        .attribute(Attributes.ACTING_MINION, diablerist.id())
                        .attribute(Attributes.TARGET_MINION, victim.id());
                game.view().optionalId(Attributes.GAME_ACTION)
                        .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));
                game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                        .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
                game.registerEntity(builder.build());
                game.view().set(Attributes.GAME_ACTION, promptId);
                GameActionView promptView = game.getView(promptId, GameActionView.class);
                promptView.initGameAction();
                game.view().recordActionLog(promptView);
                return;
            }
        }
        completeCombatDiablerie(game, combat, diablerist, victim);
    }

    /**
     * Completes combat diablerie after any older-vampire discipline search resolves.
     *
     * @param game       the current game instance, must not be {@code null}
     * @param combat     the active combat view, must not be {@code null}
     * @param diablerist the vampire committing diablerie, must not be {@code null}
     * @param victim     the opposing vampire being diablerized, must not be {@code null}
     */
    public static void completeCombatDiablerie(Game game, CombatView combat, View diablerist, View victim) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(diablerist, "diablerist is null");
        Objects.requireNonNull(victim, "victim is null");
        combat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                victim.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        executeDiablerieCore(game, combat.parentAction().orElse(null), combat, diablerist, victim, false);
        if (diablerist.isInPlay()) {
            combat.set(Attributes.AMARANTH_BLOOD_HUNT_DIABLERIST, diablerist.id());
            combat.set(Attributes.AMARANTH_BLOOD_HUNT_VICTIM, victim.id());
        }
    }

    static void completeDiablerie(Game game, ActionView action, View diablerist, View victim) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(diablerist, "diablerist is null");
        Objects.requireNonNull(victim, "victim is null");
        if (action.optionalBoolean(Attributes.DIABLERIE_CANCELED, false)) {
            return;
        }
        if (!victim.isInTorpor()
                || hasHostageCounters(victim)) {
            return;
        }
        executeDiablerieCore(game, action, null, diablerist, victim, true);
        if (action.optionalBoolean(Attributes.BURN_DIABLERIST_ON_SUCCESS, false)
                && diablerist.isInPlay()) {
            burnPermanentToAshHeap(game, diablerist);
            game.reconcile();
        }
    }

    private static void executeDiablerieCore(
            Game game,
            ActionView activeAction,
            CombatView activeCombat,
            View diablerist,
            View victim,
            boolean startBloodHuntNow) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(diablerist, "diablerist is null");
        Objects.requireNonNull(victim, "victim is null");
        if (activeAction == null && activeCombat == null) {
            throw new IllegalStateException("Diablerie must execute within an action or combat");
        }
        if (victim.interceptBurnReplacement(Region.ASH_HEAP)) {
            return;
        }
        int victimBlood = victim.optionalInteger(Attributes.BLOOD, 0);
        if (activeAction != null) {
            activeAction.set("diablerieVictimBlood", victimBlood);
        }
        if (activeCombat != null) {
            activeCombat.set("diablerieVictimBlood", victimBlood);
        }
        diablerist.set("lastDiablerieVictimBlood", victimBlood);
        if (victimBlood > 0) {
            if (activeAction != null) {
                for (ActionEffectView eff : activeAction.attachedEffects()) {
                    boolean distributes = eff.optionalCard()
                            .map(c -> Boolean.parseBoolean(c.get(Attributes.DISTRIBUTE_DIABLERIE_BLOOD)))
                            .orElse(false);
                    if (distributes) {
                        UUID beneficiaryPlayerId = eff.effectPlayerId().orElse(activeAction.actingPlayerId());
                        game.views()
                                .filter(v -> v.isInReadyRegion()
                                        && !v.isContested()
                                        && beneficiaryPlayerId.equals(v.optionalControllerId().orElse(null))
                                        && isVampire().test(game, v))
                                .forEach(v -> StandardGameActions.gainBloodCapped(v, victimBlood));
                    }
                }
            }
            diablerist.set(Attributes.BLOOD, diablerist.optionalInteger(Attributes.BLOOD, 0) + victimBlood);
            victim.set(Attributes.BLOOD, 0);
        }
        UUID diableristCtrlId = diablerist.controllerId();
        boolean diableristForbidsEquip = diablerist.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || diablerist.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                || diablerist.hasCardId("102326");
        for (View attached : List.copyOf(victim.attachedViews())) {
            boolean isEquipment = attached.optionalCard()
                    .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)) && !c.isLocation())
                    .orElse(false)
                    && !attached.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                    && !net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersStoT
                    .isDiablerieTransferForbidden(attached)
                    && !(diablerist.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                    && attached.optionalCard()
                    .map(StandardCardFollowUpActions::isRangedWeaponOtherThanIvoryBow)
                    .orElse(false));
            boolean transfersToSect = attached.optionalCard()
                    .map(c -> c.get(Attributes.TRANSFER_ON_DIABLERIE_SECT))
                    .filter(s -> !s.isBlank())
                    .map(Sect::valueOf)
                    .map(sect -> hasSect(sect).test(game, diablerist))
                    .orElse(false);
            if ((isEquipment && !diableristForbidsEquip) || transfersToSect) {
                victim.detachView(attached);
                attached.set(Attributes.CONTROLLER, diableristCtrlId);
                diablerist.attachView(attached);
                game.checkContest(attached);
                if (transfersToSect) {
                    game.checkTitleContest(diablerist);
                }
                attached.syncProvidedGameActions();
            }
        }
        GameView.recordRecentDiablerie(game, diablerist.id());
        diablerist.set(Attributes.DIABLERIE_GEHENNA_IMMUNE, true);
        net.vekn.vtes.cards.library.event.EventCardHelpers.releaseConditionalReplacementForAllPlayers(
                game, net.vekn.vtes.cards.library.event.EventCardHelpers.COND_DIABLERIE);
        CardRequirements.evaluatedClan(victim)
                .ifPresent(c -> GameView.recordRecentDiablerieClan(game, diablerist.id(), c.displayName()));
        UUID victimPrevCtrlId = victim.controllerId();
        int victimCapacity = victim.integerValue(Attributes.CAPACITY, 0).value();
        dispatchImmediateTriggers(
                game, TriggerContext.diablerieCompleted(diablerist.id(), victim.id(), victimCapacity));
        if (activeAction != null) {
            activeAction.set(Attributes.BURNED_MINION_ID, victim.id());
            activeAction.set(Attributes.BURNED_MINION_CONTROLLER, victimPrevCtrlId);
            activeAction.set(Attributes.BURNED_MINION_CAPACITY, victimCapacity);
            activeAction.set(Attributes.BURNED_MINION_IS_VAMPIRE, true);
            activeAction.set(Attributes.BURNED_BY_MINION, diablerist.id());
            activeAction.set(Attributes.DIABLERIZED_CAPACITY, victimCapacity);
        }
        if (activeCombat != null) {
            activeCombat.set(Attributes.BURNED_MINION_ID, victim.id());
            activeCombat.set(Attributes.BURNED_MINION_CONTROLLER, victimPrevCtrlId);
            activeCombat.set(Attributes.BURNED_MINION_CAPACITY, victimCapacity);
            activeCombat.set(Attributes.BURNED_MINION_IS_VAMPIRE, true);
            activeCombat.set(Attributes.BURNED_BY_MINION, diablerist.id());
            activeCombat.set(Attributes.DIABLERIZED_CAPACITY, victimCapacity);
        }
        victim.set("burningByDiablerie", true);
        try {
            victim.burn(Region.ASH_HEAP);
        } finally {
            victim.set("burningByDiablerie", (String) null);
        }
        String diableristName = diablerist.optionalCard().map(Card::name).orElse("Vampire");
        String victimName = victim.optionalCard().map(Card::name).orElse("Vampire");
        String bloodSuffix = victimBlood > 0 ? " (+" + victimBlood + " blood)" : "";
        game.view().appendCurrentActionLogDetail(diableristName + " diablerized " + victimName + bloodSuffix);
        diablerist.reconcile();
        game.view().player(diableristCtrlId).reconcile();
        if (activeAction != null) {
            activeAction.set("trophyDiablerieTriggered", true);
        }
        boolean bloodHuntSuppressed = activeAction != null
                && activeAction.optionalBoolean(Attributes.NO_BLOOD_HUNT, false);
        int diableristCap = diablerist.integerValue(Attributes.CAPACITY, 0).value();
        if (victimCapacity > 2 * diableristCap) {
            game.view().set(Attributes.SUBDUED_BY_BLOOD_PENDING, diablerist.id() + ":" + victim.id());
        } else {
            game.view().set(Attributes.SUBDUED_BY_BLOOD_PENDING, (String) null);
        }
        // [LSJ 20050222]: Open Red List Trophy search BEFORE Blood Hunt referendum so
        // Trophy: Diablerie can be retrieved to protect the diablerist from that Blood Hunt.
        boolean openedTrophyPrompt = openRedListTrophySearchIfApplicable(game, diablerist, victim);
        if (startBloodHuntNow && !bloodHuntSuppressed && diablerist.isInPlay()) {
            if (openedTrophyPrompt) {
                game.view().currentGameAction().ifPresent(ga -> ga.set("deferredBloodHuntVictimId", victim.id()));
            } else {
                startBloodHuntReferendum(game, diablerist, diableristCtrlId, victim);
            }
        }
    }

    private static void dispatchImmediateTriggers(Game game, TriggerContext context) {
        game.view().fireTriggersNow(context);
    }

    /**
     * Resolves a standard or card-provided diablerie action against a torpor vampire.
     *
     * @param game   the current game instance, must not be null
     * @param action the resolving diablerie action, must not be null
     */
    public static void resolveDiablerieAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = game.getView(action.actingMinionId());
        View target = game.getView(action.mandatoryId(Attributes.TARGET_MINION));
        if (!target.isInTorpor()) {
            return;
        }
        int victimCapacity = target.integerValue(Attributes.CAPACITY, 0).value();
        int actorCapacity = actor.integerValue(Attributes.CAPACITY, 0).value();
        if (victimCapacity > actorCapacity
                && !action.optionalBoolean(Attributes.DIABLERIE_DISCIPLINE_RESOLVED, false)) {
            PlayerView actingPlayer = game.view().player(action.actingPlayerId());
            boolean hasDisciplineInLibrary = actingPlayer.library().stream()
                    .anyMatch(StandardGameActions::isDisciplineCard);
            if (hasDisciplineInLibrary) {
                UUID promptId = UUID.randomUUID();
                UUID actingPlayerId = action.actingPlayerId();
                Entity.Builder builder = Entity.builder()
                        .id(promptId)
                        .type(EntityType.GAME_ACTION)
                        .attribute(Attributes.OWNER, actingPlayerId)
                        .attribute(Attributes.CONTROLLER, actingPlayerId)
                        .attribute(Attributes.GAME_ACTION_ID, DIABLERIE_SEARCH_DISCIPLINE)
                        .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                        .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                        .attribute(Attributes.ACTION, action.id())
                        .attribute(Attributes.ACTING_MINION, actor.id())
                        .attribute(Attributes.TARGET_MINION, target.id());
                game.view().optionalId(Attributes.GAME_ACTION)
                        .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));
                game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                        .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
                game.registerEntity(builder.build());
                game.view().set(Attributes.GAME_ACTION, promptId);
                GameActionView promptView = game.getView(promptId, GameActionView.class);
                promptView.initGameAction();
                game.view().recordActionLog(promptView);
                return;
            }
        }
        completeDiablerie(game, action, actor, target);
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard bleed action.
     *
     * @return the {@link ActionDefinition} for bleeding
     */
    public static ActionDefinition bleedActionDefinition() {
        return ActionDefinition.builder(BLEED)
                .bleed()
                .directed(true)
                .resolveAction(StandardGameActions::resolveBleedAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard hunt action (+1
     * stealth, undirected).
     *
     * @return the {@link ActionDefinition} for hunting
     */
    public static ActionDefinition huntActionDefinition() {
        return ActionDefinition.builder(HUNT)
                .hunt()
                .resolveAction((game, action) -> resolveHuntAction(game, action))
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard Go Anarch action
     * (+1 stealth, undirected, base cost 2 blood or 1 blood if the controller controls
     * a ready Anarch vampire; changes the acting vampire's sect to {@link Sect#ANARCH}).
     *
     * @return the {@link ActionDefinition} for Go Anarch
     */
    public static ActionDefinition goAnarchActionDefinition() {
        return ActionDefinition.builder(GO_ANARCH)
                .baseStealth(1)
                .directed(false)
                .variableBloodCost((game, action) -> StandardGameActions.goAnarchBaseBloodCost(game, action.actingMinion()))
                .resolveAction(StandardMinionLifecycleActions::resolveGoAnarchAction)
                .build();
    }

    private static void resolveGoAnarchAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = action.actingMinion();
        if (actor.isInPlay()) {
            actor.set(Attributes.SECT, Sect.ANARCH.name());
            String actorName = actor.optionalCard().map(Card::name).orElse("Vampire");
            game.view().appendCurrentActionLogDetail(actorName + " became an Anarch");
            game.reconcile();
        }
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard rescue action
     * from torpor.
     *
     * @return the {@link ActionDefinition} for rescuing a vampire from torpor
     */
    public static ActionDefinition rescueActionDefinition() {
        return ActionDefinition.builder(RESCUE)
                .rescue()
                .directed((game, action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                .baseStealth((game, action) ->
                        isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION) ? 0 : 1)
                .resolveAction(StandardMinionLifecycleActions::resolveRescueAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for rescuing oneself from
     * torpor.
     *
     * @return the {@link ActionDefinition} for self-rescue from torpor
     */
    public static ActionDefinition rescueSelfActionDefinition() {
        return ActionDefinition.builder(RESCUE_SELF)
                .rescue()
                .directed(false)
                .baseStealth(1)
                .requiredActorRegion(Region.TORPOR)
                .skipsCombatOnBlock(true)
                .resolveAction(StandardMinionLifecycleActions::resolveRescueSelfAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard diablerie
     * action in torpor.
     *
     * @return the {@link ActionDefinition} for committing diablerie
     */
    public static ActionDefinition diablerieActionDefinition() {
        return ActionDefinition.builder(DIABLERIE)
                .diablerie()
                .directed((game, action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                .baseStealth((game,
                              action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION) ? 0 : 1)
                .resolveAction(StandardMinionLifecycleActions::resolveDiablerieAction)
                .build();
    }

    /**
     * Resolves a bleed action against the target Methuselah, deducting
     * {@link ActionView#bleedAmount()}
     * pool (floored at {@code 0} bleed); any resulting oust is processed
     * asynchronously by
     * {@link net.vekn.vtes.events.CheckGameStateEvent}.
     *
     * @param game   the game instance, must not be {@code null}
     * @param action the ongoing bleed action view, must not be {@code null}
     * @return the positive bleed amount resolved against the target, or {@code 0}
     * if none
     */
    public static int resolveBleedAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)) {
            return 0;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer();
        if (targetOpt.isEmpty() || targetOpt.get().isOusted()) {
            return 0;
        }
        PlayerView target = targetOpt.get();
        if (action.optionalBoolean(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false)) {
            action.set(Attributes.RESOLVED_BLEED_AMOUNT, 0);
            action.actingMinion().set(Attributes.SUCCESSFULLY_BLED_THIS_TURN, true);
            PlayerView actor = action.actingPlayer();
            if (!actor.isOusted()) {
                awardEdgeAfterSuccessfulBleed(game, action, actor, target);
            }
            return 0;
        }
        int amount = action.bleedAmount();
        if (amount <= 0) {
            return 0;
        }
        List<View> targetBleedBonusCards = action.actingMinion().attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isContested()
                        && att.optionalCard()
                        .map(c -> c.get(Attributes.BURN_ATTACHED_FOR_TARGET_BLEED_BONUS))
                        .filter(s -> !s.isBlank())
                        .map(Integer::parseInt)
                        .orElse(0) > 0
                        && target.id().equals(att.optionalId(Attributes.TARGET_PLAYER).orElse(null)))
                .toList();
        for (View targetBleedBonusCard : targetBleedBonusCards) {
            int bonus = targetBleedBonusCard.optionalCard()
                    .map(c -> c.get(Attributes.BURN_ATTACHED_FOR_TARGET_BLEED_BONUS))
                    .filter(s -> !s.isBlank())
                    .map(Integer::parseInt)
                    .orElse(0);
            burnPermanentToAshHeap(game, targetBleedBonusCard);
            amount += bonus;
        }
        // Protected Resources (101500) [LSJ 20030211] [TOM 19960413]: passively caps maximum pool
        // burned from the bleed target to 2 without mutating action.bleedAmount().
        boolean hasProtectedResources = game.views().anyMatch(v -> v.isActiveInPlay()
                && target.id().equals(v.optionalControllerId().orElse(null))
                && v.hasCardId("101500"));
        int poolToBurn = hasProtectedResources ? Math.min(2, amount) : amount;
        // Night Moves (101283): cap maximum pool burned by this bleed after all bleed bonuses
        // (including Spying Mission [OBF]) without mutating action.bleedAmount().
        int maxBleedPool = action.optionalInteger(Attributes.MAX_BLEED_POOL_BURN, 0);
        if (maxBleedPool > 0) {
            poolToBurn = Math.min(poolToBurn, maxBleedPool);
        }
        int targetPoolBefore = target.pool();
        payPool(game, target, poolToBurn);
        int poolLost = Math.min(targetPoolBefore, poolToBurn);
        if (poolLost > 0) {
            action.actingMinion().set(Attributes.SUCCESSFULLY_BLED_THIS_TURN, true);
            GameView.recordRecentBleeder(target, action.actingMinionId());
            game.view().fireTriggersNow(TriggerContext.bleedResolved(action.id(), action.actingMinionId(), poolLost));
        }
        if (poolLost > 1) {
            GameView.recordRecentBleedGt1(target, action.actingMinionId());
        }
        // Public Enemy (101512) [LSJ 20020429]: record minions who bled for >= 3 pool for every
        // non-ousted player (cleared at the end of each player's own turn).
        if (poolLost >= 3 && action.actingMinionId() != null) {
            String bleederId = action.actingMinionId().toString();
            for (PlayerView pv : game.view().players()) {
                if (pv.isOusted()) {
                    continue;
                }
                String existing = pv.optionalString(Attributes.BLED_FOR_3_SINCE_LAST_TURN).orElse("");
                java.util.Set<String> ids = new java.util.LinkedHashSet<>();
                if (!existing.isBlank()) {
                    for (String tok : existing.split(",")) {
                        if (!tok.isBlank()) {
                            ids.add(tok.trim());
                        }
                    }
                }
                if (ids.add(bleederId)) {
                    pv.set(Attributes.BLED_FOR_3_SINCE_LAST_TURN, String.join(",", ids));
                }
            }
        }
        action.set(Attributes.RESOLVED_BLEED_AMOUNT, poolToBurn);
        game.view().appendCurrentActionLogDetail(
                target.optionalString(Attributes.PLAYER_NAME).orElse("Target")
                        + " lost " + poolToBurn + " pool (bleed)");
        PlayerView actor = action.actingPlayer();
        if (!actor.isOusted()) {
            awardEdgeAfterSuccessfulBleed(game, action, actor, target);
        }
        return poolToBurn;
    }

    private static void awardEdgeAfterSuccessfulBleed(
            Game game, ActionView action, PlayerView actor, PlayerView target) {
        if (action.optionalBoolean(Attributes.BURN_EDGE_ON_GAIN_THIS_ACTION, false)) {
            game.view().clearEdge();
            return;
        }
        // Edge Vitiation [SER] (100614): "If your predator would get the Edge for successfully
        // bleeding you, instead you get the Edge."
        boolean targetPredatorIsActor = target != null
                && !target.isOusted()
                && target.predator() != null
                && actor.id().equals(target.predator().id());
        if (targetPredatorIsActor
                && game.views().anyMatch(v -> v.isActiveInPlay()
                && target.id().equals(v.optionalControllerId().orElse(null))
                && v.hasCardId("100614"))) {
            game.view().setEdgeHolder(target.id());
            return;
        }
        game.view().setEdgeHolder(actor.id());
    }

    /**
     * Burns {@code amount} pool from {@code player}, recording prey pool burn during
     * active actions and gross referendum pool loss during {@code resolvePassed}
     * (used by {@code Poison Pill} {@code 101406} per {@code [ANK 20180813]}).
     *
     * @param game   current game instance, may be {@code null}
     * @param player affected Methuselah, ignored if {@code null} or ousted
     * @param amount positive pool to burn
     */
    public static void payPool(Game game, PlayerView player, int amount) {
        if (player == null || player.isOusted() || amount <= 0) {
            return;
        }
        int before = player.pool();
        player.set(Attributes.POOL, before - amount);
        if (game != null) {
            game.view().currentAction().ifPresent(action -> {
                UUID preyId = game.view().player(action.actingPlayerId())
                        .optionalId(Attributes.PREY)
                        .orElse(null);
                if (player.id().equals(preyId)) {
                    action.set(Attributes.PREY_POOL_BURNED_IN_ACTION, true);
                }
            });
            game.view().currentReferendum().ifPresent(ref -> {
                if (ref.optionalBoolean("resolvingPassed", false)) {
                    int actualBurned = Math.min(Math.max(0, before), amount);
                    if (actualBurned > 0) {
                        ref.recordReferendumGrossPoolLoss(player.id(), actualBurned);
                    }
                }
            });
        }
    }

}
