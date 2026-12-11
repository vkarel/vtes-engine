package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.enums.StrikeKind;

/**
 * Projected view of a strike declared by a combatant during the current strike pass.
 *
 * @param kind                      strike classification, must not be null
 * @param weaponCardId              optional equipped weapon card entity UUID
 * @param sourceCardId              optional physical source combat card entity UUID
 * @param strikeDefinitionId        optional static strike or combat effect definition identifier
 * @param firstStrike               {@code true} if resolving in the First Strike sub-phase
 * @param continueActionAfterCombat {@code true} if Combat Ends allows the suspended action to continue unblocked
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientDeclaredStrike(
        StrikeKind kind,
        UUID weaponCardId,
        UUID sourceCardId,
        String strikeDefinitionId,
        boolean firstStrike,
        boolean continueActionAfterCombat) {

    /**
     * Constructs a {@link ClientDeclaredStrike}, validating mandatory strike classification.
     */
    public ClientDeclaredStrike {
        Objects.requireNonNull(kind, "kind is null");
    }

    /**
     * Converts a domain {@link DeclaredStrike} value into its {@link ClientDeclaredStrike} DTO.
     *
     * @param strike domain declared strike, must not be null
     * @return projected declared strike DTO
     * @throws NullPointerException if {@code strike} is null
     */
    public static ClientDeclaredStrike from(DeclaredStrike strike) {
        Objects.requireNonNull(strike, "strike is null");
        return new ClientDeclaredStrike(
                strike.kind(),
                strike.weaponCardId(),
                strike.sourceCardId(),
                strike.strikeDefinitionId(),
                strike.firstStrike(),
                strike.continueActionAfterCombat());
    }
}
