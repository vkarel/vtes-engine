package net.vekn.vtes.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.EngineSerializationException;
import net.vekn.vtes.model.GameActionMap;
import net.vekn.vtes.views.*;

import java.util.*;

/**
 * Read-only, viewer-scoped projector and JSON serializer producing {@link ClientGameUpdate}
 * payloads in either {@link ClientSerializationMode#ALL} or {@link ClientSerializationMode#DIRTY} mode.
 * <p>
 * This class never mutates serialized entity state and never clears {@link Game} dirty flags,
 * allowing callers to project a single delta cycle across all recipients before invoking
 * {@link Game#clearDirty()} once.
 */
public final class ClientStateSerializer {
    private static final ClientStateSerializer DEFAULT_INSTANCE = builder().build();
    private static final List<String> ACTION_EFFECT_ARGUMENTS = List.of(
            Attributes.TARGET_PLAYER,
            Attributes.TARGET_MINION,
            Attributes.TARGET_CARD,
            Attributes.TARGET,
            Attributes.AMOUNT,
            Attributes.ALLOCATIONS,
            Attributes.BLOCK_ATTEMPT_COSTS);

    private final ClientSerializationProfile profile;
    private final ObjectMapper objectMapper;

    private ClientStateSerializer(Builder builder) {
        this.profile = Objects.requireNonNull(builder.profile, "profile is null");
        this.objectMapper = builder.objectMapper;
    }

    /**
     * Creates a new fluent builder for {@link ClientStateSerializer}.
     *
     * @return a new builder defaulting to {@link ClientSerializationProfile#standard()}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns a shared serializer configured with {@link ClientSerializationProfile#standard()}
     * and delegating JSON formatting to each {@link Game}'s environment {@link ObjectMapper}.
     *
     * @return standard client state serializer
     */
    public static ClientStateSerializer create() {
        return DEFAULT_INSTANCE;
    }

    /**
     * Returns the attribute projection profile used by this serializer.
     *
     * @return the serialization profile
     */
    public ClientSerializationProfile profile() {
        return profile;
    }

    /**
     * Returns the optional custom {@link ObjectMapper} configured on this serializer.
     * When empty, {@link #toJson} uses {@link Game#objectMapper()}.
     *
     * @return optional custom object mapper
     */
    public Optional<ObjectMapper> objectMapper() {
        return Optional.ofNullable(objectMapper);
    }

    /**
     * Projects the full visible state ({@link ClientSerializationMode#ALL}) for the given viewer.
     *
     * @param game           the game to project, must not be null
     * @param viewerPlayerId recipient player entity UUID, or {@code null} for spectator view
     * @return viewer-scoped full {@link ClientGameUpdate}
     * @throws NullPointerException if {@code game} is null
     */
    public ClientGameUpdate project(Game game, UUID viewerPlayerId) {
        return project(game, viewerPlayerId, ClientSerializationMode.ALL);
    }

    /**
     * Projects the game state for a {@link PlayerView} recipient in the specified mode.
     *
     * @param game   the game to project, must not be null
     * @param viewer recipient player view, or {@code null} for spectator view
     * @param mode   full or incremental projection mode, must not be null
     * @return viewer-scoped {@link ClientGameUpdate}
     * @throws NullPointerException if {@code game} or {@code mode} is null
     */
    public ClientGameUpdate project(Game game, PlayerView viewer, ClientSerializationMode mode) {
        return project(game, viewer != null ? viewer.id() : null, mode);
    }

    /**
     * Projects the game state for the specified recipient player UUID in either
     * {@link ClientSerializationMode#ALL} or {@link ClientSerializationMode#DIRTY} mode.
     *
     * @param game           the game to project, must not be null
     * @param viewerPlayerId recipient player entity UUID, or {@code null} for spectator view
     * @param mode           full or incremental projection mode, must not be null
     * @return viewer-scoped {@link ClientGameUpdate}
     * @throws NullPointerException if {@code game} or {@code mode} is null
     */
    public ClientGameUpdate project(Game game, UUID viewerPlayerId, ClientSerializationMode mode) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(mode, "mode is null");

        Map<UUID, View> viewsById = new HashMap<>();
        List<PlayerView> allPlayerViews = new ArrayList<>();
        Map<UUID, Integer> cryptCounts = new HashMap<>();
        Map<UUID, Integer> libraryCounts = new HashMap<>();
        Map<UUID, Integer> handCounts = new HashMap<>();
        List<CardView> viewerHandCards = new ArrayList<>();
        List<View> tableCandidates = new ArrayList<>();

        Optional<GameActionView> currentGameAction = game.view().currentGameAction();
        GameActionView hiddenGatheringAction = currentGameAction
                .filter(ga -> ga.isCancellableDuringArguments()
                        && (viewerPlayerId == null || !viewerPlayerId.equals(ga.controllerId())))
                .orElse(null);
        UUID hiddenCardId = hiddenGatheringAction != null
                ? hiddenGatheringAction.optionalId(Attributes.PLAYED_FROM_HAND_CARD).orElse(null)
                : null;
        UUID hiddenLogId = currentGameAction
                .filter(GameActionView::isCancellableDuringArguments)
                .flatMap(ga -> ga.optionalId(Attributes.ACTION_LOG_ID))
                .orElse(null);
        Optional<GameActionView> visibleGameAction = hiddenGatheringAction != null
                ? Optional.ofNullable(hiddenGatheringAction.parent())
                : currentGameAction;

        for (View view : game.views().toList()) {
            viewsById.put(view.id(), view);
            EntityType type = view.type();
            if (type == EntityType.PLAYER) {
                allPlayerViews.add(view.as(PlayerView.class));
                continue;
            }
            if (isNonProjectedInternalType(type)) {
                continue;
            }
            Region region = view.optionalEnum(Attributes.REGION, Region.class, null);
            UUID controllerId = view.optionalId(Attributes.CONTROLLER).orElse(null);
            if (controllerId != null && region != null) {
                if (hiddenCardId != null && view.id().equals(hiddenCardId) && region == Region.AS_IS_PLAYED) {
                    handCounts.merge(controllerId, 1, Integer::sum);
                    continue;
                }
                switch (region) {
                    case CRYPT -> cryptCounts.merge(controllerId, 1, Integer::sum);
                    case LIBRARY -> libraryCounts.merge(controllerId, 1, Integer::sum);
                    case HAND -> {
                        handCounts.merge(controllerId, 1, Integer::sum);
                        if (viewerPlayerId != null && viewerPlayerId.equals(controllerId)
                                && view instanceof CardView cardView) {
                            viewerHandCards.add(cardView);
                        }
                    }
                    default -> {
                        // Other regions do not contribute to pile counts
                    }
                }
            }
            boolean privatelyPeekedCard = (region == Region.HAND || region == Region.LIBRARY)
                    && viewerPlayerId != null
                    && viewerPlayerId.equals(view.optionalId(Attributes.PRIVATE_PEEK_VIEWER).orElse(null));
            if (isVisibleToViewer(game, type, region, controllerId, viewerPlayerId) || privatelyPeekedCard) {
                tableCandidates.add(view);
            }
        }

        viewerHandCards.sort(Comparator
                .comparingInt((CardView c) -> c.optionalInteger(Attributes.INDEX, Integer.MAX_VALUE))
                .thenComparing(View::id));

        List<PlayerView> orderedPlayers = orderPlayers(game, allPlayerViews);
        PlayerView viewerPlayer = resolveViewerPlayer(viewsById, viewerPlayerId);
        boolean viewerCanAct = viewerPlayer != null && !viewerPlayer.isOusted();

        Optional<ActionView> currentAction = game.view().currentAction();
        Optional<ReferendumView> currentReferendum = game.view().currentReferendum();
        Optional<CombatView> currentCombat = game.view().currentCombat();
        boolean hasOngoingAction = currentAction.isPresent()
                || currentReferendum.isPresent()
                || currentCombat.isPresent();
        boolean minionMandatoryOnly = viewerPlayer != null && game.view().isMinionMandatoryOnly(viewerPlayer);

        if (mode == ClientSerializationMode.ALL) {
            ClientGame clientGame = projectGame(game.view());
            List<ClientPlayer> players = new ArrayList<>(orderedPlayers.size());
            for (PlayerView player : orderedPlayers) {
                players.add(projectPlayer(
                        game,
                        player,
                        viewerPlayerId,
                        viewerHandCards,
                        hasOngoingAction,
                        minionMandatoryOnly,
                        cryptCounts,
                        libraryCounts,
                        handCounts));
            }
            List<ClientEntity> entities = projectAndSortEntities(
                    game, tableCandidates, viewerPlayerId, viewerCanAct, viewerHandCards, hasOngoingAction,
                    minionMandatoryOnly);
            ClientGameAction clientGameAction = visibleGameAction.map(ClientStateSerializer::projectGameAction).orElse(null);
            List<ClientGameAction> gameActionStack = projectGameActionStack(visibleGameAction);
            ClientAction clientAction = currentAction.map(ClientStateSerializer::projectAction).orElse(null);
            ClientReferendum clientReferendum = currentReferendum.map(ClientStateSerializer::projectReferendum).orElse(null);
            ClientCombat clientCombat = currentCombat.map(ClientStateSerializer::projectCombat).orElse(null);
            ClientPrompts prompts = projectPrompts(
                    game,
                    viewerPlayer,
                    tableCandidates,
                    currentGameAction,
                    currentAction,
                    currentReferendum,
                    currentCombat);
            return new ClientGameUpdate(
                    ClientSerializationMode.ALL,
                    clientGame,
                    players,
                    entities,
                    null,
                    clientGameAction,
                    clientAction,
                    clientReferendum,
                    clientCombat,
                    prompts,
                    projectAllActionLogs(viewsById, hiddenLogId),
                    gameActionStack,
                    Boolean.TRUE);
        }

