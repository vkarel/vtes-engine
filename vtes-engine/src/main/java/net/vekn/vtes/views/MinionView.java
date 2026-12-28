package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;

import java.util.List;
import java.util.UUID;

/**
 * View projection representing an active minion (vampire or ally) in the ready region or torpor.
 */
public class MinionView extends View {

    /**
     * Constructs a new minion view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the minion entity
     */
    public MinionView(Game game, UUID entityId) {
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

    /**
     * Returns the current blood counters on this minion.
     *
     * @return blood count
     */
    public int blood() {
        return optionalInteger(Attributes.BLOOD, 0);
    }

    /**
     * Adds blood counters to this minion capped at its current evaluated {@link #capacity()},
     * returning the actual number of blood counters gained.
     *
     * @param amount requested blood counters to add
     * @return actual number of blood counters gained ({@code 0} if {@code amount <= 0} or already at capacity)
     */
    public int gainBlood(int amount) {
        if (amount <= 0) {
            return 0;
        }
        if (game() != null && game().view().currentAction()
                .filter(a -> (a.optionalBoolean(Attributes.CANNOT_GAIN_BLOOD_THIS_ACTION, false)
                        || "100623".equals(a.optionalCardId().orElse(null)))
                        && id().equals(a.actingMinionId()))
                .isPresent()) {
            return 0;
        }
        if (game() != null && isInPlay() && (attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                        && ("100197".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        || "101518".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                || (!isAnyContested() && booleanValue(Attributes.CANNOT_GAIN_BLOOD, false).value()))) {
            return 0;
        }
        int currentBlood = blood();
        int availableRoom = Math.max(0, capacity() - currentBlood);
        int gained = Math.min(amount, availableRoom);
        if (gained > 0) {
            set(Attributes.BLOOD, currentBlood + gained);
        }
        return gained;
    }

    /**
     * Returns the starting or current capacity of this vampire, including active attribute effects.
     *
     * @return capacity
     */
    public int capacity() {
        return integerValue(Attributes.CAPACITY, 0).value();
    }

    /**
     * Returns the current combat strength of this minion (evaluating base card strength or
     * minion attribute default {@code 1} together with active attribute effects).
     *
     * @return non-negative minion strength
     */
    public int strength() {
        int baseStrength = optionalCard()
                .map(card -> card.get(Card.STRENGTH))
                .filter(raw -> !raw.isBlank())
                .map(Integer::parseInt)
                .orElse(1);
        return Math.max(0, integerValue(Attributes.STRENGTH, baseStrength).value());
    }

    /**
     * Returns {@code true} if this minion is currently marked to enter torpor at the end of
     * the active combat.
     *
     * @return {@code true} when marked going to torpor
     */
    public boolean goingToTorpor() {
        return game().view().currentCombat()
                .map(combat -> combat.isGoingToTorpor(id()))
                .orElse(false);
    }

    /**
     * Returns {@code true} if this Imbued minion is currently marked to become incapacitated
     * at the end of the active combat.
     *
     * @return {@code true} when marked for incapacitation
     */
    public boolean beingIncapacitated() {
        return game().view().currentCombat()
                .map(combat -> combat.isBeingIncapacitated(id()))
                .orElse(false);
    }

    /**
     * Returns {@code true} if this minion is currently marked to be burned to the ash heap at the
     * end of the active combat.
     *
     * @return {@code true} when marked for burning
     */
    public boolean beingBurned() {
        return game().view().currentCombat()
                .map(combat -> combat.isBeingBurned(id()))
                .orElse(false);
    }

    /**
     * Returns {@code true} if this minion has any pending transition out of {@code Region.READY}
     * queued at the end of the active combat.
     *
     * @return {@code true} when leaving ready region at end of combat
     */
    public boolean leavingReadyRegion() {
        return game().view().currentCombat()
                .map(combat -> combat.isLeavingReadyRegion(id()))
                .orElse(false);
    }

    /**
     * Returns {@code true} if this minion is currently locked (tapped).
     *
     * @return {@code true} if locked; {@code false} if unlocked
     */
    public boolean isLocked() {
        return optionalBoolean(Attributes.LOCKED, false);
    }

    @Override
    protected List<String> intrinsicGameActionIds() {
        List<String> ids = new java.util.ArrayList<>(3);
        boolean cannotAct = optionalCard().map(Card::cannotAct).orElse(false);
        if (!cannotAct) {
            ids.add(StandardGameActions.BLEED);
        }
        if (booleanValue(Card.INFERNAL, false).value()) {
            ids.add(StandardGameActions.INFERNAL_UNLOCK);
        }
        return List.copyOf(ids);
    }

    @Override
    public List<net.vekn.vtes.effects.definitions.GameActionDefinition> gameActions() {
        List<net.vekn.vtes.effects.definitions.GameActionDefinition> base = super.gameActions();
        List<net.vekn.vtes.effects.definitions.GameActionDefinition> dyn =
                net.vekn.vtes.effects.standard.ActionModifierReactionHelpers.dynamicMinionActions(game(), this);
        if (dyn.isEmpty()) {
            return base;
        }
        List<net.vekn.vtes.effects.definitions.GameActionDefinition> extended = new java.util.ArrayList<>(base);
        extended.addAll(dyn);
        return java.util.Collections.unmodifiableList(extended);
    }

    @Override
    public List<net.vekn.vtes.model.GameActionMap.GameActionEntry> gameActionEntries() {
        List<net.vekn.vtes.model.GameActionMap.GameActionEntry> base = super.gameActionEntries();
        List<net.vekn.vtes.effects.definitions.GameActionDefinition> dyn =
                net.vekn.vtes.effects.standard.ActionModifierReactionHelpers.dynamicMinionActions(game(), this);
        if (dyn.isEmpty()) {
            return base;
        }
        List<net.vekn.vtes.model.GameActionMap.GameActionEntry> extended = new java.util.ArrayList<>(base);
        for (var def : dyn) {
            extended.add(new net.vekn.vtes.model.GameActionMap.GameActionEntry(id(), def));
        }
        return java.util.Collections.unmodifiableList(extended);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.MINION);
    }
}
