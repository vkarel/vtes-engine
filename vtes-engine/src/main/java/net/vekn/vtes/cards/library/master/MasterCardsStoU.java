package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.cards.Card;

import java.util.Map;

/**
 * Standard Master library card registrations (95 cards, alphabetical S through U), sharded across
 * {@link MasterShard6StubHelpersS1}, {@link MasterShard6StubHelpersS2},
 * {@link MasterShard6TrophyHelpers}, and {@link MasterShard6StubHelpersTtoU}.
 */
public final class MasterCardsStoU {

    private MasterCardsStoU() {
    }

    /**
     * Registers part 1 of MasterCardsStoU (32 cards: {@code 102257 Saulot's Avenging Fist} through
     * {@code 101849 Spirit Summoning Chamber}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        MasterShard6StubHelpersS1.register(cards);
    }

    /**
     * Registers part 2 of MasterCardsStoU (32 cards: {@code 101855 Spontaneous Power} through
     * {@code 102005 Traditionalist}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        MasterShard6StubHelpersS2.register(cards);
    }

    /**
     * Registers part 3 of MasterCardsStoU (31 cards: all 13 Trophy cards {@code 102027}–{@code 102039}
     * and the 18 remaining T–U cards {@code 102006 Tragic Love Affair} through
     * {@code 102086 Using the Advantage}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        MasterShard6TrophyHelpers.register(cards);
        MasterShard6StubHelpersTtoU.register(cards);
    }
}