        return projectDirty(
                game,
                viewsById,
                orderedPlayers,
                tableCandidates,
                viewerPlayer,
                viewerPlayerId,
                viewerCanAct,
                viewerHandCards,
                hasOngoingAction,
                minionMandatoryOnly,
                currentGameAction,
                visibleGameAction,
                hiddenLogId,
                currentAction,
                currentReferendum,
                currentCombat,
                cryptCounts,
                libraryCounts,
                handCounts);
    }

    /**
     * Serializes the full visible state ({@link ClientSerializationMode#ALL}) as a JSON string.
     *
     * @param game           the game to serialize, must not be null
     * @param viewerPlayerId recipient player entity UUID, or {@code null} for spectator view
     * @return JSON representation of the projected {@link ClientGameUpdate}
     * @throws EngineSerializationException if JSON serialization fails
     * @throws NullPointerException         if {@code game} is null
     */
    public String toJson(Game game, UUID viewerPlayerId) {
        return toJson(game, viewerPlayerId, ClientSerializationMode.ALL);
    }

    /**
     * Serializes the projected state for a {@link PlayerView} recipient as a JSON string.
     *
     * @param game   the game to serialize, must not be null
     * @param viewer recipient player view, or {@code null} for spectator view
     * @param mode   full or incremental projection mode, must not be null
     * @return JSON representation of the projected {@link ClientGameUpdate}
     * @throws EngineSerializationException if JSON serialization fails
     * @throws NullPointerException         if {@code game} or {@code mode} is null
     */
    public String toJson(Game game, PlayerView viewer, ClientSerializationMode mode) {
        return toJson(game, viewer != null ? viewer.id() : null, mode);
    }

    /**
     * Serializes the projected state for the specified recipient as a JSON string.
     *
     * @param game           the game to serialize, must not be null
     * @param viewerPlayerId recipient player entity UUID, or {@code null} for spectator view
     * @param mode           full or incremental projection mode, must not be null
     * @return JSON representation of the projected {@link ClientGameUpdate}
     * @throws EngineSerializationException if JSON serialization fails
     * @throws NullPointerException         if {@code game} or {@code mode} is null
     */
    public String toJson(Game game, UUID viewerPlayerId, ClientSerializationMode mode) {
        ClientGameUpdate update = project(game, viewerPlayerId, mode);
        ObjectMapper mapper = objectMapper != null ? objectMapper : game.objectMapper();
        try {
            return mapper.writeValueAsString(update);
        } catch (JsonProcessingException e) {
            throw new EngineSerializationException("Failed to serialize client game state to JSON", e);
        }
    }

    private ClientGameUpdate projectDirty(
            Game game,
            Map<UUID, View> viewsById,
            List<PlayerView> orderedPlayers,
            List<View> tableCandidates,
            PlayerView viewerPlayer,
            UUID viewerPlayerId,
            boolean viewerCanAct,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            boolean minionMandatoryOnly,
            Optional<GameActionView> currentGameAction,
            Optional<GameActionView> visibleGameAction,
            UUID hiddenLogId,
            Optional<ActionView> currentAction,
            Optional<ReferendumView> currentReferendum,
            Optional<CombatView> currentCombat,
            Map<UUID, Integer> cryptCounts,
            Map<UUID, Integer> libraryCounts,
            Map<UUID, Integer> handCounts) {

        boolean contextEntityDirty = isContextEntityDirty(game, viewsById);
        boolean globalEffectDirty = hasDirtyGlobalAttributeEffect(game, viewsById);
        ClientGame clientGame = (game.isDirty(game.id()) || contextEntityDirty) ? projectGame(game.view()) : null;

        Set<UUID> affectedPlayerIds = collectAffectedPlayerIds(game, viewsById);
        boolean actionContextChanged = isActionContextChanged(game, contextEntityDirty, affectedPlayerIds, viewerPlayerId);

        List<ClientPlayer> players = new ArrayList<>();
        for (PlayerView player : orderedPlayers) {
            boolean includePlayer = globalEffectDirty
                    || affectedPlayerIds.contains(player.id())
                    || (player.id().equals(viewerPlayerId) && actionContextChanged);
            if (includePlayer) {
                players.add(projectPlayer(
                        game,
                        player,
                        viewerPlayerId,
                        viewerHandCards,
                        hasOngoingAction,
                        minionMandatoryOnly,
                        cryptCounts,
                        libraryCounts,
                        handCounts));
            }
        }

        List<View> dirtyViews = new ArrayList<>();
        for (View candidate : tableCandidates) {
            boolean directOrAttachedDirty = isViewOrAttachedDirty(game, viewsById, candidate.id());
            boolean refreshForGlobalEffect = globalEffectDirty && candidate.isInPlay();
            boolean refreshViewerActions = actionContextChanged
                    && viewerCanAct
                    && viewerPlayerId != null
                    && viewerPlayerId.equals(candidate.optionalId(Attributes.CONTROLLER).orElse(null))
                    && isActionRefreshEligible(game, candidate);
            if (directOrAttachedDirty || refreshForGlobalEffect || refreshViewerActions) {
                dirtyViews.add(candidate);
            }
        }
        List<ClientEntity> entities = projectAndSortEntities(
                game, dirtyViews, viewerPlayerId, viewerCanAct, viewerHandCards, hasOngoingAction,
                minionMandatoryOnly);

        List<UUID> removedEntityIds = collectRemovedEntityIds(game, viewsById, viewerPlayerId);

        boolean gameActionDirty = currentGameAction
                .map(ga -> actionContextChanged || game.isDirty(ga.id()))
                .orElse(false);
        boolean actionDirty = currentAction
                .map(a -> actionContextChanged
                        || isViewOrAttachedDirty(game, viewsById, a.actingMinionId())
                        || a.blockingMinionId()
                        .map(id -> isViewOrAttachedDirty(game, viewsById, id))
                        .orElse(false))
                .orElse(false);
        boolean referendumDirty = currentReferendum
                .map(r -> actionContextChanged || !affectedPlayerIds.isEmpty())
                .orElse(false);
        boolean combatDirty = currentCombat
                .map(c -> actionContextChanged
                        || isViewOrAttachedDirty(game, viewsById, c.actingMinionId())
                        || isViewOrAttachedDirty(game, viewsById, c.defendingMinionId()))
                .orElse(false);

        boolean anyContextDirty = actionContextChanged
                || gameActionDirty
                || actionDirty
                || referendumDirty
                || combatDirty;
        ClientGameAction clientGameAction = anyContextDirty
                ? visibleGameAction.map(ClientStateSerializer::projectGameAction).orElse(null)
                : null;
        List<ClientGameAction> gameActionStack = anyContextDirty
                ? projectGameActionStack(visibleGameAction)
                : null;
        ClientAction clientAction = anyContextDirty
                ? currentAction.map(ClientStateSerializer::projectAction).orElse(null)
                : null;
        ClientReferendum clientReferendum = anyContextDirty
                ? currentReferendum.map(ClientStateSerializer::projectReferendum).orElse(null)
                : null;
        ClientCombat clientCombat = anyContextDirty
                ? currentCombat.map(ClientStateSerializer::projectCombat).orElse(null)
                : null;
        ClientPrompts prompts = (viewerCanAct && anyContextDirty)
                ? projectPrompts(
                game,
                viewerPlayer,
                tableCandidates,
                currentGameAction,
                currentAction,
                currentReferendum,
                currentCombat)
                : null;

        return new ClientGameUpdate(
                ClientSerializationMode.DIRTY,
                clientGame,
                players,
                entities,
                removedEntityIds,
                clientGameAction,
                clientAction,
                clientReferendum,
                clientCombat,
                prompts,
                projectDirtyActionLogs(game, viewsById, hiddenLogId),
                gameActionStack,
                anyContextDirty ? Boolean.TRUE : null);
    }

    private static boolean isViewOrAttachedDirty(Game game, Map<UUID, View> viewsById, UUID viewId) {
        if (viewId == null) {
            return false;
        }
        if (game.isDirty(viewId)
                || game.dirtyOrigins().containsKey(viewId)
                || game.removedOrigins().containsKey(viewId)) {
            return true;
        }
        View view = viewsById.get(viewId);
        if (view != null) {
            for (View attached : view.attachedViews()) {
                if (game.isDirty(attached.id())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Optional<GameActionView> resolveCurrentGameAction(Game game, Map<UUID, View> viewsById) {
        return game.view().optionalId(Attributes.GAME_ACTION)
                .map(viewsById::get)
                .filter(GameActionView.class::isInstance)
                .map(GameActionView.class::cast);
    }

    private static boolean isActionRefreshEligible(Game game, View view) {
        Region region = view.optionalEnum(Attributes.REGION, Region.class, null);
        if (region == Region.UNCONTROLLED) {
            return true;
        }
        return view.isInPlay() && !view.isContested() && CardRequirements.isMinion().test(game, view);
    }

    private static Set<UUID> collectAffectedPlayerIds(Game game, Map<UUID, View> viewsById) {
        Set<UUID> affected = new HashSet<>();
        for (UUID dirtyId : game.dirtyEntities()) {
            View dirtyView = viewsById.get(dirtyId);
            if (dirtyView != null) {
                if (dirtyView.type() == EntityType.PLAYER) {
                    affected.add(dirtyView.id());
                } else if (!isNonProjectedInternalType(dirtyView.type()) && !isActionRelatedType(dirtyView.type())) {
                    dirtyView.optionalId(Attributes.CONTROLLER).ifPresent(affected::add);
                }
            }
        }
        for (Game.DirtyOrigin origin : game.dirtyOrigins().values()) {
            if (origin.controllerId() != null
                    && !isNonProjectedInternalType(origin.type())
                    && !isActionRelatedType(origin.type())) {
                affected.add(origin.controllerId());
            }
        }
        for (Game.DirtyOrigin origin : game.removedOrigins().values()) {
            if (origin.controllerId() != null
                    && !isNonProjectedInternalType(origin.type())
                    && !isActionRelatedType(origin.type())) {
                affected.add(origin.controllerId());
            }
        }
        return affected;
    }

    private static boolean hasDirtyGlobalAttributeEffect(Game game, Map<UUID, View> viewsById) {
        for (UUID dirtyId : game.dirtyEntities()) {
            View dirtyView = viewsById.get(dirtyId);
            if (dirtyView != null && hasAnyGlobalAttributeEffect(dirtyView)) {
                return true;
            }
        }
        for (Game.DirtyOrigin origin : game.removedOrigins().values()) {
            Region r = origin.region();
            if (r == Region.IN_PLAY || r == Region.READY || r == Region.TORPOR) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnyGlobalAttributeEffect(View view) {
        if (view.optionalCard().map(ClientStateSerializer::cardHasGlobalAttributeEffect).orElse(false)) {
            return true;
        }
        return view.optionalMergedCard().map(ClientStateSerializer::cardHasGlobalAttributeEffect).orElse(false);
    }

    private static boolean cardHasGlobalAttributeEffect(Card card) {
        return card.attributeEffects().stream().anyMatch(AttributeEffect::isGlobal);
    }

    private static boolean isContextEntityDirty(Game game, Map<UUID, View> viewsById) {
        for (UUID dirtyId : game.dirtyEntities()) {
            View dirtyView = viewsById.get(dirtyId);
            if (dirtyView != null && isActionRelatedType(dirtyView.type())) {
                return true;
            }
        }
        for (Game.DirtyOrigin origin : game.dirtyOrigins().values()) {
            if (isActionRelatedType(origin.type())) {
                return true;
            }
        }
        for (Game.DirtyOrigin origin : game.removedOrigins().values()) {
            if (isActionRelatedType(origin.type())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isActionContextChanged(
            Game game,
            boolean contextEntityDirty,
            Set<UUID> affectedPlayerIds,
            UUID viewerPlayerId) {
        if (game.isDirty(game.id()) || contextEntityDirty) {
            return true;
        }
        return viewerPlayerId != null && affectedPlayerIds.contains(viewerPlayerId);
    }

    private static List<UUID> collectRemovedEntityIds(
            Game game,
            Map<UUID, View> viewsById,
            UUID viewerPlayerId) {
        Set<UUID> removed = new HashSet<>();
        for (Map.Entry<UUID, Game.DirtyOrigin> entry : game.removedOrigins().entrySet()) {
            Game.DirtyOrigin origin = entry.getValue();
            if (origin.type() == EntityType.ACTION_LOG
                    || isVisibleToViewer(game, origin.type(), origin.region(), origin.controllerId(), viewerPlayerId)) {
                removed.add(entry.getKey());
            }
        }
        for (Map.Entry<UUID, Game.DirtyOrigin> entry : game.dirtyOrigins().entrySet()) {
            UUID entityId = entry.getKey();
            Game.DirtyOrigin origin = entry.getValue();
            if (!isVisibleToViewer(game, origin.type(), origin.region(), origin.controllerId(), viewerPlayerId)) {
                continue;
            }
            View current = viewsById.get(entityId);
            if (current == null) {
                removed.add(entityId);
                continue;
            }
            Region currentRegion = current.optionalEnum(Attributes.REGION, Region.class, null);
            UUID currentController = current.optionalId(Attributes.CONTROLLER).orElse(null);
            if (!isVisibleToViewer(game, current.type(), currentRegion, currentController, viewerPlayerId)) {
                removed.add(entityId);
            }
        }
        if (removed.isEmpty()) {
            return null;
        }
        List<UUID> sorted = new ArrayList<>(removed);
        sorted.sort(Comparator.naturalOrder());
        return sorted;
    }

    private static PlayerView resolveViewerPlayer(Map<UUID, View> viewsById, UUID viewerPlayerId) {
        if (viewerPlayerId == null) {
            return null;
        }
        View view = viewsById.get(viewerPlayerId);
        return view instanceof PlayerView player ? player : null;
    }

    private static List<PlayerView> orderPlayers(Game game, List<PlayerView> allPlayerViews) {
        List<PlayerView> ordered = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        List<PlayerView> seated = game.view().players();
        if (seated != null) {
            for (PlayerView player : seated) {
                if (seen.add(player.id())) {
                    ordered.add(player);
                }
            }
        }
        List<PlayerView> remaining = new ArrayList<>();
        for (PlayerView player : allPlayerViews) {
            if (seen.add(player.id())) {
                remaining.add(player);
            }
        }
        remaining.sort(Comparator.comparing(View::id));
        ordered.addAll(remaining);
        return ordered;
    }

    private ClientGame projectGame(GameView gameView) {
        Map<String, String> attributes = projectPlainAttributes(gameView, profile.gameAttributes());
        UUID activePlayerId = gameView.optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        UUID impulsePlayerId = gameView.impulsePlayerId().orElse(null);
        return new ClientGame(
                gameView.id(),
                activePlayerId,
                impulsePlayerId,
                attributes != null ? attributes : Map.of());
    }

    private ClientPlayer projectPlayer(
            Game game,
            PlayerView player,
            UUID viewerPlayerId,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            boolean minionMandatoryOnly,
            Map<UUID, Integer> cryptCounts,
            Map<UUID, Integer> libraryCounts,
            Map<UUID, Integer> handCounts) {
        Map<String, String> plainAttrs = projectPlainAttributes(player, profile.playerAttributes());
        Map<String, ClientValue> evaluatedAttrs = projectEvaluatedAttributes(
                player, profile.playerEvaluatedAttributes());
        if (evaluatedAttrs == null) {
            evaluatedAttrs = new LinkedHashMap<>();
        }
        if (evaluatedAttrs.containsKey(Attributes.HAND_SIZE)) {
            evaluatedAttrs.put(
                    Attributes.HAND_SIZE,
                    new ClientValue(
                            String.valueOf(player.effectiveHandSize()),
                            player.effectiveHandSizeExplanations()));
        }
        evaluatedAttrs.put(
                Attributes.MASTER_ACTIONS,
                new ClientValue(
                        String.valueOf(player.masterActions()),
                        player.masterActionExplanations()));
        evaluatedAttrs.put(
                Attributes.TRANSFERS,
                new ClientValue(
                        String.valueOf(player.transfers()),
                        player.transferExplanations()));
        evaluatedAttrs.put(
                Attributes.DISCARD_ACTIONS,
                new ClientValue(
                        String.valueOf(player.discardActions()),
                        player.discardActionExplanations()));
        boolean ousted = player.isOusted();
        int cryptCount = ousted ? 0 : cryptCounts.getOrDefault(player.id(), 0);
        int libraryCount = ousted ? 0 : libraryCounts.getOrDefault(player.id(), 0);
        int handCount = ousted ? 0 : handCounts.getOrDefault(player.id(), 0);

        boolean isSelf = viewerPlayerId != null && viewerPlayerId.equals(player.id());
        List<ClientChooseAction> possibleActions = isSelf
                ? collectPlayerPossibleActions(
                game, player, viewerHandCards, hasOngoingAction, minionMandatoryOnly)
                : null;

        return new ClientPlayer(
                player.id(),
                plainAttrs != null ? plainAttrs : Map.of(),
                evaluatedAttrs,
                cryptCount,
                libraryCount,
                handCount,
                possibleActions);
    }

    private List<ClientEntity> projectAndSortEntities(
            Game game,
            List<View> views,
            UUID viewerPlayerId,
            boolean viewerCanAct,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            boolean minionMandatoryOnly) {
        List<View> sortedViews = new ArrayList<>(views);
        sortedViews.sort(Comparator
                .comparingInt((View v) -> v.optionalEnum(Attributes.REGION, Region.class, Region.IN_PLAY).ordinal())
                .thenComparing(
                        v -> v.optionalId(Attributes.CONTROLLER).orElse(null),
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparingInt(v -> v.optionalInteger(Attributes.INDEX, Integer.MAX_VALUE))
                .thenComparing(View::id));

        List<ClientEntity> result = new ArrayList<>(sortedViews.size());
        for (View view : sortedViews) {
            result.add(projectEntity(
                    game, view, viewerPlayerId, viewerCanAct, viewerHandCards, hasOngoingAction, minionMandatoryOnly));
        }
        return result;
    }

    private ClientEntity projectEntity(
            Game game,
            View view,
            UUID viewerPlayerId,
            boolean viewerCanAct,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            boolean minionMandatoryOnly) {
        Region region = view.region();
        UUID controllerId = view.optionalId(Attributes.CONTROLLER).orElse(null);
        boolean isSelf = viewerPlayerId != null && viewerPlayerId.equals(controllerId);

        String cardId = view.optionalString(Attributes.CARD_ID).orElse(null);
        Map<String, String> plainAttrs = null;
        Map<String, ClientValue> evaluatedAttrs = null;
        List<ClientChooseAction> usableActions = null;

        switch (region) {
            case HAND -> plainAttrs = projectPlainAttributes(view, profile.handAttributes());
            case ASH_HEAP -> plainAttrs = projectPlainAttributes(view, profile.ashHeapAttributes());
            case REMOVED -> {
                if ((view.optionalBoolean(Attributes.HUKROS_STASHED_CARD, false)
                        || view.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)
                        || view.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                        || view.optionalBoolean(
                        net.vekn.vtes.cards.library.master.MasterShard1StubHelpersB.BLESSING_OF_THE_BEAST_STORED_FLAG,
                        false))
                        && !isSelf) {
                    cardId = null;
                }
                plainAttrs = projectPlainAttributes(view, profile.removedAttributes());
            }
            case RESEARCH -> {
                if (!isSelf) {
                    cardId = null;
                }
                plainAttrs = projectPlainAttributes(view, profile.removedAttributes());
            }
            case AS_IS_PLAYED -> plainAttrs = projectPlainAttributes(view, profile.asIsPlayedAttributes());
            case UNCONTROLLED -> {
                boolean isFaceUpUncontrolled = view.optionalCard()
                        .map(net.vekn.vtes.cards.Card::isAlly)
                        .orElse(false)
                        || view.optionalId(Attributes.ATTACHED_TO).isPresent();
                boolean privatelyRevealedToViewer = viewerPlayerId != null
                        && viewerPlayerId.equals(view.optionalId(Attributes.PRIVATE_PEEK_VIEWER).orElse(null));
                if (isSelf) {
                    plainAttrs = projectPlainAttributes(view, profile.uncontrolledSelfAttributes());
                    usableActions = viewerCanAct
                            ? collectSelfAssignedActions(game, view, hasOngoingAction, minionMandatoryOnly)
                            : List.of();
                } else {
                    if (!isFaceUpUncontrolled && !privatelyRevealedToViewer) {
                        cardId = null;
                    }
                    plainAttrs = projectPlainAttributes(view, profile.uncontrolledOtherAttributes());
                }
            }
            case READY, TORPOR, INCAPACITATED, IN_PLAY, CONTESTED -> {
                boolean isMinion = CardRequirements.isMinion().test(game, view);
                boolean isVampire = isMinion && CardRequirements.isVampire().test(game, view);
                evaluatedAttrs = projectInPlayEvaluatedAttributes(view, isMinion, isVampire);
                if (isSelf && viewerCanAct) {
                    if (view.isInPlay() && !view.isContested() && isMinion) {
                        usableActions = collectMinionUsableActions(
                                game, view, viewerHandCards, hasOngoingAction, minionMandatoryOnly);
                    } else if (view.isContested()) {
                        usableActions = collectSelfAssignedActions(
                                game, view, hasOngoingAction, minionMandatoryOnly);
                    }
                }
            }
            default -> {
                // Non-projected regions are filtered beforehand
            }
        }

        return new ClientEntity(
                view.id(),
                view.type(),
                region,
                controllerId,
                cardId,
                plainAttrs,
                evaluatedAttrs,
                usableActions);
    }

    private static List<ClientActionLogEntry> projectAllActionLogs(Map<UUID, View> viewsById, UUID hiddenLogId) {
        List<ClientActionLogEntry> entries = viewsById.values().stream()
                .filter(ActionLogView.class::isInstance)
                .map(ActionLogView.class::cast)
                .filter(log -> hiddenLogId == null || !hiddenLogId.equals(log.id()))
                .sorted(Comparator.comparingInt(ActionLogView::sequence))
                .map(ClientStateSerializer::projectActionLog)
                .toList();
        return entries.isEmpty() ? null : entries;
    }

    private static List<ClientActionLogEntry> projectDirtyActionLogs(
            Game game,
            Map<UUID, View> viewsById,
            UUID hiddenLogId) {
        List<ClientActionLogEntry> entries = game.dirtyEntities().stream()
                .map(viewsById::get)
                .filter(ActionLogView.class::isInstance)
                .map(ActionLogView.class::cast)
                .filter(log -> hiddenLogId == null || !hiddenLogId.equals(log.id()))
                .sorted(Comparator.comparingInt(ActionLogView::sequence))
                .map(ClientStateSerializer::projectActionLog)
                .toList();
        return entries.isEmpty() ? null : entries;
    }

    private static ClientActionLogEntry projectActionLog(ActionLogView log) {
        return new ClientActionLogEntry(
                log.id(),
                log.parentId().orElse(null),
                log.sequence(),
                log.round(),
                log.phase(),
                log.actionType(),
                log.gameActionId(),
                log.label(),
                log.optionalCardId().orElse(null),
                log.playerId(),
                log.playerName(),
                log.minionId().orElse(null),
                log.minionName().orElse(null),
                log.detail().orElse(null),
                log.isCancelled());
    }

    private static List<ClientGameAction> projectGameActionStack(Optional<GameActionView> topOpt) {
        if (topOpt.isEmpty()) {
            return null;
        }
        List<ClientGameAction> stack = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        GameActionView current = topOpt.get();
        while (current != null && visited.add(current.id())) {
            stack.add(projectGameAction(current));
            current = current.parent();
        }
        Collections.reverse(stack);
        return stack;
    }

    private static ClientGameAction projectGameAction(GameActionView ga) {
        Map<String, String> arguments = new LinkedHashMap<>();
        for (GameActionArgument arg : ga.definition().arguments()) {
            String name = arg.name();
            ga.optionalString(name).ifPresent(val -> arguments.put(name, val));
        }
        List<String> disciplines = ga.effectDisciplines();
        if (disciplines.isEmpty()) {
            disciplines = ga.definition().requiredDisciplines();
        }
        String effectLevel = ga.effectLevel().orElse(ga.definition().effectLevel());
        return new ClientGameAction(
                ga.id(),
                ga.definition().id(),
                ga.actionType(),
                ga.state(),
                ga.controllerId(),
                ga.subjectId().orElse(null),
                ga.providerId().orElse(null),
                ga.optionalId(Attributes.PARENT).orElse(null),
                ga.currentArgumentName().orElse(null),
                ga.remainingArgumentNames(),
                arguments,
                effectLevel,
                disciplines.isEmpty() ? null : disciplines);
    }

    private static ClientAction projectAction(ActionView action) {
        Map<String, String> arguments = new LinkedHashMap<>();
        for (String argName : action.argumentNames()) {
            action.argument(argName).ifPresent(val -> arguments.put(argName, val));
        }
        for (String standardArg : ACTION_EFFECT_ARGUMENTS) {
            if (!arguments.containsKey(standardArg)) {
                action.argument(standardArg).ifPresent(val -> arguments.put(standardArg, val));
            }
        }
        List<ClientActionEffect> effects = action.attachedEffects().stream()
                .map(ClientStateSerializer::projectActionEffect)
                .toList();
        List<String> disciplines = action.effectDisciplines();
        List<String> bleedExplanations = action.actionKind() == ActionKind.BLEED
                ? action.bleedAmountExplanations()
                : null;
        return new ClientAction(
                action.id(),
                action.actionDefinitionId(),
                action.actionKind(),
                action.state(),
                action.outcome().orElse(null),
                action.actingMinionId(),
                action.actingPlayerId(),
                action.optionalCardId().orElse(null),
                action.sourceCardId().orElse(null),
                action.effectLevel().orElse(null),
                action.isDirected(),
                action.targetPlayerId().orElse(null),
                action.targetMinionId().orElse(null),
                action.targetCardId().orElse(null),
                action.blockingMinionId().orElse(null),
                action.currentBlockingPlayerId().orElse(null),
                action.blockAttempt(),
                action.blockingOrder(),
                action.declinedBlockPlayerIds(),
                action.attemptedBlockerIds(),
                action.impulsePlayerId().orElse(null),
                action.consecutivePasses(),
                action.stealth(),
                action.intercept(),
                action.bleedAmount(),
                action.huntAmount(),
                arguments,
                effects,
                disciplines.isEmpty() ? null : disciplines,
                bleedExplanations);
    }

    private static ClientActionEffect projectActionEffect(ActionEffectView effect) {
        Map<String, String> arguments = new LinkedHashMap<>();
        for (String standardArg : ACTION_EFFECT_ARGUMENTS) {
            effect.optionalString(standardArg).ifPresent(val -> arguments.put(standardArg, val));
        }
        List<String> disciplines = effect.effectDisciplines();
        return new ClientActionEffect(
                effect.id(),
                effect.actionEffectDefinitionId(),
                effect.effectKind(),
                effect.optionalCardId().orElse(null),
                effect.optionalId(Attributes.SOURCE_CARD).orElse(null),
                effect.subjectId().orElse(null),
                effect.effectPlayerId().orElse(null),
                effect.effectLevel().orElse(null),
                effect.blockAttempt(),
                effect.index(),
                effect.isLimitedBleed(),
                arguments,
                disciplines.isEmpty() ? null : disciplines);
    }

    private static ClientReferendum projectReferendum(ReferendumView referendum) {
        Map<String, String> arguments = new LinkedHashMap<>();
        for (String argName : referendum.argumentNames()) {
            referendum.argument(argName).ifPresent(val -> arguments.put(argName, val));
        }
        referendum.allocationsRaw().ifPresent(raw -> arguments.putIfAbsent(Attributes.ALLOCATIONS, raw));
        referendum.optionalString(Attributes.ALLOWED_VOTER_SECTS)
                .ifPresent(val -> arguments.putIfAbsent(Attributes.ALLOWED_VOTER_SECTS, val));
        referendum.optionalString(Attributes.PROHIBITED_VOTER_SECTS)
                .ifPresent(val -> arguments.putIfAbsent(Attributes.PROHIBITED_VOTER_SECTS, val));
        referendum.optionalString(Attributes.NON_PATH_VOTE_PENALTIES)
                .ifPresent(val -> arguments.putIfAbsent(Attributes.NON_PATH_VOTE_PENALTIES, val));
        List<ClientCastVote> castVotes = referendum.castVotes().stream()
                .map(v -> new ClientCastVote(v.kind(), v.sourceId(), v.playerId(), v.side(), v.amount()))
                .toList();
        List<ClientCastBallot> castBallots = referendum.castBallots().stream()
                .map(b -> new ClientCastBallot(b.minionId(), b.playerId(), b.side()))
                .toList();
        return new ClientReferendum(
                referendum.id(),
                referendum.referendumDefinitionId(),
                referendum.state(),
                referendum.outcome().orElse(null),
                referendum.callingPlayerId(),
                referendum.callingMinionId().orElse(null),
                referendum.actionId().orElse(null),
                referendum.optionalCardId().orElse(null),
                referendum.sourceCardId().orElse(null),
                referendum.targetPlayerId().orElse(null),
                referendum.targetMinionId().orElse(null),
                referendum.impulsePlayerId().orElse(null),
                referendum.consecutivePasses(),
                referendum.castVotesFor(),
                referendum.castVotesAgainst(),
                referendum.priscusVotesFor(),
                referendum.priscusVotesAgainst(),
                referendum.effectiveVotesFor(),
                referendum.effectiveVotesAgainst(),
                referendum.ballotsFor(),
                referendum.ballotsAgainst(),
                referendum.passedBy(),
                referendum.isEdgeBurned(),
                referendum.abstainingMinionIds(),
                arguments,
                castVotes,
                castBallots,
                referendum.forcedVoteReasons());
    }

    private static ClientCombat projectCombat(CombatView combat) {
        UUID actingMinionId = combat.actingMinionId();
        UUID defendingMinionId = combat.defendingMinionId();
        List<ClientDamagePacket> packets = combat.pendingDamagePackets().stream()
                .map(ClientDamagePacket::from)
                .toList();
        List<ClientPendingRegionChange> regionChanges = combat.pendingRegionChanges().values().stream()
                .map(ClientPendingRegionChange::from)
                .toList();
        List<ClientCombatEffect> effects = combat.attachedEffects().stream()
                .map(ClientStateSerializer::projectCombatEffect)
                .toList();
        return new ClientCombat(
                combat.id(),
                combat.parentActionId().orElse(null),
                actingMinionId,
                defendingMinionId,
                combat.actingPlayerId(),
                combat.defendingPlayerId(),
                combat.round(),
                combat.step(),
                combat.range(),
                combat.strikePass(),
                combat.impulsePlayerId().orElse(null),
                combat.consecutivePasses(),
                combat.pressContinues(),
                combat.combatEndedByStrike(),
                combat.continueActionAfterCombat(),
                combat.effectiveStrength(actingMinionId),
                combat.effectiveStrength(defendingMinionId),
                combat.additionalStrikes(actingMinionId),
                combat.additionalStrikes(defendingMinionId),
                combat.hasDodged(actingMinionId),
                combat.hasDodged(defendingMinionId),
                combat.lastManeuverMinionId().orElse(null),
                combat.lastPressMinionId().orElse(null),
                combat.actingDeclaredStrike().map(ClientDeclaredStrike::from).orElse(null),
                combat.defendingDeclaredStrike().map(ClientDeclaredStrike::from).orElse(null),
                packets,
                regionChanges,
                effects,
                combat.combatLog());
    }

    private static ClientCombatEffect projectCombatEffect(CombatEffectView effect) {
        List<String> disciplines = effect.effectDisciplines();
        if (disciplines.isEmpty()) {
            String usedRaw = effect.optionalString(Attributes.EFFECT_USED_DISCIPLINES).orElse(null);
            if (usedRaw != null && !usedRaw.isBlank()) {
                disciplines = Arrays.stream(usedRaw.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();
            }
        }
        return new ClientCombatEffect(
                effect.id(),
                effect.definitionId(),
                effect.duration(),
                effect.index(),
                effect.usesRemaining(),
                effect.subjectId().orElse(null),
                effect.sourceCardId().orElse(null),
                effect.optionalCardId().orElse(null),
                effect.effectLevel().orElse(null),
                effect.targetMinionId().orElse(null),
                effect.amount().orElse(null),
                disciplines.isEmpty() ? null : disciplines);
    }

    private static ClientPrompts projectPrompts(
            Game game,
            PlayerView viewerPlayer,
            List<View> tableCandidates,
            Optional<GameActionView> currentGameAction,
            Optional<ActionView> currentAction,
            Optional<ReferendumView> currentReferendum,
            Optional<CombatView> currentCombat) {
        if (viewerPlayer == null || viewerPlayer.isOusted()) {
            return null;
        }
        UUID viewerId = viewerPlayer.id();

        ClientArgumentPrompt argumentPrompt = currentGameAction
                .filter(ga -> ga.state() == GameActionState.GATHERING_ARGUMENTS)
                .filter(ga -> !StandardGameActions.GAME_OF_MALKAV_CHOOSE.equals(ga.definition().id()))
                .filter(ga -> viewerId.equals(ga.argumentPromptPlayerId()))
                .flatMap(ga -> ga.currentArgumentName().map(argName -> {
                    GameActionDefinition def = ga.definition();
                    List<String> discs = def.requiredDisciplines();
                    ClientLocalizedText actionDescI18n = def.localizedDescription(game, null);
                    String actionDesc = actionDescI18n != null ? actionDescI18n.fallback() : def.description();
                    return new ClientArgumentPrompt(
                            ga.id(),
                            def.id(),
                            def.displayLabel(),
                            actionDesc,
                            discs.isEmpty() ? null : discs,
                            resolveGameActionCardId(ga),
                            argName,
                            ga.currentArgument().map(GameActionArgument::description).orElse(null),
                            ga.remainingArgumentNames(),
                            ga.argumentPromptSpec().orElse(null),
                            actionDescI18n,
                            ga.isCancellableDuringArguments() && viewerId.equals(ga.controllerId())
                                    ? Boolean.TRUE
                                    : Boolean.FALSE);
                }))
                .orElse(null);

        ClientSecretChoicePrompt secretChoice = buildSecretChoicePrompt(
                game, viewerId, currentGameAction.orElse(null));

        ClientPayCostPrompt payCostPrompt = buildPayCostPrompt(
                game, viewerId, currentGameAction.orElse(null));

        boolean blockedByStackOrCancel = game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                || game.view().currentWindow() == GameWindow.PAY_COST
                || currentGameAction.isPresent();

        ClientActionPrompt actionPrompt = !blockedByStackOrCancel
                ? currentAction
                .map(action -> buildActionPrompt(game, viewerId, tableCandidates, action))
                .orElse(null)
                : null;

        ClientReferendumPrompt referendumPrompt = !blockedByStackOrCancel
                ? currentReferendum
                .map(ref -> buildReferendumPrompt(viewerPlayer, tableCandidates, ref))
                .orElse(null)
                : null;

        ClientCombatPrompt combatPrompt = !blockedByStackOrCancel
                ? currentCombat
                .map(combat -> buildCombatPrompt(viewerId, combat))
                .orElse(null)
                : null;

        if (argumentPrompt == null
                && actionPrompt == null
                && referendumPrompt == null
                && combatPrompt == null
                && secretChoice == null
                && payCostPrompt == null) {
            return ClientPrompts.empty();
        }
        return new ClientPrompts(argumentPrompt, actionPrompt, referendumPrompt, combatPrompt, secretChoice, payCostPrompt);
    }

    private static ClientPayCostPrompt buildPayCostPrompt(
            Game game,
            UUID viewerId,
            GameActionView currentGameAction) {
        if (game.view().currentWindow() != GameWindow.PAY_COST || currentGameAction == null) {
            return null;
        }
        if (!StandardGameActions.PAY_COST.equals(currentGameAction.definition().id())) {
            return null;
        }
        UUID payingPlayerId = currentGameAction.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null);
        if (payingPlayerId == null || !payingPlayerId.equals(viewerId)) {
            return null;
        }
        String sourceCardId = currentGameAction.optionalId(Attributes.COST_SOURCE_CARD)
                .map(game::getView)
                .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                .orElse(null);
        String sourceCardName = sourceCardId != null
                ? java.util.Optional.ofNullable(game.cards().byId(sourceCardId))
                .map(net.vekn.vtes.cards.Card::name)
                .orElse(null)
                : null;
        int remBlood = currentGameAction.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
        int remPool = currentGameAction.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
        boolean canPayRemaining = net.vekn.vtes.effects.CardCostCalculator.canPayRemainingFromDefault(game, currentGameAction);
        return new ClientPayCostPrompt(
                currentGameAction.id(),
                payingPlayerId,
                sourceCardId,
                sourceCardName,
                remBlood,
                remPool,
                canPayRemaining);
    }

    private static ClientSecretChoicePrompt buildSecretChoicePrompt(
            Game game,
            UUID viewerId,
            GameActionView currentGameAction) {
        GameView gameView = game.view();
        UUID choiceId = gameView.optionalId(Attributes.SECRET_CHOICE_ID).orElse(null);
        if (choiceId == null) {
            return null;
        }
        String cardId = gameView.optionalString(Attributes.SECRET_CHOICE_CARD_ID).orElse("100800");
        UUID casterId = gameView.optionalId(Attributes.SECRET_CHOICE_CASTER).orElse(null);
        boolean revealed = gameView.optionalBoolean(Attributes.SECRET_CHOICE_REVEALED, false);
        String playersRaw = gameView.optionalString(Attributes.SECRET_CHOICE_PLAYERS).orElse("");
        if (playersRaw.isBlank()) {
            return null;
        }
        Map<UUID, Integer> submissions = StandardGameActions.parseSecretChoiceSubmissions(
                gameView.optionalString(Attributes.SECRET_CHOICE_SUBMISSIONS).orElse(""));
        Map<UUID, int[]> results = StandardGameActions.parseSecretChoiceResults(
                gameView.optionalString(Attributes.SECRET_CHOICE_RESULTS).orElse(""));

        List<ClientSecretChoicePrompt.PlayerStatus> statuses = new ArrayList<>();
        for (String token : playersRaw.split(",")) {
            if (token.isBlank()) {
                continue;
            }
            UUID pid = UUID.fromString(token.trim());
            String pname = game.views()
                    .filter(v -> pid.equals(v.id()))
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .map(p -> p.optionalString(Attributes.PLAYER_NAME).orElse(pid.toString()))
                    .findFirst()
                    .orElse(pid.toString());
            if (revealed) {
                int[] res = results.get(pid);
                Integer chosen = res != null ? res[0] : submissions.get(pid);
                Integer delta = res != null ? res[1] : null;
                statuses.add(new ClientSecretChoicePrompt.PlayerStatus(pid, pname, true, chosen, delta));
            } else {
                statuses.add(new ClientSecretChoicePrompt.PlayerStatus(
                        pid, pname, submissions.containsKey(pid), null, null));
            }
        }
        int max = viewerId.equals(casterId) ? 6 : 5;
        Integer myChoice = submissions.get(viewerId);
        UUID gaId = currentGameAction != null
                && StandardGameActions.GAME_OF_MALKAV_CHOOSE.equals(currentGameAction.definition().id())
                ? currentGameAction.id()
                : null;
        return new ClientSecretChoicePrompt(
                choiceId, gaId, cardId, "Game of Malkav", 1, max, myChoice, revealed, List.copyOf(statuses));
    }

    private static String resolveGameActionCardId(GameActionView ga) {
        return ga.definition().cardId()
                .or(() -> ga.provider().flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                .or(() -> ga.subject().flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                .orElse(null);
    }

    private static ClientActionPrompt buildActionPrompt(
            Game game,
            UUID viewerId,
            List<View> tableCandidates,
            ActionView action) {
        ActionState state = action.state();
        if (state != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && state != ActionState.MODIFY_ACTION
                && state != ActionState.SELECT_BLOCKERS
                && state != ActionState.BLOCK_ATTEMPT
                && state != ActionState.ACTION_BLOCKED
                && state != ActionState.BLOCKS_DECLINED
                && state != ActionState.POST_BLOCK
                && state != ActionState.POST_ACTION) {
            return null;
        }
        if (!Optional.of(viewerId).equals(action.impulsePlayerId())) {
            return null;
        }
        boolean hasBlocker = action.blockingMinionId().isPresent();
        boolean canPassImpulse = action.canPlayerPassImpulse(viewerId);
        boolean canDeclineBlocks = action.canPlayerDeclineBlocks(viewerId);
        boolean canCeaseBlock = action.canPlayerCeaseBlock(viewerId);
        boolean canDeclareBlocked = state == ActionState.BLOCK_ATTEMPT
                && hasBlocker
                && viewerId.equals(action.actingPlayerId())
                && action.intercept() >= action.stealth();
        List<UUID> eligibleBlockerIds = action.canPlayerDeclareBlock(viewerId)
                ? tableCandidates.stream()
                .filter(v -> viewerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.canDeclareBlock().test(game, v))
                .map(View::id)
                .sorted()
                .toList()
                : List.of();
        return new ClientActionPrompt(
                action.id(),
                state,
                canPassImpulse,
                canDeclineBlocks,
                canCeaseBlock,
                canDeclareBlocked,
                eligibleBlockerIds);
    }

    private static ClientReferendumPrompt buildReferendumPrompt(
            PlayerView viewerPlayer,
            List<View> tableCandidates,
            ReferendumView referendum) {
        ReferendumState state = referendum.state();
        if (state != ReferendumState.PRE_POLLING
                && state != ReferendumState.POLLING
                && state != ReferendumState.POST_REFERENDUM) {
            return null;
        }
        UUID viewerId = viewerPlayer.id();
        if (!Optional.of(viewerId).equals(referendum.impulsePlayerId())) {
            return null;
        }
        boolean polling = state == ReferendumState.POLLING;
        boolean canBurnEdge = polling && referendum.canBurnEdgeForVote(viewerId);
        int availablePlayerVotes = polling ? referendum.availableVotesForPlayer(viewerPlayer) : 0;
        List<ClientVoteSource> availableMinionVotes = polling
                ? tableCandidates.stream()
                .filter(v -> viewerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .sorted(Comparator.comparing(View::id))
                .map(v -> new Object() {
                    final UUID id = v.id();
                    final int votes = referendum.availableVotesForMinion(v);
                })
                .filter(entry -> entry.votes > 0)
                .map(entry -> new ClientVoteSource(entry.id, entry.votes))
                .toList()
                : List.of();
        List<UUID> availableBallotMinionIds = polling
                ? tableCandidates.stream()
                .filter(v -> viewerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .sorted(Comparator.comparing(View::id))
                .filter(v -> referendum.availableBallotsForMinion(v) >= 1)
                .map(View::id)
                .toList()
                : List.of();
        return new ClientReferendumPrompt(
                referendum.id(),
                state,
                true,
                canBurnEdge,
                availablePlayerVotes,
                availableMinionVotes,
                availableBallotMinionIds);
    }

    private static ClientCombatPrompt buildCombatPrompt(UUID viewerId, CombatView combat) {
        if (!viewerId.equals(combat.actingPlayerId()) && !viewerId.equals(combat.defendingPlayerId())) {
            return null;
        }
        if (!Optional.of(viewerId).equals(combat.impulsePlayerId())) {
            return null;
        }
        CombatStep step = combat.step();
        UUID minionId = combat.combatantForPlayer(viewerId);
        boolean mandatoryManeuver = step == CombatStep.DETERMINE_RANGE
                && combat.hasUnfulfilledMandatoryManeuver(minionId);
        boolean mandatoryPress = step == CombatStep.PRESS
                && combat.hasUnfulfilledMandatoryPress(minionId);
        boolean canPassImpulse = combat.isInteractiveImpulseStep(step)
                && !mandatoryManeuver
                && !mandatoryPress;

        List<ClientManeuverOption> maneuverOptions = step == CombatStep.DETERMINE_RANGE
                ? combat.availableManeuverGrants(minionId).stream()
                .map(avail -> new ClientManeuverOption(
                        avail.sourceId(),
                        avail.grant().grantId(),
                        avail.targetRange(),
                        avail.grant().isMandatory(),
                        avail.grant().usage()))
                .toList()
                : List.of();

        List<ClientStrikeOption> strikeOptions = step == CombatStep.CHOOSE_STRIKES
                ? combat.legalStrikeCandidates(minionId).stream()
                .map(candidate -> ClientStrikeOption.from(
                        candidate, combat.previewStrikeDamage(minionId, candidate)))
                .toList()
                : List.of();
        boolean strikeCommitted = step == CombatStep.CHOOSE_STRIKES
                && (combat.isStrikeCommitted(minionId)
                || (strikeOptions.size() == 1 && strikeOptions.getFirst().kind() == StrikeKind.NONE));

        List<ClientPreventionOption> preventionOptions = step == CombatStep.DAMAGE_RESOLUTION
                ? combat.availablePreventionGrants(minionId).stream()
                .map(avail -> new ClientPreventionOption(
                        avail.sourceId(),
                        avail.spec().grantId(),
                        avail.remainingAmount(),
                        avail.targetPacketIds(),
                        avail.spec().allowedTypes().stream()
                                .sorted(Comparator.comparingInt(DamageType::ordinal))
                                .toList(),
                        avail.spec().allowedSources().stream()
                                .sorted(Comparator.comparingInt(DamageSourceKind::ordinal))
                                .toList(),
                        avail.spec().usage()))
                .toList()
                : List.of();

        List<ClientPressOption> pressOptions = step == CombatStep.PRESS
                ? combat.availablePressGrants(minionId).stream()
                .map(avail -> new ClientPressOption(
                        avail.sourceId(),
                        avail.grant().grantId(),
                        avail.direction(),
                        avail.grant().isMandatory(),
                        avail.grant().usage()))
                .toList()
                : List.of();

        return new ClientCombatPrompt(
                combat.id(),
                step,
                minionId,
                canPassImpulse,
                mandatoryManeuver,
                mandatoryPress,
                maneuverOptions,
                strikeOptions,
                preventionOptions,
                pressOptions,
                strikeCommitted);
    }

    private static Map<String, String> projectPlainAttributes(View view, Set<String> keys) {
        if (keys.isEmpty()) {
            return null;
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (String key : keys) {
            String value = view.get(key);
            if (value != null) {
                result.put(key, value);
            }
        }
        return result.isEmpty() ? null : result;
    }

    private static Map<String, ClientValue> projectEvaluatedAttributes(
            View view,
            Map<String, String> configuredAttributes) {
        if (configuredAttributes.isEmpty()) {
            return null;
        }
        Map<String, ClientValue> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : configuredAttributes.entrySet()) {
            Value<String> val = view.value(entry.getKey(), entry.getValue());
            if (val.value() != null) {
                result.put(entry.getKey(), ClientValue.from(val));
            }
        }
        return result.isEmpty() ? null : result;
    }

    private Map<String, ClientValue> projectInPlayEvaluatedAttributes(
            View view, boolean isMinion, boolean isVampire) {
        Map<String, ClientValue> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : profile.inPlayAttributes().entrySet()) {
            String attr = entry.getKey();
            if (Attributes.HUNT_AMOUNT.equals(attr) && !isVampire) {
                continue;
            }
            String defaultVal = isMinion && profile.minionEvaluatedDefaults().containsKey(attr)
                    ? profile.minionEvaluatedDefaults().get(attr)
                    : entry.getValue();
            Value<String> val = view.value(attr, defaultVal);
            if (val.value() != null) {
                result.put(attr, ClientValue.from(val));
            }
        }
        if (isMinion) {
            for (Map.Entry<String, String> entry : profile.minionEvaluatedDefaults().entrySet()) {
                String attr = entry.getKey();
                if (Attributes.HUNT_AMOUNT.equals(attr) && !isVampire) {
                    continue;
                }
                if (!profile.inPlayAttributes().containsKey(attr)) {
                    Value<String> val = view.value(attr, entry.getValue());
                    if (val.value() != null) {
                        result.put(attr, ClientValue.from(val));
                    }
                }
            }
            enrichMinionVoteAndBallotModifiers(view, isVampire, result);
        }
        return result.isEmpty() ? null : result;
    }

    private static void enrichMinionVoteAndBallotModifiers(
            View view, boolean isVampire, Map<String, ClientValue> result) {
        Game game = view.game();
        if (game == null || !game.hasView(game.id()) || view.isAnyContested()) {
            return;
        }
        ReferendumView activeRef = game.view().currentReferendum().orElse(null);
        net.vekn.vtes.effects.ReferendumModifier.BonusSummary voteSummary =
                net.vekn.vtes.effects.ReferendumModifier.minionVoteBonusSummary(game, activeRef, view);
        int rastaPenalty = 0;
        if (isVampire && !view.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            net.vekn.vtes.enums.Title title = view.enumValue(Attributes.TITLE, net.vekn.vtes.enums.Title.class, null).value();
            if (title != null && title != net.vekn.vtes.enums.Title.PRISCUS && title.votes() > 0) {
                rastaPenalty = (int) view.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                                && "101546".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                        .count();
            }
        }
        int extraVoteDelta = voteSummary.total() - rastaPenalty;
        if (extraVoteDelta != 0 || !voteSummary.explanations().isEmpty() || rastaPenalty > 0) {
            ClientValue existing = result.get(Attributes.VOTES);
            int baseVotes = 0;
            List<String> mergedExp = new ArrayList<>();
            if (existing != null) {
                if (existing.value() != null && !existing.value().isBlank()) {
                    try {
                        baseVotes = Integer.parseInt(existing.value().trim());
                    } catch (NumberFormatException ignored) {
                        baseVotes = 0;
                    }
                }
                if (existing.explanations() != null) {
                    mergedExp.addAll(existing.explanations());
                }
            }
            mergedExp.addAll(voteSummary.explanations());
            if (rastaPenalty > 0) {
                String unit = rastaPenalty == 1 ? "vote" : "votes";
                mergedExp.add("-" + rastaPenalty + " " + unit + " from Rastacourere");
            }
            result.put(Attributes.VOTES, new ClientValue(
                    Integer.toString(baseVotes + extraVoteDelta),
                    List.copyOf(mergedExp)));
        }

        net.vekn.vtes.effects.ReferendumModifier.BonusSummary ballotSummary =
                net.vekn.vtes.effects.ReferendumModifier.minionBallotBonusSummary(game, activeRef, view);
        if (ballotSummary.total() != 0 || !ballotSummary.explanations().isEmpty()) {
            result.put("ballots", new ClientValue(
                    Integer.toString(ballotSummary.total()),
                    ballotSummary.explanations()));
        }
    }

    private static List<ClientChooseAction> collectPlayerPossibleActions(
            Game game,
            PlayerView player,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            boolean minionMandatoryOnly) {
        if (player.isOusted()) {
            return List.of();
        }
        Set<ClientChooseAction> actions = new LinkedHashSet<>();
        for (GameActionMap.GameActionEntry entry : player.gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (!isActionAllowedNow(def, hasOngoingAction)) {
                continue;
            }
            View provider = resolveActionProvider(game, entry.providerId(), player);
            if (minionMandatoryOnly && !def.isMandatory(game, provider, player)) {
                continue;
            }
            if (def.isUsable(game, provider, player)) {
                actions.add(toChooseAction(game, player, def, entry.providerId()));
            }
        }
        if (game.view().currentWindow() == GameWindow.PAY_COST) {
            GameActionDefinition payRemDef = game.gameActionDefinitions().byId(StandardGameActions.PAY_REMAINING_COST);
            if (payRemDef.isAssignable(game, player) && payRemDef.isUsable(game, player, player)) {
                actions.add(toChooseAction(game, player, payRemDef, null));
            }
        }
        for (CardView handCard : viewerHandCards) {
            Optional<Card> cardOpt = handCard.optionalCard();
            if (cardOpt.isPresent()) {
                cardOpt.get().gameActions(game)
                        .filter(def -> isActionAllowedNow(def, hasOngoingAction))
                        .filter(def -> !minionMandatoryOnly || def.isMandatory(game, handCard, player))
                        .filter(def -> def.isAssignable(game, player) && def.isUsable(game, handCard, player))
                        .forEach(def -> actions.add(toChooseAction(game, handCard, def, handCard.id())));
            }
        }
        return List.copyOf(actions);
    }

    private static List<ClientChooseAction> collectMinionUsableActions(
            Game game,
            View minion,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            boolean minionMandatoryOnly) {
        Set<ClientChooseAction> actions = new LinkedHashSet<>();
        for (GameActionMap.GameActionEntry entry : minion.gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (!isActionAllowedNow(def, hasOngoingAction)) {
                continue;
            }
            View provider = resolveActionProvider(game, entry.providerId(), minion);
            if (minionMandatoryOnly && !def.isMandatory(game, provider, minion)) {
                continue;
            }
            if (def.isUsable(game, provider, minion)) {
                actions.add(toChooseAction(game, minion, def, entry.providerId()));
            }
        }
        for (CardView handCard : viewerHandCards) {
            Optional<Card> cardOpt = handCard.optionalCard();
            if (cardOpt.isPresent()) {
                cardOpt.get().gameActions(game)
                        .filter(def -> isActionAllowedNow(def, hasOngoingAction))
                        .filter(def -> !minionMandatoryOnly || def.isMandatory(game, handCard, minion))
                        .filter(def -> def.isAssignable(game, minion) && def.isUsable(game, handCard, minion))
                        .forEach(def -> actions.add(toChooseAction(game, minion, def, handCard.id())));
            }
        }
        for (View attached : minion.attachedViews()) {
            if (!attached.optionalBoolean(Attributes.HUKROS_STASHED_CARD, false)) {
                continue;
            }
            Optional<Card> cardOpt = attached.optionalCard();
            if (cardOpt.isPresent()) {
                cardOpt.get().gameActions(game)
                        .filter(def -> isActionAllowedNow(def, hasOngoingAction))
                        .filter(def -> !minionMandatoryOnly || def.isMandatory(game, attached, minion))
                        .filter(def -> def.isAssignable(game, minion) && def.isUsable(game, attached, minion))
                        .forEach(def -> actions.add(toChooseAction(game, minion, def, attached.id())));
            }
        }
        // Stored play-as-if-from-hand cards on controller's permanents (e.g., Fleshforge Chamber, Erciyes Fragments)
        UUID minionCtrlId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
        if (minionCtrlId != null) {
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED)
                    .filter(v -> v.optionalBoolean(Attributes.FLESHFORGE_STORED_CARD, false)
                            || v.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)
                            || v.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false))
                    .filter(v -> v.attachedTo()
                            .filter(host -> host.isInPlay()
                                    && !host.isAnyContested()
                                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, host)
                                    && minionCtrlId.equals(host.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && (!v.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                                    || host.attachedToId().map(minion.id()::equals).orElse(false)))
                            .isPresent())
                    .forEach(stored -> stored.optionalCard().ifPresent(card -> card.gameActions(game)
                            .filter(def -> isActionAllowedNow(def, hasOngoingAction))
                            .filter(def -> !minionMandatoryOnly || def.isMandatory(game, stored, minion))
                            .filter(def -> def.isAssignable(game, minion) && def.isUsable(game, stored, minion))
                            .forEach(def -> actions.add(toChooseAction(game, minion, def, stored.id())))));
        }
        return List.copyOf(actions);
    }

    private static List<ClientChooseAction> collectSelfAssignedActions(
            Game game,
            View target,
            boolean hasOngoingAction,
            boolean minionMandatoryOnly) {
        Set<ClientChooseAction> actions = new LinkedHashSet<>();
        for (GameActionMap.GameActionEntry entry : target.gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (!isActionAllowedNow(def, hasOngoingAction)) {
                continue;
            }
            View provider = resolveActionProvider(game, entry.providerId(), target);
            if (minionMandatoryOnly && !def.isMandatory(game, provider, target)) {
                continue;
            }
            if (def.isUsable(game, provider, target)) {
                actions.add(toChooseAction(game, target, def, entry.providerId()));
            }
        }
        return List.copyOf(actions);
    }

    private static ClientChooseAction toChooseAction(
            Game game,
            View target,
            GameActionDefinition def,
            UUID providerId) {
        List<String> discs = def.requiredDisciplines();
        ClientLocalizedText descI18n = def.localizedDescription(game, target);
        String desc = descI18n != null ? descI18n.fallback() : def.description(game, target);
        return new ClientChooseAction(
                def.id(),
                target.id(),
                providerId,
                def.displayLabel(),
                desc,
                discs.isEmpty() ? null : discs,
                def.effectLevel(),
                descI18n);
    }

    private static View resolveActionProvider(Game game, UUID providerId, View fallback) {
        if (providerId == null || providerId.equals(fallback.id())) {
            return fallback;
        }
        return game.views()
                .filter(v -> providerId.equals(v.id()))
                .findFirst()
                .orElse(fallback);
    }

    private static boolean isActionAllowedNow(GameActionDefinition def, boolean hasOngoingAction) {
        // Draw-role actions are engine-internal (executed by DrawToHandSizeEvent) and never offered to clients
        if (def.drawRole() != DrawActionRole.NONE) {
            return false;
        }
        return !(def.type() == GameActionType.ACTION && hasOngoingAction);
    }

    private static boolean isNonProjectedInternalType(EntityType type) {
        return type == EntityType.GAME
                || type == EntityType.PLAYER
                || type == EntityType.GAME_ACTION
                || type == EntityType.ACTION
                || type == EntityType.ACTION_EFFECT
                || type == EntityType.REFERENDUM
                || type == EntityType.COMBAT
                || type == EntityType.COMBAT_EFFECT
                || type == EntityType.CONTEXT
                || type == EntityType.ACTION_LOG;
    }

    private static boolean isActionRelatedType(EntityType type) {
        return type == EntityType.ACTION
                || type == EntityType.ACTION_EFFECT
                || type == EntityType.REFERENDUM
                || type == EntityType.COMBAT
                || type == EntityType.COMBAT_EFFECT
                || type == EntityType.GAME_ACTION;
    }

    private static boolean isVisibleToViewer(
            Game game,
            EntityType type,
            Region region,
            UUID controllerId,
            UUID viewerPlayerId) {
        if (type == null || isNonProjectedInternalType(type) || region == null) {
            return false;
        }
        return switch (region) {
            case LIBRARY, CRYPT, GAME -> false;
            case HAND -> (viewerPlayerId != null && viewerPlayerId.equals(controllerId))
                    || isHandOpenInCombat(game, controllerId)
                    || isHandOpenByRevelations(game, controllerId)
                    || isHandPrivatelyRevealedToViewer(game, controllerId, viewerPlayerId);
            case AS_IS_PLAYED, UNCONTROLLED, ASH_HEAP, REMOVED, RESEARCH, READY, TORPOR, INCAPACITATED, IN_PLAY,
                 CONTESTED -> true;
        };
    }

    private static boolean isHandPrivatelyRevealedToViewer(Game game, UUID controllerId, UUID viewerPlayerId) {
        if (game == null || controllerId == null || viewerPlayerId == null) {
            return false;
        }
        if (viewerPlayerId.equals(game.view().optionalId(Attributes.PEEK_ALL_HANDS_PROMPT).orElse(null))) {
            return true;
        }
        // Pulse of the Canaille [aus] (101517): viewer may look at all Methuselahs' hands this turn.
        if (game.hasView(viewerPlayerId)) {
            View viewer = game.getView(viewerPlayerId);
            if (viewer.optionalBoolean(Attributes.PEEK_ALL_HANDS_THIS_TURN, false)
                    || viewer.optionalBoolean(Attributes.PEEK_ALL_HANDS_PROMPT, false)) {
                return true;
            }
            if (controllerId.equals(viewer.optionalId(Attributes.PEEKED_HAND_PLAYER_ID).orElse(null))) {
                return true;
            }
        }
        return game.views()
                .anyMatch(v -> v.isInPlay()
                        && viewerPlayerId.equals(v.optionalId(Attributes.PRIVATE_PEEK_VIEWER).orElse(null))
                        && controllerId.equals(v.optionalId(Attributes.PRIVATE_PEEK_HAND_TARGET).orElse(null)));
    }

    private static boolean isHandOpenByRevelations(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                && "101627".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(v.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                && controllerId.equals(game.view().player(v.controllerId()).preyId()));
    }

    private static boolean isHandOpenInCombat(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.view().currentCombat().map(combat -> {
            View acting = combat.actingMinion();
            View defending = combat.defendingMinion();
            boolean actingForcesOpen = acting != null
                    && Boolean.parseBoolean(acting.value(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, "false").value())
                    && controllerId.equals(combat.defendingPlayerId());
            boolean defendingForcesOpen = defending != null
                    && Boolean.parseBoolean(defending.value(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, "false").value())
                    && controllerId.equals(combat.actingPlayerId());
            boolean combatForcesDefendingOpen = combat.optionalBoolean(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, false)
                    && controllerId.equals(combat.defendingPlayerId());
            boolean explicitCombatOpenHand = combat.isHandOpenForPlayer(controllerId);
            return actingForcesOpen || defendingForcesOpen || combatForcesDefendingOpen || explicitCombatOpenHand;
        }).orElse(false);
    }

    /**
     * Fluent builder for configuring and instantiating {@link ClientStateSerializer}.
     */
    public static final class Builder {
        private ClientSerializationProfile profile = ClientSerializationProfile.standard();
        private ObjectMapper objectMapper;

        /**
         * Creates a new builder initialized with {@link ClientSerializationProfile#standard()}.
         */
        public Builder() {
        }

        /**
         * Sets the attribute profile governing which fields are emitted per zone/entity category.
         *
         * @param profile serialization profile, must not be null
         * @return this builder
         * @throws NullPointerException if {@code profile} is null
         */
        public Builder profile(ClientSerializationProfile profile) {
            this.profile = Objects.requireNonNull(profile, "profile is null");
            return this;
        }

        /**
         * Sets an explicit {@link ObjectMapper} override for JSON formatting.
         *
         * @param objectMapper custom object mapper, or {@code null} to use each game's mapper
         * @return this builder
         */
        public Builder objectMapper(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
            return this;
        }

        /**
         * Builds and returns an immutable {@link ClientStateSerializer}.
         *
         * @return configured serializer instance
         */
        public ClientStateSerializer build() {
            return new ClientStateSerializer(this);
        }
    }
}
