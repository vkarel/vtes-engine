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
 * @param argumentName           currently expected argument name, must not be null
 * @param remainingArgumentNames ordered list of remaining argument names (including {@code argumentName})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientArgumentPrompt(
        UUID gameActionId,
        String gameActionDefinitionId,
        String argumentName,
        List<String> remainingArgumentNames) {

    /**
     * Constructs a {@link ClientArgumentPrompt}, validating mandatory identity fields and defensively
     * copying remaining argument names.
     */
    public ClientArgumentPrompt {
        Objects.requireNonNull(gameActionId, "gameActionId is null");
        Objects.requireNonNull(gameActionDefinitionId, "gameActionDefinitionId is null");
        Objects.requireNonNull(argumentName, "argumentName is null");
        remainingArgumentNames = remainingArgumentNames != null ? List.copyOf(remainingArgumentNames) : List.of();
    }
}
