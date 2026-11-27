package net.vekn.vtes.decks;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.utils.Conversions;

/**
 * Standard implementation of {@link DeckValidator} enforcing official VTES tournament rules:
 * <ul>
 *   <li>Minimum crypt size of 12 cards.</li>
 *   <li>Vampire grouping compatibility (vampires may only span at most two consecutive groups, or ANY).</li>
 *   <li>No banned cards.</li>
 *   <li>All card IDs must exist in the card repository and have positive quantities.</li>
 * </ul>
 */
public class StandardDeckValidator implements DeckValidator {
    private static final int MIN_CRYPT_SIZE = 12;
    private static final String ANY_GROUP = "ANY";

    /**
     * Constructs a standard deck validator with default rules.
     */
    public StandardDeckValidator() {
    }

    @Override
    public boolean validate(Deck deck, Cards cards) {
        if (deck == null || cards == null) {
            return false;
        }

        int cryptCount = 0;
        int minGroup = Integer.MAX_VALUE;
        int maxGroup = Integer.MIN_VALUE;

        for (Map.Entry<String, Integer> entry : deck.cards().entrySet()) {
            String cardId = entry.getKey();
            Integer count = entry.getValue();
            if (cardId == null || count == null || count <= 0) {
                return false;
            }

            Card card;
            try {
                card = cards.byId(cardId);
            } catch (NoSuchElementException e) {
                return false;
            }
            if (card == null || card.isBanned()) {
                return false;
            }

            if (card.isCrypt()) {
                cryptCount += count;
                String groupStr = card.get(Card.GROUP);
                if (groupStr != null && !ANY_GROUP.equalsIgnoreCase(groupStr)) {
                    Optional<Integer> optGroup = Conversions.optionalInteger(groupStr);
                    if (optGroup.isEmpty()) {
                        return false;
                    }
                    int group = optGroup.get();
                    minGroup = Math.min(minGroup, group);
                    maxGroup = Math.max(maxGroup, group);
                }
            }
        }

        if (cryptCount < MIN_CRYPT_SIZE) {
            return false;
        }

        if (minGroup != Integer.MAX_VALUE && (maxGroup - minGroup) > 1) {
            return false;
        }

        return true;
    }
}
