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
 * @param actionDescription      optional human-readable summary of what the action does
 * @param disciplines            optional ordered list of required discipline codes for this mode
 * @param sourceCardId           optional card ID backing the action (e.g., played card in {@code AS_IS_PLAYED})
 * @param argumentName           currently expected argument name, must not be null
 * @param argumentDescription    optional human-readable description of what the argument expects
 * @param remainingArgumentNames ordered list of remaining argument names (including {@code argumentName})
 * @param spec                   optional structured {@link ArgumentPromptSpec} evaluated by the argument definition
 * @param actionDescriptionI18n  optional structured localization descriptor for {@code actionDescription}
 * @param cancellable            {@code true} when the controller can cancel this action before submitting arguments
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientArgumentPrompt(
        UUID gameActionId,
        String gameActionDefinitionId,
        String actionName,
        String actionDescription,
        List<String> disciplines,
        String sourceCardId,
        String argumentName,
        String argumentDescription,
        List<String> remainingArgumentNames,
        ArgumentPromptSpec spec,
        ClientLocalizedText actionDescriptionI18n,
        Boolean cancellable) {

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
        this(gameActionId, gameActionDefinitionId, gameActionDefinitionId, null, null, null,
                argumentName, null, remainingArgumentNames, null, null, null);
    }

    /**
     * Backward-compatible 7-argument constructor omitting action/argument descriptions and disciplines.
     *
     * @param gameActionId           active game action entity UUID, must not be null
     * @param gameActionDefinitionId static {@code GameActionDefinition} identifier, must not be null
     * @param actionName             human-readable display name of the action
     * @param sourceCardId           optional card ID backing the action
     * @param argumentName           currently expected argument name, must not be null
     * @param remainingArgumentNames ordered list of remaining argument names
     * @param spec                   optional structured {@link ArgumentPromptSpec}
     */
    public ClientArgumentPrompt(
            UUID gameActionId,
            String gameActionDefinitionId,
            String actionName,
            String sourceCardId,
            String argumentName,
            List<String> remainingArgumentNames,
            ArgumentPromptSpec spec) {
        this(gameActionId, gameActionDefinitionId, actionName, null, null, sourceCardId,
                argumentName, null, remainingArgumentNames, spec, null, null);
    }

    /**
     * Backward-compatible 10-argument constructor omitting {@code actionDescriptionI18n}.
     *
     * @param gameActionId           active game action entity UUID, must not be null
     * @param gameActionDefinitionId static {@code GameActionDefinition} identifier, must not be null
     * @param actionName             human-readable display name of the action
     * @param actionDescription      optional human-readable summary of what the action does
     * @param disciplines            optional ordered list of required discipline codes
     * @param sourceCardId           optional card ID backing the action
     * @param argumentName           currently expected argument name, must not be null
     * @param argumentDescription    optional human-readable description of what the argument expects
     * @param remainingArgumentNames ordered list of remaining argument names
     * @param spec                   optional structured {@link ArgumentPromptSpec}
     */
    public ClientArgumentPrompt(
            UUID gameActionId,
            String gameActionDefinitionId,
            String actionName,
            String actionDescription,
            List<String> disciplines,
            String sourceCardId,
            String argumentName,
            String argumentDescription,
            List<String> remainingArgumentNames,
            ArgumentPromptSpec spec) {
        this(gameActionId, gameActionDefinitionId, actionName, actionDescription, disciplines, sourceCardId,
                argumentName, argumentDescription, remainingArgumentNames, spec, null, null);
    }

    /**
     * Backward-compatible 11-argument constructor omitting {@code cancellable}.
     *
     * @param gameActionId           active game action entity UUID, must not be null
     * @param gameActionDefinitionId static {@code GameActionDefinition} identifier, must not be null
     * @param actionName             human-readable display name of the action
     * @param actionDescription      optional human-readable summary of what the action does
     * @param disciplines            optional ordered list of required discipline codes
     * @param sourceCardId           optional card ID backing the action
     * @param argumentName           currently expected argument name, must not be null
     * @param argumentDescription    optional human-readable description of what the argument expects
     * @param remainingArgumentNames ordered list of remaining argument names
     * @param spec                   optional structured {@link ArgumentPromptSpec}
     * @param actionDescriptionI18n  optional structured localization descriptor
     */
    public ClientArgumentPrompt(
            UUID gameActionId,
            String gameActionDefinitionId,
            String actionName,
            String actionDescription,
            List<String> disciplines,
            String sourceCardId,
            String argumentName,
            String argumentDescription,
            List<String> remainingArgumentNames,
            ArgumentPromptSpec spec,
            ClientLocalizedText actionDescriptionI18n) {
        this(gameActionId, gameActionDefinitionId, actionName, actionDescription, disciplines, sourceCardId,
                argumentName, argumentDescription, remainingArgumentNames, spec, actionDescriptionI18n, null);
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
        disciplines = disciplines != null && !disciplines.isEmpty() ? List.copyOf(disciplines) : null;
        remainingArgumentNames = remainingArgumentNames != null ? List.copyOf(remainingArgumentNames) : List.of();
    }
}
