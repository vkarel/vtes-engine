package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Top-level client state payload returned for a specific viewer (or spectator when
 * {@code viewerPlayerId} is null) in either {@link ClientSerializationMode#ALL} or
 * {@link ClientSerializationMode#DIRTY} mode.
 *
 * @param mode             serialization mode used to produce this payload, must not be null
 * @param game             projected game header (always non-null in {@code ALL}; null in {@code DIRTY} if unchanged)
 * @param players          projected player summaries
 * @param entities         projected visible entities
 * @param removedEntityIds entity UUIDs that ceased to be visible to this viewer in the current {@code DIRTY} cycle (null when empty or in {@code ALL})
 * @param gameAction       active top-of-stack game action projection (null when absent or unchanged in {@code DIRTY})
 * @param action           active minion action projection (null when absent or unchanged in {@code DIRTY})
 * @param referendum       active referendum projection (null when absent or unchanged in {@code DIRTY})
 * @param combat           active combat encounter projection (null when absent or unchanged in {@code DIRTY})
 * @param prompts          viewer-scoped legal control prompts (null for spectators, ousted players, or unchanged {@code DIRTY} cycles)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientGameUpdate(
        ClientSerializationMode mode,
        ClientGame game,
        List<ClientPlayer> players,
        List<ClientEntity> entities,
        List<UUID> removedEntityIds,
        ClientGameAction gameAction,
        ClientAction action,
        ClientReferendum referendum,
        ClientCombat combat,
        ClientPrompts prompts) {

    /**
     * Convenience constructor producing a {@link ClientGameUpdate} without ongoing context
     * projections or control prompts.
     *
     * @param mode             serialization mode used to produce this payload, must not be null
     * @param game             projected game header
     * @param players          projected player summaries
     * @param entities         projected visible entities
     * @param removedEntityIds removed entity UUIDs
     */
    public ClientGameUpdate(
            ClientSerializationMode mode,
            ClientGame game,
            List<ClientPlayer> players,
            List<ClientEntity> entities,
            List<UUID> removedEntityIds) {
        this(mode, game, players, entities, removedEntityIds, null, null, null, null, null);
    }

    /**
     * Constructs a {@link ClientGameUpdate}, validating {@code mode} and defensively copying lists.
     */
    public ClientGameUpdate {
        Objects.requireNonNull(mode, "mode is null");
        players = players != null ? List.copyOf(players) : List.of();
        entities = entities != null ? List.copyOf(entities) : List.of();
        removedEntityIds = removedEntityIds != null && !removedEntityIds.isEmpty()
                ? List.copyOf(removedEntityIds)
                : null;
    }
}
