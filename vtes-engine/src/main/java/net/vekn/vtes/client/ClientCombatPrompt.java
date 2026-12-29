package net.vekn.vtes.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import net.vekn.vtes.enums.CombatStep;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Viewer-scoped prompt describing legal combat control commands ({@code PassCombatImpulse},
 * {@code DeclareManeuver}, {@code ChooseStrike}, {@code PreventDamage}, and {@code DeclarePress})
 * for an active combat participant.
 *
 * @param combatId                  active combat entity UUID, must not be null
 * @param step                      current combat step, must not be null
 * @param minionId                  viewer's participating combatant minion UUID, must not be null
 * @param canPassImpulse            {@code true} if the viewer can legally submit {@code PassCombatImpulse}
 * @param mandatoryManeuverRequired {@code true} if passing is blocked due to an unfulfilled mandatory maneuver
 * @param mandatoryPressRequired    {@code true} if passing is blocked due to an unfulfilled mandatory press
 * @param maneuverOptions           legal maneuver choices available during {@code DETERMINE_RANGE}
 * @param strikeOptions             legal strike choices available during {@code CHOOSE_STRIKES}
 * @param preventionOptions         legal damage prevention choices available during {@code DAMAGE_RESOLUTION}
 * @param pressOptions              legal press choices available during {@code PRESS}
 * @param strikeCommitted           {@code true} during {@code CHOOSE_STRIKES} when the combatant is already
 *                                  committed to a fixed strike (e.g., maneuver-committed weapon, fixed
 *                                  additional strike, or forced {@code NONE})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientCombatPrompt(
        UUID combatId,
        CombatStep step,
        UUID minionId,
        boolean canPassImpulse,
        boolean mandatoryManeuverRequired,
        boolean mandatoryPressRequired,
        List<ClientManeuverOption> maneuverOptions,
        List<ClientStrikeOption> strikeOptions,
        List<ClientPreventionOption> preventionOptions,
        List<ClientPressOption> pressOptions,
        boolean strikeCommitted) {

    /**
     * Backward-compatible constructor defaulting {@code strikeCommitted} to {@code false}.
     */
    public ClientCombatPrompt(
            UUID combatId,
            CombatStep step,
            UUID minionId,
            boolean canPassImpulse,
            boolean mandatoryManeuverRequired,
            boolean mandatoryPressRequired,
            List<ClientManeuverOption> maneuverOptions,
            List<ClientStrikeOption> strikeOptions,
            List<ClientPreventionOption> preventionOptions,
            List<ClientPressOption> pressOptions) {
        this(combatId, step, minionId, canPassImpulse, mandatoryManeuverRequired, mandatoryPressRequired,
                maneuverOptions, strikeOptions, preventionOptions, pressOptions, false);
    }

    /**
     * Constructs a {@link ClientCombatPrompt}, validating mandatory fields and defensively copying
     * option lists.
     */
    public ClientCombatPrompt {
        Objects.requireNonNull(combatId, "combatId is null");
        Objects.requireNonNull(step, "step is null");
        Objects.requireNonNull(minionId, "minionId is null");
        maneuverOptions = maneuverOptions != null ? List.copyOf(maneuverOptions) : List.of();
        strikeOptions = strikeOptions != null ? List.copyOf(strikeOptions) : List.of();
        preventionOptions = preventionOptions != null ? List.copyOf(preventionOptions) : List.of();
        pressOptions = pressOptions != null ? List.copyOf(pressOptions) : List.of();
    }
}
