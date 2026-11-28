package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Viewer-scoped prompt describing an expected {@code ProvideGameActionArgument} submission
 * for an active top-of-stack {@code GameActionView} in {@code GATHERING_ARGUMENTS}.
 *
 * @param gameActionId           active game action entity UUID, must not be null
 * @param gameActionDefinitionId static {@code GameActionDefinition} identifier, must not be null
 * @param actionName             human-readable display name of the action (defaults to definition ID)
 * @param sourceCardId           optional card ID backing the action (e.g., played card in {@code AS_IS_PLAYED})
 * @param argumentName           currently expected argument name, must not be null
 * @param remainingArgumentNames ordered list of remaining argument names (including {@code argumentName})
 * @param spec                   optional structured {@link ArgumentPromptSpec} evaluated by the argument definition
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientArgumentPrompt(
        UUID gameActionId,
        String gameActionDefinitionId,
        String actionName,
        String sourceCardId,
        String argumentName,
        List<String> remainingArgumentNames,
        ArgumentPromptSpec spec) {

    /**
     * Backward-compatible constructor omitting extended action metadata and prompt spec.
     *
     * @param gameActionId           active game action entity UUID, must not be null
     * @param gameActionDefinitionId static {@code GameActionDefinition} identifier, must not be null
     * @param argumentName           currently expected argument name, must not be null
     * @param remainingArgumentNames ordered list of remaining argument names
     */
    public ClientArgumentPrompt(
            UUID gameActionId,
            String gameActionDefinitionId,
            String argumentName,
            List<String> remainingArgumentNames) {
        this(gameActionId, gameActionDefinitionId, gameActionDefinitionId, null, argumentName, remainingArgumentNames, null);
    }

    /**
     * Constructs a {@link ClientArgumentPrompt}, validating mandatory identity fields and defensively
     * copying remaining argument names.
     */
    public ClientArgumentPrompt {
        Objects.requireNonNull(gameActionId, "gameActionId is null");
        Objects.requireNonNull(gameActionDefinitionId, "gameActionDefinitionId is null");
        Objects.requireNonNull(argumentName, "argumentName is null");
        if (actionName == null || actionName.isBlank()) {
            actionName = gameActionDefinitionId;
        }
        remainingArgumentNames = remainingArgumentNames != null ? List.copyOf(remainingArgumentNames) : List.of();
    }
}
