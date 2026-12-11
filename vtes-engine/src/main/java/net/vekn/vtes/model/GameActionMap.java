package net.vekn.vtes.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.effects.definitions.GameActionDefinition;

/**
 * Tracks {@link GameActionDefinition} instances assigned to a {@link net.vekn.vtes.views.View},
 * keyed by both the originating provider entity UUID and the action definition identifier.
 * Keying by provider ensures that actions granted by attached or in-play cards can be
 * cleanly added, reconciled, and revoked without disturbing actions from other providers.
 */
public final class GameActionMap {
    private final Map<GameActionKey, GameActionDefinition> gameActions = new LinkedHashMap<>();

    /**
     * Protected constructor; use {@link #create()} to instantiate.
     */
    protected GameActionMap() {
    }

    /**
     * Creates a new empty {@link GameActionMap}.
     *
     * @return a new game action map
     */
    public static GameActionMap create() {
        return new GameActionMap();
    }

    /**
     * Registers a game action definition under the given provider ID if not already present
     * for that provider.
     *
     * @param providerId the UUID of the view/entity providing the action, must not be null
     * @param gameAction the game action definition to assign, must not be null
     * @throws NullPointerException if {@code providerId} or {@code gameAction} is null
     */
    public void add(UUID providerId, GameActionDefinition gameAction) {
        Objects.requireNonNull(providerId, "providerId is null");
        Objects.requireNonNull(gameAction, "gameAction is null");
        GameActionKey key = new GameActionKey(providerId, gameAction.id());
        gameActions.putIfAbsent(key, gameAction);
    }

    /**
     * Removes a specific game action assigned by the given provider.
     *
     * @param providerId   the provider UUID
     * @param gameActionId the game action definition ID
     */
    public void remove(UUID providerId, String gameActionId) {
        if (providerId == null || gameActionId == null) {
            return;
        }
        gameActions.remove(new GameActionKey(providerId, gameActionId));
    }

    /**
     * Removes all game actions provided by the specified provider UUID.
     *
     * @param providerId the provider UUID
     */
    public void removeByProvider(UUID providerId) {
        if (providerId == null) {
            return;
        }
        gameActions.keySet().removeIf(key -> providerId.equals(key.providerId()));
    }

    /**
     * Removes all game actions provided by any entity other than {@code selfId}.
     *
     * @param selfId the owning view's UUID to preserve
     */
    public void removeExternalProviders(UUID selfId) {
        if (selfId == null) {
            gameActions.clear();
            return;
        }
        gameActions.keySet().removeIf(key -> !selfId.equals(key.providerId()));
    }

    /**
     * Removes all assigned game actions from this map.
     */
    public void clear() {
        gameActions.clear();
    }

    /**
     * Returns an unmodifiable snapshot list of all assigned game action definitions
     * in insertion order.
     *
     * @return list of assigned game action definitions
     */
    public List<GameActionDefinition> values() {
        return List.copyOf(gameActions.values());
    }

    /**
     * Returns an unmodifiable list of all assigned entries preserving their originating
     * provider entity UUID alongside each {@link GameActionDefinition} in insertion order.
     *
     * @return list of provider-action entries
     */
    public List<GameActionEntry> entries() {
        return gameActions.entrySet().stream()
                .map(entry -> new GameActionEntry(entry.getKey().providerId(), entry.getValue()))
                .toList();
    }

    /**
     * Returns an unmodifiable list of game actions assigned by the specified provider.
     *
     * @param providerId the provider UUID
     * @return list of game actions from that provider
     */
    public List<GameActionDefinition> byProvider(UUID providerId) {
        if (providerId == null) {
            return List.of();
        }
        return gameActions.entrySet().stream()
                .filter(entry -> providerId.equals(entry.getKey().providerId()))
                .map(Map.Entry::getValue)
                .toList();
    }

    /**
     * Checks whether a specific provider has assigned the specified game action.
     *
     * @param providerId   the provider UUID
     * @param gameActionId the game action definition ID
     * @return {@code true} if present, {@code false} otherwise
     */
    public boolean contains(UUID providerId, String gameActionId) {
        if (providerId == null || gameActionId == null) {
            return false;
        }
        return gameActions.containsKey(new GameActionKey(providerId, gameActionId));
    }

    /**
     * Checks whether the specified game action definition ID has been assigned by
     * any provider.
     *
     * @param gameActionId the game action definition ID
     * @return {@code true} if present, {@code false} otherwise
     */
    public boolean contains(String gameActionId) {
        if (gameActionId == null) {
            return false;
        }
        return gameActions.keySet().stream()
                .anyMatch(key -> gameActionId.equals(key.gameActionId()));
    }

    /**
     * Returns the number of provider-action entries currently held in this map.
     *
     * @return entry count
     */
    public int size() {
        return gameActions.size();
    }

    /**
     * Returns {@code true} if no game actions are assigned in this map.
     *
     * @return {@code true} if empty, {@code false} otherwise
     */
    public boolean isEmpty() {
        return gameActions.isEmpty();
    }

    /**
     * Immutable association between a provider entity UUID and an assigned
     * {@link GameActionDefinition}.
     *
     * @param providerId the UUID of the entity providing the action
     * @param definition the assigned game action definition
     */
    public record GameActionEntry(UUID providerId, GameActionDefinition definition) {
        /**
         * Constructs a game action entry, validating non-null components.
         */
        public GameActionEntry {
            Objects.requireNonNull(providerId, "providerId is null");
            Objects.requireNonNull(definition, "definition is null");
        }
    }

    private record GameActionKey(UUID providerId, String gameActionId) {
    }
}
