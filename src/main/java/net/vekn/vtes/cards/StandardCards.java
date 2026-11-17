package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.Map;

import com.google.common.collect.ImmutableMap;

/**
 * Factory and registry initializing the standard VTES card database.
 */
public final class StandardCards {
    private StandardCards() {
    }

    /**
     * Initializes and returns a {@link Cards} repository containing all standard VTES cards.
     *
     * @return the populated standard cards repository
     */
    public static Cards create() {
        Map<String, Card> cards = new HashMap<>();
        StandardCardsVampiresGroup1.register(cards);
        StandardCardsVampiresGroup2.register(cards);
        StandardCardsVampiresGroup3.register(cards);
        StandardCardsVampiresGroup4.register(cards);
        StandardCardsVampiresGroup5.register(cards);
        StandardCardsVampiresGroup6.register(cards);
        StandardCardsVampiresGroup7.register(cards);
        StandardCardsImbued.register(cards);
        StandardCardsMasters.register(cards);
        StandardCardsActions.register(cards);
        StandardCardsActionModifiers.register(cards);
        StandardCardsReactions.register(cards);
        StandardCardsCombat.register(cards);
        StandardCardsPoliticalActions.register(cards);
        StandardCardsEquipment.register(cards);
        StandardCardsAlliesAndRetainers.register(cards);
        StandardCardsEventsAndOthers.register(cards);
        return new CardsRepository(ImmutableMap.copyOf(cards));
    }
}
