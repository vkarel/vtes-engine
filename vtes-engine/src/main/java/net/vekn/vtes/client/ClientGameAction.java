package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;

/**
 * Projected snapshot of the active top-of-stack {@code GameAction} while gathering arguments,
 * awaiting a cancel window, or finalizing.
 *
 * @param id                     game action entity UUID, must not be null
 * @param gameActionId           static {@code GameActionDefinition} identifier, must not be null
 * @param actionType             classification of this game action, must not be null
 * @param state                  current lifecycle state on the stack, must not be null
 * @param controllerId           controller player UUID, must not be null
 * @param subjectId              optional subject entity UUID
 * @param providerId             optional provider entity UUID (such as a played card)
 * @param parentId               optional parent nested game action UUID
 * @param currentArgumentName    expected argument name if gathering arguments, or {@code null}
 * @param remainingArgumentNames remaining argument names yet to be gathered, or {@code null} when empty
 * @param arguments              serialized gathered argument values keyed by argument name, or {@code null} when empty
 * @param effectLevel            optional play-mode level marker ({@code "inferior"} or {@code "superior"})
 * @param disciplines            optional required discipline codes for the chosen mode (e.g. {@code ["dom"]} or {@code ["DOM"]})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientGameAction(
        UUID id,
        String gameActionId,
        GameActionType actionType,
        GameActionState state,
        UUID controllerId,
        UUID subjectId,
        UUID providerId,
        UUID parentId,
        String currentArgumentName,
        List<String> remainingArgumentNames,
        Map<String, String> arguments,
        String effectLevel,
        List<String> disciplines) {

    /**
     * Constructs a {@link ClientGameAction}, validating mandatory identity fields and defensively
     * copying collections.
     */
    public ClientGameAction {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(gameActionId, "gameActionId is null");
        Objects.requireNonNull(actionType, "actionType is null");
        Objects.requireNonNull(state, "state is null");
        Objects.requireNonNull(controllerId, "controllerId is null");
        remainingArgumentNames = remainingArgumentNames != null && !remainingArgumentNames.isEmpty()
                ? List.copyOf(remainingArgumentNames)
                : null;
        arguments = arguments != null && !arguments.isEmpty()
                ? Collections.unmodifiableMap(new LinkedHashMap<>(arguments))
                : null;
        disciplines = disciplines != null && !disciplines.isEmpty()
                ? List.copyOf(disciplines)
                : null;
    }

    /**
     * Convenience constructor omitting optional discipline mode metadata.
     *
     * @param id                     game action entity UUID, must not be null
     * @param gameActionId           static {@code GameActionDefinition} identifier, must not be null
     * @param actionType             classification of this game action, must not be null
     * @param state                  current lifecycle state on the stack, must not be null
     * @param controllerId           controller player UUID, must not be null
     * @param subjectId              optional subject entity UUID
     * @param providerId             optional provider entity UUID (such as a played card)
     * @param parentId               optional parent nested game action UUID
     * @param currentArgumentName    expected argument name if gathering arguments, or {@code null}
     * @param remainingArgumentNames remaining argument names yet to be gathered, or {@code null} when empty
     * @param arguments              serialized gathered argument values keyed by argument name, or {@code null} when empty
     */
    public ClientGameAction(
            UUID id,
            String gameActionId,
            GameActionType actionType,
            GameActionState state,
            UUID controllerId,
            UUID subjectId,
            UUID providerId,
            UUID parentId,
            String currentArgumentName,
            List<String> remainingArgumentNames,
            Map<String, String> arguments) {
        this(id, gameActionId, actionType, state, controllerId, subjectId, providerId, parentId,
                currentArgumentName, remainingArgumentNames, arguments, null, null);
    }
}
