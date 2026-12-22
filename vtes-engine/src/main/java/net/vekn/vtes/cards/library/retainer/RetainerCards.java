package net.vekn.vtes.cards.library.retainer;

import net.vekn.vtes.cards.Card;

import java.util.Map;

/**
 * Standard Retainer library card registrations (54 cards, alphabetical), delegating to
 * {@link RetainerShardHelpersAtoL} (27 cards: {@code Camarilla Vitae Slave} through
 * {@code Malajit Chandramouli}) and {@link RetainerShardHelpersMtoZ} (27 cards:
 * {@code Marijava Ghoul} through {@code Zombie}).
 */
public final class RetainerCards {

    private RetainerCards() {
    }

    /**
     * Registers part 1 of RetainerCards (27 cards: {@code Camarilla Vitae Slave} through
     * {@code Malajit Chandramouli}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        RetainerShardHelpersAtoL.register(cards);
    }

    /**
     * Registers part 2 of RetainerCards (27 cards: {@code Marijava Ghoul} through
     * {@code Zombie}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        RetainerShardHelpersMtoZ.register(cards);
    }
}
