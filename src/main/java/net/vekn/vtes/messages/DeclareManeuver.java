package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.enums.CombatRange;

/**
 * Message indicating that the Methuselah holding combat impulse activates a maneuver grant
 * during {@link net.vekn.vtes.enums.CombatStep#DETERMINE_RANGE} to change combat range to
 * {@link #targetRange()}.
 */
public class DeclareManeuver implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID sourceId;
    private final String grantId;
    private final CombatRange targetRange;

    private DeclareManeuver(
            UUID gameId,
            UUID playerId,
            UUID sourceId,
            String grantId,
            CombatRange targetRange) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.sourceId = Objects.requireNonNull(sourceId, "SourceId is null");
        Objects.requireNonNull(grantId, "GrantId is null");
        if (grantId.isBlank()) {
            throw new IllegalArgumentException("GrantId must not be blank");
        }
        this.grantId = grantId.trim();
        this.targetRange = Objects.requireNonNull(targetRange, "TargetRange is null");
    }

    /**
     * Creates a new builder for constructing a {@link DeclareManeuver} message.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    public UUID gameId() {
        return gameId;
    }

    @Override
    public UUID playerId() {
        return playerId;
    }

    /**
     * Returns the identifier of the combat effect or equipped source granting this maneuver.
     *
     * @return the grant source UUID
     */
    public UUID sourceId() {
        return sourceId;
    }

    /**
     * Returns the identifier distinguishing the specific maneuver grant on {@link #sourceId()}.
     *
     * @return the grant identifier
     */
    public String grantId() {
        return grantId;
    }

    /**
     * Returns the desired combat range after applying this maneuver.
     *
     * @return the target {@link CombatRange}
     */
    public CombatRange targetRange() {
        return targetRange;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleDeclareManeuver(this);
    }

    /**
     * Fluent builder for {@link DeclareManeuver}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID sourceId;
        private String grantId;
        private CombatRange targetRange;

        /**
         * Constructs a new builder for {@link DeclareManeuver}.
         */
        public Builder() {
        }

        /**
         * Sets the identifier of the combat effect or equipped source granting this maneuver.
         *
         * @param sourceId the grant source UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code sourceId} is null
         */
        public Builder sourceId(UUID sourceId) {
            this.sourceId = Objects.requireNonNull(sourceId, "SourceId is null");
            return this;
        }

        /**
         * Sets the identifier of the maneuver grant on {@code sourceId}.
         *
         * @param grantId the maneuver grant identifier, must not be null or blank
         * @return this builder
         * @throws NullPointerException if {@code grantId} is null
         */
        public Builder grantId(String grantId) {
            this.grantId = Objects.requireNonNull(grantId, "GrantId is null");
            return this;
        }

        /**
         * Sets the target combat range resulting from this maneuver.
         *
         * @param targetRange the target {@link CombatRange}, must not be null
         * @return this builder
         * @throws NullPointerException if {@code targetRange} is null
         */
        public Builder targetRange(CombatRange targetRange) {
            this.targetRange = Objects.requireNonNull(targetRange, "TargetRange is null");
            return this;
        }

        @Override
        public DeclareManeuver build() {
            return new DeclareManeuver(gameId(), playerId(), sourceId, grantId, targetRange);
        }
    }
}
