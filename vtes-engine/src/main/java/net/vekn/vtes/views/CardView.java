package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;

import java.util.List;
import java.util.UUID;

/**
 * View projection representing an individual card entity residing in a player's library,
 * crypt, hand, or ash heap.
 */
public class CardView extends View {

    /**
     * Constructs a new card view for the specified game and entity ID.
     *
     * @param game     the game instance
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
        List<String> ids = new java.util.ArrayList<>(3);
        boolean isReady = optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
        boolean cannotAct = optionalCard().map(net.vekn.vtes.cards.Card::cannotAct).orElse(false);
        if (isReady && !cannotAct) {
            ids.add(StandardGameActions.BLEED);
        }
        if (booleanValue(net.vekn.vtes.cards.Card.INFERNAL, false).value()) {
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
     * Adds blood counters to this card. When this card is in an in-play region with positive
     * evaluated {@link #capacity()} (such as an influenced-out vampire), blood gain is capped at
     * capacity; otherwise (uncontrolled crypt card or non-capacity permanent), the full positive
     * amount is added.
     *
     * @param amount requested blood counters to add
     * @return actual number of blood counters gained ({@code 0} if {@code amount <= 0})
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
        if (isInPlay() && capacity() > 0) {
            int availableRoom = Math.max(0, capacity() - currentBlood);
            int gained = Math.min(amount, availableRoom);
            if (gained > 0) {
                set(Attributes.BLOOD, currentBlood + gained);
            }
            return gained;
        }
        set(Attributes.BLOOD, currentBlood + amount);
        return amount;
    }

    /**
     * Returns the capacity of this vampire card, including active attribute effects.
     *
     * @return the vampire capacity, or 0 if not defined
     */
    public int capacity() {
        return integerValue(Attributes.CAPACITY, 0).value();
    }

    /**
     * Returns the current life counters on this ally or retainer card.
     *
     * @return life counters count
     */
    public int life() {
        return optionalInteger(Attributes.LIFE, 0);
    }

    @Override
    protected List<AttributeEffect> extraAttributeEffects() {
        if (game() == null || !isInPlay() || isAnyContested()) {
            return List.of();
        }
        List<AttributeEffect> combined = new java.util.ArrayList<>(
                net.vekn.vtes.cards.library.equipment
                        .EquipmentShard2StubHelpersTtoZ.vialOfElderVitaeExtraEffects(this));
        // Field Training (100725): attached vampire gets +1 level of the chosen Discipline.
        for (View att : attachedViews()) {
            if (att.isInPlay()
                    && !att.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                    && "100725".equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                att.optionalString(Attributes.FIELD_TRAINING_DISCIPLINE)
                        .filter(d -> !d.isBlank())
                        .ifPresent(disc -> combined.add(new AttributeEffect() {
                            @Override
                            public String attribute() {
                                return disc;
                            }

                            @Override
                            public Value<String> alter(Value<String> current) {
                                String cur = current.value();
                                if (cur == null || cur.isBlank()
                                        || net.vekn.vtes.enums.DisciplineLevel.NONE.name().equalsIgnoreCase(cur)) {
                                    return current.alter(
                                            net.vekn.vtes.enums.DisciplineLevel.INFERIOR.name(),
                                            "+1 level of " + disc + " from Field Training");
                                }
                                if (net.vekn.vtes.enums.DisciplineLevel.INFERIOR.name().equalsIgnoreCase(cur)) {
                                    return current.alter(
                                            net.vekn.vtes.enums.DisciplineLevel.SUPERIOR.name(),
                                            "+1 level of " + disc + " from Field Training");
                                }
                                return current;
                            }
                        }));
            }
        }
        int gearUpStealth = optionalInteger(Attributes.GEAR_UP_STEALTH_TURN, 0);
        if (gearUpStealth != 0) {
            combined.add(new NumericAttributeEffect(
                    Attributes.STEALTH, v -> v + gearUpStealth, "+1 stealth from Gear Up [pre]", null, null));
        }
        int gearUpStrength = optionalInteger(Attributes.GEAR_UP_STRENGTH_UNTIL_UNLOCK, 0);
        if (gearUpStrength != 0) {
            combined.add(new NumericAttributeEffect(
                    Attributes.STRENGTH, v -> v + gearUpStrength, "+1 strength from Gear Up [vic]", null, null));
        }
        int mantleStr = optionalInteger(Attributes.MANTLE_BESTIAL_STR_UNTIL_UNLOCK, 0);
        if (mantleStr != 0) {
            combined.add(new NumericAttributeEffect(
                    Attributes.STRENGTH, v -> v + mantleStr, "+1 strength from Mantle of the Bestial Majesty", null, null));
        }
        int permStr = optionalInteger(Attributes.PERMANENT_STRENGTH_BONUS, 0);
        if (permStr != 0) {
            combined.add(new NumericAttributeEffect(
                    Attributes.STRENGTH, v -> v + permStr, "+" + permStr + " permanent strength", null, null));
        }
        int permVotes = optionalInteger(Attributes.PERMANENT_VOTE_BONUS, 0);
        if (permVotes != 0) {
            combined.add(new NumericAttributeEffect(
                    Attributes.VOTES, v -> v + permVotes, "+" + permVotes + " permanent votes", null, null));
        }
        if (optionalBoolean(Attributes.KHAZAR_WRAITH_ALLY, false)) {
            combined.add(new NumericAttributeEffect(
                    Attributes.STEALTH, v -> v + 1, "+1 stealth (Khazar's Diary wraith)", null, null));
        }
        boolean isRavnosVampire = optionalCard().map(Card::isVampire).orElse(false)
                && optionalString(Attributes.CLAN)
                .or(() -> optionalCard().map(c -> c.get(Card.CLAN)))
                .map(cl -> "Ravnos".equalsIgnoreCase(cl))
                .orElse(false);
        boolean weekOfNightmaresInPlay = isRavnosVampire
                && game().views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                && "102166".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (weekOfNightmaresInPlay) {
            combined.add(new NumericAttributeEffect(
                    Attributes.BLEED_AMOUNT, v -> v + 1, "+1 bleed from Week of Nightmares", null, null));
            combined.add(new NumericAttributeEffect(
                    Attributes.STRENGTH, v -> v + 1, "+1 strength from Week of Nightmares", null, null));
            combined.add(new AttributeEffect() {
                @Override
                public String attribute() {
                    return Attributes.CANNOT_HUNT;
                }

                @Override
                public Value<String> alter(Value<String> current) {
                    return current.alter("true", "Cannot hunt normally during Week of Nightmares");
                }
            });
        }
        return combined.isEmpty() ? List.of() : List.copyOf(combined);
    }
}
