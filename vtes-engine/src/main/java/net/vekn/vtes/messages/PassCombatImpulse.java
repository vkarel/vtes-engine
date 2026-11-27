package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Message indicating that the Methuselah currently holding combat impulse passes
 * impulse during an interactive combat step (such as {@link net.vekn.vtes.enums.CombatStep#BEFORE_RANGE},
 * {@link net.vekn.vtes.enums.CombatStep#DETERMINE_RANGE}, {@link net.vekn.vtes.enums.CombatStep#BEFORE_STRIKES},
 * {@link net.vekn.vtes.enums.CombatStep#DAMAGE_RESOLUTION}, {@link net.vekn.vtes.enums.CombatStep#GAIN_ADDITIONAL_STRIKE},
 * {@link net.vekn.vtes.enums.CombatStep#PRESS}, {@link net.vekn.vtes.enums.CombatStep#END_OF_ROUND}, or
 * {@link net.vekn.vtes.enums.CombatStep#END_OF_COMBAT}).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PassCombatImpulse implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;

    @JsonCreator
    private PassCombatImpulse(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Creates a new builder for constructing a {@link PassCombatImpulse} message.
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

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handlePassCombatImpulse(this);
    }

    /**
     * Fluent builder for {@link PassCombatImpulse}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {

        /**
         * Constructs a new builder for {@link PassCombatImpulse}.
         */
        public Builder() {
        }

        @Override
        public PassCombatImpulse build() {
            return new PassCombatImpulse(gameId(), playerId());
        }
    }
}
