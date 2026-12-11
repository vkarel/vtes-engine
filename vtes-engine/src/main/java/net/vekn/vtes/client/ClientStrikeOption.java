package net.vekn.vtes.client;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.StrikeKind;

/**
 * Viewer-scoped legal strike option available for {@code ChooseStrike} during
 * {@code CHOOSE_STRIKES}.
 *
 * @param kind               strike classification, must not be null
 * @param strikeDefinitionId optional static strike or combat effect definition ID
 * @param weaponCardId       optional equipped weapon card entity UUID
 * @param sourceCardId       optional physical source combat card or effect entity UUID
 * @param firstStrike        {@code true} if declaring this strike carries First Strike timing
 * @param allowedRanges      non-empty ordered list of {@link CombatRange} values permitted for this strike
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientStrikeOption(
        StrikeKind kind,
        String strikeDefinitionId,
        UUID weaponCardId,
        UUID sourceCardId,
        boolean firstStrike,
        List<CombatRange> allowedRanges) {

    /**
     * Constructs a {@link ClientStrikeOption}, validating non-null kind and non-empty allowed ranges.
     */
    public ClientStrikeOption {
        Objects.requireNonNull(kind, "kind is null");
        Objects.requireNonNull(allowedRanges, "allowedRanges is null");
        if (allowedRanges.isEmpty()) {
            throw new IllegalArgumentException("allowedRanges must not be empty");
        }
        allowedRanges = List.copyOf(allowedRanges);
    }

    /**
     * Converts a legal {@link StrikeCandidate} into its {@link ClientStrikeOption} DTO, sorting
     * permitted ranges in canonical enum order.
     *
     * @param candidate legal strike candidate, must not be null
     * @return projected strike option DTO
     * @throws NullPointerException if {@code candidate} is null
     */
    public static ClientStrikeOption from(StrikeCandidate candidate) {
        Objects.requireNonNull(candidate, "candidate is null");
        List<CombatRange> orderedRanges = candidate.allowedRanges().stream()
                .sorted(Comparator.comparingInt(CombatRange::ordinal))
                .toList();
        return new ClientStrikeOption(
                candidate.kind(),
                candidate.strikeDefinitionId(),
                candidate.weaponCardId(),
                candidate.sourceCardId(),
                candidate.firstStrike(),
                orderedRanges);
    }
}
