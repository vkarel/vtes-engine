package net.vekn.vtes.events;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionResolutionEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.ReferendumEffectConsumer;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;

/**
 * Event handler responsible for dispatching and executing logic associated with
 * internal game events.
 */
public class GameEventHandler {
    private final Game game;

    /**
     * Constructs a new game event handler for the given game.
     *
     * @param game the game instance
     */
    public GameEventHandler(Game game) {
        this.game = game;
    }

    /**
     * Returns the game instance associated with this handler.
     *
     * @return the game
     */
    public Game game() {
        return game;
    }

    /**
     * Prepends a {@link DrawToHandSizeEvent} for {@code playerId} to the front of
     * the
     * game event queue if an identical event is not already queued.
     *
     * @param game     the game instance, must not be null
     * @param playerId the target player UUID, must not be null
     * @throws NullPointerException if {@code game} or {@code playerId} is null
     */
    public static void enqueueDrawToHandSize(Game game, UUID playerId) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(playerId, "PlayerId is null");
        DrawToHandSizeEvent drawEvent = Events.drawToHandsize(playerId);
        boolean alreadyQueued = game.queue().stream().anyMatch(drawEvent::equals);
        if (!alreadyQueued) {
            game.queue().pushFirst(drawEvent);
        }
    }

    /**
     * Queues {@code count} explicit library draws for {@code playerId} through the unified
     * card draw replacement pipeline (allowing "if you would draw a card from your library"
     * replacement effects and library-draw triggers to intercept each draw, even when already
     * at or above hand size).
     *
     * @param game     the game instance, must not be null
     * @param playerId the drawing player UUID, must not be null
     * @param count    number of cards to draw (ignored if {@code <= 0})
     * @throws NullPointerException if {@code game} or {@code playerId} is null
     */
    public static void enqueueLibraryDraw(Game game, UUID playerId, int count) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(playerId, "PlayerId is null");
        if (count <= 0) {
            return;
        }
        PlayerView player = game.view().player(playerId);
        if (player.isOusted()) {
            return;
        }
        player.addPendingDirectDraws(count);
        enqueueDrawToHandSize(game, playerId);
    }

    /**
     * Convenience overload queuing a single explicit library draw for {@code playerId}
     * through the unified card draw replacement pipeline.
     *
     * @param game     the game instance, must not be null
     * @param playerId the drawing player UUID, must not be null
     */
    public static void enqueueLibraryDraw(Game game, UUID playerId) {
        enqueueLibraryDraw(game, playerId, 1);
    }

    /**
     * Prepends a {@link CheckGameStateEvent} to the front of the game event queue
     * if one is not
     * already queued.
     *
     * @param game the game instance, must not be null
     * @throws NullPointerException if {@code game} is null
     */
    public static void enqueueCheckGameState(Game game) {
        Objects.requireNonNull(game, "Game is null");
        if (game.queue().stream().noneMatch(CheckGameStateEvent.class::isInstance)) {
            game.queue().pushFirst(Events.checkGameState());
        }
    }

    /**
     * Handles asynchronous state-based checks: scans non-ousted players in
     * clockwise turn order
     * starting from the active player to oust any player whose
     * {@link Attributes#POOL} is
     * explicitly initialized to {@code 0} or less while at least two active players
     * remain in
     * the circle, then validates active participants of any ongoing minion action.
     *
     * @param game  the game instance, must not be null
     * @param event the check game state event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleCheckGameState(Game game, CheckGameStateEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleCheckGameState")
                .argument("event", event)
                .enter();

        List<PlayerView> orderedPlayers = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        UUID cursorId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        while (cursorId != null && seen.add(cursorId)) {
            PlayerView player = game.view().player(cursorId);
            if (!player.isOusted()) {
                orderedPlayers.add(player);
            }
            cursorId = player.optionalId(Attributes.PREY).orElse(null);
        }
        List<PlayerView> gamePlayers = game.view().players();
        List<PlayerView> fallbackPlayers = gamePlayers != null
                ? gamePlayers
                : game.views()
                .filter(v -> v.type() == EntityType.PLAYER)
                .map(v -> v.as(PlayerView.class))
                .toList();
        for (PlayerView player : fallbackPlayers) {
            if (seen.add(player.id()) && !player.isOusted()) {
                orderedPlayers.add(player);
            }
        }
        for (PlayerView player : orderedPlayers) {
            boolean hasZeroOrNegativePool = player.optionalInteger(Attributes.POOL)
                    .filter(pool -> pool <= 0)
                    .isPresent();
            boolean hasDistinctCircleLinks = player.optionalId(Attributes.PREDATOR)
                    .filter(id -> !id.equals(player.id()))
                    .isPresent()
                    && player.optionalId(Attributes.PREY)
                    .filter(id -> !id.equals(player.id()))
                    .isPresent();
            boolean pendingExtremisBoon = player.id().equals(
                    game.view().optionalId(Attributes.EXTREMIS_BOON_TARGET).orElse(null))
                    || player.id().equals(
                    game.view().optionalId(Attributes.LIFE_BOON_PENDING_OUST).orElse(null));
            if (!player.isOusted() && !pendingExtremisBoon && hasZeroOrNegativePool && hasDistinctCircleLinks) {
                handlePlayerOusted(game, Events.playerOusted(player.id()));
            }
        }
        enforceSectTitleConsistency(game);
        dispatchTriggersNow(game, TriggerContext.of(TriggerType.STATE_CHECK, null));
        game.view().currentAction().ifPresent(ActionView::validateActiveParticipants);
        List<View> zeroCounterCards = game.views()
                .filter(v -> v.type() == EntityType.CARD)
                .filter(View::isInPlay)
                .filter(v -> {
                    boolean zeroCounters = v.optionalInteger(Attributes.COUNTERS).filter(c -> c <= 0).isPresent()
                            && v.optionalInteger(Attributes.LEADERSHIP_VACUUM_FIXED_X).isEmpty()
                            && !v.optionalCard()
                            .map(c -> Boolean.parseBoolean(c.get(Attributes.SURVIVES_ZERO_COUNTERS)))
                            .orElse(false);
                    boolean zeroBlood = v.optionalCard()
                            .map(c -> Boolean.parseBoolean(c.get(Attributes.BURNS_AT_ZERO_BLOOD)))
                            .orElse(false)
                            && v.optionalInteger(Attributes.BLOOD).filter(b -> b <= 0).isPresent();
                    return zeroCounters || zeroBlood;
                })
                .toList();
        for (View card : zeroCounterCards) {
            burnInPlayCard(game, card);
        }
        StandardGameActions.checkAuguryOfDoom(game);
        context.leave();
    }

    /**
     * Handles a {@link PlayerOustedEvent}: ousts the target Methuselah (removing
     * controlled cards,
     * awarding predator +6 pool and +1 VP, and resolving the game if only one
     * player remains) and
     * emits {@link TriggerType#PLAYER_OUSTED}.
     *
     * @param game  the game instance, must not be null
     * @param event the player ousted event, must not be null
     */
    public void handlePlayerOusted(Game game, PlayerOustedEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handlePlayerOusted")
                .argument("event", event)
                .enter();
        PlayerView player = game.view().player(event.playerId());
        if (!player.isOusted()) {
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .toList()
                    .forEach(readyMinion -> dispatchTriggersNow(game,
                            TriggerContext.minionLeaveReady(readyMinion.id(), Region.REMOVED, player.id())));
            game.view().oustPlayer(player);
            // The Return to Innocence (101620): burn if your prey is ousted.
            game.views()
                    .filter(v -> v.isInPlay()
                            && "101620".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && player.id().equals(v.optionalId(Attributes.RETURN_TO_INNOCENCE_PREY_ID).orElse(null)))
                    .toList()
                    .forEach(rti -> StandardGameActions.burnPermanentToAshHeap(game, rti));
            game.queue().push(new TriggerEvent(TriggerContext.of(TriggerType.PLAYER_OUSTED, player.id())));
        }
        context.leave();
    }

    private static void enforceSectTitleConsistency(Game game) {
        for (View view : game.views().toList()) {
            if (view.type() != EntityType.MINION && view.type() != EntityType.CARD) {
                continue;
            }
            Region region = view.optionalEnum(Attributes.REGION, Region.class, null);
            if (region != Region.READY && region != Region.TORPOR) {
                continue;
            }
            if (!net.vekn.vtes.cards.CardRequirements.isVampire().test(game, view)) {
                continue;
            }
            // Galaric's Legacy (100798), Go Anarch (100840), Field Training (100725) [LSJ 20100811]:
            // "If this vampire changes sects, burn this card."
            List<View> anarchSectCards = view.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                            && ("100798".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                            || "100840".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                            || "100725".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                    .toList();
            if (!anarchSectCards.isEmpty()) {
                String baseSectRaw = view.optionalString(Attributes.SECT).orElse(null);
                net.vekn.vtes.enums.Sect evalSect = view.enumValue(Attributes.SECT, net.vekn.vtes.enums.Sect.class).value();
                boolean evaluatedNonAnarch = evalSect != null && evalSect != net.vekn.vtes.enums.Sect.ANARCH;
                for (View sectCard : anarchSectCards) {
                    boolean trackedBase = sectCard.optionalString(Attributes.OPTION).isPresent();
                    boolean baseChangedNonAnarch = trackedBase
                            && baseSectRaw != null
                            && !baseSectRaw.isBlank()
                            && !net.vekn.vtes.enums.Sect.ANARCH.name().equalsIgnoreCase(baseSectRaw.trim());
                    if (baseChangedNonAnarch || evaluatedNonAnarch) {
                        StandardGameActions.burnPermanentToAshHeap(game, sectCard);
                    }
                }
            }
            // [LSJ 20060904]: Sect-inappropriate titles retain their TITLE/CITY attributes while
            // View.enumValue() dynamically suppresses their benefits until the sect is appropriate again;
            // they are yielded immediately only if contested.
            if (view.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                net.vekn.vtes.enums.Title rawTitle = view.optionalEnum(Attributes.TITLE,
                        net.vekn.vtes.enums.Title.class, null);
                net.vekn.vtes.enums.Sect sect = view.enumValue(Attributes.SECT,
                        net.vekn.vtes.enums.Sect.class).value();
                if (rawTitle != null && rawTitle.sect() != net.vekn.vtes.enums.Sect.INDEPENDENT
                        && sect != null && rawTitle.sect() != sect) {
                    String oldCity = view.optionalString(Attributes.CITY).orElse(null);
                    String oldClan = view.value(Attributes.CLAN).value();
                    view.set(Attributes.TITLE, (String) null);
                    view.set(Attributes.CITY, (String) null);
                    view.set(Attributes.CONTESTED_TITLE, false);
                    game.checkTitleContest(rawTitle, oldCity, oldClan);
                }
            }
        }
        // Praetorian Backer (101446): burn if controller does not control a ready Seraph, or if
        // the attached vampire is no longer a Sabbat Cardinal (lost the Cardinal title).
        List<View> praetorianBackers = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && "101446".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View pb : praetorianBackers) {
            UUID pbCtrlId = pb.controllerId();
            boolean controlsReadySeraph = pbCtrlId != null && game.views().anyMatch(v -> v.isInPlay()
                    && !v.isAnyContested()
                    && pbCtrlId.equals(v.controllerId())
                    && net.vekn.vtes.cards.CardRequirements.isReady().test(game, v)
                    && net.vekn.vtes.cards.CardRequirements.isVampire().test(game, v)
                    && net.vekn.vtes.cards.CardRequirements.isSeraph().test(game, v));
            View host = pb.attachedTo().orElse(null);
            boolean hostValidCardinal = host != null
                    && host.isInPlay()
                    && net.vekn.vtes.cards.CardRequirements.hasSect(net.vekn.vtes.enums.Sect.SABBAT).test(game, host)
                    && host.enumValue(Attributes.TITLE, net.vekn.vtes.enums.Title.class, null).value()
                            == net.vekn.vtes.enums.Title.CARDINAL;
            if (!controlsReadySeraph || !hostValidCardinal) {
                StandardGameActions.burnPermanentToAshHeap(game, pb);
            }
        }
        // Emergency Powers (100635): "If there are no Gehenna cards in play, burn this card."
        List<View> emergencyPowers = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && "100635".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        if (!emergencyPowers.isEmpty()) {
            boolean anyGehenna = game.views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                            && v.optionalCard()
                            .map(c -> Boolean.parseBoolean(c.get(Card.GEHENNA)))
                            .orElse(false));
            if (!anyGehenna) {
                for (View ep : emergencyPowers) {
                    StandardGameActions.burnPermanentToAshHeap(game, ep);
                }
            }
        }
    }

    private static boolean isMeddlingOfSemsithTarget(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return false;
        }
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                && "101192".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                && Optional.of(playerId).equals(v.optionalId(Attributes.TARGET_PLAYER)));
    }

    /**
     * Handles a request for a player to draw cards up to their effective hand size
     * by selecting and directly initiating a usable draw
     * {@link GameActionDefinition}
     * assigned to that player ({@link DrawActionRole#REPLACEMENT} ahead of
     * {@link DrawActionRole#STANDARD}). No cards are drawn or replaced while
     * {@link GameWindow#CANCEL_WINDOW} is open, and execution stops cleanly when
     * hand size is met or no draw actions are usable.
     *
     * @param game  the game instance, must not be null
     * @param event the draw to hand size event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDrawToHandSize(Game game, DrawToHandSizeEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDrawToHandSize")
                .argument("event", event)
                .enter();
        if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                || game.view().currentGameAction().isPresent()) {
            context.leave();
            return;
        }
        PlayerView player = game.view().player(event.playerId());
        if (player.isOusted()) {
            player.consumeActiveDrawContext();
            player.clearDeclinedDrawReplacements();
            player.clearPendingDirectDraws();
            context.leave();
            return;
        }

        // Resolve or establish the DrawContext for this single draw step.
        // When Infernal Pursuit [CEL] is active for this player in combat and hand is still below
        // effective hand size, finish replacement draws before direct extra draws ([ANK 20180925-1]).
        DrawContext activeCtx = player.activeDrawContext().orElse(null);
        if (activeCtx == null) {
            boolean infernalPursuitActive = game.view().currentCombat()
                    .map(c -> c.optionalString(Attributes.INFERNAL_PURSUIT_PLAYERS).orElse(""))
                    .map(raw -> !raw.isBlank() && java.util.Arrays.stream(raw.split(","))
                            .map(String::trim)
                            .anyMatch(player.id().toString()::equals))
                    .orElse(false);
            if (infernalPursuitActive && player.hand().size() < player.effectiveHandSize()) {
                activeCtx = player.pollPendingDrawContext().orElseGet(DrawContext::handSizeRefill);
                player.setActiveDrawContext(activeCtx);
            } else if (player.pendingDirectDraws() > 0) {
                activeCtx = DrawContext.directLibraryDraw();
                player.setActiveDrawContext(activeCtx);
            } else {
                // The Meddling of Semsith (101192): the chosen Methuselah does not replace cards
                // during any Methuselah's minion phase (direct library draws still occur).
                if (game.view().phase() == Phase.MINION && isMeddlingOfSemsithTarget(game, player.id())) {
                    player.clearNonDirectDrawContexts();
                    player.clearDeclinedDrawReplacements();
                    context.leave();
                    return;
                }
                if (player.hand().size() >= player.effectiveHandSize()) {
                    player.clearNonDirectDrawContexts();
                    player.clearDeclinedDrawReplacements();
                    maybeOpenPendingDiscardDown(game);
                    context.leave();
                    return;
                }
                activeCtx = player.pollPendingDrawContext().orElseGet(DrawContext::handSizeRefill);
                player.setActiveDrawContext(activeCtx);
            }
        }

        // Handle an explicit selection previously returned by CHOOSE_DRAW_REPLACEMENT.
        Optional<String> chosenReplacement = player.optionalString(Attributes.CHOSEN_DRAW_REPLACEMENT);
        if (chosenReplacement.isPresent()) {
            String choice = chosenReplacement.get();
            player.set(Attributes.CHOSEN_DRAW_REPLACEMENT, (String) null);
            if (StandardGameActions.STANDARD_DRAW_OPTION.equals(choice)) {
                dispatchStandardDrawOrAbort(game, player, activeCtx);
                context.leave();
                return;
            }
            if (dispatchChosenReplacement(game, player, choice)) {
                context.leave();
                return;
            }
        }

        final DrawContext ctx = activeCtx;
        var usableOverrides = collectUsableDrawOverrides(game, player, ctx);

        var mandatoryLayer1 = usableOverrides.stream()
                .filter(entry -> entry.definition().drawRole() == DrawActionRole.REPLACEMENT
                        && entry.definition().drawReplacementMandatory())
                .toList();
        var mandatoryLayer2a = usableOverrides.stream()
                .filter(entry -> entry.definition().drawRole() == DrawActionRole.DRAW_SOURCE
                        && entry.definition().drawReplacementMandatory())
                .toList();
        var optional = usableOverrides.stream()
                .filter(entry -> !entry.definition().drawReplacementMandatory())
                .toList();

        boolean hasChoiceAction = game.gameActionDefinitions() != null
                && game.gameActionDefinitions().findById(StandardGameActions.CHOOSE_DRAW_REPLACEMENT).isPresent();

        var optionalReplacements = optional.stream()
                .filter(entry -> entry.definition().drawRole() == DrawActionRole.REPLACEMENT)
                .toList();

        if (!mandatoryLayer1.isEmpty() && !optionalReplacements.isEmpty()) {
            // [ANK 20200905]: When both a mandatory replacement (e.g., Visit from the Capuchin)
            // and an optional card-replacement effect (e.g., Steely Tenacity) are usable, the
            // player chooses which replacement to apply (cannot choose standard draw).
            List<DrawCandidate> combined = new ArrayList<>(mandatoryLayer1);
            combined.addAll(optionalReplacements);
            if (hasChoiceAction) {
                openDrawReplacementChoice(game, player, combined, false);
            } else {
                startDrawCandidate(game, player, combined.getFirst());
            }
            context.leave();
            return;
        }
        if (mandatoryLayer1.size() == 1) {
            startDrawCandidate(game, player, mandatoryLayer1.getFirst());
            context.leave();
            return;
        }
        if (mandatoryLayer1.size() > 1) {
            if (hasChoiceAction) {
                openDrawReplacementChoice(game, player, mandatoryLayer1, false);
            } else {
                startDrawCandidate(game, player, mandatoryLayer1.getFirst());
            }
            context.leave();
            return;
        }
        if (mandatoryLayer2a.size() == 1) {
            startDrawCandidate(game, player, mandatoryLayer2a.getFirst());
            context.leave();
            return;
        }
        if (mandatoryLayer2a.size() > 1) {
            if (hasChoiceAction) {
                openDrawReplacementChoice(game, player, mandatoryLayer2a, false);
            } else {
                startDrawCandidate(game, player, mandatoryLayer2a.getFirst());
            }
            context.leave();
            return;
        }
        if (optional.size() == 1 && optional.getFirst().definition().drawReplacementSelfDeclinable()) {
            startDrawCandidate(game, player, optional.getFirst());
            context.leave();
            return;
        }
        if (!optional.isEmpty()) {
            if (hasChoiceAction) {
                boolean canStandardDraw = findUsableStandardDraw(game, player).isPresent();
                openDrawReplacementChoice(game, player, optional, canStandardDraw);
            } else {
                startDrawCandidate(game, player, optional.getFirst());
            }
            context.leave();
            return;
        }

        dispatchStandardDrawOrAbort(game, player, activeCtx);
        context.leave();
    }

    private record DrawCandidate(GameActionDefinition definition, UUID providerId) {
    }

    private static boolean isDrawOverrideRole(DrawActionRole role) {
        return role == DrawActionRole.REPLACEMENT || role == DrawActionRole.DRAW_SOURCE;
    }

    private static List<DrawCandidate> collectUsableDrawOverrides(Game game, PlayerView player, DrawContext ctx) {
        List<DrawCandidate> result = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();
        for (var entry : player.gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (!isDrawOverrideRole(def.drawRole()) || !def.drawCauses().contains(ctx.cause())) {
                continue;
            }
            String key = StandardMinionLifecycleActions.formatDrawReplacementKey(def.id(), entry.providerId());
            if (!seenKeys.add(key) || player.isDrawReplacementDeclined(key)) {
                continue;
            }
            View provider = entry.providerId() != null ? game.getView(entry.providerId()) : null;
            if (def.isUsable(game, provider, player)) {
                result.add(new DrawCandidate(def, entry.providerId()));
            }
        }
        if (ctx.sourceCardId() != null && game.hasView(ctx.sourceCardId())) {
            View sourceCard = game.getView(ctx.sourceCardId());
            sourceCard.optionalCard().ifPresent(card -> card.providedGameActions(game)
                    .filter(def -> isDrawOverrideRole(def.drawRole())
                            && def.drawCauses().contains(ctx.cause()))
                    .forEach(def -> {
                        String key = StandardMinionLifecycleActions.formatDrawReplacementKey(def.id(), sourceCard.id());
                        if (seenKeys.add(key)
                                && !player.isDrawReplacementDeclined(key)
                                && def.isUsable(game, sourceCard, player)) {
                            result.add(new DrawCandidate(def, sourceCard.id()));
                        }
                    }));
        }
        return result;
    }

    private static void startDrawCandidate(Game game, PlayerView player, DrawCandidate candidate) {
        game.view().newGameAction(ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(candidate.definition().id())
                .providerId(candidate.providerId())
                .build());
    }

    private static Optional<DrawCandidate> findUsableStandardDraw(Game game, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(entry -> entry.definition().drawRole() == DrawActionRole.STANDARD)
                .filter(entry -> {
                    View provider = entry.providerId() != null ? game.getView(entry.providerId()) : null;
                    return entry.definition().isUsable(game, provider, player);
                })
                .findFirst()
                .map(entry -> new DrawCandidate(entry.definition(), entry.providerId()));
    }

    private static void dispatchStandardDrawOrAbort(Game game, PlayerView player, DrawContext activeCtx) {
        Optional<DrawCandidate> standard = findUsableStandardDraw(game, player);
        if (standard.isPresent()) {
            startDrawCandidate(game, player, standard.get());
            return;
        }
        player.consumeActiveDrawContext();
        player.clearDeclinedDrawReplacements();
        if (activeCtx.cause() == DrawCause.DIRECT_LIBRARY_DRAW) {
            player.clearPendingDirectDraws();
        }
        maybeOpenPendingDiscardDown(game);
    }

    private static boolean dispatchChosenReplacement(Game game, PlayerView player, String choiceKey) {
        DrawContext ctx = player.activeDrawContext().orElseGet(DrawContext::handSizeRefill);
        for (DrawCandidate candidate : collectUsableDrawOverrides(game, player, ctx)) {
            String key = StandardMinionLifecycleActions.formatDrawReplacementKey(
                    candidate.definition().id(), candidate.providerId());
            if (choiceKey.equals(key)) {
                startDrawCandidate(game, player, candidate);
                return true;
            }
        }
        return false;
    }

    private static void openDrawReplacementChoice(Game game, PlayerView player,
                                                  List<DrawCandidate> entries, boolean includeStandardDraw) {
        List<String> encoded = new ArrayList<>();
        for (DrawCandidate entry : entries) {
            String key = StandardMinionLifecycleActions.formatDrawReplacementKey(
                    entry.definition().id(), entry.providerId());
            String label = entry.definition().name()
                    .replace(";;", " ")
                    .replace("=", ":");
            encoded.add(key + "=" + label);
        }
        if (includeStandardDraw) {
            encoded.add(StandardGameActions.STANDARD_DRAW_OPTION + "=Draw from library");
        }
        player.set(Attributes.PENDING_DRAW_REPLACEMENT_OPTIONS, String.join(";;", encoded));
        game.view().newGameAction(ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(StandardGameActions.CHOOSE_DRAW_REPLACEMENT)
                .subjectId(player.id())
                .build());
    }

    /**
     * Handles burning a permanent asynchronously. Detaches stale attachments and
     * any host view, revokes
     * provided game actions, resets transient in-play attributes
     * ({@link Attributes#LOCKED},
     * {@link Attributes#BLOOD}, {@link Attributes#CONTROLLER} -&gt;
     * {@link Attributes#OWNER},
     * {@link Attributes#CONTESTED}), moves the permanent to
     * {@link BurnPermanentEvent#targetRegion()}, and
     * reconciles affected players. Attached views are queued ahead of their host by
     * {@link View#burn(Region)}.
     *
     * @param game  the game instance, must not be null
     * @param event the burn permanent event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleBurnPermanent(Game game, BurnPermanentEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleBurnPermanent")
                .argument("event", event)
                .enter();

        View permanent = game.views()
                .filter(v -> event.permanentId().equals(v.id()))
                .findFirst()
                .orElse(null);
        if (permanent == null) {
            context.leave();
            return;
        }
        Region currentRegion = permanent.optionalEnum(Attributes.REGION, Region.class, null);
        if (currentRegion == Region.ASH_HEAP || currentRegion == Region.REMOVED
                || currentRegion == event.targetRegion()) {
            context.leave();
            return;
        }
        if (event.targetRegion() == Region.ASH_HEAP
                && net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .tryStealBurnedOpposingAllyInCombat(game, permanent)) {
            context.leave();
            return;
        }

        UUID previousControllerId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID ownerId = permanent.optionalId(Attributes.OWNER).orElse(null);
        boolean wasMinion = CardRequirements.isMinion().test(game, permanent);
        boolean wasVampire = CardRequirements.isVampire().test(game, permanent);
        int minionCapacity = permanent.integerValue(Attributes.CAPACITY, 0).value();
        Region effectiveTargetRegion = event.targetRegion();
        // Host-absorbs-burn retainers (e.g. Ilomba): if burned while host is ready & uncontested
        // (and host is not burning), host burns 1 blood/life instead (or burns/incapacitates if it cannot).
        boolean hostTakesLoss = !permanent.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, permanent)
                && permanent.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.HOST_TAKES_RETAINER_LOSS)))
                .orElse(false);
        if (hostTakesLoss
                && effectiveTargetRegion == Region.ASH_HEAP
                && permanent.attachedTo().isPresent()) {
            View host = permanent.attachedTo().get();
            boolean hostAlsoBurning = game.queue().stream()
                    .filter(BurnPermanentEvent.class::isInstance)
                    .map(BurnPermanentEvent.class::cast)
                    .anyMatch(b -> host.id().equals(b.permanentId()));
            if (host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !host.isAnyContested()
                    && !hostAlsoBurning) {
                boolean hostIsVamp = CardRequirements.isVampire().test(game, host);
                if (hostIsVamp) {
                    int cur = host.optionalInteger(Attributes.BLOOD, 0);
                    if (cur >= 1) {
                        host.set(Attributes.BLOOD, cur - 1);
                    } else {
                        StandardGameActions.burnPermanentToAshHeap(game, host);
                    }
                } else {
                    int cur = host.optionalInteger(Attributes.LIFE, 0);
                    int next = Math.max(0, cur - 1);
                    host.set(Attributes.LIFE, next);
                    if (next <= 0) {
                        boolean isImbued = host.optionalCard().map(Card::isImbued).orElse(false);
                        if (isImbued) {
                            game.queue().push(Events.changeMinionRegion(
                                    host.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
                        } else {
                            StandardGameActions.burnPermanentToAshHeap(game, host);
                        }
                    }
                }
                context.leave();
                return;
            }
        }
        // Prey-minion exile retainers (e.g. Charigger, The Axe): if a minion controlled by controller's prey
        // would be burned, instead remove it from the game and put 1 counter on the retainer.
        effectiveTargetRegion = maybeExilePreyBurnedMinionForCharigger(
                game, previousControllerId, wasMinion, effectiveTargetRegion);
        if (effectiveTargetRegion == Region.ASH_HEAP && wasMinion) {
            maybeDetachAndPromptCharnasReattach(game, permanent);
        }
        boolean isBurnDestination = effectiveTargetRegion == Region.ASH_HEAP
                || effectiveTargetRegion == Region.REMOVED;
        if (isBurnDestination && permanent.isInPlay() && !permanent.isContested()) {
            View permanency = permanent.attachedViews().stream()
                    .filter(att -> att.isInPlay() && !att.isContested()
                            && "101389".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .findFirst()
                    .orElse(null);
            if (permanency != null) {
                // Permanency [CHI] (101389): if the attached action card would be burned, instead
                // return it to its owner's hand (discard down afterward) and burn Permanency.
                permanent.detachView(permanency);
                permanency.optionalId(Attributes.OWNER)
                        .map(game.view()::player)
                        .ifPresent(pOwner -> {
                            permanency.set(Attributes.INDEX, pOwner.ashHeap().size());
                            permanency.moveTo(Region.ASH_HEAP);
                            pOwner.reconcile();
                        });
                permanent.attachedTo().ifPresent(host -> host.detachView(permanent));
                permanent.revokeProvidedGameActions();
                permanent.optionalId(Attributes.OWNER)
                        .map(game.view()::player)
                        .ifPresent(owner -> {
                            permanent.set(Attributes.INDEX, owner.hand().size());
                            permanent.moveTo(Region.HAND);
                            owner.reconcile();
                        });
                maybeOpenPendingDiscardDown(game);
                context.leave();
                return;
            }
            if (effectiveTargetRegion == Region.ASH_HEAP
                    && net.vekn.vtes.effects.standard.ActionModifierReactionHelpers
                    .maybeInterceptConsumeTheDead(game, permanent, "BURN_EVENT")) {
                context.leave();
                return;
            }
            if (effectiveTargetRegion == Region.ASH_HEAP) {
                net.vekn.vtes.effects.standard.ActionModifierReactionHelpers
                        .recordBurnedFromPlayForSpiritTracking(game, permanent);
            }
        }
        TriggerContext burnContext = isBurnDestination
                ? buildCardBurnedContext(game, permanent, previousControllerId, effectiveTargetRegion, wasMinion, wasVampire)
                : null;
        if (wasMinion && isBurnDestination) {
            if (game.view().currentReferendum().isEmpty()) {
                game.view().currentAction().ifPresent(activeAction -> {
                    activeAction.set(Attributes.BURNED_MINION_ID, permanent.id());
                    if (previousControllerId != null) {
                        activeAction.set(Attributes.BURNED_MINION_CONTROLLER, previousControllerId);
                    }
                    activeAction.set(Attributes.BURNED_MINION_CAPACITY, minionCapacity);
                    activeAction.set(Attributes.BURNED_MINION_IS_VAMPIRE, wasVampire);
                    activeAction.set(Attributes.BURNED_BY_MINION, activeAction.actingMinionId());
                });
            }
            game.view().currentCombat().ifPresent(activeCombat -> {
                if (activeCombat.isCombatant(permanent.id())) {
                    activeCombat.set(Attributes.BURNED_MINION_ID, permanent.id());
                    if (previousControllerId != null) {
                        activeCombat.set(Attributes.BURNED_MINION_CONTROLLER, previousControllerId);
                    }
                    activeCombat.set(Attributes.BURNED_MINION_CAPACITY, minionCapacity);
                    activeCombat.set(Attributes.BURNED_MINION_IS_VAMPIRE, wasVampire);
                    activeCombat.set(Attributes.BURNED_BY_MINION, activeCombat.opposingMinionId(permanent.id()));
                    grantHectorTrelaneCombatPoolIfApplicable(game, activeCombat, permanent);
                }
            });
            grantHectorTrelaneAmaranthPoolIfApplicable(game, permanent);
        }

        if (currentRegion == Region.READY && !permanent.isContested()
                && CardRequirements.isMinion().test(game, permanent)) {
            dispatchTriggersNow(game,
                    TriggerContext.minionLeaveReady(permanent.id(), event.targetRegion(), previousControllerId));
        } else if (permanent.isInPlay() && !permanent.isContested()) {
            permanent.attachedTo()
                    .filter(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && CardRequirements.isMinion().test(game, host))
                    .ifPresent(host -> game.queue().stream()
                            .filter(BurnPermanentEvent.class::isInstance)
                            .map(BurnPermanentEvent.class::cast)
                            .filter(b -> host.id().equals(b.permanentId()))
                            .findFirst()
                            .ifPresent(hostBurn -> dispatchSourceTriggersNow(
                                    game,
                                    permanent.id(),
                                    TriggerContext.minionLeaveReady(
                                            host.id(),
                                            hostBurn.targetRegion(),
                                            host.optionalId(Attributes.CONTROLLER).orElse(null)))));
            Region updatedRegion = permanent.optionalEnum(Attributes.REGION, Region.class, null);
            if (updatedRegion == Region.ASH_HEAP || updatedRegion == Region.REMOVED) {
                context.leave();
                return;
            }
        }
        if (permanent.isInPlay()) {
            dispatchTriggersNow(game, TriggerContext.of(TriggerType.CARD_LEAVE_PLAY, permanent.id()));
        }

        List<Trigger> selfBurnTriggers = burnContext == null ? List.of()
                : game.view().matchingTriggers(burnContext).stream()
                .filter(t -> permanent.id().equals(t.sourceId()) && t.definition().matchSubject())
                .toList();

        net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersStoT
                .resolveSoulGemOnVampireBurn(game, permanent, effectiveTargetRegion, previousControllerId, minionCapacity);

        for (View stale : List.copyOf(permanent.attachedViews())) {
            permanent.detachView(stale);
        }

        permanent.attachedTo().ifPresent(host -> host.detachView(permanent));
        permanent.revokeProvidedGameActions();

        if (permanent.optionalBoolean(Attributes.LOCKED, false)) {
            permanent.set(Attributes.LOCKED, false);
        }
        if (permanent.optionalInteger(Attributes.BLOOD, 0) != 0) {
            permanent.set(Attributes.BLOOD, 0);
        }
        for (String transientAttr : List.of(
                Attributes.LIFE,
                Attributes.STRENGTH,
                Attributes.BLEED_AMOUNT,
                Attributes.STEALTH,
                Attributes.INTERCEPT,
                Attributes.EFFECT_LEVEL,
                Attributes.BARBARO_TAINT_COUNTERS,
                Card.INFERNAL,
                Attributes.CLAN,
                Attributes.CORRUPTION_COUNTERS,
                Attributes.HOSTAGE_COUNTERS,
                Attributes.COUNTERS,
                Attributes.SECT,
                Attributes.TITLE,
                Attributes.CITY,
                Attributes.CONTESTED_TITLE,
                Attributes.CAPACITY,
                Attributes.USED_THIS_TURN,
                Attributes.PROHIBITED_ACTIONS_THIS_TURN,
                Attributes.CHRISTOPHER_MARKED_MINION,
                Attributes.DEMDEMEH_CONVERTED_ALLY,
                Attributes.STARTING_LIFE,
                Attributes.SOLOMON_ENTER_PLAY_PAID,
                net.vekn.vtes.cards.crypt.CryptCardsJ.JIMMY_DUNN_ENTER_SEQ,
                net.vekn.vtes.cards.crypt.CryptCardsJ.LOCATION_ENTERED_TRACKED,
                net.vekn.vtes.cards.crypt.CryptCardsJ.JACK_DAWSON_EQUIP_HANDLED,
                net.vekn.vtes.cards.crypt.CryptCardsPtoQ.QUINCY_TRAP_COUNTERS,
                "porphyrionEnterPlayHandled",
                "wraithEnteredTracked",
                Attributes.PAOLO_WRAITHS_SEEDED,
                Card.TYPE,
                Card.SUBTYPE)) {
            if (permanent.get(transientAttr) != null) {
                permanent.set(transientAttr, (String) null);
            }
        }
        for (String discKey : net.vekn.vtes.cards.Disciplines.ALL) {
            if (permanent.get(discKey) != null) {
                permanent.set(discKey, (String) null);
            }
        }
        if (ownerId != null && !ownerId.equals(previousControllerId)) {
            permanent.set(Attributes.CONTROLLER, ownerId);
        }

        PlayerView ownerPlayer = ownerId != null ? game.view().player(ownerId) : null;
        PlayerView previousController = previousControllerId != null ? game.view().player(previousControllerId) : null;

        final Region finalTargetRegion = effectiveTargetRegion;
        if (finalTargetRegion == Region.ASH_HEAP
                && permanent.type() == EntityType.CARD
                && ownerPlayer != null) {
            permanent.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
        }
        if (finalTargetRegion == Region.ASH_HEAP
                && wasVampire
                && (currentRegion == Region.READY
                || currentRegion == Region.TORPOR
                || currentRegion == Region.INCAPACITATED)) {
            permanent.set(Attributes.BURNED_FROM_PLAY, true);
        }
        permanent.moveTo(finalTargetRegion);
        permanent.optionalId(Attributes.MERGED_ENTITY_ID)
                .map(game::getView)
                .ifPresent(mergedPartner -> {
                    mergedPartner.set(Attributes.BLOOD, 0);
                    if (finalTargetRegion == Region.ASH_HEAP && ownerPlayer != null) {
                        mergedPartner.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
                    }
                    mergedPartner.moveTo(finalTargetRegion);
                });
        if (permanent.optionalBoolean(Attributes.MERGED, false)) {
            permanent.set(Attributes.MERGED, (String) null);
            permanent.set(Attributes.MERGED_CARD_ID, (String) null);
            permanent.set(Attributes.MERGED_ENTITY_ID, (UUID) null);
        }
        if (burnContext != null) {
            dispatchCardBurnedTriggers(game, permanent.id(), selfBurnTriggers, burnContext);
        }
        permanent.syncProvidedGameActions();

        if (ownerPlayer != null) {
            ownerPlayer.reconcile();
        }
        if (previousController != null && !previousController.id().equals(ownerId)) {
            previousController.reconcile();
        }
        if (game.view().currentAction().isPresent()) {
            enqueueCheckGameState(game);
        }
        context.leave();
    }

    /**
     * Handles setting an argument value on a game action.
     *
     * @param game  the game instance
     * @param event the game action argument event
     */
    public void handleGameActionArgument(Game game, GameActionArgumentEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        boolean accepted = event.argumentValue() != null
                ? actionView.handleArgument(event.argumentName(), event.argumentValue())
                : actionView.handleArgument(event.argumentName(), event.value());
        if (!accepted) {
            throw TraceContext.of(actionView, "handleGameActionArgument")
                    .argument("argumentName", event.argumentName())
                    .argument("value", event.value())
                    .invalidArgument("Invalid value for argument '${argumentName}': ${value}")
                    .build();
        }
    }

    /**
     * Handles finalizing a game action. If the action is in the
     * {@link GameActionState#READY} state,
     * evaluates its definition (which initiates ongoing {@link ActionView}s,
     * attaches {@link ActionEffectView}s, or executes the instant card/ability
     * effect directly) before marking it {@link GameActionState#RESOLVED}, and
     * immediately moves any played {@link GameActionType#MODIFIER},
     * {@link GameActionType#REACTION}, {@link GameActionType#MASTER}, or
     * {@link GameActionType#COMBAT} card still in {@link Region#AS_IS_PLAYED} to
     * {@link Region#ASH_HEAP}. If the
     * action is {@link GameActionState#CANCELLED}, moves any played provider or
     * subject card still in {@link Region#AS_IS_PLAYED} to {@link Region#ASH_HEAP}.
     * Cleans up the action from the stack in all cases, enqueueing
     * {@link DrawToHandSizeEvent} when the stack drains, closing any restored
     * {@link GameActionState#CANCELLED} parent window, or restoring a non-cancelled
     * parent's saved cancel priority when returning to an open
     * {@link GameWindow#CANCEL_WINDOW}.
     *
     * @param game  the game instance
     * @param event the game action finalize event
     */
    public void handleGameActionFinalize(Game game, GameActionFinalizeEvent event) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(event, "event is null");
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        checkInfernalFamiliarInvestment(game, actionView);
        net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .consumeAmuletTemporisOnCardPlay(game, actionView);
        boolean wasReady = actionView.state() == GameActionState.READY;
        GameActionType actionType = actionView.definition().type();
        DrawActionRole drawRole = actionView.definition().drawRole();
        UUID controllerId = actionView.controllerId();
        View controllerView = actionView.controller();
        if (wasReady) {
            boolean requiresCardPlayCost = actionType == GameActionType.MODIFIER
                    || actionType == GameActionType.REACTION
                    || actionType == GameActionType.MASTER
                    || actionType == GameActionType.COMBAT;
            if (requiresCardPlayCost
                    && !actionView.optionalBoolean(Attributes.COST_PAID, false)
                    && !actionView.optionalBoolean(Attributes.COST_FIZZLED, false)) {
                CardCostCalculator.PaymentStatus status = CardCostCalculator.openOrAutoPayForGameAction(game,
                        actionView);
                if (status == CardCostCalculator.PaymentStatus.AWAITING_PAYMENT) {
                    return;
                }
            }
            // [ANK 20180928-1]: If an ally playing as a vampire spent its last life to pay for an
            // action modifier, the action immediately fails; if to pay for a strike card, combat
            // ends before strike resolution.
            if (!actionView.optionalBoolean(Attributes.COST_FIZZLED, false)
                    && actionView.subject().isPresent()) {
                View payingSubj = actionView.subject().get();
                boolean allyBurnedPayingCost = payingSubj.optionalCard().map(Card::isAlly).orElse(false)
                        && !payingSubj.isInPlay();
                if (allyBurnedPayingCost) {
                    if (actionType == GameActionType.MODIFIER) {
                        game.view().currentAction()
                                .filter(a -> payingSubj.id().equals(a.actingMinionId()))
                                .ifPresent(ActionView::failFromEffect);
                        actionView.set(Attributes.COST_FIZZLED, true);
                    } else if (actionType == GameActionType.COMBAT
                            && actionView.definition().combatEffectDefinition()
                            .map(d -> d.strikeDefinition().isPresent())
                            .orElse(false)) {
                        game.view().currentCombat()
                                .filter(c -> c.isCombatant(payingSubj.id()))
                                .ifPresent(CombatView::enterEndOfCombat);
                        actionView.set(Attributes.COST_FIZZLED, true);
                    }
                }
            }
            if (!actionView.optionalBoolean(Attributes.COST_FIZZLED, false)) {
                java.util.Set<UUID> handBeforeDraw = (drawRole != DrawActionRole.NONE
                        && controllerView instanceof PlayerView drawingPlayer)
                        ? drawingPlayer.hand().stream()
                        .map(CardView::id)
                        .collect(java.util.stream.Collectors.toSet())
                        : null;
                java.util.Set<UUID> ownLibraryBeforeDraw = (drawRole != DrawActionRole.NONE
                        && controllerView instanceof PlayerView drawingPlayer)
                        ? drawingPlayer.library().stream()
                        .map(CardView::id)
                        .collect(java.util.stream.Collectors.toSet())
                        : null;
                // [ANK 20260317]: For forced-block reactions when a block-attempt library burn cost
                // applies (e.g., Parijat), draw the replacement card after cancel window passes and
                // BEFORE declareBlockFromReaction pays the library burn cost.
                if (actionView.definition().type() == GameActionType.REACTION
                        && game.actionEffectDefinitions().findById(actionView.definition().id())
                        .map(net.vekn.vtes.effects.definitions.ActionEffectDefinition::requiresBlockDeclaration)
                        .orElse(false)
                        && controllerView instanceof PlayerView reactingPlayer
                        && !actionView.optionalBoolean(Attributes.DELAYED_REPLACEMENT_ADDED, false)
                        && actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent()) {
                    ActionView ongoing = game.view().currentAction().orElse(null);
                    View reactingMinion = actionView.subject().orElse(null);
                    if (ongoing != null && reactingMinion != null
                            && net.vekn.vtes.effects.ActionModifier.blockAttemptLibraryBurnCost(
                            game, ongoing, ongoing.actingMinion(), reactingMinion) > 0
                            && reactingPlayer.hand().size() < reactingPlayer.handSize()
                            && !reactingPlayer.library().isEmpty()) {
                        CardView topLib = reactingPlayer.library().getFirst();
                        topLib.moveTo(Region.HAND);
                        topLib.set(Attributes.INDEX, reactingPlayer.hand().size());
                        reactingPlayer.reconcile();
                    }
                }
                actionView.definition().evaluate(game, actionView);
                // Shadow Court Satyr (101737) [LSJ 20010716]: mark once-per-combat use of stored card,
                // and clear SATYR_STORED_COMBAT_CARD if the card's own effect moved it out of REMOVED.
                if (actionView.optionalBoolean("playedFromSatyr", false)) {
                    actionView.subject().ifPresent(satyr -> satyr.markUsedInCombat("101737:use_card"));
                    actionView.provider().ifPresent(storedCard -> {
                        if (storedCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
                            storedCard.set(Attributes.SATYR_STORED_COMBAT_CARD, (String) null);
                        }
                    });
                }
                recordVicissitudePoisoningCardPlay(game, actionView);
                recordAllyShard1CardPlayHooks(game, actionView);
                // Record once-per-game cards on play/declaration so blocked/failed political actions
                // (e.g. Reins of Power, Ancient Influence, Political Stranglehold) also consume limit.
                actionView.definition().cardId()
                        .or(() -> actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                                .filter(game::hasView)
                                .flatMap(cid -> game.getView(cid).optionalString(Attributes.CARD_ID)))
                        .ifPresent(playedDefId -> {
                            Card playedCard = game.cards().byId(playedDefId);
                            if (playedCard != null
                                    && Boolean.parseBoolean(playedCard.get(Attributes.ONCE_PER_GAME))) {
                                String existingOnce = game.view()
                                        .optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS)
                                        .orElse("");
                                if (!java.util.Arrays.asList(existingOnce.split(",")).contains(playedDefId)) {
                                    game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                                            existingOnce.isBlank() ? playedDefId : existingOnce + "," + playedDefId);
                                }
                            }
                            if (playedCard != null
                                    && Boolean.parseBoolean(playedCard.get(Attributes.ONCE_PER_TURN))) {
                                String existingTurn = game.view()
                                        .optionalString(Attributes.PLAYED_ONCE_PER_TURN_CARDS)
                                        .orElse("");
                                if (!java.util.Arrays.asList(existingTurn.split(",")).contains(playedDefId)) {
                                    game.view().set(Attributes.PLAYED_ONCE_PER_TURN_CARDS,
                                            existingTurn.isBlank() ? playedDefId : existingTurn + "," + playedDefId);
                                }
                            }
                        });
                // Track non-canceled Chimerstry action modifier plays for Permanency [chi] (101389)
                // and clear Hay Ride / XTC-Laced Blood windows once a new minion action begins.
                if (actionView.definition().type() == GameActionType.ACTION && controllerView instanceof PlayerView actingP) {
                    if (actingP.optionalId(Attributes.HAY_RIDE_ACTION_CARD).isPresent()) {
                        actingP.set(Attributes.HAY_RIDE_CHOSEN_BB, (UUID) null);
                        actingP.set(Attributes.HAY_RIDE_ACTION_CARD, (UUID) null);
                    }
                    if (game.view().optionalId(Attributes.XTC_HUNT_WINDOW_VAMP).isPresent()) {
                        game.view().set(Attributes.XTC_HUNT_WINDOW_VAMP, (UUID) null);
                    }
                }
                if (actionView.definition().type() == GameActionType.MODIFIER && actionView.parent() == null) {
                    game.view().currentAction().ifPresent(ongoing -> actionView.provider().ifPresent(prov -> {
                        String cid = prov.optionalString(Attributes.CARD_ID).orElse(null);
                        boolean requiresChi = prov.optionalCard()
                                .map(c -> c.get(net.vekn.vtes.cards.Disciplines.CHIMERSTRY) != null)
                                .orElse(false);
                        if (requiresChi && !"101389".equals(cid)
                                && actionView.subjectId().map(ongoing.actingMinionId()::equals).orElse(false)) {
                            ongoing.set(Attributes.LAST_CHI_MODIFIER_CARD, prov.id());
                        }
                    }));
                }
                dispatchPostEvaluationTriggers(game, actionView, controllerView);
                if (drawRole != DrawActionRole.NONE && controllerView instanceof PlayerView drawnPlayer) {
                    boolean declined = actionView.optionalBoolean(Attributes.DRAW_REPLACEMENT_DECLINED, false);
                    if (!declined) {
                        DrawContext completedCtx = drawnPlayer.consumeActiveDrawContext()
                                .orElseGet(DrawContext::handSizeRefill);
                        drawnPlayer.clearDeclinedDrawReplacements();
                        if (completedCtx.cause() == DrawCause.DIRECT_LIBRARY_DRAW) {
                            drawnPlayer.decrementPendingDirectDraws();
                        }
                        if (handBeforeDraw != null) {
                            drawnPlayer.hand().stream()
                                    .filter(c -> !handBeforeDraw.contains(c.id()))
                                    .toList()
                                    .forEach(drawn -> dispatchTriggersNow(
                                            game,
                                            TriggerContext.cardPutInHand(
                                                    drawn.id(),
                                                    drawnPlayer.id(),
                                                    completedCtx,
                                                    ownLibraryBeforeDraw != null
                                                            && ownLibraryBeforeDraw.contains(drawn.id()))));
                        }
                        if (completedCtx.isReplacement()) {
                            applyCombatReplacementExtraDraws(game, drawnPlayer);
                        }
                    }
                }
                if (requiresCardPlayCost) {
                    game.view().currentCombat().ifPresent(combat -> {
                        UUID playedCardId = actionView.provider()
                                .map(View::id)
                                .orElse(null);
                        combat.recordCardPlayedInCombat(playedCardId);
                    });
                }
                if (actionType == GameActionType.EVENT
                        && controllerView instanceof PlayerView player) {
                    View eventCard = actionView.provider()
                            .filter(c -> c.type() == EntityType.CARD)
                            .or(() -> actionView.subject().filter(c -> c.type() == EntityType.CARD))
                            .orElse(null);
                    boolean isEventLibraryCard = eventCard != null
                            && eventCard.optionalCard()
                            .map(c -> "Event".equals(c.get(Card.TYPE)))
                            .orElse(false);
                    if (isEventLibraryCard) {
                        if (player.discardActions() > 0) {
                            player.set(Attributes.DISCARD_ACTIONS, player.discardActions() - 1);
                        }
                        game.view().set(Attributes.EVENT_PLAYED_THIS_TURN, true);
                        eventCard.optionalString(Attributes.CARD_ID)
                                .ifPresent(cid -> StandardGameActions.recordEventPlayedThisGame(game, cid));
                        if (eventCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED) {
                            eventCard.moveTo(Region.IN_PLAY);
                            player.reconcile();
                        }
                        enqueueDrawToHandSize(game, player.id());
                    }
                }
                if (actionType == GameActionType.MASTER
                        && controllerView instanceof PlayerView player) {
                    if (game.view().phase() == Phase.MASTER
                            && player.optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)) {
                        player.set(Attributes.MATTHEW_MASTER_DISCOUNT_READY, (String) null);
                    }
                    boolean isTrifle = actionView.subject()
                            .flatMap(View::optionalCard)
                            .or(() -> actionView.provider().flatMap(View::optionalCard))
                            .map(card -> card.isTrifle() || isCardTreatedAsTrifle(game, card))
                            .orElse(false);
                    if (isTrifle) {
                        if (game.view().phase() == Phase.MASTER
                                && controllerId.equals(game.view().activePlayerId())
                                && !player.optionalBoolean(Attributes.TRIFLE_USED_THIS_TURN, false)) {
                            player.set(Attributes.TRIFLE_USED_THIS_TURN, true);
                            player.set(Attributes.MASTER_ACTIONS, player.masterActions() + 1);
                        } else if (!controllerId.equals(game.view().activePlayerId())
                                && !player.optionalBoolean(Attributes.TRIFLE_USED_THIS_TURN, false)) {
                            player.set(Attributes.TRIFLE_USED_THIS_TURN, true);
                            int bonusNext = player.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0);
                            player.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, bonusNext + 1);
                        }
                    }
                }
            }
            actionView.setState(GameActionState.RESOLVED);
            if (requiresCardPlayCost) {
                actionView.provider().ifPresent(card -> movePlayedCardToAshHeap(game, card));
                actionView.subject().ifPresent(card -> movePlayedCardToAshHeap(game, card));
            }
        } else if (actionView.state() == GameActionState.CANCELLED) {
            if (actionView.optionalBoolean(Attributes.COST_STILL_PAID, false)
                    && !actionView.optionalBoolean(Attributes.COST_PAID, false)
                    && !actionView.optionalBoolean(Attributes.COST_FIZZLED, false)) {
                CardCostCalculator.PaymentStatus status = CardCostCalculator.openOrAutoPayForGameAction(game,
                        actionView);
                if (status == CardCostCalculator.PaymentStatus.AWAITING_PAYMENT) {
                    return;
                }
            }
            recordVicissitudePoisoningCardPlay(game, actionView);
            // [ANK 20190104] [RBK cancel-a-card]: Canceled once-per-game Master cards still count
            // as played (Vox Domini 102132 per Methuselah; Week of Nightmares 102166 globally).
            if (actionType == GameActionType.MASTER) {
                String cancelledMasterCardId = actionView.provider()
                        .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                        .or(() -> actionView.subject().flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                        .orElse(null);
                if ("102132".equals(cancelledMasterCardId)
                        && controllerView instanceof PlayerView cancelledMasterPlayer) {
                    cancelledMasterPlayer.set(Attributes.VOX_DOMINI_PLAYED, true);
                } else if ("102166".equals(cancelledMasterCardId)) {
                    game.view().set(Attributes.WEEK_OF_NIGHTMARES_PLAYED, true);
                }
            }
            if (actionType == GameActionType.REACTION || actionType == GameActionType.MODIFIER) {
                UUID subjectId = actionView.subject().map(View::id).orElse(null);
                String playedCardDefId = actionView.provider().flatMap(v -> v.optionalString(Attributes.CARD_ID))
                        .or(() -> actionView.subject().flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                        .orElse(null);
                if (subjectId != null && playedCardDefId != null) {
                    game.view().currentAction()
                            .ifPresent(a -> a.recordCancelledPlayedCard(actionType, subjectId, playedCardDefId));
                    // [ANK 20190104] [RBK cancel-a-card]: Canceled once-between-unlock-phases
                    // wakes still count as played for that minion.
                    if ("101321".equals(playedCardDefId) && game.hasView(subjectId)) {
                        game.getView(subjectId).set(Attributes.ON_THE_QUI_VIVE_PLAYED, true);
                    } else if ("102294".equals(playedCardDefId) && game.hasView(subjectId)) {
                        game.getView(subjectId).set(Attributes.SHADOW_SENTINEL_PLAYED, true);
                    }
                    net.vekn.vtes.effects.standard.ArchetypeMasterActions
                            .recordCancelledCardDisciplines(game, actionView);
                }
            }
            // [ANK 20190104] [RBK cancel-a-card]: A canceled combat card still counts as played
            // for per-combat and per-round play limits (e.g., Angel's Gift, Aura Reading, Bear's Skin).
            if (actionType == GameActionType.COMBAT) {
                UUID subjectId = actionView.subject().map(View::id).orElse(null);
                String playedCardDefId = actionView.provider().flatMap(v -> v.optionalString(Attributes.CARD_ID))
                        .or(() -> actionView.subject().flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                        .orElse(null);
                if (subjectId != null && playedCardDefId != null) {
                    net.vekn.vtes.effects.standard.ArchetypeMasterActions
                            .recordCancelledCardDisciplines(game, actionView);
                    UUID playedCardEntityId = actionView.provider().map(View::id).orElse(null);
                    game.view().currentCombat().ifPresent(combat -> {
                        combat.recordCardPlayedInCombat(playedCardEntityId);
                        combat.recordPlayedCombatCard(subjectId, playedCardDefId);
                        String modeId = actionView.definition().combatEffectDefinition()
                                .map(def -> def.id())
                                .orElse(actionView.definition().id());
                        if (modeId != null && !modeId.isBlank()) {
                            combat.recordPlayedCombatMode(subjectId, modeId);
                        }
                    });
                }
            }
            // [LSJ 19980212] [ANK 20190701]: A card played by Marthe Dizier (200942) during combat
            // that is canceled as it is played is still considered played and can be recovered.
            game.view().currentCombat().ifPresent(combat -> {
                View subjectView = actionView.subject().orElse(null);
                View providerView = actionView.provider().orElse(null);
                if (subjectView != null
                        && providerView != null
                        && !providerView.id().equals(subjectView.id())
                        && "200942".equals(subjectView.optionalString(Attributes.CARD_ID).orElse(null))
                        && combat.isCombatant(subjectView.id())) {
                    net.vekn.vtes.cards.crypt.CryptCardHelpers.appendCardId(
                            subjectView, Attributes.MARTHE_COMBAT_CARDS, providerView.id());
                }
            });
            // [ANK 20190104] [RBK cancel-a-card]: A canceled Event card has still been played;
            // it consumes the discard-phase action, marks EVENT_PLAYED_THIS_TURN, and prevents
            // replaying another copy of that Event card this game.
            if (actionType == GameActionType.EVENT
                    && controllerView instanceof PlayerView cancelledEventPlayer) {
                View eventCard = actionView.provider()
                        .filter(c -> c.type() == EntityType.CARD)
                        .or(() -> actionView.subject().filter(c -> c.type() == EntityType.CARD))
                        .orElse(null);
                boolean isEventLibraryCard = eventCard != null
                        && eventCard.optionalCard()
                        .map(c -> "Event".equals(c.get(Card.TYPE)))
                        .orElse(false);
                if (isEventLibraryCard) {
                    if (cancelledEventPlayer.discardActions() > 0) {
                        cancelledEventPlayer.set(Attributes.DISCARD_ACTIONS,
                                cancelledEventPlayer.discardActions() - 1);
                    }
                    game.view().set(Attributes.EVENT_PLAYED_THIS_TURN, true);
                    eventCard.optionalString(Attributes.CARD_ID)
                            .ifPresent(cid -> StandardGameActions.recordEventPlayedThisGame(game, cid));
                }
            }
            // Johannes Castelein (200713): if a political action card he plays is canceled,
            // the Methuselah canceling it burns 2 pool.
            if (actionType == GameActionType.ACTION) {
                UUID cancelerId = actionView.optionalId(Attributes.CANCELING_PLAYER).orElse(null);
                View actor = actionView.subject().orElse(null);
                boolean isPoliticalActionCard = actionView.provider()
                        .flatMap(View::optionalCard)
                        .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false);
                if (cancelerId != null && isPoliticalActionCard
                        && actor != null && actor.isInPlay() && !actor.isContested()
                        && "200713".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
                    PlayerView canceler = game.view().player(cancelerId);
                    if (canceler != null && !canceler.isOusted()) {
                        StandardGameActions.payPool(game, canceler, 2);
                        enqueueCheckGameState(game);
                    }
                }
            }
            // [LSJ 20080630] [LSJ 20011023]: Canceling a card as played also cancels its own
            // "Do not replace until..." clause; the card is replaced normally (unless another
            // in-play effect such as Hagar Stone or Skidmark delays it).
            if (controllerView instanceof PlayerView cancelledPlayer) {
                UUID playedCardId = actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD).orElse(null);
                String cancelledCardDefId = actionView.definition().cardId()
                        .or(() -> playedCardId != null && game.hasView(playedCardId)
                                ? game.getView(playedCardId).optionalString(Attributes.CARD_ID)
                                : Optional.empty())
                        .orElse(null);
                if (cancelledCardDefId != null && !cancelledCardDefId.isBlank()) {
                    String existingCanceled = cancelledPlayer.optionalString(Attributes.CANCELED_PLAYED_CARDS)
                            .orElse("");
                    String token = playedCardId != null ? playedCardId.toString() : cancelledCardDefId;
                    cancelledPlayer.set(Attributes.CANCELED_PLAYED_CARDS,
                            existingCanceled.isBlank() ? token : existingCanceled + "," + token);
                    Card cancelledCard = game.cards().byId(cancelledCardDefId);
                    boolean isOncePerGame = (cancelledCard != null
                            && Boolean.parseBoolean(cancelledCard.get(Attributes.ONCE_PER_GAME)))
                            || "101561".equals(cancelledCardDefId)
                            || "100723".equals(cancelledCardDefId)
                            || "100775".equals(cancelledCardDefId)
                            || "100793".equals(cancelledCardDefId)
                            || "101036".equals(cancelledCardDefId)
                            || "101133".equals(cancelledCardDefId)
                            || "101335".equals(cancelledCardDefId);
                    if (isOncePerGame) {
                        String existingOnce = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS)
                                .orElse("");
                        if (!java.util.Arrays.asList(existingOnce.split(",")).contains(cancelledCardDefId)) {
                            game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                                    existingOnce.isBlank()
                                            ? cancelledCardDefId
                                            : existingOnce + "," + cancelledCardDefId);
                        }
                    }
                    if ("102099".equals(cancelledCardDefId)) {
                        game.view().set(Attributes.VELES_HUNT_LOCKED, true);
                    }
                    boolean isOncePerTurn = (cancelledCard != null
                            && Boolean.parseBoolean(cancelledCard.get(Attributes.ONCE_PER_TURN)))
                            || "100993".equals(cancelledCardDefId);
                    if (isOncePerTurn) {
                        String existingTurn = game.view().optionalString(Attributes.PLAYED_ONCE_PER_TURN_CARDS)
                                .orElse("");
                        if (!java.util.Arrays.asList(existingTurn.split(",")).contains(cancelledCardDefId)) {
                            game.view().set(Attributes.PLAYED_ONCE_PER_TURN_CARDS,
                                    existingTurn.isBlank()
                                            ? cancelledCardDefId
                                            : existingTurn + "," + cancelledCardDefId);
                        }
                    }
                    // The Line (101110) [ANK 20230620]: "This location is not locked if that card is canceled as it is played."
                    actionView.optionalId(Attributes.THE_LINE_LOCKED_ID)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(lineLoc -> lineLoc.set(Attributes.LOCKED, false));
                    // Powerbase: Tshwane (101443) [LSJ 20090705]: unlock if canceled as played.
                    actionView.optionalId(Attributes.TSHWANE_LOCKED_ID)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(tshwaneLoc -> tshwaneLoc.set(Attributes.LOCKED, false));
                    // The Shard, London (102244) / Sunset Strip (101904) [LSJ 20090705]: unlock if canceled.
                    actionView.optionalId(Attributes.PRELOCKED_COST_LOCATION_ID)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(costLoc -> costLoc.set(Attributes.LOCKED, false));
                    if ("100824".equals(cancelledCardDefId)) {
                        game.view().set(Attributes.GIANTS_BLOOD_PLAYED, true);
                    }
                    if ("100106".equals(cancelledCardDefId)) {
                        cancelledPlayer.set(Attributes.ASHUR_TABLETS_PLAYED_THIS_TURN, true);
                    }
                    if ("100541".equals(cancelledCardDefId)) {
                        game.view().set(Attributes.DIA_DE_LOS_MUERTOS_PLAYED, true);
                    }
                }
                boolean cardDelayCanceled = false;
                if (actionView.optionalBoolean(Attributes.DELAYED_REPLACEMENT_ADDED, false)) {
                    Phase delayPhase = actionView.definition().delayedReplacementUntil();
                    if (delayPhase == null && actionView.optionalBoolean(Attributes.MINOR_CURSE_DISCARD_DELAY, false)) {
                        delayPhase = Phase.DISCARD;
                    }
                    if (delayPhase != null) {
                        cancelledPlayer.removeDelayedReplacement(delayPhase, playedCardId);
                        cardDelayCanceled = true;
                    }
                }
                if (actionView.optionalBoolean(Attributes.DELAYED_ACTION_REPLACEMENT_ADDED, false)
                        && (actionView.definition().delayReplacementAfterAction()
                        || game.view().currentAction().isEmpty())) {
                    cancelledPlayer.removeDelayedActionReplacement(playedCardId);
                    cardDelayCanceled = true;
                }
                if (actionView.optionalBoolean(Attributes.DELAYED_COMBAT_REPLACEMENT_ADDED, false)
                        && actionView.definition().delayReplacementAfterCombat()) {
                    cancelledPlayer.removeDelayedCombatReplacement(playedCardId);
                    cardDelayCanceled = true;
                }
                if (actionView.optionalBoolean(Attributes.DELAYED_END_OF_TURN_REPLACEMENT_ADDED, false)
                        && actionView.definition().delayReplacementUntilEndOfTurn()) {
                    cancelledPlayer.removeDelayedEndOfTurnReplacement(playedCardId);
                    cardDelayCanceled = true;
                }
                if (cardDelayCanceled && playedCardId != null) {
                    String defId = game.hasView(playedCardId)
                            ? game.getView(playedCardId).optionalString(Attributes.CARD_ID).orElse(null)
                            : null;
                    UUID playingMinionId = actionView.subject()
                            .filter(s -> s.type() == EntityType.MINION || s.type() == EntityType.CARD)
                            .map(View::id)
                            .orElse(null);
                    String usedDiscs = actionView.definition().requiredDisciplines().isEmpty()
                            ? null
                            : String.join(",", actionView.definition().requiredDisciplines());
                    cancelledPlayer.enqueueDrawContext(
                            DrawContext.cardPlayReplacement(playedCardId, defId, playingMinionId, usedDiscs)
                                    .asCancelled());
                }
            }
            actionView.provider().ifPresent(card -> movePlayedCardToAshHeap(game, card));
            actionView.subject().ifPresent(card -> movePlayedCardToAshHeap(game, card));
            View cancelledCard = actionView.provider()
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && c.optionalCard().isPresent())
                    .or(() -> actionView.subject()
                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                    && c.optionalCard().isPresent()))
                    .orElse(null);
            if (cancelledCard != null) {
                String cancelledName = cancelledCard.card().name();
                UUID ownerId = cancelledCard.ownerId();
                UUID playingCtrlId = actionView.controllerId();
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v))
                        .filter(v -> ownerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && (playingCtrlId == null || playingCtrlId.equals(ownerId)))
                        .filter(v -> v.optionalString(Attributes.RECYCLE_CANCELLED_CARD_NAME)
                                .map(name -> name.equalsIgnoreCase(cancelledName))
                                .orElse(false))
                        .forEach(v -> v.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, cancelledCard.id()));
            }
        }
        game.view().enrichActionLogFromArguments(actionView, true);
        actionView.optionalId(Attributes.ACTION_LOG_ID)
                .flatMap(logId -> game.views()
                        .filter(v -> logId.equals(v.id()))
                        .findFirst())
                .ifPresent(logView -> {
                    if (actionView.state() == GameActionState.CANCELLED) {
                        logView.set(Attributes.CANCELLED, true);
                    }
                    if (logView.optionalString(Attributes.LOG_DETAIL).isEmpty()) {
                        actionView.optionalString(Attributes.EFFECT_LEVEL)
                                .ifPresent(level -> logView.set(Attributes.LOG_DETAIL, level));
                    }
                });
        boolean stackEmpty = game.removeGameAction(actionView);
        if (stackEmpty) {
            enqueueDrawsAfterStackDrain(game, controllerId, controllerView);
        } else {
            game.view().currentGameAction().ifPresent(parent -> {
                if (parent.state() == GameActionState.CANCELLED) {
                    game.view().closeCancelWindow(parent);
                } else if (parent.definition().type() == GameActionType.PAY_COST) {
                    CardCostCalculator.checkAutoCompleteAfterSubAction(game, parent);
                } else if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                        && game.view().priorityPlayerId().isEmpty()) {
                    parent.optionalId(Attributes.PRIORITY_PLAYER)
                            .ifPresent(game.view()::setPriorityPlayer);
                }
            });
        }
        if (game.view().currentGameAction().isEmpty()
                && game.view().optionalId(Attributes.ILONKA_PENDING_VICTIM_PLAYER).isPresent()
                && game.view().optionalId(Attributes.ILONKA_PENDING_ACTOR_PLAYER).isPresent()) {
            UUID pendingVictim = game.view().optionalId(Attributes.ILONKA_PENDING_VICTIM_PLAYER).orElse(null);
            UUID pendingActor = game.view().optionalId(Attributes.ILONKA_PENDING_ACTOR_PLAYER).orElse(null);
            game.view().set(Attributes.ILONKA_PENDING_VICTIM_PLAYER, (UUID) null);
            game.view().set(Attributes.ILONKA_PENDING_ACTOR_PLAYER, (UUID) null);
            StandardGameActions.maybePromptIlonkaBleedResponse(game, pendingVictim, pendingActor);
        }
        if (game.view().currentGameAction().isEmpty()
                && game.view().optionalId(Attributes.SECRET_CHOICE_ID).isPresent()
                && !game.view().optionalBoolean(Attributes.SECRET_CHOICE_REVEALED, false)) {
            UUID casterId = game.view().optionalId(Attributes.SECRET_CHOICE_CASTER).orElse(controllerId);
            game.view().newGameAction(ChooseGameAction.builder()
                    .gameId(game.id())
                    .playerId(casterId)
                    .actionId(net.vekn.vtes.effects.standard.StandardGameActions.GAME_OF_MALKAV_CHOOSE)
                    .subjectId(casterId)
                    .build());
        }
        if (game.view().currentGameAction().isEmpty()
                && game.view().optionalId(Attributes.PENDING_GOLCONDA_TARGET).isPresent()) {
            UUID targetId = game.view().optionalId(Attributes.PENDING_GOLCONDA_TARGET).orElseThrow();
            UUID targetCtrlId = game.view().optionalId(Attributes.PENDING_GOLCONDA_CONTROLLER).orElse(controllerId);
            game.view().newGameAction(ChooseGameAction.builder()
                    .gameId(game.id())
                    .playerId(targetCtrlId)
                    .actionId(net.vekn.vtes.effects.standard.StandardGameActions.GOLCONDA_CANCEL_PROMPT)
                    .subjectId(targetId)
                    .build());
            game.view().set(Attributes.PENDING_GOLCONDA_TARGET, (UUID) null);
            game.view().set(Attributes.PENDING_GOLCONDA_CONTROLLER, (UUID) null);
        }
        maybeOpenPendingDiscardDown(game);
        if (game.view().currentGameAction().isEmpty()) {
            game.view().clearCurrentMasterLog();
        }
        boolean targetFinalizePending = actionType == GameActionType.USE
                && game.queue().stream().anyMatch(GameActionFinalizeEvent.class::isInstance);
        if (wasReady && actionType != GameActionType.ACTION
                && actionType != GameActionType.REFERENDUM
                && drawRole == DrawActionRole.NONE
                && !targetFinalizePending) {
            enqueueCheckGameState(game);
        }
    }

    private static void dispatchPostEvaluationTriggers(
            Game game, GameActionView actionView, View controllerView) {
        String actionId = actionView.definition().id();
        UUID actingPlayerId = controllerView != null ? controllerView.id() : null;
        if (StandardGameActions.DISCARD_CARD.equals(actionId)) {
            actionView.optionalId(Attributes.TARGET_CARD)
                    .ifPresent(discardedId -> dispatchTriggersNow(
                            game, TriggerContext.cardDiscarded(discardedId, actingPlayerId)));
        } else if (StandardGameActions.INFLUENCE_OUT.equals(actionId)) {
            actionView.subject()
                    .filter(s -> s.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(entered -> dispatchTriggersNow(
                            game, TriggerContext.of(TriggerType.CARD_ENTER_PLAY, entered.id())));
        }
        actionView.provider().ifPresent(provider -> provider.optionalCard().ifPresent(playedCard -> {
            UUID targetMinionId = null;
            String rawTargetMinion = actionView.optionalString(Attributes.TARGET_MINION).orElse(null);
            if (rawTargetMinion != null && !rawTargetMinion.isBlank() && !rawTargetMinion.contains(",")) {
                try {
                    targetMinionId = UUID.fromString(rawTargetMinion.trim());
                } catch (IllegalArgumentException ignored) {
                    // Multi-target or non-UUID targetMinion value
                }
            }
            dispatchTriggersNow(
                    game,
                    TriggerContext.cardPlayed(
                            provider.id(),
                            playedCard.id(),
                            actingPlayerId,
                            actionView.subject().map(View::id).orElse(null),
                            targetMinionId,
                            actionId,
                            actionView.definition().type()));
        }));
    }

    private static void applyCombatReplacementExtraDraws(Game game, PlayerView player) {
        // Combat-scoped mandatory replacement extra draws (e.g., Infernal Pursuit [CEL]):
        // each time you replace a card this combat, draw 1 additional card & discard down
        game.view().currentCombat().ifPresent(combat -> {
            String raw = combat.optionalString(Attributes.INFERNAL_PURSUIT_PLAYERS).orElse("");
            if (!raw.isBlank()) {
                String playerToken = player.id().toString();
                for (String token : raw.split(",")) {
                    if (playerToken.equals(token.trim())) {
                        enqueueLibraryDraw(game, player.id(), 1);
                        player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                    }
                }
            }
        });
    }

    private static void maybeOpenPendingDiscardDown(Game game) {
        if (game.view().currentGameAction().isPresent()
                || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                || game.view().currentAction()
                .filter(a -> a.state() == ActionState.RESOLVING)
                .isPresent()) {
            return;
        }
        if (game.gameActionDefinitions() == null
                || game.gameActionDefinitions().findById(StandardGameActions.FRAGMENT_DISCARD).isEmpty()) {
            return;
        }
        List<PlayerView> gamePlayers = game.view().players();
        List<PlayerView> allPlayers = (gamePlayers != null && !gamePlayers.isEmpty())
                ? gamePlayers
                : game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .toList();
        for (PlayerView p : allPlayers) {
            if (p.isOusted()) {
                continue;
            }
            boolean aisataReturnPending = game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> p.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200028".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .anyMatch(v -> v.optionalBoolean(
                            net.vekn.vtes.cards.crypt.CryptCardsAaToAl.AISATA_RETURN_PENDING, false));
            if (p.pendingDirectDraws() > 0
                    || p.activeDrawContext().isPresent()
                    || p.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0
                    || aisataReturnPending) {
                continue;
            }
            boolean hasHandLimit = p.optionalInteger(Attributes.HAND_SIZE).isPresent()
                    || p.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false);
            if (!hasHandLimit) {
                continue;
            }
            if (p.hand().size() <= p.effectiveHandSize()) {
                if (p.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)) {
                    p.set(Attributes.FRAGMENT_DISCARD_PENDING, (String) null);
                }
                continue;
            }
            game.view().newGameAction(ChooseGameAction.builder()
                    .gameId(game.id())
                    .playerId(p.id())
                    .actionId(StandardGameActions.FRAGMENT_DISCARD)
                    .subjectId(p.id())
                    .build());
            return;
        }
        maybeLaunchDeferredQueuedCombat(game);
    }

    /**
     * Synchronizes combat-scoped hand-size changes ({@code Raptor [ANI]}, {@code Nar-Sheptha})
     * across active players: enqueues {@link DrawToHandSizeEvent} when a player's hand is below
     * {@code effectiveHandSize()} with a non-empty library, and opens discard-down when above.
     *
     * @param game the current game instance
     */
    public static void syncCombatHandSizes(Game game) {
        if (game == null || !game.hasView(game.id())) {
            return;
        }
        GameView gv = game.view();
        List<PlayerView> gamePlayers = gv.players();
        List<PlayerView> allPlayers = (gamePlayers != null && !gamePlayers.isEmpty())
                ? gamePlayers
                : game.views().filter(PlayerView.class::isInstance).map(PlayerView.class::cast).toList();
        for (PlayerView p : allPlayers) {
            if (p.isOusted()) {
                continue;
            }
            if (p.hand().size() < p.effectiveHandSize() && !p.library().isEmpty()) {
                boolean alreadyQueued = game.queue().stream()
                        .anyMatch(e -> e instanceof DrawToHandSizeEvent d && p.id().equals(d.playerId()));
                if (!alreadyQueued) {
                    game.queue().push(Events.drawToHandsize(p.id()));
                }
            }
        }
        maybeOpenPendingDiscardDown(game);
    }

    private static boolean anyPlayerNeedsCombatHandAdjustment(Game game) {
        GameView gv = game.view();
        List<PlayerView> gamePlayers = gv.players();
        List<PlayerView> allPlayers = (gamePlayers != null && !gamePlayers.isEmpty())
                ? gamePlayers
                : game.views().filter(PlayerView.class::isInstance).map(PlayerView.class::cast).toList();
        for (PlayerView p : allPlayers) {
            if (p.isOusted()) {
                continue;
            }
            if (p.hand().size() < p.effectiveHandSize() && !p.library().isEmpty()) {
                return true;
            }
            if (p.optionalInteger(Attributes.HAND_SIZE).isPresent()
                    && p.hand().size() > p.effectiveHandSize()) {
                return true;
            }
        }
        return false;
    }

    private static void maybeLaunchDeferredQueuedCombat(Game game) {
        GameView gv = game.view();
        if (!gv.optionalBoolean(Attributes.DEFERRED_QUEUED_COMBAT, false)
                || gv.currentCombat().isPresent()
                || gv.currentGameAction().isPresent()
                || gv.currentWindow() == GameWindow.CANCEL_WINDOW) {
            return;
        }
        if (anyPlayerNeedsCombatHandAdjustment(game)) {
            return;
        }
        UUID actionId = gv.optionalId("deferredQueuedCombatActionId").orElse(null);
        gv.set(Attributes.DEFERRED_QUEUED_COMBAT, (String) null);
        gv.set("deferredQueuedCombatActionId", (UUID) null);
        if (actionId != null && game.hasView(actionId)) {
            View av = game.getView(actionId);
            if (av instanceof ActionView action) {
                StandardGameActions.launchQueuedCombatForActionIfPresent(game, action);
                return;
            }
        }
        StandardGameActions.launchQueuedCombatIfPresent(game);
    }

    /**
     * Checks whether an active uncontested unsuppressed {@code Charigger, The Axe} ({@code 100331})
     * controlled by the predator of {@code previousControllerId} replaces burning a minion with
     * removing it from the game and adding a soul counter.
     *
     * @param game                 current game instance
     * @param previousControllerId controller UUID of the burning minion
     * @param wasMinion            whether the burning permanent is a minion
     * @param targetRegion         proposed burn destination
     * @return {@link Region#REMOVED} if replaced by Charigger, otherwise {@code targetRegion}
     */
    public static Region maybeExilePreyBurnedMinionForCharigger(
            Game game, UUID previousControllerId, boolean wasMinion, Region targetRegion) {
        if (!wasMinion || targetRegion != Region.ASH_HEAP || previousControllerId == null) {
            return targetRegion;
        }
        View exiler = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v))
                .filter(v -> v.optionalCard()
                        .map(c -> Boolean.parseBoolean(c.get(Attributes.EXILE_PREY_BURNED_MINION_FOR_COUNTER)))
                        .orElse(false))
                .filter(v -> v.attachedTo()
                        .map(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !host.isAnyContested())
                        .orElse(false))
                .filter(v -> {
                    PlayerView ctrl = game.view().player(v.controllerId());
                    return ctrl != null && !ctrl.isOusted() && ctrl.prey() != null
                            && previousControllerId.equals(ctrl.prey().id());
                })
                .findFirst()
                .orElse(null);
        if (exiler != null) {
            exiler.set(Attributes.COUNTERS, exiler.optionalInteger(Attributes.COUNTERS, 0) + 1);
            return Region.REMOVED;
        }
        return targetRegion;
    }

    /**
     * Checks whether {@code leavingMinion} has an active uncontested unsuppressed
     * {@code Charnas the Imp} ({@code 100335}) attached and another ready uncontested minion can
     * receive it; if so, detaches Charnas and opens the optional {@code 100335:reattach} prompt.
     *
     * @param game          current game instance
     * @param leavingMinion minion being burned to the ash heap
     * @return the detached Charnas view if prompted, otherwise {@code null}
     */
    public static View maybeDetachAndPromptCharnasReattach(Game game, View leavingMinion) {
        if (game == null || leavingMinion == null
                || game.gameActionDefinitions() == null
                || game.gameActionDefinitions().findById("100335:reattach").isEmpty()) {
            return null;
        }
        View charnas = leavingMinion.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "100335".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(null);
        if (charnas == null) {
            return null;
        }
        boolean hasEligibleRecipient = game.views().anyMatch(v -> !v.id().equals(leavingMinion.id())
                && CardRequirements.isMinion().and(CardRequirements.isReady()).test(game, v)
                && !v.isAnyContested()
                && net.vekn.vtes.cards.library.LibraryCardSupport.canReceiveEquipmentOrRetainer(game, charnas, v));
        if (!hasEligibleRecipient) {
            return null;
        }
        leavingMinion.detachView(charnas);
        UUID charnasCtrl = charnas.controllerId();
        StandardGameActions.openFollowUpPrompt(game, "100335:reattach", charnasCtrl, charnasCtrl, charnas.id());
        return charnas;
    }

    private static boolean needsDrawProcessing(PlayerView player) {
        return !player.isOusted()
                && (player.activeDrawContext().isPresent()
                || player.pendingDirectDraws() > 0
                || player.hand().size() < player.effectiveHandSize());
    }

    private static void enqueueDrawsAfterStackDrain(Game game, UUID controllerId, View controllerView) {
        UUID deferredZhengaPlayer = game.view().currentAction()
                .filter(a -> a.optionalBoolean("zhengaNeedsHandReplace", false))
                .map(ActionView::actingPlayerId)
                .orElse(null);
        List<UUID> playersNeedingDraw = new ArrayList<>();
        if (controllerView instanceof PlayerView controllerPlayer
                && !controllerPlayer.id().equals(deferredZhengaPlayer)
                && needsDrawProcessing(controllerPlayer)) {
            playersNeedingDraw.add(controllerPlayer.id());
        }
        List<PlayerView> gamePlayers = game.view().players();
        List<PlayerView> allPlayers = gamePlayers != null
                ? gamePlayers
                : game.views()
                .filter(v -> v.type() == EntityType.PLAYER)
                .map(v -> v.as(PlayerView.class))
                .toList();
        for (PlayerView player : allPlayers) {
            if (!player.id().equals(controllerId)
                    && !player.id().equals(deferredZhengaPlayer)
                    && needsDrawProcessing(player)) {
                playersNeedingDraw.add(player.id());
            }
        }
        for (int i = playersNeedingDraw.size() - 1; i >= 0; i--) {
            enqueueDrawToHandSize(game, playersNeedingDraw.get(i));
        }
    }

    /**
     * Handles advancing cancel priority when a player passes their opportunity to
     * play a cancel reaction.
     *
     * @param game  the game instance
     * @param event the pass cancel priority event
     * @throws IllegalStateException if the game is not currently in a cancel window
     *                               or if the player does not have priority
     */
    public void handlePassCancelPriority(Game game, PassCancelPriorityEvent event) {
        GameView gameView = game.view();
        if (gameView.currentWindow() != GameWindow.CANCEL_WINDOW) {
            throw new IllegalStateException("Game is not in CANCEL_WINDOW");
        }
        Optional<UUID> currentPriority = gameView.priorityPlayerId();
        if (currentPriority.isPresent() && !currentPriority.get().equals(event.playerId())) {
            throw new IllegalStateException("Player " + event.playerId() + " does not have cancel priority");
        }
        gameView.passCancelPriority();
    }

    /**
     * Handles unified asynchronous minion region transitions (moving a minion to
     * {@link Region#TORPOR},
     * {@link Region#INCAPACITATED}, {@link Region#ASH_HEAP},
     * {@link Region#REMOVED}, or {@link Region#READY})
     * with cause attribution. Burning to {@link Region#ASH_HEAP} or
     * {@link Region#REMOVED} schedules
     * attached equipment and retainers to burn asynchronously ahead of subsequent
     * game-state checks
     * and resets transient in-play attributes, whereas {@link Region#TORPOR} and
     * {@link Region#INCAPACITATED} relocate and lock the minion while preserving
     * attachments.
     *
     * @param game  the game instance, must not be null
     * @param event the change minion region event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleChangeMinionRegion(Game game, ChangeMinionRegionEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleChangeMinionRegion")
                .argument("event", event)
                .enter();

        View minionView = game.views()
                .filter(v -> event.minionId().equals(v.id()))
                .findFirst()
                .orElse(null);
        if (minionView == null) {
            context.leave();
            return;
        }
        Region currentRegion = minionView.optionalEnum(Attributes.REGION, Region.class, null);
        Region targetRegion = event.targetRegion();
        if (currentRegion == targetRegion
                || currentRegion == Region.ASH_HEAP
                || currentRegion == Region.REMOVED) {
            context.leave();
            return;
        }
        // [LSJ 20060409]: If an ally (or Imbued converted to Zombie Ally by Pressing Flesh) would
        // be sent to torpor, it burns instead.
        if (targetRegion == Region.TORPOR
                && (minionView.optionalCard().map(Card::isAlly).orElse(false)
                || minionView.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false))) {
            targetRegion = Region.ASH_HEAP;
        }
        // Potio Martyrium (101425) [LSJ 20100205] [ANK 20181024]: if attached Gargoyle is burned
        // or sent to torpor in combat, it burns instead and deals 3 agg to opposing minion & retainers.
        if ((targetRegion == Region.TORPOR || targetRegion == Region.ASH_HEAP)
                && CombatStateSupport.hasActivePotioMartyrium(game, minionView)) {
            CombatView activeCombat = game.view().currentCombat()
                    .filter(c -> c.isCombatant(minionView.id()))
                    .orElse(null);
            if (activeCombat != null) {
                if (targetRegion == Region.TORPOR) {
                    targetRegion = Region.ASH_HEAP;
                }
                CombatStateSupport.triggerPotioMartyriumIfApplicable(activeCombat, minionView);
            }
        }
        if ((targetRegion == Region.TORPOR || targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED)
                && "200582".equals(minionView.optionalString(Attributes.CARD_ID).orElse(null))
                && !minionView.isContested()) {
            CombatView activeCombat = game.view().currentCombat()
                    .filter(c -> c.isCombatant(minionView.id()))
                    .orElse(null);
            if (activeCombat != null) {
                if (targetRegion == Region.TORPOR) {
                    targetRegion = Region.ASH_HEAP;
                }
                grantHectorTrelaneCombatPoolIfApplicable(game, activeCombat, minionView);
            } else if (targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED) {
                grantHectorTrelaneAmaranthPoolIfApplicable(game, minionView);
            }
        }
        if ((currentRegion == Region.READY || currentRegion == Region.TORPOR)
                && targetRegion != Region.READY
                && targetRegion != Region.TORPOR
                && targetRegion != Region.REMOVED
                && "201306".equals(minionView.optionalString(Attributes.CARD_ID).orElse(null))) {
            // Sonja Blue (201306): "If Sonja leaves play, remove her from the game." [LSJ 20070829-2]
            targetRegion = Region.REMOVED;
        }
        if (targetRegion == Region.READY && minionView.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0) {
            context.leave();
            return;
        }

        UUID ownerId = minionView.ownerId();
        UUID previousControllerId = minionView.controllerId();
        PlayerView ownerPlayer = game.view().player(ownerId);
        PlayerView previousController = game.view().player(previousControllerId);

        if (targetRegion == Region.ASH_HEAP && minionView.interceptBurnReplacement(targetRegion)) {
            context.leave();
            return;
        }
        // The Name Forgotten (101263) [LSJ 20050611]: remove victim from game & purge all same-name copies.
        if (targetRegion == Region.ASH_HEAP && View.hasActiveNameForgottenAttached(game, minionView)) {
            targetRegion = Region.REMOVED;
            View.purgeSameNameCopiesForNameForgotten(game, minionView);
        }
        if (targetRegion == Region.ASH_HEAP
                && net.vekn.vtes.effects.standard.ActionModifierReactionHelpers
                .maybeInterceptConsumeTheDead(game, minionView, "MINION_REGION")) {
            context.leave();
            return;
        }
        if (targetRegion == Region.ASH_HEAP && minionView.isInPlay()
                && !minionView.optionalBoolean(Attributes.KHAZAR_WRAITH_ALLY, false)) {
            net.vekn.vtes.effects.standard.ActionModifierReactionHelpers
                    .recordBurnedFromPlayForSpiritTracking(game, minionView);
        }
        if ((targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED) && minionView.isInPlay()) {
            boolean wasVampire = CardRequirements.isVampire().test(game, minionView);
            int cap = minionView.integerValue(Attributes.CAPACITY, 0).value();
            // Rubicon (101657) [LSJ 20020429]: record killer vampire when a non-Red List vampire is burned.
            if (targetRegion == Region.ASH_HEAP
                    && wasVampire
                    && previousControllerId != null
                    && !CardRequirements.isRedList().test(game, minionView)) {
                UUID killerId = game.view().currentCombat()
                        .filter(c -> c.isCombatant(minionView.id()))
                        .map(c -> c.opposingMinionId(minionView.id()))
                        .or(() -> game.view().currentAction()
                                .filter(a -> game.view().currentReferendum().isEmpty())
                                .map(ActionView::actingMinionId))
                        .orElse(null);
                if (killerId != null && !killerId.equals(minionView.id()) && game.hasView(killerId)
                        && CardRequirements.isVampire().test(game, game.getView(killerId))) {
                    PlayerView victimCtrl = game.view().player(previousControllerId);
                    if (victimCtrl != null) {
                        String existing = victimCtrl.optionalString(Attributes.BURNED_NON_RED_LIST_VAMP_SINCE_LAST_TURN).orElse("");
                        String tok = killerId.toString();
                        if (existing.isBlank()) {
                            victimCtrl.set(Attributes.BURNED_NON_RED_LIST_VAMP_SINCE_LAST_TURN, tok);
                        } else if (!java.util.Arrays.asList(existing.split(",")).contains(tok)) {
                            victimCtrl.set(Attributes.BURNED_NON_RED_LIST_VAMP_SINCE_LAST_TURN, existing + "," + tok);
                        }
                    }
                }
            }
            if (game.view().currentReferendum().isEmpty()) {
                game.view().currentAction().ifPresent(activeAction -> {
                    activeAction.set(Attributes.BURNED_MINION_ID, minionView.id());
                    if (previousControllerId != null) {
                        activeAction.set(Attributes.BURNED_MINION_CONTROLLER, previousControllerId);
                    }
                    activeAction.set(Attributes.BURNED_MINION_CAPACITY, cap);
                    activeAction.set(Attributes.BURNED_MINION_IS_VAMPIRE, wasVampire);
                    activeAction.set(Attributes.BURNED_BY_MINION, activeAction.actingMinionId());
                });
            }
            game.view().currentCombat().ifPresent(activeCombat -> {
                if (activeCombat.isCombatant(minionView.id())) {
                    activeCombat.set(Attributes.BURNED_MINION_ID, minionView.id());
                    if (previousControllerId != null) {
                        activeCombat.set(Attributes.BURNED_MINION_CONTROLLER, previousControllerId);
                    }
                    activeCombat.set(Attributes.BURNED_MINION_CAPACITY, cap);
                    activeCombat.set(Attributes.BURNED_MINION_IS_VAMPIRE, wasVampire);
                    activeCombat.set(Attributes.BURNED_BY_MINION, activeCombat.opposingMinionId(minionView.id()));
                }
            });
        }
        if (currentRegion == Region.READY && targetRegion != Region.READY) {
            game.view().currentAction()
                    .filter(act -> minionView.id().equals(act.actingMinionId()))
                    .ifPresent(act -> act.set(Attributes.ACTOR_LEFT_READY_DURING_ACTION, true));
        }
        if (currentRegion == Region.READY && !minionView.isContested() && targetRegion != Region.READY) {
            if (targetRegion == Region.TORPOR
                    || targetRegion == Region.ASH_HEAP
                    || targetRegion == Region.REMOVED) {
                net.vekn.vtes.cards.library.master.MasterShard4StubHelpersL
                        .recordLeadershipVacuumOpportunity(game, minionView);
            }
            dispatchTriggersNow(game,
                    TriggerContext.minionLeaveReady(minionView.id(), targetRegion, previousControllerId));
        }

        if (targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED) {
            boolean wasMinion = CardRequirements.isMinion().test(game, minionView);
            boolean wasVampire = CardRequirements.isVampire().test(game, minionView);
            targetRegion = maybeExilePreyBurnedMinionForCharigger(
                    game, previousControllerId, wasMinion, targetRegion);
            TriggerContext burnContext = buildCardBurnedContext(
                    game, minionView, previousControllerId, targetRegion, wasMinion, wasVampire);
            List<Trigger> selfBurnTriggers = game.view().matchingTriggers(burnContext).stream()
                    .filter(t -> minionView.id().equals(t.sourceId()) && t.definition().matchSubject())
                    .toList();
            if (targetRegion == Region.ASH_HEAP) {
                net.vekn.vtes.cards.library.action.ActionShard2StubHelpersD
                        .reattachDeathPactOnHostBurnIfApplicable(game, minionView);
            }
            View reattachCharnas = targetRegion == Region.ASH_HEAP
                    ? maybeDetachAndPromptCharnasReattach(game, minionView)
                    : null;
            List<View> attachedLeafFirst = new ArrayList<>();
            collectAttachedLeafFirst(minionView, attachedLeafFirst);
            for (int i = attachedLeafFirst.size() - 1; i >= 0; i--) {
                View attached = attachedLeafFirst.get(i);
                Region attachedRegion = attached.optionalEnum(Attributes.REGION, Region.class, null);
                if (attachedRegion == Region.ASH_HEAP || attachedRegion == Region.REMOVED) {
                    continue;
                }
                if (reattachCharnas != null && attached.id().equals(reattachCharnas.id())) {
                    continue;
                }
                boolean alreadyQueued = game.queue().stream()
                        .anyMatch(queued -> queued instanceof BurnPermanentEvent burnEvent
                                && burnEvent.permanentId().equals(attached.id()));
                if (!alreadyQueued) {
                    Region attachedTarget = resolveAttachedBurnRegion(game, attached, targetRegion);
                    game.queue().pushFirst(Events.burnPermanent(attached.id(), attachedTarget));
                }
            }

            for (View stale : List.copyOf(minionView.attachedViews())) {
                minionView.detachView(stale);
            }
            minionView.attachedTo().ifPresent(host -> host.detachView(minionView));
            minionView.revokeProvidedGameActions();

            if (minionView.optionalBoolean(Attributes.LOCKED, false)) {
                minionView.set(Attributes.LOCKED, false);
            }
            if (minionView.optionalInteger(Attributes.BLOOD, 0) != 0) {
                minionView.set(Attributes.BLOOD, 0);
            }
            if (minionView.optionalInteger(Attributes.LIFE).filter(life -> life != 0).isPresent()) {
                minionView.set(Attributes.LIFE, 0);
            }
            if (ownerId != null && !ownerId.equals(previousControllerId)) {
                minionView.set(Attributes.CONTROLLER, ownerId);
            }

            if (targetRegion == Region.ASH_HEAP
                    && wasVampire
                    && (currentRegion == Region.READY
                    || currentRegion == Region.TORPOR
                    || currentRegion == Region.INCAPACITATED)) {
                minionView.set(Attributes.BURNED_FROM_PLAY, true);
            }
            if (minionView.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) != 0) {
                minionView.set(Attributes.HOSTAGE_COUNTERS, (String) null);
            }
            clearTransientMinionAttributes(minionView);
            if (wasVampire && currentRegion == Region.READY) {
                markCodeOfSamielUnlockEligible(game, minionView);
            }
            minionView.moveTo(targetRegion);
            dispatchCardBurnedTriggers(game, minionView.id(), selfBurnTriggers, burnContext);
            reconcileAffectedPlayers(ownerPlayer, previousController);
            enqueueCheckGameState(game);
            context.leave();
            return;
        }

        Region previousRegion = minionView.optionalEnum(Attributes.REGION, Region.class, null);
        minionView.moveTo(targetRegion);
        if (targetRegion == Region.TORPOR || targetRegion == Region.INCAPACITATED) {
            minionView.set(Attributes.LOCKED, true);
        }
        if (targetRegion == Region.TORPOR && previousRegion != Region.TORPOR) {
            if (CardRequirements.isVampire().test(game, minionView)) {
                markCodeOfSamielUnlockEligible(game, minionView);
            }
            game.queue().push(new TriggerEvent(TriggerContext.of(TriggerType.MINION_ENTER_TORPOR, minionView.id())));
        }
        if (previousRegion == Region.TORPOR && targetRegion != Region.TORPOR) {
            for (View attached : List.copyOf(minionView.attachedViews())) {
                if (attached.isInPlay()
                        && "101251".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))) {
                    StandardGameActions.burnPermanentToAshHeap(game, attached);
                }
            }
        }
        reconcileAffectedPlayers(ownerPlayer, previousController);
        context.leave();
    }

    private static void collectAttachedLeafFirst(View host, List<View> collected) {
        for (View attached : List.copyOf(host.attachedViews())) {
            collectAttachedLeafFirst(attached, collected);
            collected.add(attached);
        }
    }

    private static Region resolveAttachedBurnRegion(Game game, View attached, Region hostTargetRegion) {
        if (hostTargetRegion != Region.REMOVED) {
            return Region.ASH_HEAP;
        }
        boolean controlledByOusted = game.view().player(attached.controllerId()).isOusted();
        return controlledByOusted ? Region.REMOVED : Region.ASH_HEAP;
    }

    private static void reconcileAffectedPlayers(PlayerView ownerPlayer, PlayerView controllerPlayer) {
        if (ownerPlayer != null) {
            ownerPlayer.reconcile();
        }
        if (controllerPlayer != null && (ownerPlayer == null || !controllerPlayer.id().equals(ownerPlayer.id()))) {
            controllerPlayer.reconcile();
        }
    }

    /**
     * Marks a Salubri antitribu as eligible to unlock after the minion phase via
     * {@code Code of Samiel} ({@code 100372}) when it burns a ready vampire or sends a vampire to
     * torpor in combat or as a {@code (D)} action.
     */
    private static void markCodeOfSamielUnlockEligible(Game game, View victim) {
        if (game == null || victim == null) {
            return;
        }
        View credit = null;
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat != null && combat.isCombatant(victim.id())) {
            View opp = victim.id().equals(combat.actingMinionId())
                    ? combat.defendingMinion()
                    : combat.actingMinion();
            if (opp != null && opp.isInPlay() && !opp.isAnyContested()
                    && CardRequirements.hasClan(Clan.SALUBRI_ANTITRIBU).test(game, opp)) {
                credit = opp;
            }
        } else {
            ActionView act = game.view().currentAction().orElse(null);
            if (act != null && act.isDirected() && !victim.id().equals(act.actingMinionId())) {
                View actor = act.actingMinion();
                if (actor != null && actor.isInPlay() && !actor.isAnyContested()
                        && CardRequirements.hasClan(Clan.SALUBRI_ANTITRIBU).test(game, actor)) {
                    credit = actor;
                }
            }
        }
        if (credit != null) {
            credit.set(Attributes.CODE_OF_SAMIEL_UNLOCK_ELIGIBLE, true);
        }
    }

    /**
     * Handles initializing a game by resetting opening influence transfers,
     * shuffling libraries
     * and crypts, setting starting pool, initial hand size, victory points, master
     * actions,
     * drawing initial uncontrolled crypt cards, and queuing initial draws.
     *
     * @param game  the game instance
     * @param event the game initialization event
     */
    public void handleGameInit(Game game, GameInitEvent event) {
        game.reconcile();
        game.view().set(Attributes.NEXT_INFLUENCE_TRANSFERS, game.view().initialInfluenceTransfers());
        game.view().players().forEach(p -> {
            p.shuffle(p.library());
            p.shuffle(p.crypt());
            p.set(Attributes.VICTORY_POINTS, 0);
            p.set(Attributes.POOL, Constants.STARTING_POOL);
            p.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);
            p.set(Attributes.MASTER_ACTIONS, Constants.MASTER_PHASE_ACTIONS);
            p.drawCryptCards(Constants.STARTING_UNCONTROLLED_SIZE);
            game.queue().push(Events.drawToHandsize(p.id()));
        });
        game.reconcile();
    }

    /**
     * Handles switching the game turn phase. If a target phase is specified,
     * switches to that phase;
     * otherwise advances the game to the next phase in the standard turn order.
     *
     * @param game  the game instance
     * @param event the switch phase event
     */
    public void handleSwitchPhase(Game game, SwitchPhaseEvent event) {
        GameView gameView = game.view();
        Phase previousPhase = gameView.phase();
        UUID activeBefore = gameView.optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (event.phase() != null) {
            gameView.setPhase(event.phase());
        } else {
            gameView.nextPhase();
        }
        if (previousPhase == Phase.MINION && gameView.phase() != Phase.MINION) {
            for (View v : game.views().toList()) {
                if (!v.isInPlay()) {
                    continue;
                }
                String expiry = v.optionalString(Attributes.SUMMON_SPIRIT_BEAST_EXPIRY).orElse(null);
                if (expiry == null || expiry.isBlank()) {
                    continue;
                }
                if ("CURRENT".equals(expiry)) {
                    v.set(Attributes.SUMMON_SPIRIT_BEAST_EXPIRY, (String) null);
                    StandardGameActions.burnPermanentToAshHeap(game, v);
                } else if (activeBefore != null && ("NEXT:" + activeBefore).equals(expiry)) {
                    v.set(Attributes.SUMMON_SPIRIT_BEAST_EXPIRY, (String) null);
                    StandardGameActions.burnPermanentToAshHeap(game, v);
                } else if (activeBefore != null && ("NEXT_AFTER:" + activeBefore).equals(expiry)) {
                    v.set(Attributes.SUMMON_SPIRIT_BEAST_EXPIRY, "NEXT:" + activeBefore);
                }
            }
        }
        if (gameView.phase() == Phase.MASTER) {
            UUID activeId = gameView.optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
            if (activeId != null) {
                game.views()
                        .filter(v -> activeId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalString(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE).isPresent())
                        .toList()
                        .forEach(v -> v.set(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE, (String) null));
            }
        }
    }

    /**
     * Handles the end of a player's turn, advancing to the next player's turn.
     *
     * @param game  the game instance
     * @param event the end of turn event
     */
    public void handleEndOfTurn(Game game, EndOfTurnEvent event) {
        game.views()
                .filter(v -> v.optionalBoolean(Attributes.GHOUL_MESSENGER_UNLOCK_EOT, false))
                .toList()
                .forEach(v -> {
                    v.set(Attributes.GHOUL_MESSENGER_UNLOCK_EOT, (String) null);
                    if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        v.set(Attributes.LOCKED, false);
                    }
                });
        UUID endingPlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        game.view().nextTurn();
        if (endingPlayerId != null) {
            dispatchTriggersNow(game, TriggerContext.of(TriggerType.TURN_END, endingPlayerId));
        }
    }

    /**
     * Handles a trigger firing point by matching all currently active triggers in
     * VTES turn
     * order and pushing {@link ExecuteTriggerEvent}s onto the front of the event
     * queue so they
     * resolve completely before any subsequent events.
     *
     * @param game  the game instance, must not be null
     * @param event the trigger event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleTrigger(Game game, TriggerEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleTrigger")
                .argument("event", event)
                .enter();
        List<Trigger> matched = game.view().matchingTriggers(event.context());
        for (int i = matched.size() - 1; i >= 0; i--) {
            game.queue().pushFirst(Events.executeTrigger(matched.get(i).id(), event.context()));
        }
        context.leave();
    }

    /**
     * Handles execution of a single matched trigger instance after re-validating
     * that the trigger
     * is still registered and that its live condition still evaluates to
     * {@code true}.
     *
     * @param game  the game instance, must not be null
     * @param event the execute-trigger event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleExecuteTrigger(Game game, ExecuteTriggerEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleExecuteTrigger")
                .argument("event", event)
                .enter();
        Optional<Trigger> opt = game.view().trigger(event.triggerId());
        if (opt.isPresent()) {
            Trigger trigger = opt.get();
            if (trigger.definition().condition().test(game, trigger)) {
                trigger.definition().effect().execute(game, trigger, event.context());
                List<PlayerView> currentPlayers = game.view().players();
                boolean anyPlayerAtZeroPool = currentPlayers != null && currentPlayers.stream()
                        .anyMatch(p -> !p.isOusted() && p.pool() <= 0);
                if (anyPlayerAtZeroPool) {
                    enqueueCheckGameState(game);
                }
            }
        }
        context.leave();
    }

    public static TriggerContext buildCardBurnedContext(
            Game game,
            View permanent,
            UUID previousControllerId,
            Region targetRegion,
            boolean wasMinion,
            boolean wasVampire) {
        Map<String, String> meta = new LinkedHashMap<>();
        if (wasMinion) {
            meta.put(TriggerContext.META_WAS_MINION, Boolean.TRUE.toString());
        }
        if (wasVampire) {
            meta.put(TriggerContext.META_WAS_VAMPIRE, Boolean.TRUE.toString());
        }
        Region fromRegion = permanent.optionalEnum(Attributes.REGION, Region.class, null);
        if (fromRegion != null) {
            meta.put(TriggerContext.META_FROM_REGION, fromRegion.name());
        }
        if (permanent.isAnyContested()) {
            meta.put(TriggerContext.META_WAS_CONTESTED, Boolean.TRUE.toString());
        }
        UUID combatOpponentId = game.view().currentCombat()
                .filter(c -> c.isCombatant(permanent.id()))
                .map(c -> c.opposingMinionId(permanent.id()))
                .orElse(null);
        if (combatOpponentId != null) {
            meta.put(TriggerContext.META_COMBAT_OPPONENT_ID, combatOpponentId.toString());
        }
        UUID burnerId = combatOpponentId != null
                ? combatOpponentId
                : (game.view().currentReferendum().isEmpty()
                ? game.view().currentAction().map(ActionView::actingMinionId).orElse(null)
                : null);
        if (burnerId != null) {
            meta.put(TriggerContext.META_BURNER_ID, burnerId.toString());
        }
        boolean hadContract = permanent.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && v.optionalCard().map(c -> c.hasSubtype("Contract")).orElse(false));
        if (hadContract) {
            meta.put(TriggerContext.META_HAD_CONTRACT, Boolean.TRUE.toString());
        }
        Title title = permanent.enumValue(Attributes.TITLE, Title.class, null).value();
        if (title != null) {
            int titleVotes = permanent.optionalBoolean(Attributes.CONTESTED_TITLE, false) ? 0 : title.votes();
            meta.put(TriggerContext.META_TITLE_VOTES, Integer.toString(titleVotes));
        }
        return TriggerContext.cardBurned(permanent.id(), previousControllerId, targetRegion, meta);
    }

    public static void dispatchCardBurnedTriggers(
            Game game,
            UUID burnedId,
            List<Trigger> selfBurnTriggers,
            TriggerContext burnContext) {
        UUID prevBurnCtrlId = burnContext.previousControllerId().orElse(null);
        if (burnContext.wasVampire()
                && burnContext.toRegion().orElse(null) == Region.ASH_HEAP
                && prevBurnCtrlId != null
                && game.hasView(prevBurnCtrlId)) {
            PlayerView prevCtrl = game.view().player(prevBurnCtrlId);
            net.vekn.vtes.cards.crypt.CryptCardHelpers.appendUuidToCsv(
                    prevCtrl,
                    net.vekn.vtes.cards.crypt.CryptCardsAmToAz.AUGUSTUS_BURNED_VAMPIRES,
                    burnedId);
        }
        for (Trigger selfTrigger : selfBurnTriggers) {
            if (selfTrigger.definition().condition().test(game, selfTrigger)) {
                selfTrigger.definition().effect().execute(game, selfTrigger, burnContext);
            }
        }
        for (Trigger trigger : game.view().matchingTriggers(burnContext)) {
            if (burnedId.equals(trigger.sourceId())) {
                continue;
            }
            game.view().trigger(trigger.id())
                    .filter(t -> t.definition().condition().test(game, t))
                    .ifPresent(t -> t.definition().effect().execute(game, t, burnContext));
        }
    }

    /**
     * Dispatches all matching active triggers synchronously for {@code context}.
     *
     * @param game    current game instance
     * @param context trigger context to dispatch
     */
    public static void dispatchTriggersNow(Game game, TriggerContext context) {
        for (Trigger trigger : game.view().matchingTriggers(context)) {
            game.view().trigger(trigger.id())
                    .filter(t -> t.definition().condition().test(game, t))
                    .ifPresent(t -> t.definition().effect().execute(game, t, context));
        }
    }

    private static void dispatchSourceTriggersNow(Game game, UUID sourceId, TriggerContext context) {
        for (Trigger trigger : game.view().matchingTriggers(context)) {
            if (!sourceId.equals(trigger.sourceId())) {
                continue;
            }
            game.view().trigger(trigger.id())
                    .filter(t -> t.definition().condition().test(game, t))
                    .ifPresent(t -> t.definition().effect().execute(game, t, context));
        }
    }

    /**
     * Handles declaring a ready unlocked minion as blocking the active minion
     * action.
     *
     * @param game  the game instance, must not be null
     * @param event the declare block event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclareBlock(Game game, DeclareBlockEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclareBlock")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleDeclareBlock");
        action.declareBlock(event.playerId(), event.minionId());
        game.view().recordActionStatusLog(
                event.playerId(),
                event.minionId(),
                "block_declared",
                "Block declared",
                "intercept " + action.intercept() + " vs stealth " + action.stealth());
        context.leave();
    }

    /**
     * Handles withdrawing the currently declared blocking minion from blocking.
     *
     * @param game  the game instance, must not be null
     * @param event the cease block event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleCeaseBlock(Game game, CeaseBlockEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleCeaseBlock")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleCeaseBlock");
        UUID blockerId = action.blockingMinionId().orElse(null);
        action.ceaseBlock(event.playerId());
        game.view().recordActionStatusLog(
                event.playerId(),
                blockerId,
                "block_ceased",
                "Block ceased",
                null);
        context.leave();
    }

    /**
     * Handles declining to block on behalf of the current defending player.
     *
     * @param game  the game instance, must not be null
     * @param event the decline blocks event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclineBlocks(Game game, DeclineBlocksEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclineBlocks")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleDeclineBlocks");
        action.declineBlocks(event.playerId());
        game.view().recordActionStatusLog(
                event.playerId(),
                null,
                "blocks_declined",
                "Blocks declined",
                null);
        context.leave();
    }

    /**
     * Handles the acting player declaring the active minion action blocked.
     *
     * @param game  the game instance, must not be null
     * @param event the declare blocked event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclareBlocked(Game game, DeclareBlockedEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclareBlocked")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleDeclareBlocked");
        UUID blockerId = action.blockingMinionId().orElse(null);
        UUID blockerPlayerId = action.currentBlockingPlayerId().orElse(event.playerId());
        action.declareBlocked(event.playerId());
        if (action.outcome().filter(o -> o == net.vekn.vtes.enums.ActionOutcome.BLOCKED).isPresent()) {
            game.view().recordActionStatusLog(
                    blockerPlayerId,
                    blockerId,
                    "block_succeeded",
                    "Block succeeded",
                    "intercept " + action.intercept() + " vs stealth " + action.stealth());
        }
        context.leave();
    }

    /**
     * Handles passing action impulse between the acting player and the current
     * blocking player.
     *
     * @param game  the game instance, must not be null
     * @param event the pass action impulse event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handlePassActionImpulse(Game game, PassActionImpulseEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handlePassActionImpulse")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handlePassActionImpulse");
        action.passImpulse(event.playerId());
        context.leave();
    }

    /**
     * Handles resolving an active minion action that has transitioned into
     * {@link ActionState#RESOLVING}: executes the action's own resolver (on
     * {@link ActionOutcome#SUCCESSFUL} only, suspending in
     * {@link ActionState#IN_COMBAT}
     * if enter-combat opens combat), opens combat via
     * {@link CombatView#createFromAction}
     * and suspends in {@link ActionState#IN_COMBAT} on
     * {@link ActionOutcome#BLOCKED},
     * runs matching deferred resolution effects from attached
     * {@link ActionEffectView}s in
     * {@link Attributes#INDEX} order for non-combat resolution, moves played cards
     * still in
     * {@link Region#AS_IS_PLAYED} to {@link Region#ASH_HEAP} (leaving
     * {@link Region#IN_PLAY}
     * cards intact), removes action and effect entities safely, clears
     * {@link Attributes#CURRENT_ACTION}, and restores
     * {@link GameWindow#MINION_PHASE_ACTION}
     * when the current window is {@link GameWindow#ACTION_DECLARATION} or
     * {@link GameWindow#REACTION_WINDOW}. Idempotent if the action is absent or not
     * resolving.
     *
     * @param game  the game instance, must not be null
     * @param event the resolve action event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleResolveAction(Game game, ResolveActionEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleResolveAction")
                .argument("event", event)
                .enter();
        Optional<ActionView> optionalAction = game.views()
                .filter(v -> event.actionId().equals(v.id()))
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .findFirst();
        if (optionalAction.isEmpty()) {
            context.leave();
            return;
        }
        ActionView action = optionalAction.get();
        if (action.optionalBoolean("resumeEnterResolvingAfterPayCost", false)) {
            action.resumeAfterPoliticalActionCostPayment();
            context.leave();
            return;
        }
        if (action.state() != ActionState.RESOLVING) {
            context.leave();
            return;
        }

        ActionOutcome outcome = action.outcome().orElse(ActionOutcome.FAILED);
        UUID actionId = action.id();
        UUID actingMinionId = action.actingMinionId();
        UUID blockingMinionId = action.blockingMinionId().orElse(null);
        List<ActionEffectView> effects = List.copyOf(action.attachedEffects());
        List<UUID> playedCardIds = new ArrayList<>();
        action.sourceCardId().ifPresent(playedCardIds::add);
        for (ActionEffectView effectView : effects) {
            effectView.optionalId(Attributes.SOURCE_CARD).ifPresent(playedCardIds::add);
        }

        StandardGameActions.applyPreResolutionEffects(game, action, effects);
        for (ActionEffectView effectView : effects) {
            if (!effectView.definition().preResolutionEffects().isEmpty()
                    && !effectView.optionalBoolean("preResolutionApplied", false)) {
                effectView.set("preResolutionApplied", true);
                for (var preConsumer : effectView.definition().preResolutionEffects()) {
                    preConsumer.accept(game, action, effectView);
                }
            }
        }

        if (outcome == ActionOutcome.SUCCESSFUL) {
            if (!action.optionalBoolean("actionBodyResolved", false)) {
                boolean equipmentProviderDetached = action.optionalBoolean("requireProviderAttachedToActor", false)
                        && action.sourceCard()
                        .map(src -> !src.isInPlay()
                                || src.isAnyContested()
                                || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, src)
                                || !src.attachedToId().map(action.actingMinionId()::equals).orElse(false))
                        .orElse(true);
                if (equipmentProviderDetached) {
                    action.set(Attributes.COST_FIZZLED, true);
                }
            }
            if (!action.optionalBoolean(Attributes.COST_PAID, false)
                    && !action.optionalBoolean(Attributes.COST_FIZZLED, false)) {
                CardCostCalculator.PaymentStatus status = CardCostCalculator.openOrAutoPayForAction(game, action);
                if (status == CardCostCalculator.PaymentStatus.AWAITING_PAYMENT) {
                    context.leave();
                    return;
                }
            }
            if (!action.optionalBoolean(Attributes.COST_FIZZLED, false)) {
                if (!action.optionalBoolean(Attributes.POST_ACTION_DONE, false)) {
                    if (!action.optionalBoolean("actionBodyResolved", false)) {
                        if (applySoundOfBreakingOathReplacementIfApplicable(game, action)) {
                            action.set("actionBodyResolved", true);
                        } else {
                            action.definition().resolve(game, action);
                            if (action.state() == ActionState.IN_COMBAT
                                    || game.view().currentGameAction().isPresent()) {
                                context.leave();
                                return;
                            }
                            action.set("actionBodyResolved", true);
                        }
                    }
                    // Strix [STR] (101887) [ANK 20200221]: after the bleed resolves (burning no pool
                    // and still granting the Edge), enter combat with the acting minion BEFORE POST_ACTION.
                    UUID strixReactorId = action.optionalId(Attributes.STRIX_COMBAT_REACTOR).orElse(null);
                    if (strixReactorId != null) {
                        action.set(Attributes.STRIX_COMBAT_REACTOR, (UUID) null);
                        UUID strixActorId = action.actingMinionId();
                        if (game.hasView(strixReactorId) && game.hasView(strixActorId)
                                && game.getView(strixReactorId).optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && game.getView(strixActorId).optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                            CombatView.createFromAction(game, action, strixReactorId, strixActorId, false);
                            context.leave();
                            return;
                        }
                    }
                    if (!action.optionalBoolean("successfulArchetypesApplied", false)) {
                        action.set("successfulArchetypesApplied", true);
                        StandardGameActions.applySuccessfulActionArchetypes(game, action, effects);
                        if (game.view().currentGameAction().isPresent()) {
                            // Optional archetype prompt opened (e.g. Perfectionist [ANK 20210309-3]);
                            // pause before POST_ACTION so [ANK 20190113] holds after prompt resolves.
                            context.leave();
                            return;
                        }
                    }
                    if (action.actionKind() == ActionKind.HUNT) {
                        View huntActor = action.actingMinion();
                        if (!huntActor.isContested()
                                && huntActor.integerValue(Attributes.SKIP_UNLOCK_AFTER_HUNT, 0).value() > 0) {
                            huntActor.set(Attributes.SKIP_NEXT_UNLOCK, true);
                        }
                        if (action.optionalString(Attributes.CARD_ID).isPresent()) {
                            // [RBK action-card-or-card-in-play]: special hunt action cards are non-repeatable.
                            recordProhibitedActionThisTurn(action);
                        }
                    }
                    StandardGameActions.burnLoupOnSuccessfulToreadorAction(game, action);
                    if (StandardGameActions.maybePromptFeverPitchAttach(game, action, effects)) {
                        context.leave();
                        return;
                    }
                    if (openPostActionWindowIfApplicable(game, game.view(), action)) {
                        context.leave();
                        return;
                    }
                }
            } else {
                StandardGameActions.burnLoupOnSuccessfulToreadorAction(game, action);
                if (!action.optionalBoolean("canceledBeforeResolution", false)
                        || action.optionalBoolean(Attributes.POST_BLOCK_DONE, false)) {
                    recordProhibitedActionThisTurn(action);
                }
                if (!action.optionalBoolean("canceledBeforeResolution", false)
                        && !action.optionalBoolean(Attributes.POST_ACTION_DONE, false)
                        && openPostActionWindowIfApplicable(game, game.view(), action)) {
                    context.leave();
                    return;
                }
            }
        }
        if (outcome == ActionOutcome.FAILED) {
            if (action.optionalBoolean("failedByEffect", false)) {
                ActionKind kind = action.actionKind();
                boolean isDefaultHunt = kind == ActionKind.HUNT
                        && action.optionalString(Attributes.CARD_ID).isEmpty();
                boolean nraExempt = isDefaultHunt
                        || kind == ActionKind.RESCUE
                        || kind == ActionKind.DIABLERIE;
                if (!nraExempt
                        && (!action.optionalBoolean("canceledBeforeResolution", false)
                        || action.optionalBoolean(Attributes.POST_BLOCK_DONE, false))) {
                    recordProhibitedActionThisTurn(action);
                }
            }
            if (!action.optionalBoolean("canceledBeforeResolution", false)
                    && !action.optionalBoolean(Attributes.POST_ACTION_DONE, false)
                    && openPostActionWindowIfApplicable(game, game.view(), action)) {
                context.leave();
                return;
            }
        }

        if (outcome == ActionOutcome.BLOCKED
                && blockingMinionId != null
                && !action.optionalBoolean(Attributes.POST_BLOCK_DONE, false)
                && !action.optionalBoolean(Attributes.POST_ACTION_DONE, false)) {
            View blocker = game.getView(blockingMinionId);
            // Aelswith, The Irresistible (201735): "When an action Aelswith attempts is blocked,
            // the blocking minion's controller burns 1 pool before any other card or effect can be used."
            // [ANK 20220116] — must fire BEFORE ACTION_BLOCKED modifier window opens, idempotently.
            View actorForAelswith = action.actingMinion();
            if (!action.optionalBoolean("aelswithPoolBurned", false)
                    && !actorForAelswith.isContested()
                    && "201735".equals(actorForAelswith.optionalString(Attributes.CARD_ID).orElse(null))
                    && blocker.isInPlay()
                    && !blocker.isContested()) {
                action.set("aelswithPoolBurned", true);
                PlayerView aelswithBlockerCtrl = game.view().player(blocker.controllerId());
                StandardGameActions.payPool(game, aelswithBlockerCtrl, 1);
                if (aelswithBlockerCtrl != null && aelswithBlockerCtrl.pool() <= 0) {
                    handleCheckGameState(game, Events.checkGameState());
                }
            }
            // Iris Bennett (200641): "If an older vampire blocks Iris, their controller can look
            // at your hand before block resolution." — must fire BEFORE ACTION_BLOCKED window & lock.
            if (!action.optionalBoolean("irisBennettRevealed", false)
                    && !actorForAelswith.isContested()
                    && "200641".equals(actorForAelswith.optionalString(Attributes.CARD_ID).orElse(null))
                    && CardRequirements.isVampire().test(game, blocker)
                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                    > actorForAelswith.integerValue(Attributes.CAPACITY, 0).value()) {
                action.set("irisBennettRevealed", true);
                UUID blockerCtrlId = blocker.controllerId();
                UUID irisCtrlId = actorForAelswith.controllerId();
                action.set(net.vekn.vtes.cards.crypt.CryptCardsHtoI.IRIS_HAND_REVEALED_TO, blockerCtrlId);
                actorForAelswith.set(Attributes.PRIVATE_PEEK_VIEWER, blockerCtrlId);
                actorForAelswith.set(Attributes.PRIVATE_PEEK_HAND_TARGET, irisCtrlId);
            }
            // Marialena (201677): if Marialena is blocked, she burns 1 blood before block resolution
            // (applies even in torpor per [LSJ 20011022]).
            if (!action.optionalBoolean("marialenaBlockedBurned", false)
                    && actorForAelswith != null
                    && !actorForAelswith.isContested()
                    && (actorForAelswith.region() == Region.READY || actorForAelswith.region() == Region.TORPOR)
                    && "201677".equals(actorForAelswith.optionalString(Attributes.CARD_ID).orElse(null))) {
                action.set("marialenaBlockedBurned", true);
                if (actorForAelswith.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    StandardGameActions.payBlood(actorForAelswith, 1);
                }
            }
            // Phantasmagoria [PRE] (102358): burn 1 blood or life BEFORE block resolution
            // (before ACTION_BLOCKED window so Change of Target / Crypt's Sons cannot bypass it).
            if (!action.optionalBoolean(Attributes.PHANTASMAGORIA_PRE_BLOCK_BURNED, false)
                    && actorForAelswith != null
                    && actorForAelswith.isInPlay()) {
                long phantSupCount = actorForAelswith.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                                && "102358".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        att.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                        .count();
                if (phantSupCount > 0) {
                    action.set(Attributes.PHANTASMAGORIA_PRE_BLOCK_BURNED, true);
                    for (long i = 0; i < phantSupCount; i++) {
                        if (actorForAelswith.isInPlay()) {
                            net.vekn.vtes.cards.library.LibraryCardSupport.burnBloodOrLife(
                                    game, actorForAelswith, 1);
                        }
                    }
                    game.handleAllEvents();
                }
            }
            // Spleen, Georgio Gutterpunk (201311): if Spleen is blocked by an older vampire, he burns
            // 1 blood before block resolution — must fire BEFORE ACTION_BLOCKED modifier window & blocker lock.
            if (!action.optionalBoolean(Attributes.SPLEEN_PRE_BLOCK_BURNED, false)
                    && actorForAelswith != null
                    && !actorForAelswith.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, actorForAelswith)
                    && (actorForAelswith.region() == Region.READY || actorForAelswith.region() == Region.TORPOR)
                    && "201311".equals(actorForAelswith.optionalString(Attributes.CARD_ID).orElse(null))
                    && CardRequirements.isVampire().test(game, blocker)
                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                    > actorForAelswith.integerValue(Attributes.CAPACITY, 0).value()) {
                action.set(Attributes.SPLEEN_PRE_BLOCK_BURNED, true);
                if (actorForAelswith.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    StandardGameActions.payBlood(actorForAelswith, 1);
                }
            }
            for (ActionEffectView eff : List.copyOf(action.attachedEffects())) {
                if (!eff.definition().preCombatBlockedEffects().isEmpty()
                        && !eff.optionalBoolean("preCombatBlockedApplied", false)) {
                    eff.set("preCombatBlockedApplied", true);
                    for (var consumer : eff.definition().preCombatBlockedEffects()) {
                        consumer.accept(game, action, eff);
                    }
                }
            }
            if (game.view().currentGameAction().isPresent()) {
                context.leave();
                return;
            }
            if (action.outcome().orElse(null) != ActionOutcome.BLOCKED
                    || action.optionalBoolean(Attributes.POST_ACTION_DONE, false)) {
                context.leave();
                return;
            }
            net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                    .burnContinuedAmbulanceOnReblock(game, action);
            net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                    .applyBansheeIronwailPreBlockBurn(game, action, blocker);
            ActionView.burnUnlicensedTaxicabIfBlockedByPrinceOrArchbishop(game, action, blocker);
            ActionView.applyAchingBeautyIfBlocked(game, action, blocker);
            boolean millicentBurned = action.optionalBoolean("millicentBurned", false)
                    || ActionView.applyMillicentSmithIfBlocked(game, action);
            // [ANK 20220116] [LSJ 20091125]: Action-level "if blocked" effects (e.g., Swarm,
            // Ghoul Messenger) apply before the ACTION_BLOCKED modifier/use window opens.
            if (!millicentBurned && !action.optionalBoolean("actionDefOnBlockedDone", false)) {
                action.set("actionDefOnBlockedDone", true);
                action.definition().onBlocked(game, action, blocker);
                if (game.view().currentGameAction().isPresent()) {
                    context.leave();
                    return;
                }
            }
            if (action.optionalBoolean(Attributes.SOWING_DISSENSION_CANCEL_COMBAT, false)) {
                action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                if (actingMinionId != null && game.hasView(actingMinionId)) {
                    game.getView(actingMinionId).set(Attributes.LOCKED, false);
                }
            }
            if (!millicentBurned && openActionBlockedModifierWindowIfApplicable(game, action)) {
                context.leave();
                return;
            }
            // [RBK resolve-the-action]: If the acting minion left ready before block resolution
            // (e.g., Revelation of Despair [ser] burned a 1-life ally's last life, or Millicent Smith
            // burned the acting vampire), the action ends without entering combat.
            UUID preResolveCombatActorId = action.optionalId(Attributes.IARA_REDIRECT_COMBAT)
                    .or(() -> action.optionalId(Attributes.SLAVE_INTERCEPTOR))
                    .orElse(actingMinionId);
            Region expectedActorRegion = action.definition().requiredActorRegion() != null
                    ? action.definition().requiredActorRegion()
                    : Region.READY;
            boolean actorReadyBeforeLock = !millicentBurned
                    && preResolveCombatActorId != null
                    && game.hasView(preResolveCombatActorId)
                    && game.getView(preResolveCombatActorId)
                    .optionalEnum(Attributes.REGION, Region.class, null) == expectedActorRegion;
            if (!actorReadyBeforeLock) {
                action.set(Attributes.POST_BLOCK_DONE, true);
            } else {
                boolean effectSkipsBlockerLock = action.optionalBoolean(Attributes.SKIPS_BLOCKER_LOCK_ON_BLOCK, false)
                        || action.attachedEffects().stream()
                        .anyMatch(eff -> eff.definition().skipsBlockerLock(game, action, eff));
                boolean wasAlreadyLocked = blocker.optionalBoolean(Attributes.LOCKED, false);
                if (!effectSkipsBlockerLock
                        && !net.vekn.vtes.effects.ActionModifier.shouldSkipBlockerLock(game, action, blocker)) {
                    blocker.set(Attributes.LOCKED, true);
                    if (!wasAlreadyLocked) {
                        action.set(Attributes.BLOCKER_LOCKED_BY_BLOCK, true);
                    }
                }
                dispatchTriggersNow(game, TriggerContext.blockSucceeded(action.id(), blocker.id()));
                StandardGameActions.applyBlockedActionArchetypes(game, action, blocker);
                // Tears, The Dark Pierrot (201351): if blocked attempting a bleed or political action,
                // burns 1 blood before combat begins (if any).
                if (!action.optionalBoolean(Attributes.TEARS_BLOCKED_BURNED, false)
                        && actorForAelswith != null
                        && !actorForAelswith.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, actorForAelswith)
                        && (actorForAelswith.region() == Region.READY || actorForAelswith.region() == Region.TORPOR)
                        && "201351".equals(actorForAelswith.optionalString(Attributes.CARD_ID).orElse(null))
                        && (action.actionKind() == ActionKind.BLEED || action.actionKind() == ActionKind.POLITICAL)) {
                    action.set(Attributes.TEARS_BLOCKED_BURNED, true);
                    if (actorForAelswith.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(actorForAelswith, 1);
                    }
                }
                UUID framingRedirectId = applyTheFramingOnBlocked(game, action, actorForAelswith, blocker);
                UUID combatActorId = framingRedirectId != null
                        ? framingRedirectId
                        : action.optionalId(Attributes.IARA_REDIRECT_COMBAT)
                        .or(() -> action.optionalId(Attributes.SLAVE_INTERCEPTOR))
                        .orElse(actingMinionId);
                boolean actorStillReady = game.getView(combatActorId)
                        .optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                PlayerView blockerController = game.view().player(blocker.controllerId());
                boolean blockerStillReady = blocker.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && blockerController != null
                        && !blockerController.isOusted();
                if (action.definition().skipsCombatOnBlock()
                        || action.optionalBoolean(Attributes.SKIP_COMBAT_ON_BLOCK, false)) {
                    if (StandardGameActions.handleBlockedSelfRescue(game, action, blocker)) {
                        context.leave();
                        return;
                    }
                    action.set(Attributes.POST_BLOCK_DONE, true);
                } else if (!actorStillReady || !blockerStillReady) {
                    action.set(Attributes.POST_BLOCK_DONE, true);
                } else {
                    context.info("Action blocked; combat begins between "
                            + combatActorId
                            + " and "
                            + blockingMinionId);
                    // Kamiri wa Itherero (200749): if an ally blocks Kamiri and combat occurs,
                    // burn the ally at the end of the action.
                    if (!actorForAelswith.isContested()
                            && ("200749".equals(actorForAelswith.optionalString(Attributes.CARD_ID).orElse(null))
                            || "200749".equals(actorForAelswith.optionalString(Attributes.MERGED_CARD_ID).orElse(null)))
                            && CardRequirements.isAlly().test(game, blocker)) {
                        action.set(Attributes.KAMIRI_BURN_BLOCKING_ALLY, blocker.id());
                    }
                    CombatView.createFromAction(game, action, combatActorId, blockingMinionId, true);
                    context.leave();
                    return;
                }
            }
        }
        if (action.optionalBoolean(Attributes.BLOOD_BROTHER_AMBUSH_ACTIVE, false)) {
            // [LSJ 20010806-2]: Blood Brother Ambush immediately starts combat with the temporary ally;
            // no other modifiers can be played afterwards.
            action.set(Attributes.ACTION_STEP, ActionState.RESOLVING);
        }
        if (outcome == ActionOutcome.BLOCKED
                && openPostActionWindowIfApplicable(game, game.view(), action)) {
            context.leave();
            return;
        }

        for (ActionEffectView effectView : effects) {
            for (ActionResolutionEffect resolutionEffect : effectView.definition().resolutionEffects()) {
                if (resolutionEffect.timing().matches(outcome)) {
                    resolutionEffect.effect().accept(game, action, effectView);
                }
            }
        }
        applyForceOfWillResolutionDamage(game, action);
        burnEnrageSuperiorAfterAction(game, action);
        net.vekn.vtes.cards.crypt.CryptCardsG.lockRecordedYoungerFailedBlockers(game, action);
        action.optionalId(Attributes.KAMIRI_BURN_BLOCKING_ALLY)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .ifPresent(ally -> handleBurnPermanent(game, Events.burnPermanent(ally.id(), Region.ASH_HEAP)));
        applySpiderBlockedEndOfActionBurn(game, action, outcome);
        if (outcome == ActionOutcome.SUCCESSFUL) {
            View successfulActor = action.actingMinion();
            if (successfulActor != null && successfulActor.isInPlay()) {
                successfulActor.set(Attributes.PERFORMED_SUCCESSFUL_ACTION_THIS_TURN, true);
            }
            StandardGameActions.burnLoupOnSuccessfulToreadorAction(game, action);
            dispatchTriggersNow(game, TriggerContext.actionResolved(action.id(), outcome));
            // Trophy: Diablerie (102029) [LSJ 20050222]: burn all copies on acting vampire at end of successful diablerie.
            if (action.optionalBoolean("trophyDiablerieTriggered", false)) {
                View diabActor = action.actingMinion();
                diabActor.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && "102029".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                        .toList()
                        .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
            }
            // Tower of London (102001): after ANY Methuselah's successful [nec] action, controller may lock for +1 pool.
            if (!action.optionalBoolean("towerOfLondonPrompted", false)
                    && net.vekn.vtes.effects.ActionModifier.actionRequiresDiscipline(
                    game, action, net.vekn.vtes.cards.Disciplines.NECROMANCY)
                    && game.gameActionDefinitions().findById("102001:lock_pool").isPresent()) {
                action.set("towerOfLondonPrompted", true);
                game.views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                && "102001".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .findFirst()
                        .ifPresent(tower -> {
                            PlayerView towerCtrl = game.view().player(tower.controllerId());
                            if (towerCtrl != null && !towerCtrl.isOusted()) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, "102001:lock_pool", towerCtrl.id(), tower.id(), null);
                            }
                        });
            }
            // [ANK 20220507]: If a directed action burned a Red List minion outside combat, offer Trophy search.
            UUID burnedId = action.optionalId(Attributes.BURNED_MINION_ID).orElse(null);
            UUID killerId = action.optionalId(Attributes.BURNED_BY_MINION).orElse(null);
            if (burnedId != null && killerId != null && game.hasView(burnedId) && game.hasView(killerId)) {
                View burned = game.getView(burnedId);
                View killer = game.getView(killerId);
                if (burned.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && killer.isInPlay()) {
                    StandardGameActions.openRedListTrophySearchIfApplicable(game, killer, burned);
                }
            }
        }
        if (outcome == ActionOutcome.SUCCESSFUL
                && action.optionalBoolean(Attributes.WARSAW_STATION_UNLOCK, false)) {
            View actor = action.actingMinion();
            if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && CardRequirements.isVampire().and(CardRequirements.hasClan(Clan.NOSFERATU)).test(game, actor)) {
                actor.set(Attributes.LOCKED, false);
            }
        }
        checkVicissitudePoisoningBurn(game);
        applyAllyShard1EndOfActionHooks(game, action, outcome);
        if (action.optionalBoolean("zhengaNeedsHandReplace", false)) {
            action.set("zhengaNeedsHandReplace", (String) null);
            game.queue().push(Events.drawToHandsize(action.actingPlayerId()));
        }

        for (UUID sourceId : playedCardIds) {
            movePlayedCardToAshHeap(game, game.getView(sourceId));
        }

        View recycleActor = action.actingMinion();
        if (recycleActor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !recycleActor.isContested()
                && recycleActor.optionalBoolean(Attributes.RECYCLE_PLAYED_ACTION_TO_LIBRARY, false)) {
            action.optionalId(Attributes.SOURCE_CARD)
                    .map(game::getView)
                    .filter(card -> card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                    .filter(card -> recycleActor.controllerId().equals(card.ownerId()))
                    .filter(card -> card.optionalCard()
                            .map(GameEventHandler::isRecyclableActionCard)
                            .orElse(false))
                    .ifPresent(card -> recycleActor.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, card.id()));
        }

        for (ActionEffectView effectView : effects) {
            UUID effectId = effectView.id();
            if (game.hasView(effectId)) {
                game.removeEntity(effectId);
            }
        }
        if (!action.optionalBoolean("canceledBeforeResolution", false)) {
            StandardGameActions.applyPostActionArchetypes(game, action);
            net.vekn.vtes.cards.library.master.MasterShard2StubHelpersD
                    .applyPostActionDanseMacabre(game, action);
            StandardGameActions.applyPostActionForwardMomentum(game, action, outcome);
            net.vekn.vtes.cards.library.action.ActionShard2StubHelpersC
                    .applyPostActionChainOfCommand(game, action, outcome);
            // Rumble (101661): if acting vampire is not ready at the end of the action (blocked or unblocked),
            // acting player burns 1 pool.
            if ("101661".equals(action.optionalCardId().orElse(null))) {
                View rumbleActor = action.actingMinion();
                PlayerView rumbleCtrl = action.actingPlayer();
                if (rumbleActor != null && rumbleCtrl != null && !rumbleCtrl.isOusted()
                        && rumbleActor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    StandardGameActions.payPool(game, rumbleCtrl, 1);
                    game.view().appendCurrentActionLogDetail("Rumble: acting vampire not ready, burned 1 pool");
                }
            }
            // Rise of the Fallen (101638): prey of each controller who burned corruption counters
            // during this action burns 1 pool after resolution.
            String corrPlayers = action.optionalString(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS).orElse("");
            if (!corrPlayers.isBlank()) {
                java.util.Set<String> burnedCtrlIds = java.util.Set.of(corrPlayers.split(","));
                game.views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                                && "101638".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && burnedCtrlIds.contains(String.valueOf(v.controllerId())))
                        .toList()
                        .forEach(rotf -> {
                            PlayerView prey = game.view().player(rotf.controllerId()).prey();
                            if (prey != null && !prey.isOusted()) {
                                StandardGameActions.payPool(game, prey, 1);
                                game.view().appendCurrentActionLogDetail(
                                        "Rise of the Fallen: prey burned 1 pool");
                            }
                        });
            }
        }
        StandardGameActions.applyPostActionCappadocianCrypt(game, action, outcome);
        boolean ilonkaEligibleBleed = outcome == ActionOutcome.SUCCESSFUL
                && action.actionKind() == ActionKind.BLEED
                && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1;
        UUID ilonkaVictimId = ilonkaEligibleBleed ? action.targetPlayerId().orElse(null) : null;
        UUID ilonkaActorPlayerId = ilonkaEligibleBleed ? action.actingPlayerId() : null;
        if (action.id().equals(game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).orElse(null))
                && game.view().optionalBoolean("queuedCombatAfterAction", false)) {
            if (outcome == ActionOutcome.FAILED) {
                // [LSJ 20090826]: If the action ends prematurely (e.g. Change of Target / Kiss of Ra),
                // a queued combat (Hedonism) does not occur.
                game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
                game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
                game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
                game.view().set("queuedCombatAfterAction", (String) null);
            } else if (launchAfterActionQueuedCombat(game, action)) {
                context.leave();
                return;
            }
        }
        if (game.hasView(actionId)) {
            action.set(Attributes.ACTION_STEP, ActionState.RESOLVED);
            game.removeEntity(actionId);
        }

        GameView gameView = game.view();
        if (Optional.of(actionId).equals(gameView.currentActionId())) {
            gameView.clearCurrentAction();
        }
        // Clear transient post-action ability flags once the action concludes
        game.views()
                .filter(v -> v.optionalInteger(net.vekn.vtes.cards.crypt.CryptCardsAmToAz.AMENOPHOBIS_SER_DRAW_COUNT, 0) > 0
                        || v.optionalBoolean(Attributes.AZRAEL_HUNT_REDIRECT_READY, false)
                        || v.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                        || v.optionalBoolean(Attributes.STANDALONE_AWAKE_MINION, false))
                .toList()
                .forEach(v -> {
                    if (v.optionalInteger(net.vekn.vtes.cards.crypt.CryptCardsAmToAz.AMENOPHOBIS_SER_DRAW_COUNT, 0) > 0) {
                        v.set(net.vekn.vtes.cards.crypt.CryptCardsAmToAz.AMENOPHOBIS_SER_DRAW_COUNT, (String) null);
                    }
                    if (v.optionalBoolean(Attributes.AZRAEL_HUNT_REDIRECT_READY, false)) {
                        v.set(Attributes.AZRAEL_HUNT_REDIRECT_READY, (String) null);
                    }
                    if (v.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
                        v.set(Attributes.TREATED_AS_MORTAL_ALLY, (String) null);
                    }
                    if (v.optionalBoolean(Attributes.STANDALONE_AWAKE_MINION, false)) {
                        v.set(Attributes.STANDALONE_AWAKE_MINION, (String) null);
                    }
                });
        GameWindow currentWindow = gameView.currentWindow();
        if (gameView.currentReferendumId().isEmpty()
                && (currentWindow == GameWindow.ACTION_DECLARATION
                || currentWindow == GameWindow.REACTION_WINDOW
                || currentWindow == GameWindow.POST_ACTION
                || currentWindow == GameWindow.REFERENDUM_TERMS
                || currentWindow == GameWindow.REFERENDUM_PRE_POLLING
                || currentWindow == GameWindow.REFERENDUM_POLLING
                || currentWindow == GameWindow.REFERENDUM_POST)) {
            gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
        }
        StandardGameActions.launchQueuedCombatIfPresent(game);
        if (ilonkaEligibleBleed) {
            if (game.view().currentGameAction().isEmpty()) {
                StandardGameActions.maybePromptIlonkaBleedResponse(game, ilonkaVictimId, ilonkaActorPlayerId);
            } else if (ilonkaVictimId != null && ilonkaActorPlayerId != null) {
                gameView.set(Attributes.ILONKA_PENDING_VICTIM_PLAYER, ilonkaVictimId);
                gameView.set(Attributes.ILONKA_PENDING_ACTOR_PLAYER, ilonkaActorPlayerId);
            }
        }
        returnSpiritMarionetteMinions(game, action);
        releaseDelayedActionReplacements(game);
        maybeOpenPendingDiscardDown(game);
        enqueueCheckGameState(game);
        context.leave();
    }

    /**
     * Handles resolving an active referendum that has transitioned into
     * {@link ReferendumState#RESOLVING}: finalizes cancellation when
     * {@link ReferendumOutcome#CANCELLED}, or tallies effective votes (including
     * the Priscus 3-vote block), determines {@link ReferendumOutcome#PASSED} vs.
     * {@link ReferendumOutcome#FAILED} and {@link Attributes#PASSED_BY}, invokes
     * the definition's resolution handler, opens
     * {@link ReferendumState#POST_REFERENDUM} (or cleans up immediately if the
     * calling
     * player was already ousted), and enqueues {@link CheckGameStateEvent}.
     * Idempotent if the referendum entity is missing or not in
     * {@link ReferendumState#RESOLVING}.
     *
     * @param game  the game instance, must not be null
     * @param event the resolve referendum event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleResolveReferendum(Game game, ResolveReferendumEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleResolveReferendum")
                .argument("event", event)
                .enter();
        Optional<ReferendumView> optionalReferendum = game.views()
                .filter(v -> event.referendumId().equals(v.id()))
                .filter(ReferendumView.class::isInstance)
                .map(ReferendumView.class::cast)
                .findFirst();
        if (optionalReferendum.isEmpty()) {
            context.leave();
            return;
        }
        ReferendumView referendum = optionalReferendum.get();
        if (referendum.state() != ReferendumState.RESOLVING) {
            context.leave();
            return;
        }

        if (referendum.outcome().orElse(null) == ReferendumOutcome.CANCELLED) {
            referendum.definition().resolveCancelled(game, referendum);
            dispatchTriggersNow(game, TriggerContext.referendumResolved(
                    referendum.id(), ReferendumOutcome.CANCELLED, false));
            game.view().appendActionLogDetail(referendum.resolveLogTargetId(), "Referendum cancelled");
            referendum.finishCancelledAndCleanup();
            maybeOpenPendingDiscardDown(game);
            enqueueCheckGameState(game);
            context.leave();
            return;
        }

        boolean forcedFailed = referendum.outcome().orElse(null) == ReferendumOutcome.FAILED;
        boolean autoPassed = !forcedFailed && referendum.optionalBoolean(Attributes.AUTO_PASSED, false);
        int votesFor = referendum.effectiveVotesFor();
        int votesAgainst = referendum.effectiveVotesAgainst();
        ReferendumOutcome outcome = forcedFailed
                ? ReferendumOutcome.FAILED
                : (autoPassed || votesFor > votesAgainst
                ? ReferendumOutcome.PASSED
                : ReferendumOutcome.FAILED);
        int passedBy = forcedFailed || autoPassed
                ? 0
                : (outcome == ReferendumOutcome.PASSED ? (votesFor - votesAgainst) : 0);

        referendum.set(Attributes.REFERENDUM_OUTCOME, outcome);
        referendum.set(Attributes.PASSED_BY, passedBy);
        game.view().appendActionLogDetail(
                referendum.resolveLogTargetId(),
                autoPassed
                        ? "Referendum passed automatically"
                        : ((outcome == ReferendumOutcome.PASSED ? "Referendum passed" : "Referendum failed")
                        + " (" + votesFor + " for, " + votesAgainst + " against)"));

        dispatchTriggersNow(game, TriggerContext.referendumPreResolve(
                referendum.id(), outcome, !forcedFailed && !autoPassed));
        List<ActionEffectView> tallyEffects = referendum.action()
                .map(ActionView::attachedEffects)
                .map(List::copyOf)
                .orElse(List.of());
        for (ActionEffectView effectView : tallyEffects) {
            for (ReferendumEffectConsumer consumer : effectView.definition().referendumTallyEffects()) {
                consumer.accept(game, referendum, effectView);
            }
        }
        if (referendum.action().isEmpty()) {
            for (String[] entry : referendum.standaloneEffectEntries()) {
                game.actionEffectDefinitions().findById(entry[0]).ifPresent(def -> {
                    for (ReferendumEffectConsumer consumer : def.referendumTallyEffects()) {
                        consumer.accept(game, referendum, null);
                    }
                });
            }
        }
        if (outcome == ReferendumOutcome.PASSED) {
            java.util.Map<UUID, Integer> poolBeforePass = new java.util.HashMap<>();
            List<PlayerView> allRefPlayers = game.view().players();
            if (allRefPlayers != null) {
                for (PlayerView pv : allRefPlayers) {
                    poolBeforePass.put(pv.id(), pv.pool());
                }
            }
            referendum.set("resolvingPassed", true);
            try {
                referendum.definition().resolvePassed(game, referendum);
            } finally {
                referendum.set("resolvingPassed", (String) null);
            }
            if (allRefPlayers != null) {
                for (PlayerView pv : allRefPlayers) {
                    int before = poolBeforePass.getOrDefault(pv.id(), pv.pool());
                    int netLoss = Math.max(0, before - pv.pool());
                    int recorded = referendum.referendumGrossPoolLoss(pv.id());
                    if (netLoss > recorded) {
                        referendum.recordReferendumGrossPoolLoss(pv.id(), netLoss - recorded);
                    }
                }
            }
        } else {
            referendum.definition().resolveFailed(game, referendum);
        }
        recordLastReferendumVotes(game, referendum);

        // Aura of Invincibility (100112) already attached before this referendum resolves:
        // add a counter on passed referendum called by host; on failed referendum, burn it and send host to torpor.
        referendum.callingMinionId()
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(caller -> caller.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isContested()
                                && "100112".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                        .toList()
                        .forEach(aura -> {
                            if (outcome == ReferendumOutcome.PASSED) {
                                aura.set(Attributes.COUNTERS, aura.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            } else if (outcome == ReferendumOutcome.FAILED) {
                                StandardGameActions.burnPermanentToAshHeap(game, aura);
                                if (caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                    caller.set(Attributes.REGION, Region.TORPOR);
                                    caller.set(Attributes.LOCKED, false);
                                }
                            }
                        }));

        // Apply state-based checks (including ousting from referendum pool loss and +6 pool for predator)
        // BEFORE referendumResolvedEffects (e.g. Treachery [LSJ 20090115-2]) and REFERENDUM_RESOLVED triggers.
        handleCheckGameState(game, Events.checkGameState());

        List<ActionEffectView> effects = referendum.action()
                .map(ActionView::attachedEffects)
                .map(List::copyOf)
                .orElse(List.of());
        for (ActionEffectView effectView : effects) {
            for (ReferendumEffectConsumer consumer : effectView.definition().referendumResolvedEffects()) {
                consumer.accept(game, referendum, effectView);
            }
            if (outcome == ReferendumOutcome.PASSED
                    && "101156".equals(effectView.optionalCardId().orElse(null))) {
                effectView.effectPlayerId().ifPresent(pid -> {
                    PlayerView p = game.view().player(pid);
                    p.set(Attributes.AUTO_PASS_NEXT_REFERENDUM,
                            p.optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM, 0) + 1);
                });
            }
        }
        if (referendum.action().isEmpty()) {
            for (String[] entry : referendum.standaloneEffectEntries()) {
                game.actionEffectDefinitions().findById(entry[0]).ifPresent(def -> {
                    for (ReferendumEffectConsumer consumer : def.referendumResolvedEffects()) {
                        consumer.accept(game, referendum, null);
                    }
                });
            }
        }
        StandardGameActions.applyReferendumArchetypes(game, referendum, outcome);
        handleCheckGameState(game, Events.checkGameState());
        dispatchTriggersNow(game, TriggerContext.referendumResolved(
                referendum.id(), outcome, !forcedFailed && !autoPassed));

        UUID callingPlayerId = referendum.callingPlayerId();
        UUID callingMinionId = referendum.callingMinionId().orElse(null);
        boolean callerActive = !referendum.callingPlayer().isOusted();
        if (callerActive && (!autoPassed || hasPlayablePostReferendumCard(game, referendum))) {
            referendum.enterPostReferendum();
        } else {
            referendum.completeAndCleanup();
        }
        if (outcome == ReferendumOutcome.PASSED) {
            StandardGameActions.openPrivilegedPositionIfApplicable(game, callingPlayerId, callingMinionId);
        }
        enqueueCheckGameState(game);
        context.leave();
    }

    private static void recordLastReferendumVotes(Game game, ReferendumView referendum) {
        Map<UUID, Integer> votesByVampire = new LinkedHashMap<>();
        for (ReferendumView.CastVote cv : referendum.castVotes()) {
            if ("EDGE".equalsIgnoreCase(cv.kind()) || cv.amount() <= 0 || cv.sourceId() == null || !game.hasView(cv.sourceId())) {
                continue;
            }
            View source = game.getView(cv.sourceId());
            if (CardRequirements.isVampire().test(game, source)) {
                votesByVampire.merge(cv.sourceId(), cv.amount(), Integer::sum);
            }
        }
        StringBuilder encoded = new StringBuilder();
        for (Map.Entry<UUID, Integer> entry : votesByVampire.entrySet()) {
            if (!encoded.isEmpty()) {
                encoded.append(',');
            }
            encoded.append(entry.getKey()).append(':').append(entry.getValue());
        }
        game.view().set(Attributes.LAST_REFERENDUM_TURN, game.view().turnNumber());
        game.view().set(Attributes.LAST_REFERENDUM_VOTES, encoded.isEmpty() ? null : encoded.toString());
    }

    /**
     * Handles casting votes in the currently active referendum during
     * {@link ReferendumState#POLLING}.
     *
     * @param game  the game instance, must not be null
     * @param event the cast votes event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleCastVotes(Game game, CastVotesEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleCastVotes")
                .argument("event", event)
                .enter();
        ReferendumView referendum = requireActiveReferendum(game, "handleCastVotes");
        referendum.castVotes(event.playerId(), event.sourceId(), event.side(), event.amount(), event.burnEdge());
        context.leave();
    }

    /**
     * Handles casting 1 Priscus sub-referendum ballot in the currently active
     * referendum during
     * {@link ReferendumState#POLLING}.
     *
     * @param game  the game instance, must not be null
     * @param event the cast ballot event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleCastBallot(Game game, CastBallotEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleCastBallot")
                .argument("event", event)
                .enter();
        ReferendumView referendum = requireActiveReferendum(game, "handleCastBallot");
        referendum.castBallot(event.playerId(), event.minionId(), event.side());
        context.leave();
    }

    /**
     * Handles passing referendum impulse in the currently active referendum.
     *
     * @param game  the game instance, must not be null
     * @param event the pass referendum impulse event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handlePassReferendumImpulse(Game game, PassReferendumImpulseEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handlePassReferendumImpulse")
                .argument("event", event)
                .enter();
        ReferendumView referendum = requireActiveReferendum(game, "handlePassReferendumImpulse");
        referendum.passImpulse(event.playerId());
        context.leave();
    }

    /**
     * Handles passing combat impulse in the currently active combat encounter.
     *
     * @param game  the game instance, must not be null
     * @param event the pass combat impulse event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handlePassCombatImpulse(Game game, PassCombatImpulseEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handlePassCombatImpulse")
                .argument("event", event)
                .enter();
        CombatView combat = requireActiveCombat(game, "handlePassCombatImpulse");
        combat.passImpulse(event.playerId());
        context.leave();
    }

    /**
     * Handles declaring a maneuver grant in the currently active combat encounter.
     *
     * @param game  the game instance, must not be null
     * @param event the declare maneuver event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclareManeuver(Game game, DeclareManeuverEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclareManeuver")
                .argument("event", event)
                .enter();
        CombatView combat = requireActiveCombat(game, "handleDeclareManeuver");
        combat.declareManeuver(event.playerId(), event.sourceId(), event.grantId(), event.targetRange());
        context.leave();
    }

    /**
     * Handles declaring a combat strike in the currently active combat encounter.
     *
     * @param game  the game instance, must not be null
     * @param event the choose strike event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleChooseStrike(Game game, ChooseStrikeEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleChooseStrike")
                .argument("event", event)
                .enter();
        CombatView combat = requireActiveCombat(game, "handleChooseStrike");
        combat.chooseStrike(
                event.playerId(),
                event.kind(),
                event.weaponCardId(),
                event.sourceCardId(),
                event.strikeDefinitionId(),
                event.firstStrike(),
                event.continueActionAfterCombat());
        context.leave();
    }

    /**
     * Handles applying a damage prevention grant in the currently active combat
     * encounter.
     *
     * @param game  the game instance, must not be null
     * @param event the prevent damage event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handlePreventDamage(Game game, PreventDamageEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handlePreventDamage")
                .argument("event", event)
                .enter();
        CombatView combat = requireActiveCombat(game, "handlePreventDamage");
        combat.preventDamage(event.playerId(), event.sourceId(), event.grantId(), event.packetId(), event.amount());
        context.leave();
    }

    /**
     * Handles declaring a press grant in the currently active combat encounter.
     *
     * @param game  the game instance, must not be null
     * @param event the declare press event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclarePress(Game game, DeclarePressEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclarePress")
                .argument("event", event)
                .enter();
        CombatView combat = requireActiveCombat(game, "handleDeclarePress");
        combat.declarePress(event.playerId(), event.sourceId(), event.grantId(), event.direction());
        context.leave();
    }

    /**
     * Handles {@link ResumeActionAfterCombatEvent} at the end of combat: removes
     * attached
     * {@link CombatEffectView}s and {@link CombatView}, clears
     * {@link Attributes#CURRENT_COMBAT},
     * and either resumes the suspended {@link ActionState#IN_COMBAT} parent
     * {@link ActionView}
     * in {@link ActionState#SELECT_BLOCKERS} (when
     * {@code continueActionAfterCombat} is set and the
     * acting minion remains ready and uncontested) or completes standard
     * post-action finalization
     * and card cleanup.
     *
     * @param game  the game instance, must not be null
     * @param event the resume-after-combat event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleResumeActionAfterCombat(Game game, ResumeActionAfterCombatEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleResumeActionAfterCombat")
                .argument("event", event)
                .enter();
        Optional<CombatView> optionalCombat = game.views()
                .filter(v -> event.combatId().equals(v.id()))
                .filter(CombatView.class::isInstance)
                .map(CombatView.class::cast)
                .findFirst();
        if (optionalCombat.isEmpty()) {
            context.leave();
            return;
        }
        CombatView combat = optionalCombat.get();
        boolean continueAction = combat.continueActionAfterCombat();
        boolean formOfMistContinuePending = combat.optionalBoolean(Attributes.FORM_OF_MIST_CONTINUE_PENDING, false);
        UUID amaranthBloodHuntDiableristId = combat.optionalId(Attributes.AMARANTH_BLOOD_HUNT_DIABLERIST)
                .orElse(null);
        UUID amaranthBloodHuntVictimId = combat.optionalId(Attributes.AMARANTH_BLOOD_HUNT_VICTIM)
                .orElse(null);
        UUID actingMinionId = combat.actingMinionId();
        UUID defendingMinionId = combat.defendingMinionId();
        if (amaranthBloodHuntDiableristId != null && game.hasView(amaranthBloodHuntDiableristId)) {
            View diableristView = game.getView(amaranthBloodHuntDiableristId);
            if ("200582".equals(diableristView.optionalString(Attributes.CARD_ID).orElse(null))
                    && !diableristView.isContested()) {
                UUID oppMinionId = combat.opposingMinionId(amaranthBloodHuntDiableristId);
                if (oppMinionId != null && game.hasView(oppMinionId)) {
                    diableristView.set(Attributes.HECTOR_AMARANTH_OPPONENT_PLAYER,
                            game.getView(oppMinionId).controllerId());
                }
            }
        }
        boolean marielPostCombatDamage = combat.optionalBoolean(Attributes.MARIEL_DAMAGE_AFTER_COMBAT, false);
        boolean amaranthResolved = amaranthBloodHuntDiableristId != null
                || combat.attachedEffects().stream()
                .anyMatch(e -> "100043".equals(e.optionalCardId().orElse(null)));
        UUID ariannePostCombatTarget = combat.optionalBoolean(Attributes.COMBAT_ENDED_BY_STRIKE, false)
                && combat.optionalInteger(
                net.vekn.vtes.cards.crypt.CryptCardsAmToAz.ARIANNE_STRIKE_ROUND, -1) == combat.round()
                ? combat.optionalId(net.vekn.vtes.cards.crypt.CryptCardsAmToAz.ARIANNE_POST_COMBAT_TARGET)
                .orElse(null)
                : null;
        UUID contractCardId = combat.optionalId(Attributes.CONTRACT_CARD_ID).orElse(null);
        UUID contractHunterId = combat.optionalId(Attributes.CONTRACT_HUNTER_ID).orElse(null);
        if (contractCardId != null && contractHunterId != null && game.hasView(contractHunterId)) {
            View hunter = game.getView(contractHunterId);
            UUID opponentId = contractHunterId.equals(actingMinionId) ? defendingMinionId : actingMinionId;
            boolean opponentNotReady = opponentId == null || !game.hasView(opponentId)
                    || game.getView(opponentId).optionalEnum(Attributes.REGION, Region.class, null) != Region.READY;
            if (hunter.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !hunter.isContested()
                    && opponentNotReady) {
                hunter.set(Attributes.PROVISION_SILSILA_CONTRACT_CARD, contractCardId);
            }
        }
        UUID parentActionId = event.actionId() != null
                ? event.actionId()
                : combat.parentActionId().orElse(null);

        if (parentActionId != null) {
            game.views()
                    .filter(v -> parentActionId.equals(v.id()))
                    .filter(ActionView.class::isInstance)
                    .map(ActionView.class::cast)
                    .findFirst()
                    .ifPresent(parentAction -> {
                        UUID parentActorId = parentAction.actingMinionId();
                        for (CombatEffectView effectView : combat.attachedEffects()) {
                            if (Optional.of(parentActorId).equals(effectView.subjectId())) {
                                effectView.sourceCardId()
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .ifPresent(card -> StandardGameActions
                                                .recordActionDisciplines(parentAction, card));
                            }
                        }
                        parentAction.definition().onPostCombat(game, combat, parentAction);
                    });
        }

        boolean legacyOfPowerTorpor = combat.optionalBoolean(Attributes.LEGACY_OF_POWER_TORPOR, false);
        for (CombatEffectView effectView : List.copyOf(combat.attachedEffects())) {
            if (game.hasView(effectView.id())) {
                game.removeEntity(effectView.id());
            }
        }
        boolean combatHadHandSizeEffect = combat.optionalBoolean("combatHadHandSizeEffect", false)
                || combat.hasCombatHandSizeEffect();
        if (game.hasView(combat.id())) {
            game.removeEntity(combat.id());
        }
        GameView gameView = game.view();
        if (Optional.of(combat.id()).equals(gameView.currentCombatId())) {
            gameView.clearCurrentCombat();
        }
        List<PlayerView> players = gameView.players();
        if (players != null) {
            for (PlayerView pv : players) {
                int narBonus = pv.optionalInteger(Attributes.NAR_SHEPTHA_HAND_BONUS, 0);
                if (narBonus > 0) {
                    pv.set(Attributes.NAR_SHEPTHA_HAND_BONUS, (String) null);
                    pv.set(Attributes.HAND_SIZE, Math.max(1, pv.optionalInteger(Attributes.HAND_SIZE, 7) - narBonus));
                }
            }
        }

        Optional<ActionView> optionalAction = parentActionId == null
                ? Optional.empty()
                : game.views()
                .filter(v -> parentActionId.equals(v.id()))
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .filter(a -> a.state() == ActionState.IN_COMBAT)
                .findFirst();

        // Burn temporary combat allies (Blood Brother Ambush 100195, Conscripted Statue [VIS] 100412)
        for (UUID combatantId : List.of(actingMinionId, defendingMinionId)) {
            if (combatantId != null && game.hasView(combatantId)) {
                View cView = game.getView(combatantId);
                if (cView.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)) {
                    cView.set(Attributes.TEMP_COMBAT_ALLY, (String) null);
                    cView.set(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, (String) null);
                    cView.set(Attributes.PLAY_AS_VAMPIRE_CAPACITY, (String) null);
                    if (cView.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                            && cView.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
                        StandardGameActions.burnPermanentToAshHeap(game, cView);
                    }
                }
            }
        }

        boolean hasQueuedCombat = gameView.optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()
                && gameView.optionalId(Attributes.QUEUED_COMBAT_DEFENDING).isPresent();
        // Legacy of Power (101088) [RTR 20020501] [LSJ 20021126]: send still-ready vampire
        // combatants to torpor only when combat finishes without a follow-up combat (e.g. Psyche!).
        if (legacyOfPowerTorpor && !hasQueuedCombat) {
            for (UUID cid : List.of(actingMinionId, defendingMinionId)) {
                if (cid != null && game.hasView(cid)) {
                    View cv = game.getView(cid);
                    if (CardRequirements.isVampire().test(game, cv)
                            && cv.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        cv.set(Attributes.REGION, Region.TORPOR);
                        cv.set(Attributes.LOCKED, false);
                    }
                }
            }
        }
        boolean effectiveMarielDamage = marielPostCombatDamage && !hasQueuedCombat;

        if (optionalAction.isEmpty()) {
            StandardGameActions.applyPostCombatArchetypes(game, actingMinionId, defendingMinionId, null);
            checkRedListTrophyAfterCombat(game, actingMinionId, defendingMinionId);
            if (gameView.currentWindow().isCombatWindow()) {
                gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
            }
            dispatchTriggersNow(game, TriggerContext.combatEnd(
                    actingMinionId, defendingMinionId, effectiveMarielDamage, amaranthResolved,
                    ariannePostCombatTarget));
            if (!hasQueuedCombat) {
                StandardGameActions.openFollowTheAlphaIfApplicable(game, actingMinionId, defendingMinionId, null);
            }
            if (combatHadHandSizeEffect && hasQueuedCombat && anyPlayerNeedsCombatHandAdjustment(game)) {
                // [LSJ 20030530]: Between combats (e.g. Psyche!), players adjust hand size
                // (Raptor redraw / Nar-Sheptha discard) before the next combat begins.
                gameView.set(Attributes.DEFERRED_QUEUED_COMBAT, true);
                gameView.set("deferredQueuedCombatActionId", (UUID) null);
                syncCombatHandSizes(game);
            } else {
                if (combatHadHandSizeEffect) {
                    syncCombatHandSizes(game);
                }
                StandardGameActions.launchQueuedCombatIfPresent(game);
            }
            startDeferredAmaranthBloodHuntIfNeeded(game, amaranthBloodHuntDiableristId, amaranthBloodHuntVictimId);
            enqueueCheckGameState(game);
            context.leave();
            return;
        }

        ActionView action = optionalAction.get();
        StandardGameActions.applyPostCombatArchetypes(game, actingMinionId, defendingMinionId, action);
        checkRedListTrophyAfterCombat(game, actingMinionId, defendingMinionId);
        dispatchTriggersNow(game, TriggerContext.combatEnd(
                actingMinionId, defendingMinionId, effectiveMarielDamage, amaranthResolved,
                ariannePostCombatTarget));
        if (!hasQueuedCombat && StandardGameActions.openFollowTheAlphaIfApplicable(
                game, actingMinionId, defendingMinionId, action)) {
            context.leave();
            return;
        }
        if (!hasQueuedCombat
                && !action.optionalBoolean(Attributes.ACTOR_LEFT_READY_DURING_ACTION, false)
                && net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .openAmbulanceContinuePromptIfApplicable(game, actingMinionId, defendingMinionId, action)) {
            context.leave();
            return;
        }
        if (game.view().optionalBoolean("queuedCombatAfterAction", false)) {
            // [ANK 20250613-2]: Hedonism / queued after-action combat cancels after-combat continuation.
            continueAction = false;
            formOfMistContinuePending = false;
        }
        if (!game.view().optionalBoolean("queuedCombatAfterAction", false) && hasQueuedCombat) {
            if (combatHadHandSizeEffect && anyPlayerNeedsCombatHandAdjustment(game)) {
                gameView.set(Attributes.DEFERRED_QUEUED_COMBAT, true);
                gameView.set("deferredQueuedCombatActionId", action.id());
                syncCombatHandSizes(game);
                context.leave();
                return;
            }
            if (StandardGameActions.launchQueuedCombatForActionIfPresent(game, action)) {
                context.leave();
                return;
            }
        }
        if (combatHadHandSizeEffect) {
            syncCombatHandSizes(game);
        }
        if (action.optionalBoolean("hedonismQueuedCombatRunning", false)) {
            action.set("hedonismQueuedCombatRunning", (String) null);
            for (ActionEffectView effectView : List.copyOf(action.attachedEffects())) {
                UUID effectId = effectView.id();
                if (game.hasView(effectId)) {
                    game.removeEntity(effectId);
                }
            }
            if (game.hasView(action.id())) {
                action.set(Attributes.ACTION_STEP, ActionState.RESOLVED);
                game.removeEntity(action.id());
            }
            if (Optional.of(action.id()).equals(gameView.currentActionId())) {
                gameView.clearCurrentAction();
            }
            GameWindow cw = gameView.currentWindow();
            if (cw.isCombatWindow() || cw == GameWindow.POST_ACTION) {
                gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
            }
            releaseDelayedActionReplacements(game);
            startDeferredAmaranthBloodHuntIfNeeded(game, amaranthBloodHuntDiableristId, amaranthBloodHuntVictimId);
            maybeOpenPendingDiscardDown(game);
            enqueueCheckGameState(game);
            context.leave();
            return;
        }
        View actingMinion = game.getView(actingMinionId);
        boolean actingReadyAndUncontested =
                actingMinion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !actingMinion.isContested()
                        && !action.optionalBoolean(Attributes.ACTOR_LEFT_READY_DURING_ACTION, false);

        if (action.optionalBoolean(Attributes.YAWP_COURT_IN_COMBAT, false)) {
            action.resumeAfterYawpCourt(actingReadyAndUncontested);
            context.leave();
            return;
        }

        if (continueAction && actingReadyAndUncontested
                && !action.optionalBoolean(Attributes.ENSCONCED_FAILED_COMBAT, false)) {
            boolean canFinishContinuation = true;
            // [LSJ 20070808-1]: If a blocked Action card left the ash heap (or limbo) during
            // combat (e.g., removed from game or shuffled back to library/hand), it cannot continue.
            if (action.sourceCardId().isPresent() && game.hasView(action.sourceCardId().get())) {
                View srcCard = game.getView(action.sourceCardId().get());
                boolean isActionCard = srcCard.optionalCard()
                        .map(c -> {
                            String t = c.get(Card.TYPE);
                            return t != null && t.contains("Action") && !t.contains("Action Modifier");
                        })
                        .orElse(false);
                Region srcReg = srcCard.optionalEnum(Attributes.REGION, Region.class, null);
                if (isActionCard && srcReg != Region.AS_IS_PLAYED && srcReg != Region.ASH_HEAP
                        && srcReg != Region.IN_PLAY) {
                    canFinishContinuation = false;
                }
            }
            if (canFinishContinuation && formOfMistContinuePending) {
                if (actingMinion.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    StandardGameActions.payBlood(actingMinion, 1);
                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                } else {
                    canFinishContinuation = false;
                }
            }
            if (canFinishContinuation) {
                UUID previousBlockerId = action.blockingMinionId().orElse(defendingMinionId);
                action.resumeSelectBlockersAfterCombat(previousBlockerId);
                context.leave();
                return;
            }
        }

        ActionOutcome outcome = action.outcome().orElse(ActionOutcome.FAILED);
        if (action.optionalBoolean(Attributes.ENSCONCED_FAILED_COMBAT, false)) {
            action.set(Attributes.ENSCONCED_FAILED_COMBAT, (String) null);
            ActionKind kind = action.actionKind();
            boolean isDefaultHunt = kind == ActionKind.HUNT
                    && action.optionalString(Attributes.CARD_ID).isEmpty();
            boolean nraExempt = isDefaultHunt
                    || kind == ActionKind.RESCUE
                    || kind == ActionKind.DIABLERIE;
            if (!nraExempt) {
                recordProhibitedActionThisTurn(action);
            }
        }
        if (outcome == ActionOutcome.BLOCKED && openPostBlockWindowIfApplicable(game, gameView, action)) {
            context.leave();
            return;
        }
        if ((outcome == ActionOutcome.BLOCKED
                || outcome == ActionOutcome.SUCCESSFUL
                || (outcome == ActionOutcome.FAILED && !action.optionalBoolean("canceledBeforeResolution", false)))
                && openPostActionWindowIfApplicable(game, gameView, action)) {
            context.leave();
            return;
        }
        List<ActionEffectView> effects = List.copyOf(action.attachedEffects());
        List<UUID> playedCardIds = new ArrayList<>();
        action.sourceCardId().ifPresent(playedCardIds::add);
        for (ActionEffectView effectView : effects) {
            effectView.optionalId(Attributes.SOURCE_CARD).ifPresent(playedCardIds::add);
        }

        for (ActionEffectView effectView : effects) {
            for (ActionResolutionEffect resolutionEffect : effectView.definition().resolutionEffects()) {
                if (resolutionEffect.timing().matches(outcome)) {
                    resolutionEffect.effect().accept(game, action, effectView);
                }
            }
        }
        applyForceOfWillResolutionDamage(game, action);
        burnEnrageSuperiorAfterAction(game, action);
        net.vekn.vtes.cards.crypt.CryptCardsG.lockRecordedYoungerFailedBlockers(game, action);
        action.optionalId(Attributes.KAMIRI_BURN_BLOCKING_ALLY)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .ifPresent(ally -> handleBurnPermanent(game, Events.burnPermanent(ally.id(), Region.ASH_HEAP)));
        applySpiderBlockedEndOfActionBurn(game, action, outcome);
        if (outcome == ActionOutcome.SUCCESSFUL) {
            View successfulActor = action.actingMinion();
            if (successfulActor != null && successfulActor.isInPlay()) {
                successfulActor.set(Attributes.PERFORMED_SUCCESSFUL_ACTION_THIS_TURN, true);
            }
            StandardGameActions.burnLoupOnSuccessfulToreadorAction(game, action);
            dispatchTriggersNow(game, TriggerContext.actionResolved(action.id(), outcome));
            // Trophy: Diablerie (102029) [LSJ 20050222]: burn all copies on acting vampire at end of successful diablerie.
            if (action.optionalBoolean("trophyDiablerieTriggered", false)) {
                View diabActor = action.actingMinion();
                diabActor.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && "102029".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                        .toList()
                        .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
            }
            // Tower of London (102001): after ANY Methuselah's successful [nec] action, controller may lock for +1 pool.
            if (!action.optionalBoolean("towerOfLondonPrompted", false)
                    && net.vekn.vtes.effects.ActionModifier.actionRequiresDiscipline(
                    game, action, net.vekn.vtes.cards.Disciplines.NECROMANCY)
                    && game.gameActionDefinitions().findById("102001:lock_pool").isPresent()) {
                action.set("towerOfLondonPrompted", true);
                game.views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                && "102001".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .findFirst()
                        .ifPresent(tower -> {
                            PlayerView towerCtrl = game.view().player(tower.controllerId());
                            if (towerCtrl != null && !towerCtrl.isOusted()) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, "102001:lock_pool", towerCtrl.id(), tower.id(), null);
                            }
                        });
            }
            // [ANK 20220507]: If a directed action burned a Red List minion outside combat, offer Trophy search.
            UUID burnedId = action.optionalId(Attributes.BURNED_MINION_ID).orElse(null);
            UUID killerId = action.optionalId(Attributes.BURNED_BY_MINION).orElse(null);
            if (burnedId != null && killerId != null && game.hasView(burnedId) && game.hasView(killerId)) {
                View burned = game.getView(burnedId);
                View killer = game.getView(killerId);
                if (burned.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && killer.isInPlay()) {
                    StandardGameActions.openRedListTrophySearchIfApplicable(game, killer, burned);
                }
            }
        }
        if (outcome == ActionOutcome.SUCCESSFUL
                && action.optionalBoolean(Attributes.WARSAW_STATION_UNLOCK, false)) {
            View actor = action.actingMinion();
            if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && CardRequirements.isVampire().and(CardRequirements.hasClan(Clan.NOSFERATU)).test(game, actor)) {
                actor.set(Attributes.LOCKED, false);
            }
        }
        checkVicissitudePoisoningBurn(game);
        applyAllyShard1EndOfActionHooks(game, action, outcome);
        if (action.optionalBoolean("zhengaNeedsHandReplace", false)) {
            action.set("zhengaNeedsHandReplace", (String) null);
            game.queue().push(Events.drawToHandsize(action.actingPlayerId()));
        }

        for (UUID sourceId : playedCardIds) {
            movePlayedCardToAshHeap(game, game.getView(sourceId));
        }

        View recycleActor = action.actingMinion();
        if (recycleActor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !recycleActor.isContested()
                && recycleActor.optionalBoolean(Attributes.RECYCLE_PLAYED_ACTION_TO_LIBRARY, false)) {
            action.optionalId(Attributes.SOURCE_CARD)
                    .map(game::getView)
                    .filter(card -> card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                    .filter(card -> recycleActor.controllerId().equals(card.ownerId()))
                    .filter(card -> card.optionalCard()
                            .map(GameEventHandler::isRecyclableActionCard)
                            .orElse(false))
                    .ifPresent(card -> recycleActor.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, card.id()));
        }

        for (ActionEffectView effectView : effects) {
            UUID effectId = effectView.id();
            if (game.hasView(effectId)) {
                game.removeEntity(effectId);
            }
        }
        if (!action.optionalBoolean("canceledBeforeResolution", false)) {
            StandardGameActions.applyPostActionArchetypes(game, action);
            net.vekn.vtes.cards.library.master.MasterShard2StubHelpersD
                    .applyPostActionDanseMacabre(game, action);
            net.vekn.vtes.cards.library.action.ActionShard2StubHelpersC
                    .applyPostActionChainOfCommand(game, action, outcome);
            // Rumble (101661): if acting vampire is not ready at the end of the action (blocked or unblocked),
            // acting player burns 1 pool.
            if ("101661".equals(action.optionalCardId().orElse(null))) {
                View rumbleActor = action.actingMinion();
                PlayerView rumbleCtrl = action.actingPlayer();
                if (rumbleActor != null && rumbleCtrl != null && !rumbleCtrl.isOusted()
                        && rumbleActor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    StandardGameActions.payPool(game, rumbleCtrl, 1);
                    game.view().appendCurrentActionLogDetail("Rumble: acting vampire not ready, burned 1 pool");
                }
            }
            // Rise of the Fallen (101638): prey of each controller who burned corruption counters
            // during this action burns 1 pool after resolution.
            String corrPlayers = action.optionalString(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS).orElse("");
            if (!corrPlayers.isBlank()) {
                java.util.Set<String> burnedCtrlIds = java.util.Set.of(corrPlayers.split(","));
                game.views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                                && "101638".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && burnedCtrlIds.contains(String.valueOf(v.controllerId())))
                        .toList()
                        .forEach(rotf -> {
                            PlayerView prey = game.view().player(rotf.controllerId()).prey();
                            if (prey != null && !prey.isOusted()) {
                                StandardGameActions.payPool(game, prey, 1);
                                game.view().appendCurrentActionLogDetail(
                                        "Rise of the Fallen: prey burned 1 pool");
                            }
                        });
            }
        }
        if (action.id().equals(game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).orElse(null))
                && game.view().optionalBoolean("queuedCombatAfterAction", false)) {
            if (outcome == ActionOutcome.FAILED) {
                game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
                game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
                game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
                game.view().set("queuedCombatAfterAction", (String) null);
            } else if (launchAfterActionQueuedCombat(game, action)) {
                context.leave();
                return;
            }
        }
        if (game.hasView(action.id())) {
            action.set(Attributes.ACTION_STEP, ActionState.RESOLVED);
            game.removeEntity(action.id());
        }
        if (Optional.of(action.id()).equals(gameView.currentActionId())) {
            gameView.clearCurrentAction();
        }
        game.views()
                .filter(v -> v.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                        || v.optionalBoolean(Attributes.STANDALONE_AWAKE_MINION, false))
                .toList()
                .forEach(v -> {
                    v.set(Attributes.TREATED_AS_MORTAL_ALLY, (String) null);
                    v.set(Attributes.STANDALONE_AWAKE_MINION, (String) null);
                });
        GameWindow currentWindow = gameView.currentWindow();
        if (currentWindow.isCombatWindow()
                || currentWindow == GameWindow.ACTION_DECLARATION
                || currentWindow == GameWindow.REACTION_WINDOW
                || currentWindow == GameWindow.POST_ACTION
                || currentWindow == GameWindow.REFERENDUM_TERMS
                || currentWindow == GameWindow.REFERENDUM_PRE_POLLING
                || currentWindow == GameWindow.REFERENDUM_POLLING
                || currentWindow == GameWindow.REFERENDUM_POST) {
            gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
        }
        StandardGameActions.launchQueuedCombatIfPresent(game);
        returnSpiritMarionetteMinions(game, action);
        releaseDelayedActionReplacements(game);
        startDeferredAmaranthBloodHuntIfNeeded(game, amaranthBloodHuntDiableristId, amaranthBloodHuntVictimId);
        maybeOpenPendingDiscardDown(game);
        enqueueCheckGameState(game);
        context.leave();
    }

    /**
     * Mandatory replacement for {@code Sound of a Breaking Oath [aus][dom]} ({@code 101837}):
     * if an action to steal the attached minion is successful, that minion is burned instead and
     * the acting minion takes 1 unpreventable normal damage (the action remains successful).
     */
    private static boolean applySoundOfBreakingOathReplacementIfApplicable(Game game, ActionView action) {
        if (game == null || action == null || !action.definition().stealsMinion()) {
            return false;
        }
        View target = action.targetMinion().orElse(null);
        if (target == null || !target.isInPlay() || target.isAnyContested()) {
            return false;
        }
        boolean hasOath = target.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && "101837".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!hasOath) {
            return false;
        }
        game.queue().push(Events.changeMinionRegion(target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        View actor = action.actingMinion();
        if (actor != null && actor.isInPlay() && !actor.isAnyContested()) {
            net.vekn.vtes.effects.standard.MinionActionResolvers.inflictNonCombatDamage(game, target, actor, 1, false);
        }
        game.view().appendCurrentActionLogDetail("Sound of a Breaking Oath: target burned instead of stolen; acting minion took 1 unpreventable damage");
        return true;
    }

    /**
     * Returns temporary control of minions stolen via {@code Spirit Marionette [OBE]} ({@code 101848})
     * at the end of the next action ({@code [RTR 20020501]}, {@code [LSJ 20030219]}), after all
     * post-resolution effects, skipping the action that originally applied Spirit Marionette.
     */
    private static void returnSpiritMarionetteMinions(Game game, ActionView finishedAction) {
        if (game == null) {
            return;
        }
        UUID finishedActionId = finishedAction != null ? finishedAction.id() : null;
        for (View v : game.views().toList()) {
            UUID returnToId = v.optionalId(Attributes.SPIRIT_MARIONETTE_RETURN_TO).orElse(null);
            if (returnToId == null) {
                continue;
            }
            // Do not return on the very action that cast Spirit Marionette [OBE].
            UUID castActionId = v.optionalId("spiritMarionetteCastActionId").orElse(null);
            if (finishedActionId != null && finishedActionId.equals(castActionId)) {
                v.set("spiritMarionetteCastActionId", (UUID) null);
                continue;
            }
            v.set(Attributes.SPIRIT_MARIONETTE_RETURN_TO, (UUID) null);
            v.set(Attributes.SPIRIT_MARIONETTE_STEALER, (UUID) null);
            v.set(Attributes.SPIRIT_MARIONETTE_MANDATORY_BLEED, (String) null);
            v.set("spiritMarionetteCastActionId", (UUID) null);
            if (v.isInPlay() && game.hasView(returnToId)) {
                PlayerView orig = game.view().player(returnToId);
                if (!orig.isOusted()) {
                    if (CardRequirements.isAlly().test(game, v)) {
                        net.vekn.vtes.effects.standard.MinionActionResolvers.transferAllyControl(game, v, orig);
                    } else {
                        net.vekn.vtes.cards.crypt.CryptCardHelpers.transferMinionControl(game, v, orig);
                    }
                }
            }
        }
    }

    private static void grantHectorTrelaneCombatPoolIfApplicable(Game game, CombatView combat, View hector) {
        if (combat == null || hector == null
                || !"200582".equals(hector.optionalString(Attributes.CARD_ID).orElse(null))
                || hector.isContested()
                || combat.optionalBoolean(Attributes.HECTOR_COMBAT_POOL_GRANTED, false)) {
            return;
        }
        UUID oppId = combat.opposingMinionId(hector.id());
        if (oppId == null || !game.hasView(oppId)) {
            return;
        }
        PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
        if (oppCtrl != null && !oppCtrl.isOusted()) {
            combat.set(Attributes.HECTOR_COMBAT_POOL_GRANTED, true);
            oppCtrl.set(Attributes.POOL, oppCtrl.pool() + 4);
        }
    }

    private static void grantHectorTrelaneAmaranthPoolIfApplicable(Game game, View hector) {
        if (hector == null
                || !"200582".equals(hector.optionalString(Attributes.CARD_ID).orElse(null))
                || hector.isContested()) {
            return;
        }
        UUID recordedOppPlayer = hector.optionalId(Attributes.HECTOR_AMARANTH_OPPONENT_PLAYER).orElse(null);
        if (recordedOppPlayer == null) {
            return;
        }
        boolean inBloodHunt = game.view().currentReferendum()
                .filter(ReferendumView::isBloodHunt)
                .filter(r -> r.callingMinionId().map(hector.id()::equals).orElse(false))
                .isPresent();
        if (!inBloodHunt) {
            return;
        }
        hector.set(Attributes.HECTOR_AMARANTH_OPPONENT_PLAYER, (UUID) null);
        PlayerView oppCtrl = game.view().player(recordedOppPlayer);
        if (oppCtrl != null && !oppCtrl.isOusted()) {
            oppCtrl.set(Attributes.POOL, oppCtrl.pool() + 4);
        }
    }

    private static void startDeferredAmaranthBloodHuntIfNeeded(Game game, UUID diableristId, UUID victimId) {
        Objects.requireNonNull(game, "game is null");
        if (diableristId == null) {
            return;
        }
        GameView gameView = game.view();
        if (gameView.currentCombat().isPresent() || gameView.currentReferendum().isPresent()) {
            return;
        }
        View diablerist = game.getView(diableristId);
        View victim = victimId != null ? game.getView(victimId) : null;
        if (diablerist.isInPlay() && !diablerist.isContested()) {
            StandardGameActions.startBloodHuntReferendum(game, diablerist, diablerist.controllerId(), victim);
        }
    }

    private static void releaseDelayedActionReplacements(Game game) {
        Objects.requireNonNull(game, "game is null");
        if (game.view().currentCombat().isPresent()) {
            // [LSJ 20001120]: Delayed action replacements (e.g. New Management) wait until all
            // combats from the action conclude.
            return;
        }
        resolveEndOfActionCombatEffects(game);
        for (PlayerView player : game.view().players()) {
            if (!player.isOusted()
                    && player.releaseDelayedActionReplacements() > 0
                    && player.hand().size() < player.effectiveHandSize()) {
                game.queue().push(Events.drawToHandsize(player.id()));
            }
        }
    }

    private static void resolveEndOfActionCombatEffects(Game game) {
        boolean changed = false;
        for (View v : game.views().toList()) {
            if (!game.hasView(v.id()) || !v.isInPlay()) {
                continue;
            }
            if (v.optionalBoolean(Attributes.COBRA_FANGS_BURN_AFTER_ACTION, false)) {
                v.set(Attributes.COBRA_FANGS_BURN_AFTER_ACTION, (String) null);
                StandardGameActions.burnPermanentToAshHeap(game, v);
                changed = true;
            }
            if (v.optionalBoolean(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, false)) {
                v.set(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, (String) null);
                v.set(Attributes.NON_CONTESTING, (String) null);
                v.moveTo(Region.REMOVED);
                changed = true;
            } else if (v.optionalBoolean(Attributes.CLEAVE_ENHANCED_WEAPON, false)) {
                v.set(Attributes.CLEAVE_ENHANCED_WEAPON, (String) null);
                if (!net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR.isCleaveBurnImmune(v)) {
                    StandardGameActions.burnPermanentToAshHeap(game, v);
                    changed = true;
                }
            }
        }
        if (changed) {
            game.reconcile();
        }
    }

    private static ActionView requireActiveAction(Game game, String operation) {
        TraceContext context = TraceContext.of(game, operation);
        return game.view().currentAction()
                .orElseThrow(() -> context.noSuchElement("No active minion action in game").build());
    }

    private static ReferendumView requireActiveReferendum(Game game, String operation) {
        TraceContext context = TraceContext.of(game, operation);
        return game.view().currentReferendum()
                .orElseThrow(() -> context.noSuchElement("No active referendum in game").build());
    }

    private static void checkRedListTrophyAfterCombat(Game game, UUID actingMinionId, UUID defendingMinionId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actingMinionId, "actingMinionId is null");
        Objects.requireNonNull(defendingMinionId, "defendingMinionId is null");
        View acting = game.getView(actingMinionId);
        View defending = game.getView(defendingMinionId);
        if (defending.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && acting.isInPlay()) {
            StandardGameActions.openRedListTrophySearchIfApplicable(game, acting, defending);
        } else if (acting.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && defending.isInPlay()) {
            StandardGameActions.openRedListTrophySearchIfApplicable(game, defending, acting);
        }
    }

    private static boolean openActionBlockedModifierWindowIfApplicable(Game game, ActionView action) {
        if (action.optionalBoolean("actionBlockedWindowDone", false)) {
            return false;
        }
        View actor = action.actingMinion();
        PlayerView actingPlayer = action.actingPlayer();
        Region actorRegion = actor != null ? actor.optionalEnum(Attributes.REGION, Region.class, null) : null;
        if (actor == null
                || (actorRegion != Region.READY && actorRegion != Region.TORPOR)
                || actor.isContested()
                || actingPlayer.isOusted()) {
            return false;
        }
        ActionState previousState = action.state();
        UUID previousImpulse = action.impulsePlayerId().orElse(null);
        int previousPasses = action.consecutivePasses();
        GameWindow previousWindow = game.view().currentWindow();

        action.set(Attributes.ACTION_STEP, ActionState.ACTION_BLOCKED);
        action.set(Attributes.IMPULSE_PLAYER, actingPlayer.id());
        action.set(Attributes.CONSECUTIVE_PASSES, Math.max(0, action.impulseOrder().size() - 1));
        game.view().setWindow(GameWindow.ACTION_DECLARATION);

        List<View> controlledReadyMinions = game.views()
                .filter(v -> actingPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .toList();
        boolean hasPlayableModifier = actingPlayer.hand().stream()
                .map(CardView::card)
                .flatMap(card -> card.gameActionIds().stream()
                        .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                        .filter(Objects::nonNull)
                        .filter(def -> def.type() == GameActionType.MODIFIER)
                        .filter(def -> {
                            ActionEffectDefinition effDef = game.actionEffectDefinitions().findById(def.id()).orElse(null);
                            if (effDef == null || !effDef.isUsableOnlyWhenBlocked()) {
                                return false;
                            }
                            if (effDef.isUsableByNonActingMinion()) {
                                return controlledReadyMinions.stream()
                                        .anyMatch(m -> !m.id().equals(actor.id())
                                                && def.isAssignable(game, m) && def.isUsable(game, m));
                            }
                            return def.isAssignable(game, actor) && def.isUsable(game, actor);
                        }))
                .findFirst()
                .isPresent();
        boolean hasEligibleSlaveInterceptor = game.gameActionDefinitions()
                .findById(StandardGameActions.SLAVE_INTERCEPT_COMBAT)
                .map(def -> game.views()
                        .filter(v -> actingPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .anyMatch(v -> def.isAssignable(game, v) && def.isUsable(game, v)))
                .orElse(false);
        boolean hasBlockedSelfUseAction = actor.gameActionEntries().stream()
                .filter(Objects::nonNull)
                .filter(e -> e.definition() != null && e.definition().type() == GameActionType.USE)
                .anyMatch(e -> {
                    View entryProvider = e.providerId() != null && game.hasView(e.providerId())
                            ? game.getView(e.providerId())
                            : actor;
                    return e.definition().isAssignable(game, actor)
                            && e.definition().isUsable(game, entryProvider, actor);
                });
        boolean hasBlockedActingPlayerUseAction = actingPlayer.gameActionEntries().stream()
                .filter(e -> "201463:intercept_block".equals(e.definition().id()))
                .anyMatch(e -> e.definition().isUsable(
                        game, e.providerId() != null ? game.getView(e.providerId()) : null, actingPlayer));
        boolean hasActingBlockedOption = hasPlayableModifier || hasEligibleSlaveInterceptor
                || hasBlockedSelfUseAction || hasBlockedActingPlayerUseAction;
        PlayerView prey = actingPlayer.prey();
        boolean hasBlockedPreyUseAction = false;
        if (prey != null && !prey.isOusted()) {
            action.set(Attributes.IMPULSE_PLAYER, prey.id());
            hasBlockedPreyUseAction = prey.gameActionEntries().stream()
                    .filter(e -> "201252:prey_return_card".equals(e.definition().id()))
                    .anyMatch(e -> e.definition().isUsable(
                            game, e.providerId() != null ? game.getView(e.providerId()) : null, prey));
        }
        PlayerView blockerCtrl = action.blockingMinion()
                .map(View::controllerId)
                .map(game.view()::player)
                .filter(p -> !p.isOusted())
                .orElse(null);
        boolean hasBlockedBlockerUseAction = false;
        if (blockerCtrl != null) {
            action.set(Attributes.IMPULSE_PLAYER, blockerCtrl.id());
            View blockerView = action.blockingMinion().orElse(null);
            hasBlockedBlockerUseAction = blockerCtrl.gameActionEntries().stream()
                    .filter(e -> "201267:block_discard_action".equals(e.definition().id()))
                    .anyMatch(e -> e.definition().isUsable(
                            game, e.providerId() != null ? game.getView(e.providerId()) : null, blockerCtrl))
                    || (blockerView != null && blockerView.gameActionEntries().stream()
                    .filter(Objects::nonNull)
                    .filter(e -> e.definition() != null && e.definition().type() == GameActionType.USE)
                    .anyMatch(e -> {
                        View ep = e.providerId() != null && game.hasView(e.providerId())
                                ? game.getView(e.providerId())
                                : blockerView;
                        return e.definition().isAssignable(game, blockerView)
                                && e.definition().isUsable(game, ep, blockerView);
                    }))
                    || net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                    .hasCanopicJarBlockedOption(game, action);
        }
        UUID firstDefendingBlockedReactor = null;
        if (!action.optionalBoolean("blockerActionBlockedDone", false)) {
            for (UUID pid : action.impulseOrder()) {
                if (pid.equals(actingPlayer.id())) {
                    continue;
                }
                PlayerView p = game.view().player(pid);
                if (p == null || p.isOusted()) {
                    continue;
                }
                action.set(Attributes.IMPULSE_PLAYER, pid);
                List<View> defMinions = game.views()
                        .filter(v -> pid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isAnyContested())
                        .toList();
                boolean hasOnlyWhenBlockedReaction = p.hand().stream()
                        .map(CardView::card)
                        .flatMap(card -> card.gameActionIds().stream()
                                .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                                .filter(Objects::nonNull)
                                .filter(def -> def.type() == GameActionType.REACTION)
                                .filter(def -> game.actionEffectDefinitions().findById(def.id())
                                        .map(ActionEffectDefinition::isUsableOnlyWhenBlocked)
                                        .orElse(false))
                                .filter(def -> defMinions.stream()
                                        .anyMatch(m -> def.isAssignable(game, m) && def.isUsable(game, m))))
                        .findFirst()
                        .isPresent();
                if (hasOnlyWhenBlockedReaction) {
                    firstDefendingBlockedReactor = pid;
                    break;
                }
            }
        }
        if (hasActingBlockedOption || hasBlockedPreyUseAction || hasBlockedBlockerUseAction
                || firstDefendingBlockedReactor != null) {
            if (firstDefendingBlockedReactor != null) {
                UUID startPlayer = blockerCtrl != null ? blockerCtrl.id() : firstDefendingBlockedReactor;
                action.set(Attributes.IMPULSE_PLAYER, startPlayer);
                action.set(Attributes.CONSECUTIVE_PASSES, 0);
            } else {
                int otherParticipants = (hasBlockedPreyUseAction ? 1 : 0) + (hasBlockedBlockerUseAction ? 1 : 0);
                if (hasActingBlockedOption) {
                    action.set(Attributes.IMPULSE_PLAYER, actingPlayer.id());
                    action.set(Attributes.CONSECUTIVE_PASSES,
                            otherParticipants > 0 ? 0 : Math.max(0, action.impulseOrder().size() - 1));
                } else if (hasBlockedBlockerUseAction && blockerCtrl != null) {
                    action.set(Attributes.IMPULSE_PLAYER, blockerCtrl.id());
                    action.set(Attributes.CONSECUTIVE_PASSES,
                            hasBlockedPreyUseAction ? 0 : Math.max(0, action.impulseOrder().size() - 1));
                } else {
                    action.set(Attributes.IMPULSE_PLAYER, prey.id());
                    action.set(Attributes.CONSECUTIVE_PASSES, Math.max(0, action.impulseOrder().size() - 1));
                }
            }
            action.set("actionBlockedWindowDone", true);
            UUID impulseId = action.impulsePlayerId().orElse(actingPlayer.id());
            game.view().setWindow(actingPlayer.id().equals(impulseId)
                    ? GameWindow.ACTION_DECLARATION
                    : GameWindow.REACTION_WINDOW);
            return true;
        }

        action.set(Attributes.ACTION_STEP, previousState);
        action.set(Attributes.IMPULSE_PLAYER, previousImpulse);
        action.set(Attributes.CONSECUTIVE_PASSES, previousPasses);
        game.view().setWindow(previousWindow);
        return false;
    }

    private static void applySpiderBlockedEndOfActionBurn(
            Game game, ActionView action, ActionOutcome outcome) {
        if (outcome != ActionOutcome.BLOCKED) {
            return;
        }
        View spider = action.actingMinion();
        if (spider == null
                || !spider.isInPlay()
                || spider.isAnyContested()
                || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, spider)
                || !"201308".equals(spider.optionalString(Attributes.CARD_ID).orElse(null))
                || spider.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return;
        }
        action.blockingMinion()
                .filter(blocker -> blocker.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !blocker.isAnyContested())
                .ifPresent(ignored -> StandardGameActions.payBlood(spider, 1));
    }

    private static void applyForceOfWillResolutionDamage(Game game, ActionView action) {
        if (action == null || !"100759".equals(action.optionalString(Attributes.CARD_ID).orElse(null))) {
            return;
        }
        if (action.optionalBoolean(Attributes.FORCE_OF_WILL_DAMAGE_APPLIED, false)) {
            return;
        }
        if (action.optionalBoolean("canceledBeforeResolution", false)
                && !action.optionalBoolean(Attributes.ENDED_BEFORE_COMBAT, false)) {
            return;
        }
        action.set(Attributes.FORCE_OF_WILL_DAMAGE_APPLIED, true);
        int damage = action.effectLevel()
                .filter(level -> "SUPERIOR".equalsIgnoreCase(level))
                .isPresent() ? 1 : 2;
        View actor = action.actingMinion();
        Region actorRegion = actor.optionalEnum(Attributes.REGION, Region.class, null);
        if ((actorRegion == Region.READY || actorRegion == Region.TORPOR) && !actor.isAnyContested()) {
            StandardGameActions.applyNonCombatAggravatedDamage(game, actor, damage);
            game.view().appendCurrentActionLogDetail(
                    "Force of Will deals " + damage + " unpreventable aggravated damage");
        }
    }

    private static void burnEnrageSuperiorAfterAction(Game game, ActionView action) {
        if (action == null || action.optionalBoolean("canceledBeforeResolution", false)) {
            return;
        }
        View actor = action.actingMinion();
        if (actor == null) {
            return;
        }
        actor.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "100647".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        att.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                .toList()
                .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
    }

    private static UUID applyTheFramingOnBlocked(
            Game game, ActionView action, View actor, View blocker) {
        if (actor == null || blocker == null || !CardRequirements.hasSect(Sect.ANARCH).test(game, actor)) {
            return null;
        }
        View framing = actor.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "100786".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(null);
        if (framing == null) {
            return null;
        }
        UUID chosenId = framing.optionalId(Attributes.FRAMING_CHOSEN_MINION).orElse(null);
        StandardGameActions.burnPermanentToAshHeap(game, framing);
        if (chosenId == null || !game.hasView(chosenId)) {
            action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
            return null;
        }
        View chosen = game.getView(chosenId);
        PlayerView chosenCtrl = chosen.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .orElse(null);
        PlayerView blockerCtrl = blocker.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .orElse(null);
        boolean combatLegal = chosen.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !chosen.isAnyContested()
                && !chosen.id().equals(blocker.id())
                && chosenCtrl != null && !chosenCtrl.isOusted()
                && blockerCtrl != null && !blockerCtrl.isOusted()
                && !chosenCtrl.id().equals(blockerCtrl.id());
        if (!combatLegal) {
            action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
            return null;
        }
        return chosen.id();
    }

    private static boolean openPostBlockWindowIfApplicable(Game game, GameView gameView, ActionView action) {
        if (action.optionalBoolean(Attributes.POST_BLOCK_DONE, false)) {
            return false;
        }
        UUID blockerId = action.blockingMinionId().orElse(null);
        if (blockerId == null) {
            return false;
        }
        View blocker = game.getView(blockerId);
        ActionState previousState = action.state();
        UUID previousImpulse = action.impulsePlayerId().orElse(null);
        GameWindow previousWindow = gameView.currentWindow();

        List<View> postBlockCandidates = new ArrayList<>();
        if (blocker != null) {
            postBlockCandidates.add(blocker);
        }
        String coterieRaw = action.optionalString(Attributes.COTERIE_BLOCKERS).orElse("");
        if (!coterieRaw.isBlank()) {
            for (String token : coterieRaw.split(",")) {
                try {
                    UUID cid = UUID.fromString(token.trim());
                    if (!cid.equals(blockerId) && game.hasView(cid)) {
                        postBlockCandidates.add(game.getView(cid));
                    }
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed UUID
                }
            }
        }
        for (View candidateBlocker : postBlockCandidates) {
            if (candidateBlocker != null
                    && candidateBlocker.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && candidateBlocker.optionalBoolean(Attributes.LOCKED, false)) {
                UUID blockingPlayerId = candidateBlocker.optionalId(Attributes.CONTROLLER).orElse(null);
                PlayerView blockingPlayer = blockingPlayerId != null
                        ? game.view().player(blockingPlayerId)
                        : null;
                if (blockingPlayer != null && !blockingPlayer.isOusted()) {
                    action.set(Attributes.ACTION_STEP, ActionState.POST_BLOCK);
                    action.set(Attributes.IMPULSE_PLAYER, blockingPlayerId);
                    gameView.setWindow(GameWindow.REACTION_WINDOW);

                    boolean hasPlayablePostBlock = blockingPlayer.hand().stream()
                            .map(CardView::card)
                            .flatMap(card -> card.gameActionIds().stream()
                                    .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                                    .filter(Objects::nonNull)
                                    .filter(def -> def.type() == GameActionType.REACTION)
                                    .filter(def -> game.actionEffectDefinitions().findById(def.id())
                                            .map(ActionEffectDefinition::isUsableAfterBlocking)
                                            .orElse(false))
                                    .filter(def -> def.isAssignable(game, candidateBlocker)
                                            && def.isUsable(game, candidateBlocker)))
                            .findFirst()
                            .isPresent()
                            || candidateBlocker.gameActions().stream()
                            .filter(def -> def.type() == GameActionType.REACTION)
                            .filter(def -> game.actionEffectDefinitions().findById(def.id())
                                    .map(ActionEffectDefinition::isUsableAfterBlocking)
                                    .orElse(false))
                            .anyMatch(def -> def.isAssignable(game, candidateBlocker)
                                    && def.isUsable(game, candidateBlocker))
                            || game.gameActionDefinitions().findById(StandardGameActions.TRUTH_IN_DARKNESS_UNLOCK)
                            .filter(def -> def.isAssignable(game, candidateBlocker)
                                    && def.isUsable(game, candidateBlocker))
                            .isPresent();

                    if (hasPlayablePostBlock) {
                        return true;
                    }
                }
            }
        }

        // Also check if the acting player holds a usable POST_BLOCK modifier (e.g.
        // Go-getter [OBF], Hidden Lurker [obf]/[OBF])
        View actor = action.actingMinion();
        PlayerView actingPlayer = action.actingPlayer();
        if (actor != null && !actingPlayer.isOusted()) {
            action.enterPostBlockForActingPlayer();
            boolean hasPlayableActorPostBlock = actingPlayer.hand().stream()
                    .map(CardView::card)
                    .flatMap(card -> card.gameActionIds().stream()
                            .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .filter(def -> def.type() == GameActionType.MODIFIER)
                            .filter(def -> game.actionEffectDefinitions().findById(def.id())
                                    .filter(ActionEffectDefinition::isUsableAfterBlocking)
                                    .map(effectDef -> {
                                        if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !actor.isContested()
                                                && def.isAssignable(game, actor)
                                                && def.isUsable(game, actor)) {
                                            return true;
                                        }
                                        if (!effectDef.isUsableByNonActingMinion()) {
                                            return false;
                                        }
                                        return game.views()
                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && !v.isAnyContested()
                                                        && actingPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                        && !v.id().equals(actor.id()))
                                                .anyMatch(v -> def.isAssignable(game, v) && def.isUsable(game, v));
                                    })
                                    .orElse(false)))
                    .findFirst()
                    .isPresent();
            if (hasPlayableActorPostBlock) {
                return true;
            }
        }

        action.set(Attributes.ACTION_STEP, previousState);
        action.set(Attributes.IMPULSE_PLAYER, previousImpulse);
        gameView.setWindow(previousWindow);
        return false;
    }

    private static boolean hasPlayablePostReferendumCard(Game game, ReferendumView referendum) {
        PlayerView caller = referendum.callingPlayer();
        View actor = referendum.callingMinion().orElse(null);
        if (caller == null || caller.isOusted() || actor == null) {
            return false;
        }
        ReferendumState prevState = referendum.state();
        UUID prevImpulse = referendum.impulsePlayerId().orElse(null);
        GameWindow prevWindow = game.view().currentWindow();
        referendum.set(Attributes.REFERENDUM_STATE, ReferendumState.POST_REFERENDUM);
        referendum.set(Attributes.IMPULSE_PLAYER, caller.id());
        game.view().setWindow(GameWindow.REFERENDUM_POST);
        boolean playable = caller.hand().stream()
                .map(CardView::card)
                .flatMap(card -> card.gameActionIds().stream()
                        .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                        .filter(Objects::nonNull)
                        .filter(def -> def.type() == GameActionType.MODIFIER)
                        .filter(def -> def.isAssignable(game, actor) && def.isUsable(game, actor)))
                .findFirst()
                .isPresent();
        if (!playable && "blood_hunt".equals(referendum.referendumDefinitionId())
                && referendum.outcome().orElse(null) == ReferendumOutcome.PASSED) {
            playable = referendum.targetMinion().map(victim -> {
                PlayerView victimCtrl = game.view().player(victim.controllerId());
                if (victimCtrl == null || victimCtrl.isOusted()) {
                    return false;
                }
                referendum.set(Attributes.IMPULSE_PLAYER, victimCtrl.id());
                return victimCtrl.hand().stream()
                        .map(CardView::card)
                        .filter(c -> "101075".equals(c.id()))
                        .flatMap(c -> c.gameActionIds().stream()
                                .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                                .filter(Objects::nonNull))
                        .anyMatch(def -> def.isAssignable(game, victim) && def.isUsable(game, victim));
            }).orElse(false);
        }
        if (!playable) {
            List<PlayerView> allPlayers = game.view().players();
            if (allPlayers != null) {
                for (PlayerView pv : allPlayers) {
                    if (pv.isOusted() || pv.id().equals(caller.id())) {
                        continue;
                    }
                    referendum.set(Attributes.IMPULSE_PLAYER, pv.id());
                    List<View> minions = game.views()
                            .filter(v -> pv.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(v -> !v.isAnyContested())
                            .toList();
                    boolean hasDefReaction = pv.hand().stream()
                            .map(CardView::card)
                            .flatMap(card -> card.gameActionIds().stream()
                                    .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                                    .filter(Objects::nonNull)
                                    .filter(def -> def.type() == GameActionType.REACTION)
                                    .filter(def -> minions.stream()
                                            .anyMatch(m -> def.isAssignable(game, m) && def.isUsable(game, m))))
                            .findFirst()
                            .isPresent();
                    if (hasDefReaction) {
                        playable = true;
                        break;
                    }
                }
            }
        }
        referendum.set(Attributes.REFERENDUM_STATE, prevState);
        referendum.set(Attributes.IMPULSE_PLAYER, prevImpulse);
        game.view().setWindow(prevWindow);
        return playable;
    }

    private static boolean launchAfterActionQueuedCombat(Game game, ActionView action) {
        UUID actingId = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).orElse(null);
        UUID defendingId = game.view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING).orElse(null);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
        game.view().set("queuedCombatAfterAction", (String) null);
        if (actingId == null || defendingId == null) {
            return false;
        }
        boolean actingReady = game.views().anyMatch(v -> actingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        boolean defendingReady = game.views().anyMatch(v -> defendingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        if (actingReady && defendingReady) {
            action.set("hedonismQueuedCombatRunning", true);
            action.set(Attributes.POST_ACTION_DONE, true);
            action.set(Attributes.ACTION_STEP, ActionState.IN_COMBAT);
            CombatView.createFromAction(game, action, actingId, defendingId, false);
            return true;
        }
        return false;
    }

    private static void checkInfernalFamiliarInvestment(Game game, GameActionView actionView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actionView, "actionView is null");
        if (actionView.optionalBoolean(Attributes.INFERNAL_FAMILIAR_CHECKED, false)) {
            return;
        }
        actionView.set(Attributes.INFERNAL_FAMILIAR_CHECKED, true);
        View subject = actionView.subject().orElse(null);
        View provider = actionView.provider().orElse(null);
        if (subject == null || provider == null || !subject.isInPlay()) {
            return;
        }
        Card playedCard = provider.optionalCard().orElse(null);
        if (playedCard == null || playedCard.isCrypt()) {
            return;
        }
        List<View> familiars = CardRequirements.activeInfernalFamiliars(game, subject);
        if (familiars.isEmpty()) {
            return;
        }
        // [RTR 20020501] [LSJ 20100517]: Check whether the played mode actually required
        // Infernal Familiar (handles OR-discipline cards, disciplineless modes, and other
        // discipline-substitution effects like Ian Forestal / Infernal Pact / Inceptor / Amulet).
        boolean assignableWithoutFamiliar = CardRequirements.evaluateWithoutInfernalFamiliar(
                () -> actionView.definition().isAssignable(game, subject));
        if (assignableWithoutFamiliar) {
            return;
        }
        if (familiars.size() > 1
                && game.gameActionDefinitions() != null
                && game.gameActionDefinitions().findById("100978:choose_familiar").isPresent()) {
            StandardGameActions.openFollowUpPrompt(
                    game, "100978:choose_familiar", subject.controllerId(), subject.id(), null);
            return;
        }
        View familiar = familiars.getFirst();
        int nextCounters = familiar.optionalInteger(Attributes.COUNTERS, 0) + 1;
        familiar.set(Attributes.COUNTERS, nextCounters);
        int capacity = subject.integerValue(Attributes.CAPACITY, 0).value();
        if (nextCounters > capacity) {
            StandardGameActions.burnPermanentToAshHeap(game, subject);
        }
    }

    private static boolean openPostActionWindowIfApplicable(Game game, GameView gameView, ActionView action) {
        if (action.optionalBoolean(Attributes.POST_ACTION_DONE, false)) {
            return false;
        }
        View actor = action.actingMinion();
        PlayerView actingPlayer = action.actingPlayer();
        ActionState previousState = action.state();
        UUID previousImpulse = action.impulsePlayerId().orElse(null);
        GameWindow previousWindow = gameView.currentWindow();

        action.enterPostAction();
        boolean actorEligible = actor != null
                && actor.isInPlay()
                && !actor.isContested()
                && !actingPlayer.isOusted();
        if (actorEligible) {
            boolean hasPlayablePostAction = actingPlayer.hand().stream()
                    .map(CardView::card)
                    .flatMap(card -> card.gameActionIds().stream()
                            .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .filter(def -> def.type() == GameActionType.MODIFIER)
                            .filter(def -> game.actionEffectDefinitions().findById(def.id())
                                    .filter(ActionEffectDefinition::isUsablePostAction)
                                    .map(effectDef -> {
                                        if (def.isAssignable(game, actor) && def.isUsable(game, actor)) {
                                            return true;
                                        }
                                        if (!effectDef.isUsableByNonActingMinion()) {
                                            return false;
                                        }
                                        return game.views()
                                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                                .filter(v -> actingPlayer.id()
                                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                                .anyMatch(v -> def.isAssignable(game, v) && def.isUsable(game, v));
                                    })
                                    .orElse(false)))
                    .findFirst()
                    .isPresent();
            boolean hasPlayablePostActionUnlock = actingPlayer.gameActionEntries().stream()
                    .filter(e -> e.definition().isPostActionUse()
                            || "200811:merged_post_action_unlock".equals(e.definition().id())
                            || "201332:equip_unlock".equals(e.definition().id())
                            || "201460:unlock_after_vehicle".equals(e.definition().id())
                            || "201576:unlock".equals(e.definition().id())
                            || "201659:unlock".equals(e.definition().id())
                            || "201725:unlock_hecata".equals(e.definition().id())
                            || "201788:unlock".equals(e.definition().id())
                            || "201771:unlock".equals(e.definition().id())
                            || "201811:corruption".equals(e.definition().id()))
                    .anyMatch(e -> e.definition().isUsable(
                            game, e.providerId() != null ? game.getView(e.providerId()) : null, actingPlayer));
            boolean hasPlayableAttachedPostAction = actor.attachedViews().stream()
                    .filter(att -> att.isInPlay() && !att.isContested())
                    .anyMatch(att -> att.optionalCard()
                            .map(card -> card.providedGameActionIds().stream()
                                    .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                                    .filter(Objects::nonNull)
                                    .filter(def -> def.type() == GameActionType.MODIFIER)
                                    .filter(def -> game.actionEffectDefinitions().findById(def.id())
                                            .map(ActionEffectDefinition::isUsablePostAction)
                                            .orElse(false))
                                    .anyMatch(def -> def.isAssignable(game, actor) && def.isUsable(game, att, actor)))
                            .orElse(false));
            boolean hasPlayableControlledPostAction = game.views()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .filter(v -> actingPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .anyMatch(v -> v.optionalCard()
                            .map(card -> card.providedGameActionIds().stream()
                                    .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                                    .filter(Objects::nonNull)
                                    .filter(def -> def.type() == GameActionType.MODIFIER)
                                    .filter(def -> game.actionEffectDefinitions().findById(def.id())
                                            .map(ActionEffectDefinition::isUsablePostAction)
                                            .orElse(false))
                                    .anyMatch(def -> (def.isAssignable(game, actor) && def.isUsable(game, v, actor))
                                            || (def.isAssignable(game, actingPlayer)
                                            && def.isUsable(game, v, actingPlayer))))
                            .orElse(false));
            boolean hasPlayableSelfPostActionUse = game.views()
                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                    .filter(v -> actingPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .anyMatch(v -> v.gameActionEntries().stream()
                            .filter(e -> e.definition().isPostActionUse())
                            .anyMatch(e -> e.definition().isUsable(
                                    game,
                                    e.providerId() != null ? game.getView(e.providerId()) : null,
                                    v)));
            if (hasPlayablePostAction || hasPlayableAttachedPostAction
                    || hasPlayableControlledPostAction || hasPlayablePostActionUnlock
                    || hasPlayableSelfPostActionUse) {
                return true;
            }
        }
        for (UUID candidate : action.impulseOrder()) {
            if (!candidate.equals(actingPlayer.id()) && action.hasPlayablePostActionReaction(candidate)) {
                action.set(Attributes.IMPULSE_PLAYER, candidate);
                return true;
            }
        }

        action.set(Attributes.POST_ACTION_DONE, (String) null);
        action.set(Attributes.ACTION_STEP, previousState);
        action.set(Attributes.IMPULSE_PLAYER, previousImpulse);
        gameView.setWindow(previousWindow);
        return false;
    }

    private static CombatView requireActiveCombat(Game game, String operation) {
        TraceContext context = TraceContext.of(game, operation);
        return game.view().currentCombat()
                .orElseThrow(() -> context.noSuchElement("No active combat in game").build());
    }

    /**
     * Moves a played card view still residing in {@link Region#AS_IS_PLAYED} to its
     * owner's {@link Region#ASH_HEAP} and reconciles affected players. No-op when
     * {@code game} or {@code card} is {@code null} or when {@code card} is not a
     * card in
     * {@link Region#AS_IS_PLAYED}.
     *
     * @param game the game instance, may be {@code null}
     * @param card the played card view, may be {@code null}
     */
    public static void movePlayedCardToAshHeap(Game game, View card) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(card, "card is null");
        if (card.type() != EntityType.CARD
                || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.AS_IS_PLAYED) {
            return;
        }
        UUID ownerId = card.ownerId();
        UUID controllerId = card.controllerId();
        PlayerView ownerPlayer = game.view().player(ownerId);
        PlayerView controllerPlayer = game.view().player(controllerId);
        if (card.optionalBoolean(Attributes.REMOVE_FROM_GAME_WHEN_BURNED, false)
                || "101590".equals(card.optionalString(Attributes.CARD_ID).orElse(null))) {
            card.attachedToId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(host -> {
                        host.detachView(card);
                        host.reconcile();
                    });
            card.set(Attributes.ERCIYES_STORED_CARD, (String) null);
            card.moveTo(Region.REMOVED);
            ownerPlayer.reconcile();
            if (!controllerPlayer.id().equals(ownerId)) {
                controllerPlayer.reconcile();
            }
            return;
        }
        card.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
        card.moveTo(Region.ASH_HEAP);
        ownerPlayer.reconcile();
        if (!controllerPlayer.id().equals(ownerId)) {
            controllerPlayer.reconcile();
        }
    }

    /**
     * Burns an in-play card (e.g., an equipment card whose counters reached zero),
     * detaching it
     * from any host, clearing {@link Attributes#COUNTERS}, moving it to its owner's
     * {@link Region#ASH_HEAP}, and reconciling affected players and host.
     *
     * @param game the game instance, must not be {@code null}
     * @param card the in-play card view to burn, must not be {@code null}
     */
    public static void burnInPlayCard(Game game, View card) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(card, "card is null");
        if (card.type() != EntityType.CARD || !card.isInPlay()) {
            return;
        }
        // [LSJ 20021128]: Burning an in-play permanent also burns cards attached to it
        // (e.g., Elder Michaelis's Hold's chosen action modifier).
        for (View attached : List.copyOf(card.attachedViews())) {
            card.detachView(attached);
            if (attached.type() == EntityType.CARD) {
                UUID attOwnerId = attached.ownerId();
                PlayerView attOwner = game.view().player(attOwnerId);
                attached.set(Attributes.INDEX, attOwner.ashHeap().size());
                if (attached.optionalInteger(Attributes.COUNTERS).isPresent()) {
                    attached.set(Attributes.COUNTERS, (String) null);
                }
                attached.moveTo(Region.ASH_HEAP);
                attOwner.reconcile();
            }
        }
        View host = card.optionalId(Attributes.ATTACHED_TO)
                .map(game::getView)
                .orElse(null);
        if (host != null) {
            host.detachView(card);
        }
        UUID ownerId = card.ownerId();
        UUID controllerId = card.controllerId();
        PlayerView ownerPlayer = game.view().player(ownerId);
        PlayerView controllerPlayer = game.view().player(controllerId);
        card.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
        if (card.optionalInteger(Attributes.COUNTERS).isPresent()) {
            card.set(Attributes.COUNTERS, (String) null);
        }
        card.moveTo(Region.ASH_HEAP);
        if (host != null) {
            host.reconcile();
        }
        ownerPlayer.reconcile();
        if (!controllerPlayer.id().equals(ownerId)) {
            controllerPlayer.reconcile();
        }
    }

    private static void recordProhibitedActionThisTurn(ActionView action) {
        if (action.actionKind() == ActionKind.BLEED
                && action.optionalBoolean("usedExtraBleedAction", false)) {
            return;
        }
        View actor = action.actingMinion();
        String defId = action.definition().id();
        // [LSJ 20100909]: Distinct provided actions on an in-play card (e.g. Lunatic Eruption
        // enter_combat vs burn) do not cross-restrict each other, so key by action definition ID.
        String actionKey = (defId != null && defId.contains(":"))
                ? defId
                : action.optionalString(Attributes.CARD_ID).orElse(defId);
        String existing = actor.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (existing.isBlank()) {
            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, actionKey);
        } else if (!java.util.Arrays.asList(existing.split(",")).contains(actionKey)) {
            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, existing + "," + actionKey);
        }
    }

    private static boolean isRecyclableActionCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null || type.isBlank()) {
            return false;
        }
        for (String part : type.split("/")) {
            if ("Action".equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

    private static void recordVicissitudePoisoningCardPlay(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        GameActionType type = actionView.definition().type();
        if (type != GameActionType.ACTION
                && type != GameActionType.MODIFIER
                && type != GameActionType.REACTION
                && type != GameActionType.COMBAT) {
            return;
        }
        if (actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
            return;
        }
        View subject = actionView.subject().orElse(null);
        View provider = actionView.provider().orElse(null);
        if (subject == null || provider == null || provider.id().equals(subject.id())
                || !subject.isInPlay()
                || !CardRequirements.isVampire().test(game, subject)) {
            return;
        }
        boolean requiresVic = false;
        List<String> reqDiscs = actionView.definition().requiredDisciplines();
        if (reqDiscs != null && !reqDiscs.isEmpty()) {
            for (String d : reqDiscs) {
                if ("vic".equalsIgnoreCase(d)
                        || net.vekn.vtes.cards.Disciplines.VICISSITUDE.equalsIgnoreCase(d)) {
                    requiresVic = true;
                    break;
                }
            }
        } else {
            String effectLevel = actionView.optionalString(Attributes.EFFECT_LEVEL).orElse("");
            if ("vic".equalsIgnoreCase(effectLevel)
                    || net.vekn.vtes.cards.Disciplines.VICISSITUDE.equalsIgnoreCase(effectLevel)) {
                requiresVic = true;
            } else if (effectLevel.isBlank()) {
                requiresVic = provider.optionalCard()
                        .map(c -> c.get(net.vekn.vtes.cards.Disciplines.VICISSITUDE) != null)
                        .orElse(false);
            }
        }
        if (!requiresVic) {
            return;
        }
        for (View att : subject.attachedViews()) {
            if (att.isInPlay()
                    && !att.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                    && "102117".equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                att.set(Attributes.POISON_COUNTERS, att.optionalInteger(Attributes.POISON_COUNTERS, 0) + 1);
            }
        }
    }

    /**
     * Checks all in-play vampires for {@code Vicissitude Poisoning} ({@code 102117}) and enqueues
     * burning any vampire whose attached poison counters strictly exceed their effective capacity.
     *
     * @param game the current game instance, may be {@code null}
     */
    public static void checkVicissitudePoisoningBurn(Game game) {
        if (game == null) {
            return;
        }
        List<View> toBurn = new ArrayList<>();
        for (View v : game.views().toList()) {
            if (!v.isInPlay() || !CardRequirements.isVampire().test(game, v)) {
                continue;
            }
            int capacity = v.integerValue(Attributes.CAPACITY, 0).value();
            boolean lethal = v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                    && !att.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                    && "102117".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                    && att.optionalInteger(Attributes.POISON_COUNTERS, 0) > capacity);
            if (lethal) {
                toBurn.add(v);
            }
        }
        for (View v : toBurn) {
            game.queue().push(Events.changeMinionRegion(
                    v.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        }
    }

    private static void clearTransientMinionAttributes(View view) {
        if (view == null) {
            return;
        }
        for (String attr : List.of(
                Attributes.STRENGTH,
                Attributes.BLEED_AMOUNT,
                Attributes.STEALTH,
                Attributes.INTERCEPT,
                Attributes.USED_THIS_TURN,
                Attributes.COUNTERS,
                Attributes.STARTING_LIFE,
                Attributes.RECRUITED_BY_MINION,
                Attributes.RECRUITED_WITH_SUPERIOR,
                Attributes.PROHIBITED_ACTIONS_THIS_TURN,
                Attributes.PUPPETEER_ORIGINAL_CONTROLLER,
                Attributes.REANIMATED_CORPSE_PATHOS,
                Attributes.SATYR_STORED_COMBAT_CARD,
                "warGhoulSacrificeTriggered",
                "rottingBehemothEnterTriggered",
                "satyrEnterTriggered")) {
            if (view.optionalEntityString(attr).isPresent()) {
                view.set(attr, (String) null);
            }
        }
    }

    private static void recordAllyShard1CardPlayHooks(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        View subject = actionView.subject().orElse(null);
        View provider = actionView.provider().orElse(null);
        if (subject == null || !subject.isInPlay()) {
            return;
        }
        boolean fromHand = actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent();
        if (fromHand && provider != null && !provider.id().equals(subject.id())) {
            // Ananasi Vampirephile (100051): at most one [ani] card played as a vampire per turn.
            if (("true".equalsIgnoreCase(subject.get(Attributes.PLAY_AS_VAMPIRE_ONCE_PER_TURN))
                    || subject.booleanValue(Attributes.PLAY_AS_VAMPIRE_ONCE_PER_TURN, false).value())
                    && provider.optionalCard().map(c -> c.get(net.vekn.vtes.cards.Disciplines.ANIMALISM) != null)
                    .orElse(false)) {
                subject.markUsedThisTurn("playAsVampire");
            }
            // Ossian (101333) [LSJ 20050201] [ANK 20210614]: track vampires who play an [aus] card
            // during an action (prior to combat strike choice) for Ossian's round-1 lockout.
            boolean isCombatCard = actionView.definition().type() == GameActionType.COMBAT;
            if (!isCombatCard && CardRequirements.isVampire().test(game, subject)) {
                boolean reqAus = actionView.definition().requiredDisciplines().stream()
                        .anyMatch(d -> "aus".equalsIgnoreCase(d)
                                || net.vekn.vtes.cards.Disciplines.AUSPEX.equalsIgnoreCase(d));
                if (!reqAus && actionView.definition().requiredDisciplines().isEmpty()) {
                    String el = actionView.optionalString(Attributes.EFFECT_LEVEL).orElse("");
                    reqAus = "aus".equalsIgnoreCase(el)
                            || (el.isBlank() && provider.optionalCard()
                            .map(c -> c.get(net.vekn.vtes.cards.Disciplines.AUSPEX) != null)
                            .orElse(false));
                }
                if (reqAus) {
                    game.view().currentAction().ifPresent(act -> {
                        String existing = act.optionalString("ausPlayedByMinions").orElse("");
                        String token = subject.id().toString();
                        if (existing.isBlank()) {
                            act.set("ausPlayedByMinions", token);
                        } else if (!java.util.Arrays.asList(existing.split(",")).contains(token)) {
                            act.set("ausPlayedByMinions", existing + "," + token);
                        }
                    });
                }
            }
        }
    }

    private static void applyAllyShard1EndOfActionHooks(Game game, ActionView action, ActionOutcome outcome) {
        if (game == null || action == null) {
            return;
        }
        View actor = action.actingMinion();
        // Cry Wolf (100475) [ANK 20220116]: if recruit action is blocked, acting vampire goes to torpor.
        if (outcome == ActionOutcome.BLOCKED
                && action.sourceCard()
                .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                .map("100475"::equals)
                .orElse(false)
                && actor != null
                && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && CardRequirements.isVampire().test(game, actor)) {
            actor.set(Attributes.LOCKED, true);
            game.queue().push(Events.changeMinionRegion(actor.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        }
        // Infernal Servitor (100981): remove from the game after a successful action.
        if (outcome == ActionOutcome.SUCCESSFUL
                && actor != null
                && actor.isInPlay()
                && !actor.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, actor)
                && "100981".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            game.queue().push(Events.changeMinionRegion(actor.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
        }
    }

    private static boolean isCardTreatedAsTrifle(Game game, Card card) {
        if (game == null || card == null) {
            return false;
        }
        if (!"Master".equalsIgnoreCase(card.get(Card.TYPE))
                || !Boolean.parseBoolean(card.get(Attributes.DISCIPLINE_CARD))) {
            return false;
        }
        return game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && (v.optionalCard()
                        .map(c -> Boolean.parseBoolean(
                                c.get(Attributes.MASTER_DISCIPLINE_CARDS_ARE_TRIFLES)))
                        .orElse(false)
                        || v.optionalMergedCard()
                        .map(c -> Boolean.parseBoolean(
                                c.get(Attributes.MASTER_DISCIPLINE_CARDS_ARE_TRIFLES)))
                        .orElse(false)));
    }
}
