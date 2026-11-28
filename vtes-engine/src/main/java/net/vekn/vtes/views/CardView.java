package net.vekn.vtes.views;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;

/**
 * View projection representing an individual card entity residing in a player's library,
 * crypt, hand, or ash heap.
 */
public class CardView extends View {

    /**
     * Constructs a new card view for the specified game and entity ID.
     *
     * @param game the game instance
     * @param entityId the UUID of the card entity
     */
    public CardView(Game game, UUID entityId) {
        super(game, entityId);
    }

    @Override
    public PlayerView owner() {
        return game().getView(ownerId(), PlayerView.class);
    }

    @Override
    public PlayerView controller() {
        return game().getView(controllerId(), PlayerView.class);
    }

    @Override
    protected List<String> intrinsicGameActionIds() {
        return optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                ? List.of(StandardGameActions.BLEED)
                : List.of();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type() == EntityType.CARD;
    }

    /**
     * Returns the zero-based index of this card within its region.
     *
     * @return the card order index
     */
    public int index() {
        return mandatoryInteger(Attributes.INDEX);
    }

    /**
     * Returns the blood counters currently placed on this card (e.g. while in the uncontrolled region).
     *
     * @return blood counters count
     */
    public int blood() {
        return optionalInteger(Attributes.BLOOD, 0);
    }

    /**
     * Returns the capacity of this vampire card, including active attribute effects.
     *
     * @return the vampire capacity, or 0 if not defined
     */
    public int capacity() {
        return integerValue(Attributes.CAPACITY, 0).value();
    }
}
