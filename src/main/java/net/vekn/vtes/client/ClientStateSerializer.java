package net.vekn.vtes.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineSerializationException;
import net.vekn.vtes.model.GameActionMap;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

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
    private static final Set<String> COMBAT_PROJECTED_ATTRIBUTES = new LinkedHashSet<>(List.of(
            Attributes.ACTING_MINION,
            Attributes.DEFENDING_MINION,
            Attributes.ACTING_PLAYER,
            Attributes.DEFENDING_PLAYER,
            Attributes.COMBAT_ROUND,
            Attributes.COMBAT_STEP,
            Attributes.COMBAT_RANGE,
            Attributes.IMPULSE_PLAYER,
            Attributes.PRESS_CONTINUES,
            Attributes.COMBAT_ENDED_BY_STRIKE,
            Attributes.ACTING_DECLARED_STRIKE,
            Attributes.DEFENDING_DECLARED_STRIKE,
            Attributes.PENDING_DAMAGE_PACKETS,
            Attributes.PENDING_REGION_CHANGES,
            Attributes.LAST_MANEUVER_MINION,
            Attributes.LAST_PRESS_MINION,
            Attributes.ACTING_ADDITIONAL_STRIKES,
            Attributes.DEFENDING_ADDITIONAL_STRIKES,
            Attributes.CONTINUE_ACTION_AFTER_COMBAT,
            Attributes.ACTION));
    private static final Set<String> COMBAT_EFFECT_PROJECTED_ATTRIBUTES = new LinkedHashSet<>(List.of(
            Attributes.ATTACHED_TO,
            Attributes.COMBAT_EFFECT_DEFINITION_ID,
            Attributes.COMBAT_DURATION,
            Attributes.INDEX,
            Attributes.USES_REMAINING,
            Attributes.SUBJECT,
            Attributes.SOURCE_CARD,
            Attributes.EFFECT_LEVEL,
            Attributes.TARGET_MINION,
            Attributes.AMOUNT));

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
            if (isVisibleToViewer(type, region, controllerId, viewerPlayerId)) {
                tableCandidates.add(view);
            }
        }

        viewerHandCards.sort(Comparator
                .comparingInt((CardView c) -> c.optionalInteger(Attributes.INDEX, Integer.MAX_VALUE))
                .thenComparing(View::id));

        List<PlayerView> orderedPlayers = orderPlayers(game, allPlayerViews);
        PlayerView viewerPlayer = resolveViewerPlayer(viewsById, viewerPlayerId);
        boolean viewerCanAct = viewerPlayer != null && !viewerPlayer.isOusted();
        boolean hasOngoingAction = game.view().currentAction().isPresent()
                || game.view().currentReferendum().isPresent()
                || game.view().currentCombat().isPresent();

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
                        cryptCounts,
                        libraryCounts,
                        handCounts));
            }
            List<ClientEntity> entities = projectAndSortEntities(
                    game, tableCandidates, viewerPlayerId, viewerCanAct, viewerHandCards, hasOngoingAction);
            return new ClientGameUpdate(ClientSerializationMode.ALL, clientGame, players, entities, null);
        }

        return projectDirty(
                game,
                viewsById,
                orderedPlayers,
                tableCandidates,
                viewerPlayerId,
                viewerCanAct,
                viewerHandCards,
                hasOngoingAction,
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
            UUID viewerPlayerId,
            boolean viewerCanAct,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            Map<UUID, Integer> cryptCounts,
            Map<UUID, Integer> libraryCounts,
            Map<UUID, Integer> handCounts) {

        ClientGame clientGame = game.isDirty(game.id()) ? projectGame(game.view()) : null;

        Set<UUID> affectedPlayerIds = collectAffectedPlayerIds(game, viewsById);
        boolean actionContextChanged = isActionContextChanged(game, viewsById, affectedPlayerIds, viewerPlayerId);

        List<ClientPlayer> players = new ArrayList<>();
        for (PlayerView player : orderedPlayers) {
            boolean includePlayer = affectedPlayerIds.contains(player.id())
                    || (player.id().equals(viewerPlayerId) && actionContextChanged);
            if (includePlayer) {
                players.add(projectPlayer(
                        game,
                        player,
                        viewerPlayerId,
                        viewerHandCards,
                        hasOngoingAction,
                        cryptCounts,
                        libraryCounts,
                        handCounts));
            }
        }

        List<View> dirtyViews = new ArrayList<>();
        for (View candidate : tableCandidates) {
            boolean directDirty = game.isDirty(candidate.id());
            boolean refreshViewerActions = actionContextChanged
                    && viewerCanAct
                    && viewerPlayerId != null
                    && viewerPlayerId.equals(candidate.optionalId(Attributes.CONTROLLER).orElse(null))
                    && isActionRefreshEligible(game, candidate);
            if (directDirty || refreshViewerActions) {
                dirtyViews.add(candidate);
            }
        }
        List<ClientEntity> entities = projectAndSortEntities(
                game, dirtyViews, viewerPlayerId, viewerCanAct, viewerHandCards, hasOngoingAction);

        List<UUID> removedEntityIds = collectRemovedEntityIds(game, viewsById, viewerPlayerId);
        return new ClientGameUpdate(ClientSerializationMode.DIRTY, clientGame, players, entities, removedEntityIds);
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

    private static boolean isActionContextChanged(
            Game game,
            Map<UUID, View> viewsById,
            Set<UUID> affectedPlayerIds,
            UUID viewerPlayerId) {
        if (game.isDirty(game.id())) {
            return true;
        }
        if (viewerPlayerId != null && affectedPlayerIds.contains(viewerPlayerId)) {
            return true;
        }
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

    private static List<UUID> collectRemovedEntityIds(
            Game game,
            Map<UUID, View> viewsById,
            UUID viewerPlayerId) {
        Set<UUID> removed = new HashSet<>();
        for (Map.Entry<UUID, Game.DirtyOrigin> entry : game.removedOrigins().entrySet()) {
            Game.DirtyOrigin origin = entry.getValue();
            if (isVisibleToViewer(origin.type(), origin.region(), origin.controllerId(), viewerPlayerId)) {
                removed.add(entry.getKey());
            }
        }
        for (Map.Entry<UUID, Game.DirtyOrigin> entry : game.dirtyOrigins().entrySet()) {
            UUID entityId = entry.getKey();
            Game.DirtyOrigin origin = entry.getValue();
            if (!isVisibleToViewer(origin.type(), origin.region(), origin.controllerId(), viewerPlayerId)) {
                continue;
            }
            View current = viewsById.get(entityId);
            if (current == null) {
                removed.add(entityId);
                continue;
            }
            Region currentRegion = current.optionalEnum(Attributes.REGION, Region.class, null);
            UUID currentController = current.optionalId(Attributes.CONTROLLER).orElse(null);
            if (!isVisibleToViewer(current.type(), currentRegion, currentController, viewerPlayerId)) {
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
        return new ClientGame(gameView.id(), attributes != null ? attributes : Map.of());
    }

    private ClientPlayer projectPlayer(
            Game game,
            PlayerView player,
            UUID viewerPlayerId,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction,
            Map<UUID, Integer> cryptCounts,
            Map<UUID, Integer> libraryCounts,
            Map<UUID, Integer> handCounts) {
        Map<String, String> plainAttrs = projectPlainAttributes(player, profile.playerAttributes());
        Map<String, ClientValue> evaluatedAttrs = projectEvaluatedAttributes(
                player, profile.playerEvaluatedAttributes());
        boolean ousted = player.isOusted();
        int cryptCount = ousted ? 0 : cryptCounts.getOrDefault(player.id(), 0);
        int libraryCount = ousted ? 0 : libraryCounts.getOrDefault(player.id(), 0);
        int handCount = ousted ? 0 : handCounts.getOrDefault(player.id(), 0);

        boolean isSelf = viewerPlayerId != null && viewerPlayerId.equals(player.id());
        List<ClientChooseAction> possibleActions = isSelf
                ? collectPlayerPossibleActions(game, player, viewerHandCards, hasOngoingAction)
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
            boolean hasOngoingAction) {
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
            result.add(projectEntity(game, view, viewerPlayerId, viewerCanAct, viewerHandCards, hasOngoingAction));
        }
        return result;
    }

    private ClientEntity projectEntity(
            Game game,
            View view,
            UUID viewerPlayerId,
            boolean viewerCanAct,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction) {
        if (view.type() == EntityType.COMBAT) {
            return new ClientEntity(
                    view.id(),
                    EntityType.COMBAT,
                    Region.GAME,
                    view.optionalId(Attributes.CONTROLLER).orElse(null),
                    null,
                    projectPlainAttributes(view, COMBAT_PROJECTED_ATTRIBUTES),
                    null,
                    null);
        }
        if (view.type() == EntityType.COMBAT_EFFECT) {
            return new ClientEntity(
                    view.id(),
                    EntityType.COMBAT_EFFECT,
                    Region.GAME,
                    view.optionalId(Attributes.CONTROLLER).orElse(null),
                    view.optionalString(Attributes.CARD_ID).orElse(null),
                    projectPlainAttributes(view, COMBAT_EFFECT_PROJECTED_ATTRIBUTES),
                    null,
                    null);
        }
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
            case REMOVED -> plainAttrs = projectPlainAttributes(view, profile.removedAttributes());
            case UNCONTROLLED -> {
                if (isSelf) {
                    plainAttrs = projectPlainAttributes(view, profile.uncontrolledSelfAttributes());
                    usableActions = viewerCanAct
                            ? collectSelfAssignedActions(game, view, hasOngoingAction)
                            : List.of();
                } else {
                    cardId = null;
                    plainAttrs = projectPlainAttributes(view, profile.uncontrolledOtherAttributes());
                }
            }
            case READY, TORPOR, INCAPACITATED, IN_PLAY, CONTESTED -> {
                boolean isMinion = CardRequirements.isMinion().test(game, view);
                evaluatedAttrs = projectInPlayEvaluatedAttributes(view, isMinion);
                if (isSelf && viewerCanAct && view.isInPlay() && !view.isContested() && isMinion) {
                    usableActions = collectMinionUsableActions(game, view, viewerHandCards, hasOngoingAction);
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

    private Map<String, ClientValue> projectInPlayEvaluatedAttributes(View view, boolean isMinion) {
        Map<String, ClientValue> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : profile.inPlayAttributes().entrySet()) {
            String attr = entry.getKey();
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
                if (!profile.inPlayAttributes().containsKey(attr)) {
                    Value<String> val = view.value(attr, entry.getValue());
                    if (val.value() != null) {
                        result.put(attr, ClientValue.from(val));
                    }
                }
            }
        }
        return result.isEmpty() ? null : result;
    }

    private static List<ClientChooseAction> collectPlayerPossibleActions(
            Game game,
            PlayerView player,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction) {
        if (player.isOusted()) {
            return List.of();
        }
        Set<ClientChooseAction> actions = new LinkedHashSet<>();
        for (GameActionMap.GameActionEntry entry : player.gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (isActionAllowedNow(def, hasOngoingAction) && def.isUsable(game, player)) {
                actions.add(new ClientChooseAction(def.id(), player.id(), entry.providerId()));
            }
        }
        for (CardView handCard : viewerHandCards) {
            Optional<Card> cardOpt = handCard.optionalCard();
            if (cardOpt.isPresent()) {
                cardOpt.get().gameActions(game)
                        .filter(def -> isActionAllowedNow(def, hasOngoingAction))
                        .filter(def -> def.isAssignable(game, player) && def.isUsable(game, player))
                        .forEach(def -> actions.add(new ClientChooseAction(def.id(), handCard.id(), handCard.id())));
            }
        }
        return List.copyOf(actions);
    }

    private static List<ClientChooseAction> collectMinionUsableActions(
            Game game,
            View minion,
            List<CardView> viewerHandCards,
            boolean hasOngoingAction) {
        Set<ClientChooseAction> actions = new LinkedHashSet<>();
        for (GameActionMap.GameActionEntry entry : minion.gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (isActionAllowedNow(def, hasOngoingAction) && def.isUsable(game, minion)) {
                actions.add(new ClientChooseAction(def.id(), minion.id(), entry.providerId()));
            }
        }
        for (CardView handCard : viewerHandCards) {
            Optional<Card> cardOpt = handCard.optionalCard();
            if (cardOpt.isPresent()) {
                cardOpt.get().gameActions(game)
                        .filter(def -> isActionAllowedNow(def, hasOngoingAction))
                        .filter(def -> def.isAssignable(game, minion) && def.isUsable(game, minion))
                        .forEach(def -> actions.add(new ClientChooseAction(def.id(), minion.id(), handCard.id())));
            }
        }
        return List.copyOf(actions);
    }

    private static List<ClientChooseAction> collectSelfAssignedActions(
            Game game,
            View target,
            boolean hasOngoingAction) {
        Set<ClientChooseAction> actions = new LinkedHashSet<>();
        for (GameActionMap.GameActionEntry entry : target.gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (isActionAllowedNow(def, hasOngoingAction) && def.isUsable(game, target)) {
                actions.add(new ClientChooseAction(def.id(), target.id(), entry.providerId()));
            }
        }
        return List.copyOf(actions);
    }

    private static boolean isActionAllowedNow(GameActionDefinition def, boolean hasOngoingAction) {
        return !(def.type() == GameActionType.ACTION && hasOngoingAction);
    }

    private static boolean isNonProjectedInternalType(EntityType type) {
        return type == EntityType.GAME
                || type == EntityType.PLAYER
                || type == EntityType.GAME_ACTION
                || type == EntityType.ACTION
                || type == EntityType.ACTION_EFFECT
                || type == EntityType.REFERENDUM
                || type == EntityType.CONTEXT;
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
            EntityType type,
            Region region,
            UUID controllerId,
            UUID viewerPlayerId) {
        if (type == null || isNonProjectedInternalType(type)) {
            return false;
        }
        if (type == EntityType.COMBAT || type == EntityType.COMBAT_EFFECT) {
            return true;
        }
        if (region == null) {
            return false;
        }
        return switch (region) {
            case LIBRARY, CRYPT, AS_IS_PLAYED, GAME -> false;
            case HAND -> viewerPlayerId != null && viewerPlayerId.equals(controllerId);
            case UNCONTROLLED, ASH_HEAP, REMOVED, READY, TORPOR, INCAPACITATED, IN_PLAY, CONTESTED -> true;
        };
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
         * Sets an optional custom Jackson {@link ObjectMapper} for JSON serialization.
         * When {@code null}, {@link Game#objectMapper()} is used.
         *
         * @param objectMapper custom object mapper, or {@code null} to use game default
         * @return this builder
         */
        public Builder objectMapper(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
            return this;
        }

        /**
         * Builds and returns a configured {@link ClientStateSerializer}.
         *
         * @return a new client state serializer
         */
        public ClientStateSerializer build() {
            return new ClientStateSerializer(this);
        }
    }
}
