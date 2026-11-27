package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import net.vekn.vtes.enums.StrikeKind;

/**
 * Message indicating that the Methuselah holding combat impulse declares a strike for their
 * combatant minion during {@link net.vekn.vtes.enums.CombatStep#CHOOSE_STRIKES}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChooseStrike implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final StrikeKind kind;
    private final UUID weaponCardId;
    private final UUID sourceCardId;
    private final String strikeDefinitionId;
    private final boolean firstStrike;
    private final boolean continueActionAfterCombat;

    @JsonCreator
    private ChooseStrike(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("kind") StrikeKind kind,
            @JsonProperty("weaponCardId") UUID weaponCardId,
            @JsonProperty("sourceCardId") UUID sourceCardId,
            @JsonProperty("strikeDefinitionId") String strikeDefinitionId,
            @JsonProperty("firstStrike") boolean firstStrike,
            @JsonProperty("continueActionAfterCombat") boolean continueActionAfterCombat) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.kind = Objects.requireNonNull(kind, "StrikeKind is null");
        if (kind == StrikeKind.WEAPON_STRIKE && weaponCardId == null) {
            throw new IllegalArgumentException("WeaponCardId is required for WEAPON_STRIKE");
        }
        if (continueActionAfterCombat && kind != StrikeKind.COMBAT_ENDS) {
            throw new IllegalArgumentException("continueActionAfterCombat is only valid for COMBAT_ENDS");
        }
        this.weaponCardId = weaponCardId;
        this.sourceCardId = sourceCardId;
        this.strikeDefinitionId = (strikeDefinitionId == null || strikeDefinitionId.isBlank())
                ? null
                : strikeDefinitionId.trim();
        this.firstStrike = firstStrike;
        this.continueActionAfterCombat = continueActionAfterCombat;
    }

    /**
     * Creates a new builder for constructing a {@link ChooseStrike} message.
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
     * Returns the classification of strike declared.
     *
     * @return the strike kind
     */
    @JsonGetter("kind")
    public StrikeKind kind() {
        return kind;
    }

    /**
     * Returns the equipped weapon entity UUID when declaring {@link StrikeKind#WEAPON_STRIKE},
     * or {@code null} otherwise.
     *
     * @return optional weapon card UUID, may be null
     */
    @JsonGetter("weaponCardId")
    public UUID weaponCardId() {
        return weaponCardId;
    }

    /**
     * Returns the optional backing combat card or effect entity UUID associated with this strike.
     *
     * @return optional source card/effect UUID, may be null
     */
    @JsonGetter("sourceCardId")
    public UUID sourceCardId() {
        return sourceCardId;
    }

    /**
     * Returns the optional static strike or combat effect definition identifier.
     *
     * @return optional strike definition identifier, may be null
     */
    @JsonGetter("strikeDefinitionId")
    public String strikeDefinitionId() {
        return strikeDefinitionId;
    }

    /**
     * Returns {@code true} if the strike carries First Strike timing priority.
     *
     * @return {@code true} for First Strike
     */
    @JsonGetter("firstStrike")
    public boolean firstStrike() {
        return firstStrike;
    }

    /**
     * Returns {@code true} if resolving a {@link StrikeKind#COMBAT_ENDS} strike should allow
     * the suspended parent action to resume unblocked at end of combat.
     *
     * @return {@code true} to continue suspended parent action unblocked
     */
    @JsonGetter("continueActionAfterCombat")
    public boolean continueActionAfterCombat() {
        return continueActionAfterCombat;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleChooseStrike(this);
    }

    /**
     * Fluent builder for {@link ChooseStrike}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private StrikeKind kind;
        private UUID weaponCardId;
        private UUID sourceCardId;
        private String strikeDefinitionId;
        private boolean firstStrike;
        private boolean continueActionAfterCombat;

        /**
         * Constructs a new builder for {@link ChooseStrike}.
         */
        public Builder() {
        }

        /**
         * Sets the strike classification.
         *
         * @param kind the strike kind, must not be null
         * @return this builder
         * @throws NullPointerException if {@code kind} is null
         */
        public Builder kind(StrikeKind kind) {
            this.kind = Objects.requireNonNull(kind, "StrikeKind is null");
            return this;
        }

        /**
         * Sets the equipped weapon card entity UUID for {@link StrikeKind#WEAPON_STRIKE}.
         *
         * @param weaponCardId weapon entity UUID, may be null for non-weapon strikes
         * @return this builder
         */
        public Builder weaponCardId(UUID weaponCardId) {
            this.weaponCardId = weaponCardId;
            return this;
        }

        /**
         * Sets the optional backing combat card or effect entity UUID.
         *
         * @param sourceCardId source entity UUID, may be null
         * @return this builder
         */
        public Builder sourceCardId(UUID sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets the optional static strike or combat effect definition identifier.
         *
         * @param strikeDefinitionId static definition identifier, may be null
         * @return this builder
         */
        public Builder strikeDefinitionId(String strikeDefinitionId) {
            this.strikeDefinitionId = strikeDefinitionId;
            return this;
        }

        /**
         * Sets whether this strike resolves during the First Strike sub-phase.
         *
         * @param firstStrike {@code true} for First Strike timing
         * @return this builder
         */
        public Builder firstStrike(boolean firstStrike) {
            this.firstStrike = firstStrike;
            return this;
        }

        /**
         * Sets whether resolving Combat Ends resumes the suspended parent action unblocked.
         *
         * @param continueActionAfterCombat {@code true} to resume unblocked
         * @return this builder
         */
        public Builder continueActionAfterCombat(boolean continueActionAfterCombat) {
            this.continueActionAfterCombat = continueActionAfterCombat;
            return this;
        }

        @Override
        public ChooseStrike build() {
            return new ChooseStrike(
                    gameId(),
                    playerId(),
                    kind,
                    weaponCardId,
                    sourceCardId,
                    strikeDefinitionId,
                    firstStrike,
                    continueActionAfterCombat);
        }
    }
}
