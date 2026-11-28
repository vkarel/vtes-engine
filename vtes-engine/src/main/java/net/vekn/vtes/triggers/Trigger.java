package net.vekn.vtes.triggers;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.View;

/**
 * Active transient trigger instance registered in {@link net.vekn.vtes.views.GameView}.
 * Identifiers are derived deterministically from {@code (sourceId, subjectId, definitionId)} so
 * they remain identical across JSON serialization and {@code reconcile()}.
 *
 * @param id           deterministic unique trigger instance UUID, must not be null
 * @param sourceId     UUID of the originating entity (player or card), must not be null
 * @param subjectId    UUID of the entity monitored or targeted by this trigger, must not be null
 * @param controllerId UUID of the controlling player used for simultaneous turn-order resolution, nullable
 * @param definition   backing static trigger behavior definition, must not be null
 */
public record Trigger(
        UUID id,
        UUID sourceId,
        UUID subjectId,
        UUID controllerId,
        TriggerDefinition definition) {

    /**
     * Validates non-null mandatory trigger instance components.
     */
    public Trigger {
        Objects.requireNonNull(id, "Trigger ID is null");
        Objects.requireNonNull(sourceId, "Source ID is null");
        Objects.requireNonNull(subjectId, "Subject ID is null");
        Objects.requireNonNull(definition, "TriggerDefinition is null");
    }

    /**
     * Computes a deterministic UUID from {@code sourceId}, {@code subjectId}, and {@code definitionId}.
     *
     * @param sourceId     originating entity UUID, must not be null
     * @param subjectId    subject entity UUID, must not be null
     * @param definitionId trigger definition ID, must not be null
     * @return deterministic UUID
     */
    public static UUID deterministicId(UUID sourceId, UUID subjectId, String definitionId) {
        Objects.requireNonNull(sourceId, "Source ID is null");
        Objects.requireNonNull(subjectId, "Subject ID is null");
        Objects.requireNonNull(definitionId, "TriggerDefinition ID is null");
        String key = sourceId + ":" + subjectId + ":" + definitionId;
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Creates a {@link Trigger} instance with a deterministic identifier derived from its key tuple.
     *
     * @param sourceId     originating entity UUID, must not be null
     * @param subjectId    subject entity UUID, must not be null
     * @param controllerId controlling player UUID, may be null
     * @param definition   trigger definition, must not be null
     * @return constructed trigger instance
     */
    public static Trigger create(
            UUID sourceId,
            UUID subjectId,
            UUID controllerId,
            TriggerDefinition definition) {
        Objects.requireNonNull(definition, "TriggerDefinition is null");
        UUID id = deterministicId(sourceId, subjectId, definition.id());
        return new Trigger(id, sourceId, subjectId, controllerId, definition);
    }

    /**
     * Resolves the live source {@link View} in {@code game}, if still present.
     *
     * @param game the game instance, must not be null
     * @return optional source view
     */
    public Optional<View> source(Game game) {
        Objects.requireNonNull(game, "Game is null");
        return game.hasView(sourceId) ? Optional.of(game.getView(sourceId)) : Optional.empty();
    }

    /**
     * Resolves the live subject {@link View} in {@code game}, if still present.
     *
     * @param game the game instance, must not be null
     * @return optional subject view
     */
    public Optional<View> subject(Game game) {
        Objects.requireNonNull(game, "Game is null");
        return game.hasView(subjectId) ? Optional.of(game.getView(subjectId)) : Optional.empty();
    }

    /**
     * Resolves the live controller {@link View} in {@code game}, if present and still registered.
     *
     * @param game the game instance, must not be null
     * @return optional controller view
     */
    public Optional<View> controller(Game game) {
        Objects.requireNonNull(game, "Game is null");
        return controllerId != null && game.hasView(controllerId)
                ? Optional.of(game.getView(controllerId))
                : Optional.empty();
    }
}
