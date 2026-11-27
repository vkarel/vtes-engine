package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Minimal action descriptor providing all per-action fields required alongside
 * {@code game.id} and viewer {@code playerId} to construct a
 * {@link net.vekn.vtes.messages.ChooseGameAction} command.
 *
 * @param actionId   game action definition identifier, must not be null
 * @param subjectId  subject entity UUID (nullable)
 * @param providerId provider entity UUID (nullable)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientChooseAction(
        String actionId,
        UUID subjectId,
        UUID providerId) {

    /**
     * Constructs a {@link ClientChooseAction}, validating that {@code actionId} is present.
     */
    public ClientChooseAction {
        Objects.requireNonNull(actionId, "actionId is null");
    }
}
