package net.vekn.vtes.client;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Viewer-scoped prompt for simultaneous secret-number choices and reveal (e.g., Game of Malkav).
 *
 * @param choiceId     unique identifier for this secret-choice instance
 * @param gameActionId active {@code GameAction} UUID receiving {@code ProvideGameActionArgument}
 * @param cardId       card definition ID initiating the secret choice (e.g., {@code "100800"})
 * @param title        human-readable modal title
 * @param min          minimum allowed integer choice for the viewing player
 * @param max          maximum allowed integer choice for the viewing player
 * @param myChoice     the viewing player's already-submitted number, or {@code null} if not yet submitted
 * @param revealed     {@code true} once all participants have submitted and choices are revealed
 * @param players      per-participant status and (once revealed) chosen number and pool delta
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientSecretChoicePrompt(
        UUID choiceId,
        UUID gameActionId,
        String cardId,
        String title,
        int min,
        int max,
        Integer myChoice,
        boolean revealed,
        List<PlayerStatus> players) {

    /**
     * Per-Methuselah status within a concurrent secret-choice prompt.
     *
     * @param playerId       participant player UUID
     * @param playerName     participant display name
     * @param ready          {@code true} if this player has locked in a secret choice
     * @param revealedChoice chosen number once {@code revealed == true}, otherwise {@code null}
     * @param poolDelta      pool gained ({@code > 0}) or burned ({@code < 0}) once {@code revealed == true}, otherwise {@code null}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PlayerStatus(
            UUID playerId,
            String playerName,
            boolean ready,
            Integer revealedChoice,
            Integer poolDelta) {
    }
}
