package net.vekn.vtes.effects.combat;

import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;

import java.util.*;

/**
 * Immutable serializable combat damage packet tracking damage amount, type, prevention progress,
 * and source attribution so dodge and prevention filters can distinguish minion vs. environmental
 * damage accurately.
 *
 * @param packetId                         non-negative monotonic packet identifier within the combat
 * @param targetMinionId                   UUID of the target minion receiving the damage, must not be null
 * @param sourceKind                       attribution classifying minion vs. retainer vs. card damage, must not be null
 * @param sourceEntityId                   UUID of the damage-dealing entity (minion, retainer, or card), must not be null
 * @param sourceCardId                     optional card definition identifier backing the source, or {@code null}
 * @param damageType                       {@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED}, must not be null
 * @param initialAmount                    strictly positive initial damage amount
 * @param preventedAmount                  cumulative prevented points in {@code [0, initialAmount]}
 * @param fortitudeUnpreventable           {@code true} if this damage cannot be prevented by cards requiring Fortitude
 * @param unpreventable                    {@code true} if this damage cannot be prevented at all
 * @param burnsIfSentToTorpor              {@code true} if a vampire that would be sent to torpor by this damage is burned instead ({@code Ahriman's Demesne [OBT]})
 * @param fromHandStrike                   {@code true} if this damage originated from a hand strike ({@code Basilisk's Touch})
 * @param weaponEntityId                   optional equipped weapon entity UUID that dealt this damage, or {@code null}
 * @param ignoresNonAggravatedImmunity     {@code true} if this normal damage bypasses non-aggravated damage immunity ({@code Cleave} {@code 100358})
 * @param onlyPreventableByDisciplines     optional comma-separated discipline allowlist (e.g. {@code "for,vis"} for {@code Death of the Drum} {@code 100508}), or {@code null}
 * @param usedDisciplines                  optional comma-separated lowercase discipline codes used to play the strike card (e.g. {@code "pot"} per {@code [LSJ 20011204-3]}), or {@code null}
 * @param equipmentUnpreventable           {@code true} if this damage cannot be prevented by equipment ({@code Personal Scourge} {@code 101395})
 * @param cannotBeAggravated               {@code true} if effects that would make this damage aggravated leave it normal instead ({@code Psychic Assault} {@code 101508})
 * @param onlyEquipmentOrStrikePreventable {@code true} if this damage can only be prevented by equipment or by other strikes ({@code Strike at the True Flesh} {@code 101885})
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
        boolean unpreventable,
        boolean burnsIfSentToTorpor,
        boolean fromHandStrike,
        UUID weaponEntityId,
        boolean ignoresNonAggravatedImmunity,
        String onlyPreventableByDisciplines,
        String usedDisciplines,
        boolean equipmentUnpreventable,
        boolean cannotBeAggravated,
        boolean onlyEquipmentOrStrikePreventable) {

    /**
     * Backward-compatible 8-argument constructor defaulting optional flags to {@code false} / {@code null}.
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
                damageType, initialAmount, preventedAmount, false, false, false, false, null, false, null, null, false, false, false);
    }

    /**
     * Backward-compatible 9-argument constructor defaulting {@code unpreventable} and extra flags to {@code false} / {@code null}.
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
                damageType, initialAmount, preventedAmount, fortitudeUnpreventable, false, false, false, null, false, null, null, false, false, false);
    }

    /**
     * Backward-compatible 10-argument constructor defaulting extra metadata flags to {@code false} / {@code null}.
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
            boolean fortitudeUnpreventable,
            boolean unpreventable) {
        this(packetId, targetMinionId, sourceKind, sourceEntityId, sourceCardId,
                damageType, initialAmount, preventedAmount, fortitudeUnpreventable, unpreventable,
                false, false, null, false, null, null, false, false, false);
    }

    /**
     * Backward-compatible 13-argument constructor defaulting immunity-bypass, discipline allowlist, and extra flags to {@code false} / {@code null}.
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
            boolean fortitudeUnpreventable,
            boolean unpreventable,
            boolean burnsIfSentToTorpor,
            boolean fromHandStrike,
            UUID weaponEntityId) {
        this(packetId, targetMinionId, sourceKind, sourceEntityId, sourceCardId,
                damageType, initialAmount, preventedAmount, fortitudeUnpreventable, unpreventable,
                burnsIfSentToTorpor, fromHandStrike, weaponEntityId, false, null, null, false, false, false);
    }

    /**
     * Backward-compatible 15-argument constructor defaulting {@code usedDisciplines} and extra flags to {@code null} / {@code false}.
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
            boolean fortitudeUnpreventable,
            boolean unpreventable,
            boolean burnsIfSentToTorpor,
            boolean fromHandStrike,
            UUID weaponEntityId,
            boolean ignoresNonAggravatedImmunity,
            String onlyPreventableByDisciplines) {
        this(packetId, targetMinionId, sourceKind, sourceEntityId, sourceCardId,
                damageType, initialAmount, preventedAmount, fortitudeUnpreventable, unpreventable,
                burnsIfSentToTorpor, fromHandStrike, weaponEntityId, ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines, null, false, false, false);
    }

    /**
     * Backward-compatible 16-argument constructor defaulting {@code equipmentUnpreventable},
     * {@code cannotBeAggravated}, and {@code onlyEquipmentOrStrikePreventable} to {@code false}.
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
            boolean fortitudeUnpreventable,
            boolean unpreventable,
            boolean burnsIfSentToTorpor,
            boolean fromHandStrike,
            UUID weaponEntityId,
            boolean ignoresNonAggravatedImmunity,
            String onlyPreventableByDisciplines,
            String usedDisciplines) {
        this(packetId, targetMinionId, sourceKind, sourceEntityId, sourceCardId,
                damageType, initialAmount, preventedAmount, fortitudeUnpreventable, unpreventable,
                burnsIfSentToTorpor, fromHandStrike, weaponEntityId, ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines, usedDisciplines, false, false, false);
    }

    /**
     * Backward-compatible 18-argument constructor defaulting {@code onlyEquipmentOrStrikePreventable} to {@code false}.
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
            boolean fortitudeUnpreventable,
            boolean unpreventable,
            boolean burnsIfSentToTorpor,
            boolean fromHandStrike,
            UUID weaponEntityId,
            boolean ignoresNonAggravatedImmunity,
            String onlyPreventableByDisciplines,
            String usedDisciplines,
            boolean equipmentUnpreventable,
            boolean cannotBeAggravated) {
        this(packetId, targetMinionId, sourceKind, sourceEntityId, sourceCardId,
                damageType, initialAmount, preventedAmount, fortitudeUnpreventable, unpreventable,
                burnsIfSentToTorpor, fromHandStrike, weaponEntityId, ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines, usedDisciplines, equipmentUnpreventable, cannotBeAggravated, false);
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
        onlyPreventableByDisciplines = (onlyPreventableByDisciplines == null || onlyPreventableByDisciplines.isBlank())
                ? null : onlyPreventableByDisciplines.trim().toLowerCase(Locale.ROOT);
        usedDisciplines = (usedDisciplines == null || usedDisciplines.isBlank())
                ? null : usedDisciplines.trim().toLowerCase(Locale.ROOT);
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
                unpreventable,
                burnsIfSentToTorpor,
                fromHandStrike,
                weaponEntityId,
                ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines,
                usedDisciplines,
                equipmentUnpreventable,
                cannotBeAggravated,
                onlyEquipmentOrStrikePreventable);
    }

    /**
     * Returns an updated copy of this packet with a different {@link DamageType}.
     *
     * @param newType replacement damage type, must not be null
     * @return updated {@link DamagePacket}
     */
    public DamagePacket withDamageType(DamageType newType) {
        return new DamagePacket(
                packetId,
                targetMinionId,
                sourceKind,
                sourceEntityId,
                sourceCardId,
                Objects.requireNonNull(newType, "newType is null"),
                initialAmount,
                preventedAmount,
                fortitudeUnpreventable,
                unpreventable,
                burnsIfSentToTorpor,
                fromHandStrike,
                weaponEntityId,
                ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines,
                usedDisciplines,
                equipmentUnpreventable,
                cannotBeAggravated,
                onlyEquipmentOrStrikePreventable);
    }

    /**
     * Returns an updated copy of this packet with a different {@code initialAmount}.
     *
     * @param newInitialAmount strictly positive replacement damage amount
     * @return updated {@link DamagePacket}
     */
    public DamagePacket withInitialAmount(int newInitialAmount) {
        return new DamagePacket(
                packetId,
                targetMinionId,
                sourceKind,
                sourceEntityId,
                sourceCardId,
                damageType,
                newInitialAmount,
                Math.min(preventedAmount, newInitialAmount),
                fortitudeUnpreventable,
                unpreventable,
                burnsIfSentToTorpor,
                fromHandStrike,
                weaponEntityId,
                ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines,
                usedDisciplines,
                equipmentUnpreventable,
                cannotBeAggravated,
                onlyEquipmentOrStrikePreventable);
    }

    /**
     * Returns an updated copy of this packet tagged with {@code fromHandStrike}.
     *
     * @param isHandStrike whether this packet originated from a hand strike
     * @return updated {@link DamagePacket}
     */
    public DamagePacket withFromHandStrike(boolean isHandStrike) {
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
                unpreventable,
                burnsIfSentToTorpor,
                isHandStrike,
                weaponEntityId,
                ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines,
                usedDisciplines,
                equipmentUnpreventable,
                cannotBeAggravated,
                onlyEquipmentOrStrikePreventable);
    }

    /**
     * Returns an updated copy of this packet tagged with {@code weaponId}.
     *
     * @param weaponId equipped weapon entity UUID, may be null
     * @return updated {@link DamagePacket}
     */
    public DamagePacket withWeaponEntityId(UUID weaponId) {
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
                unpreventable,
                burnsIfSentToTorpor,
                fromHandStrike,
                weaponId,
                ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines,
                usedDisciplines,
                equipmentUnpreventable,
                cannotBeAggravated,
                onlyEquipmentOrStrikePreventable);
    }

    /**
     * Returns an updated copy of this packet tagged with {@code ignoresImmunity}.
     *
     * @param ignoresImmunity whether this packet bypasses non-aggravated damage immunity
     * @return updated {@link DamagePacket}
     */
    public DamagePacket withIgnoresNonAggravatedImmunity(boolean ignoresImmunity) {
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
                unpreventable,
                burnsIfSentToTorpor,
                fromHandStrike,
                weaponEntityId,
                ignoresImmunity,
                onlyPreventableByDisciplines,
                usedDisciplines,
                equipmentUnpreventable,
                cannotBeAggravated,
                onlyEquipmentOrStrikePreventable);
    }

    /**
     * Returns an updated copy of this packet tagged with {@code disciplines} used to play the strike.
     *
     * @param disciplines comma-separated lowercase discipline codes, may be null
     * @return updated {@link DamagePacket}
     */
    public DamagePacket withUsedDisciplines(String disciplines) {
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
                unpreventable,
                burnsIfSentToTorpor,
                fromHandStrike,
                weaponEntityId,
                ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines,
                disciplines,
                equipmentUnpreventable,
                cannotBeAggravated);
    }

    /**
     * Returns {@code true} if {@code disciplineCode} (case-insensitive, e.g., {@code "pot"}) was
     * among the disciplines used to play this strike packet.
     *
     * @param disciplineCode lowercase or uppercase discipline code
     * @return {@code true} when {@code disciplineCode} is present in {@link #usedDisciplines()}
     */
    public boolean hasUsedDiscipline(String disciplineCode) {
        if (usedDisciplines == null || usedDisciplines.isBlank()
                || disciplineCode == null || disciplineCode.isBlank()) {
            return false;
        }
        String needle = disciplineCode.trim().toLowerCase(Locale.ROOT);
        for (String token : usedDisciplines.split(",")) {
            if (needle.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if a prevention source with {@code sourceDisciplines} is allowed
     * to prevent this packet under {@link #onlyPreventableByDisciplines()}.
     *
     * @param sourceDisciplines lowercase discipline tokens required by the prevention source
     * @return {@code true} when prevention is allowed by the discipline allowlist
     */
    public boolean allowsPreventionByDisciplines(Collection<String> sourceDisciplines) {
        if (onlyPreventableByDisciplines == null || onlyPreventableByDisciplines.isBlank()) {
            return true;
        }
        if (sourceDisciplines == null || sourceDisciplines.isEmpty()) {
            return false;
        }
        Set<String> allowed = new HashSet<>();
        for (String token : onlyPreventableByDisciplines.split(",")) {
            String t = token.trim().toLowerCase(Locale.ROOT);
            if (!t.isEmpty()) {
                allowed.add(t);
            }
        }
        for (String d : sourceDisciplines) {
            if (d != null && allowed.contains(d.trim().toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns an updated copy of this packet with a different {@code onlyEquipmentOrStrikePreventable} flag.
     *
     * @param flag {@code true} if damage can only be prevented by equipment or other strikes
     * @return updated {@link DamagePacket}
     */
    public DamagePacket withOnlyEquipmentOrStrikePreventable(boolean flag) {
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
                unpreventable,
                burnsIfSentToTorpor,
                fromHandStrike,
                weaponEntityId,
                ignoresNonAggravatedImmunity,
                onlyPreventableByDisciplines,
                usedDisciplines,
                equipmentUnpreventable,
                cannotBeAggravated,
                flag);
    }

    /**
     * Returns the optional equipped weapon entity UUID that generated this packet.
     *
     * @return optional weapon entity UUID
     */
    public Optional<UUID> optionalWeaponEntityId() {
        return Optional.ofNullable(weaponEntityId);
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
        String base = packetId
                + "|" + targetMinionId
                + "|" + sourceKind.name()
                + "|" + sourceEntityId
                + "|" + (sourceCardId != null ? sourceCardId : "")
                + "|" + damageType.name()
                + "|" + initialAmount
                + "|" + preventedAmount
                + "|" + (fortitudeUnpreventable ? "1" : "0")
                + "|" + (unpreventable ? "1" : "0");
        if (!burnsIfSentToTorpor && !fromHandStrike && weaponEntityId == null
                && !ignoresNonAggravatedImmunity && onlyPreventableByDisciplines == null
                && usedDisciplines == null && !equipmentUnpreventable && !cannotBeAggravated
                && !onlyEquipmentOrStrikePreventable) {
            return base;
        }
        String ext = base
                + "|" + (burnsIfSentToTorpor ? "1" : "0")
                + "|" + (fromHandStrike ? "1" : "0")
                + "|" + (weaponEntityId != null ? weaponEntityId : "");
        if (!ignoresNonAggravatedImmunity && onlyPreventableByDisciplines == null
                && usedDisciplines == null && !equipmentUnpreventable && !cannotBeAggravated
                && !onlyEquipmentOrStrikePreventable) {
            return ext;
        }
        String ext2 = ext
                + "|" + (ignoresNonAggravatedImmunity ? "1" : "0")
                + "|" + (onlyPreventableByDisciplines != null ? onlyPreventableByDisciplines : "");
        if (usedDisciplines == null && !equipmentUnpreventable && !cannotBeAggravated
                && !onlyEquipmentOrStrikePreventable) {
            return ext2;
        }
        String ext3 = ext2 + "|" + (usedDisciplines != null ? usedDisciplines : "");
        if (!equipmentUnpreventable && !cannotBeAggravated && !onlyEquipmentOrStrikePreventable) {
            return ext3;
        }
        String ext4 = ext3
                + "|" + (equipmentUnpreventable ? "1" : "0")
                + "|" + (cannotBeAggravated ? "1" : "0");
        if (!onlyEquipmentOrStrikePreventable) {
            return ext4;
        }
        return ext4 + "|1";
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
        if (parts.length < 8 || parts.length > 19) {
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
        boolean isUnpreventable = parts.length >= 10 && "1".equals(parts[9]);
        boolean burnsOnTorpor = parts.length >= 11 && "1".equals(parts[10]);
        boolean handStrike = parts.length >= 12 && "1".equals(parts[11]);
        UUID weaponId = (parts.length >= 13 && !parts[12].isBlank()) ? UUID.fromString(parts[12]) : null;
        boolean ignoresNonAgg = parts.length >= 14 && "1".equals(parts[13]);
        String onlyDiscs = (parts.length >= 15 && !parts[14].isBlank()) ? parts[14] : null;
        String usedDiscs = (parts.length >= 16 && !parts[15].isBlank()) ? parts[15] : null;
        boolean equipUnprev = parts.length >= 17 && "1".equals(parts[16]);
        boolean noAgg = parts.length >= 18 && "1".equals(parts[17]);
        boolean onlyEquipOrStrike = parts.length >= 19 && "1".equals(parts[18]);
        return new DamagePacket(id, target, kind, sourceEntity, cardId, type, initial, prevented,
                fortUnpreventable, isUnpreventable, burnsOnTorpor, handStrike, weaponId,
                ignoresNonAgg, onlyDiscs, usedDiscs, equipUnprev, noAgg, onlyEquipOrStrike);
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
        private boolean burnsIfSentToTorpor;
        private boolean fromHandStrike;
        private UUID weaponEntityId;
        private boolean ignoresNonAggravatedImmunity;
        private String onlyPreventableByDisciplines;
        private String usedDisciplines;
        private boolean equipmentUnpreventable;
        private boolean cannotBeAggravated;
        private boolean onlyEquipmentOrStrikePreventable;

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
         * Marks whether a vampire sent to torpor by this packet is burned instead
         * (e.g., {@code Ahriman's Demesne [OBT]} per {@code [LSJ 20040608]}).
         *
         * @param burnsIfSentToTorpor {@code true} to burn instead of sending to torpor
         * @return this builder
         */
        public Builder burnsIfSentToTorpor(boolean burnsIfSentToTorpor) {
            this.burnsIfSentToTorpor = burnsIfSentToTorpor;
            return this;
        }

        /**
         * Marks whether this damage packet originated from a hand strike.
         *
         * @param fromHandStrike {@code true} if dealt by a hand strike
         * @return this builder
         */
        public Builder fromHandStrike(boolean fromHandStrike) {
            this.fromHandStrike = fromHandStrike;
            return this;
        }

        /**
         * Associates the equipped weapon entity UUID that generated this packet.
         *
         * @param weaponEntityId equipped weapon entity UUID, may be null
         * @return this builder
         */
        public Builder weaponEntityId(UUID weaponEntityId) {
            this.weaponEntityId = weaponEntityId;
            return this;
        }

        /**
         * Marks whether this damage packet bypasses non-aggravated damage immunity
         * (e.g., {@code Cleave} {@code 100358}).
         *
         * @param ignoresNonAggravatedImmunity {@code true} to bypass non-aggravated immunity
         * @return this builder
         */
        public Builder ignoresNonAggravatedImmunity(boolean ignoresNonAggravatedImmunity) {
            this.ignoresNonAggravatedImmunity = ignoresNonAggravatedImmunity;
            return this;
        }

        /**
         * Restricts prevention of this damage packet to cards requiring at least one of the
         * comma-separated discipline codes (e.g., {@code "for,vis"} for {@code Death of the Drum}).
         *
         * @param onlyPreventableByDisciplines comma-separated discipline codes, or {@code null}
         * @return this builder
         */
        public Builder onlyPreventableByDisciplines(String onlyPreventableByDisciplines) {
            this.onlyPreventableByDisciplines = onlyPreventableByDisciplines;
            return this;
        }

        /**
         * Tags the comma-separated lowercase discipline codes used to play the strike card that
         * generated this packet (e.g., {@code "pot"} per {@code [LSJ 20011204-3]}).
         *
         * @param usedDisciplines comma-separated lowercase discipline codes, or {@code null}
         * @return this builder
         */
        public Builder usedDisciplines(String usedDisciplines) {
            this.usedDisciplines = usedDisciplines;
            return this;
        }

        /**
         * Marks whether this damage packet cannot be prevented by equipment (e.g., {@code Personal Scourge}).
         *
         * @param equipmentUnpreventable {@code true} if unpreventable by equipment
         * @return this builder
         */
        public Builder equipmentUnpreventable(boolean equipmentUnpreventable) {
            this.equipmentUnpreventable = equipmentUnpreventable;
            return this;
        }

        /**
         * Marks whether effects that would make this damage aggravated leave it normal instead
         * (e.g., {@code Psychic Assault} {@code 101508}).
         *
         * @param cannotBeAggravated {@code true} to keep this damage normal
         * @return this builder
         */
        public Builder cannotBeAggravated(boolean cannotBeAggravated) {
            this.cannotBeAggravated = cannotBeAggravated;
            return this;
        }

        /**
         * Marks whether this damage can only be prevented by equipment or by other strikes
         * (e.g., {@code Strike at the True Flesh} {@code 101885}).
         *
         * @param onlyEquipmentOrStrikePreventable {@code true} to restrict prevention to equipment/strikes
         * @return this builder
         */
        public Builder onlyEquipmentOrStrikePreventable(boolean onlyEquipmentOrStrikePreventable) {
            this.onlyEquipmentOrStrikePreventable = onlyEquipmentOrStrikePreventable;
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
                    unpreventable,
                    burnsIfSentToTorpor,
                    fromHandStrike,
                    weaponEntityId,
                    ignoresNonAggravatedImmunity,
                    onlyPreventableByDisciplines,
                    usedDisciplines,
                    equipmentUnpreventable,
                    cannotBeAggravated);
        }
    }
}
