package net.vekn.vtes.views;

import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;

/**
 * View projection for a serialized {@link net.vekn.vtes.enums.EntityType#ACTION_LOG} entry
 * representing a tree node in the game action history (root master cards / declared actions and
 * nested cancel-window cards, modifiers, and reactions).
 */
public class ActionLogView extends View {

    /**
     * Constructs an action log view for the given game and entity UUID.
     *
     * @param game     owning game instance
     * @param entityId entity UUID
     */
    public ActionLogView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Returns the 1-based monotonic sequence number of this log entry within the match.
     *
     * @return sequence number
     */
    public int sequence() {
        return mandatoryInteger(Attributes.INDEX);
    }

    /**
     * Returns the optional parent {@code ACTION_LOG} entity UUID, or empty for root entries.
     *
     * @return optional parent log entry UUID
     */
    public Optional<UUID> parentId() {
        return optionalId(Attributes.PARENT);
    }

    /**
     * Returns the 1-based game round number in which this entry was recorded.
     *
     * @return round number
     */
    public int round() {
        return optionalInteger(Attributes.ROUND, 1);
    }

    /**
     * Returns the turn {@link Phase} in which this entry was recorded.
     *
     * @return turn phase
     */
    public Phase phase() {
        return optionalEnum(Attributes.PHASE, Phase.class, Phase.UNLOCK);
    }

    /**
     * Returns the {@link GameActionType} classification of the logged game action.
     *
     * @return game action type
     */
    public GameActionType actionType() {
        return optionalEnum(Attributes.ACTION_TYPE, GameActionType.class, GameActionType.USE);
    }

    /**
     * Returns the static {@code GameActionDefinition} identifier.
     *
     * @return game action definition ID
     */
    public String gameActionId() {
        return mandatoryString(Attributes.GAME_ACTION_ID);
    }

    /**
     * Returns the human-readable card or action label for this entry.
     *
     * @return display label
     */
    public String label() {
        return mandatoryString(Attributes.LOG_LABEL);
    }

    /**
     * Returns the optional static card definition ID if a card was played or provided.
     *
     * @return optional card ID
     */
    public Optional<String> optionalCardId() {
        return optionalString(Attributes.CARD_ID);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public PlayerView controller() {
        return game().getView(controllerId(), PlayerView.class);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.ACTION_LOG);
    }

    /**
     * Returns the UUID of the Methuselah who performed this game action.
     *
     * @return player UUID
     */
    public UUID playerId() {
        return controllerId();
    }

    /**
     * Returns the display name of the Methuselah who performed this game action.
     *
     * @return player display name
     */
    public String playerName() {
        return optionalString(Attributes.PLAYER_NAME).orElse("Player");
    }

    /**
     * Returns the optional UUID of the acting or subject minion when applicable.
     *
     * @return optional minion UUID
     */
    public Optional<UUID> minionId() {
        return optionalId(Attributes.ACTING_MINION);
    }

    /**
     * Returns the optional display name of the acting or subject minion when applicable.
     *
     * @return optional minion name
     */
    public Optional<String> minionName() {
        return optionalString(Attributes.MINION_NAME);
    }

    /**
     * Returns optional secondary detail (such as {@code inferior} or {@code superior}).
     *
     * @return optional detail string
     */
    public Optional<String> detail() {
        return optionalString(Attributes.LOG_DETAIL);
    }

    /**
     * Returns {@code true} if the logged game action was cancelled in a cancel window.
     *
     * @return {@code true} when cancelled
     */
    public boolean isCancelled() {
        return optionalBoolean(Attributes.CANCELLED, false);
    }
}
