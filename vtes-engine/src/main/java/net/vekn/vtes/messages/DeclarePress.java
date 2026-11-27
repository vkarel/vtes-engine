package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import net.vekn.vtes.enums.PressDirection;

/**
 * Message indicating that the Methuselah holding combat impulse activates a press grant
 * during {@link net.vekn.vtes.enums.CombatStep#PRESS} to continue or end combat.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeclarePress implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID sourceId;
    private final String grantId;
    private final PressDirection direction;

    @JsonCreator
    private DeclarePress(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("sourceId") UUID sourceId,
            @JsonProperty("grantId") String grantId,
            @JsonProperty("direction") PressDirection direction) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.sourceId = Objects.requireNonNull(sourceId, "SourceId is null");
        Objects.requireNonNull(grantId, "GrantId is null");
        if (grantId.isBlank()) {
            throw new IllegalArgumentException("GrantId must not be blank");
        }
        this.grantId = grantId.trim();
        Objects.requireNonNull(direction, "PressDirection is null");
        if (direction == PressDirection.EITHER) {
            throw new IllegalArgumentException("PressDirection must be CONTINUE or END");
        }
        this.direction = direction;
    }

    /**
     * Creates a new builder for constructing a {@link DeclarePress} message.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    @JsonGetter("gameId")
    public UUID gameId() {
        return gameId;
    }

    @Override
    @JsonGetter("playerId")
    public UUID playerId() {
        return playerId;
    }

    /**
     * Returns the identifier of the combat effect or equipped source granting this press.
     *
     * @return the grant source UUID
     */
    @JsonGetter("sourceId")
    public UUID sourceId() {
        return sourceId;
    }

    /**
     * Returns the identifier distinguishing the specific press grant on {@link #sourceId()}.
     *
     * @return the grant identifier
     */
    @JsonGetter("grantId")
    public String grantId() {
        return grantId;
    }

    /**
     * Returns the concrete press direction ({@link PressDirection#CONTINUE} or {@link PressDirection#END}).
     *
     * @return the concrete {@link PressDirection}
     */
    @JsonGetter("direction")
    public PressDirection direction() {
        return direction;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleDeclarePress(this);
    }

    /**
     * Fluent builder for {@link DeclarePress}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID sourceId;
        private String grantId;
        private PressDirection direction;

        /**
         * Constructs a new builder for {@link DeclarePress}.
         */
        public Builder() {
        }

        /**
         * Sets the identifier of the combat effect or equipped source granting this press.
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
         * Sets the identifier of the press grant on {@code sourceId}.
         *
         * @param grantId the press grant identifier, must not be null or blank
         * @return this builder
         * @throws NullPointerException if {@code grantId} is null
         */
        public Builder grantId(String grantId) {
            this.grantId = Objects.requireNonNull(grantId, "GrantId is null");
            return this;
        }

        /**
         * Sets the concrete press direction ({@link PressDirection#CONTINUE} or {@link PressDirection#END}).
         *
         * @param direction the concrete press direction, must not be null
         * @return this builder
         * @throws NullPointerException if {@code direction} is null
         */
        public Builder direction(PressDirection direction) {
            this.direction = Objects.requireNonNull(direction, "PressDirection is null");
            return this;
        }

        @Override
        public DeclarePress build() {
            return new DeclarePress(gameId(), playerId(), sourceId, grantId, direction);
        }
    }
}
