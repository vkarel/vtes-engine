package net.vekn.vtes.effects.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;

/**
 * Immutable serializable combat damage packet tracking damage amount, type, prevention progress,
 * and source attribution so dodge and prevention filters can distinguish minion vs. environmental
 * damage accurately.
 *
 * @param packetId        non-negative monotonic packet identifier within the combat
 * @param targetMinionId  UUID of the target minion receiving the damage, must not be null
 * @param sourceKind      attribution classifying minion vs. retainer vs. card damage, must not be null
 * @param sourceEntityId  UUID of the damage-dealing entity (minion, retainer, or card), must not be null
 * @param sourceCardId    optional card definition identifier backing the source, or {@code null}
 * @param damageType      {@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED}, must not be null
 * @param initialAmount          strictly positive initial damage amount
 * @param preventedAmount        cumulative prevented points in {@code [0, initialAmount]}
 * @param fortitudeUnpreventable {@code true} if this damage cannot be prevented by cards requiring Fortitude
 * @param unpreventable          {@code true} if this damage cannot be prevented at all
 */
public record DamagePacket(
        int packetId,
        UUID targetMinionId,
        DamageSourceKind sourceKind,
        UUID sourceEntityId,
        String sourceCardId,
        DamageType damageType,
        int initialAmount,
        int preventedAmount,
        boolean fortitudeUnpreventable,
        boolean unpreventable) {

    /**
     * Backward-compatible 8-argument constructor defaulting {@code fortitudeUnpreventable} and
     * {@code unpreventable} to {@code false}.
     */
    public DamagePacket(
            int packetId,
            UUID targetMinionId,
            DamageSourceKind sourceKind,
            UUID sourceEntityId,
            String sourceCardId,
            DamageType damageType,
            int initialAmount,
            int preventedAmount) {
        this(packetId, targetMinionId, sourceKind, sourceEntityId, sourceCardId,
                damageType, initialAmount, preventedAmount, false, false);
    }

    /**
     * Backward-compatible 9-argument constructor defaulting {@code unpreventable} to {@code false}.
     */
    public DamagePacket(
            int packetId,
            UUID targetMinionId,
            DamageSourceKind sourceKind,
            UUID sourceEntityId,
            String sourceCardId,
            DamageType damageType,
            int initialAmount,
            int preventedAmount,
            boolean fortitudeUnpreventable) {
        this(packetId, targetMinionId, sourceKind, sourceEntityId, sourceCardId,
                damageType, initialAmount, preventedAmount, fortitudeUnpreventable, false);
    }

    /**
     * Compact constructor validating packet invariants and normalizing blank {@code sourceCardId} to {@code null}.
     */
    public DamagePacket {
        if (packetId < 0) {
            throw new IllegalArgumentException("packetId must be >= 0, got: " + packetId);
        }
        Objects.requireNonNull(targetMinionId, "targetMinionId is null");
        Objects.requireNonNull(sourceKind, "sourceKind is null");
        Objects.requireNonNull(sourceEntityId, "sourceEntityId is null");
        Objects.requireNonNull(damageType, "damageType is null");
        if (initialAmount <= 0) {
            throw new IllegalArgumentException("initialAmount must be > 0, got: " + initialAmount);
        }
        if (preventedAmount < 0 || preventedAmount > initialAmount) {
            throw new IllegalArgumentException(
                    "preventedAmount must be in [0, " + initialAmount + "], got: " + preventedAmount);
        }
        sourceCardId = (sourceCardId == null || sourceCardId.isBlank()) ? null : sourceCardId.trim();
    }

    /**
     * Returns the remaining unprevented damage points in this packet.
     *
     * @return {@code initialAmount - preventedAmount}
     */
    public int remaining() {
        return initialAmount - preventedAmount;
    }

    /**
     * Returns {@code true} if this packet originated from an environmental (non-minion) source.
     *
     * @return {@code true} for retainer or card damage, {@code false} for opposing minion damage
     */
    public boolean isEnvironmental() {
        return sourceKind.isEnvironmental();
    }

    /**
     * Returns an updated packet with {@code amount} additional prevention applied, clamped at
     * {@code initialAmount}.
     *
     * @param amount non-negative prevention points to apply
     * @return updated {@link DamagePacket} with increased {@code preventedAmount}
     * @throws IllegalArgumentException if {@code amount < 0}
     */
    public DamagePacket withAdditionalPrevention(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("prevention amount must be >= 0, got: " + amount);
        }
        int nextPrevented = Math.min(initialAmount, preventedAmount + amount);
        return new DamagePacket(
                packetId,
                targetMinionId,
                sourceKind,
                sourceEntityId,
                sourceCardId,
                damageType,
                initialAmount,
                nextPrevented,
                fortitudeUnpreventable,
                unpreventable);
    }

    /**
     * Returns the optional static card definition identifier of the source.
     *
     * @return optional source card ID
     */
    public Optional<String> optionalSourceCardId() {
        return Optional.ofNullable(sourceCardId);
    }

    /**
     * Encodes this packet as a pipe-delimited string suitable for entity attribute storage.
     *
     * @return encoded packet string
     */
    public String encode() {
        return packetId
                + "|" + targetMinionId
                + "|" + sourceKind.name()
                + "|" + sourceEntityId
                + "|" + (sourceCardId != null ? sourceCardId : "")
                + "|" + damageType.name()
                + "|" + initialAmount
                + "|" + preventedAmount
                + "|" + (fortitudeUnpreventable ? "1" : "0")
                + "|" + (unpreventable ? "1" : "0");
    }

    /**
     * Decodes a pipe-delimited damage packet string produced by {@link #encode()}.
     *
     * @param encoded encoded packet string, must not be null
     * @return decoded {@link DamagePacket}
     * @throws NullPointerException     if {@code encoded} is null
     * @throws IllegalArgumentException if the format or any field value is invalid
     */
    public static DamagePacket decode(String encoded) {
        Objects.requireNonNull(encoded, "encoded packet is null");
        String[] parts = encoded.split("\\|", -1);
        if (parts.length < 8 || parts.length > 10) {
            throw new IllegalArgumentException("Malformed DamagePacket encoding: '" + encoded + "'");
        }
        int id = Integer.parseInt(parts[0]);
        UUID target = UUID.fromString(parts[1]);
        DamageSourceKind kind = DamageSourceKind.valueOf(parts[2]);
        UUID sourceEntity = UUID.fromString(parts[3]);
        String cardId = parts[4].isBlank() ? null : parts[4];
        DamageType type = DamageType.valueOf(parts[5]);
        int initial = Integer.parseInt(parts[6]);
        int prevented = Integer.parseInt(parts[7]);
        boolean fortUnpreventable = parts.length >= 9 && "1".equals(parts[8]);
        boolean isUnpreventable = parts.length == 10 && "1".equals(parts[9]);
        return new DamagePacket(id, target, kind, sourceEntity, cardId, type, initial, prevented,
                fortUnpreventable, isUnpreventable);
    }

    /**
     * Encodes an ordered list of damage packets into a single semicolon-delimited attribute value.
     *
     * @param packets list of damage packets, may be null or empty
     * @return serialized packet list string (empty string when empty)
     */
    public static String encodeList(List<DamagePacket> packets) {
        if (packets == null || packets.isEmpty()) {
            return "";
        }
        return String.join(";", packets.stream().map(DamagePacket::encode).toList());
    }

    /**
     * Decodes a semicolon-delimited list of damage packets from {@link #encodeList(List)}.
     *
     * @param encoded serialized packet list string, may be null or blank
     * @return unmodifiable list of decoded {@link DamagePacket} instances
     * @throws IllegalArgumentException if any packet entry is malformed
     */
    public static List<DamagePacket> decodeList(String encoded) {
        if (encoded == null || encoded.isBlank()) {
            return List.of();
        }
        String[] entries = encoded.split(";", -1);
        List<DamagePacket> result = new ArrayList<>(entries.length);
        for (String entry : entries) {
            if (!entry.isBlank()) {
                result.add(decode(entry));
            }
        }
        return List.copyOf(result);
    }

    /**
     * Creates a new fluent builder for constructing a {@link DamagePacket}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link DamagePacket}.
     */
    public static final class Builder {
        private int packetId;
        private UUID targetMinionId;
        private DamageSourceKind sourceKind = DamageSourceKind.MINION;
        private UUID sourceEntityId;
        private String sourceCardId;
        private DamageType damageType = DamageType.NORMAL;
        private int initialAmount = 1;
        private int preventedAmount;
        private boolean fortitudeUnpreventable;
        private boolean unpreventable;

        /**
         * Creates an empty damage packet builder.
         */
        public Builder() {
        }

        /**
         * Sets the packet identifier.
         *
         * @param packetId non-negative packet identifier
         * @return this builder
         */
        public Builder packetId(int packetId) {
            this.packetId = packetId;
            return this;
        }

        /**
         * Sets the target minion UUID.
         *
         * @param targetMinionId target minion UUID, must not be null
         * @return this builder
         */
        public Builder targetMinionId(UUID targetMinionId) {
            this.targetMinionId = targetMinionId;
            return this;
        }

        /**
         * Sets the damage source classification.
         *
         * @param sourceKind source classification, must not be null
         * @return this builder
         */
        public Builder sourceKind(DamageSourceKind sourceKind) {
            this.sourceKind = sourceKind;
            return this;
        }

        /**
         * Sets the damage source entity UUID.
         *
         * @param sourceEntityId source entity UUID, must not be null
         * @return this builder
         */
        public Builder sourceEntityId(UUID sourceEntityId) {
            this.sourceEntityId = sourceEntityId;
            return this;
        }

        /**
         * Sets the optional static source card identifier.
         *
         * @param sourceCardId static card ID, may be null
         * @return this builder
         */
        public Builder sourceCardId(String sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets the damage type ({@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED}).
         *
         * @param damageType damage type, must not be null
         * @return this builder
         */
        public Builder damageType(DamageType damageType) {
            this.damageType = damageType;
            return this;
        }

        /**
         * Sets the initial damage amount.
         *
         * @param initialAmount positive initial damage amount
         * @return this builder
         */
        public Builder initialAmount(int initialAmount) {
            this.initialAmount = initialAmount;
            return this;
        }

        /**
         * Sets the already-prevented damage points.
         *
         * @param preventedAmount prevented points in {@code [0, initialAmount]}
         * @return this builder
         */
        public Builder preventedAmount(int preventedAmount) {
            this.preventedAmount = preventedAmount;
            return this;
        }

        /**
         * Marks whether this damage packet cannot be prevented by cards requiring Fortitude.
         *
         * @param fortitudeUnpreventable {@code true} if unpreventable by Fortitude cards
         * @return this builder
         */
        public Builder fortitudeUnpreventable(boolean fortitudeUnpreventable) {
            this.fortitudeUnpreventable = fortitudeUnpreventable;
            return this;
        }

        /**
         * Marks whether this damage packet is completely unpreventable.
         *
         * @param unpreventable {@code true} if unpreventable
         * @return this builder
         */
        public Builder unpreventable(boolean unpreventable) {
            this.unpreventable = unpreventable;
            return this;
        }

        /**
         * Builds the immutable {@link DamagePacket}.
         *
         * @return constructed {@link DamagePacket}
         */
        public DamagePacket build() {
            return new DamagePacket(
                    packetId,
                    targetMinionId,
                    sourceKind,
                    sourceEntityId,
                    sourceCardId,
                    damageType,
                    initialAmount,
                    preventedAmount,
                    fortitudeUnpreventable,
                    unpreventable);
        }
    }
}
