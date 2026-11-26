package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Viewer-scoped entry reporting remaining uncast votes available from a controlled voting minion.
 *
 * @param sourceId       voting minion entity UUID, must not be null
 * @param availableVotes strictly positive remaining uncast vote count ({@code >= 1})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientVoteSource(
        UUID sourceId,
        int availableVotes) {

    /**
     * Constructs a {@link ClientVoteSource}, validating source identity and positive available votes.
     */
    public ClientVoteSource {
        Objects.requireNonNull(sourceId, "sourceId is null");
        if (availableVotes < 1) {
            throw new IllegalArgumentException("availableVotes must be >= 1, got: " + availableVotes);
        }
    }
}
