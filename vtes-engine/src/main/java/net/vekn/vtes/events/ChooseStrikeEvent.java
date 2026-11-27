package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.StrikeKind;

/**
 * Event emitted when the Methuselah holding combat impulse declares a strike for their
 * combatant minion during {@link net.vekn.vtes.enums.CombatStep#CHOOSE_STRIKES}.
 *
 * @param playerId                  the Methuselah declaring the strike, must not be null
 * @param kind                      strike classification, must not be null
 * @param weaponCardId              equipped weapon entity UUID (required for {@link StrikeKind#WEAPON_STRIKE})
 * @param sourceCardId              optional backing combat card or effect entity UUID
 * @param strikeDefinitionId        optional static strike or combat effect definition identifier
 * @param firstStrike               {@code true} if the strike has First Strike timing priority
 * @param continueActionAfterCombat {@code true} if resolving Combat Ends continues the parent action unblocked
 */
public record ChooseStrikeEvent(
        UUID playerId,
        StrikeKind kind,
        UUID weaponCardId,
        UUID sourceCardId,
        String strikeDefinitionId,
        boolean firstStrike,
        boolean continueActionAfterCombat) implements GameEvent {

    /**
     * Compact constructor validating strike invariants and normalizing {@code strikeDefinitionId}.
     */
    public ChooseStrikeEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
        Objects.requireNonNull(kind, "StrikeKind is null");
        if (kind == StrikeKind.WEAPON_STRIKE && weaponCardId == null) {
            throw new IllegalArgumentException("WeaponCardId is required for WEAPON_STRIKE");
        }
        if (continueActionAfterCombat && kind != StrikeKind.COMBAT_ENDS) {
            throw new IllegalArgumentException("continueActionAfterCombat is only valid for COMBAT_ENDS");
        }
        strikeDefinitionId = (strikeDefinitionId == null || strikeDefinitionId.isBlank())
                ? null
                : strikeDefinitionId.trim();
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handleChooseStrike(Game, ChooseStrikeEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleChooseStrike(game, this);
    }
}
