package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Message indicating that the Methuselah holding combat impulse activates a damage prevention
 * capability during {@link net.vekn.vtes.enums.CombatStep#DAMAGE_RESOLUTION} against a
 * specific pending {@link net.vekn.vtes.effects.combat.DamagePacket}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PreventDamage implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID sourceId;
    private final String grantId;
    private final int packetId;
    private final int amount;

    @JsonCreator
    private PreventDamage(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("sourceId") UUID sourceId,
            @JsonProperty("grantId") String grantId,
            @JsonProperty("packetId") int packetId,
            @JsonProperty("amount") int amount) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.sourceId = Objects.requireNonNull(sourceId, "SourceId is null");
        Objects.requireNonNull(grantId, "GrantId is null");
        if (grantId.isBlank()) {
            throw new IllegalArgumentException("GrantId must not be blank");
        }
        this.grantId = grantId.trim();
        if (packetId < 0) {
            throw new IllegalArgumentException("PacketId must be non-negative");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Prevention amount must be positive");
        }
        this.packetId = packetId;
        this.amount = amount;
    }

    /**
     * Creates a new builder for constructing a {@link PreventDamage} message.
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
     * Returns the identifier of the combat effect or backing source providing prevention.
     *
     * @return the prevention source UUID
     */
    @JsonGetter("sourceId")
    public UUID sourceId() {
        return sourceId;
    }

    /**
     * Returns the identifier distinguishing the specific damage prevention grant on {@link #sourceId()}.
     *
     * @return the grant identifier
     */
    @JsonGetter("grantId")
    public String grantId() {
        return grantId;
    }

    /**
     * Returns the monotonic identifier of the target {@link net.vekn.vtes.effects.combat.DamagePacket}.
     *
     * @return non-negative target packet ID
     */
    @JsonGetter("packetId")
    public int packetId() {
        return packetId;
    }

    /**
     * Returns the positive number of damage points to prevent from the target packet.
     *
     * @return positive damage prevention amount
     */
    @JsonGetter("amount")
    public int amount() {
        return amount;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handlePreventDamage(this);
    }

    /**
     * Fluent builder for {@link PreventDamage}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID sourceId;
        private String grantId;
        private int packetId = -1;
        private int amount = 1;

        /**
         * Constructs a new builder for {@link PreventDamage}.
         */
        public Builder() {
        }

        /**
         * Sets the identifier of the combat effect or backing card granting prevention.
         *
         * @param sourceId prevention source UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code sourceId} is null
         */
        public Builder sourceId(UUID sourceId) {
            this.sourceId = Objects.requireNonNull(sourceId, "SourceId is null");
            return this;
        }

        /**
         * Sets the identifier distinguishing the prevention spec on {@code sourceId}.
         *
         * @param grantId prevention grant identifier, must not be null or blank
         * @return this builder
         * @throws NullPointerException if {@code grantId} is null
         */
        public Builder grantId(String grantId) {
            this.grantId = Objects.requireNonNull(grantId, "GrantId is null");
            return this;
        }

        /**
         * Sets the target {@link net.vekn.vtes.effects.combat.DamagePacket} identifier.
         *
         * @param packetId non-negative packet ID
         * @return this builder
         */
        public Builder packetId(int packetId) {
            this.packetId = packetId;
            return this;
        }

        /**
         * Sets the positive number of damage points to prevent (defaults to {@code 1}).
         *
         * @param amount positive prevention amount
         * @return this builder
         */
        public Builder amount(int amount) {
            this.amount = amount;
            return this;
        }

        @Override
        public PreventDamage build() {
            return new PreventDamage(gameId(), playerId(), sourceId, grantId, packetId, amount);
        }
    }
}
