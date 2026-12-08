package net.vekn.vtes.cards;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableMap;

/**
 * Factory and registry initializing the standard VTES card database.
 */
public final class StandardCards {
    private static final List<Consumer<Map<String, Card>>> REGISTRARS = List.of(
            // Crypt — Group 1
            StandardCardsVampiresGroup1::registerPart1,
            StandardCardsVampiresGroup1::registerPart2,
            // Crypt — Group 2
            StandardCardsVampiresGroup2Part1::registerPart1,
            StandardCardsVampiresGroup2Part1::registerPart2,
            StandardCardsVampiresGroup2Part1::registerPart3,
            StandardCardsVampiresGroup2Part2::registerPart4,
            StandardCardsVampiresGroup2Part2::registerPart5,
            StandardCardsVampiresGroup2Part2::registerPart6,
            // Crypt — Group 3
            StandardCardsVampiresGroup3::registerPart1,
            StandardCardsVampiresGroup3::registerPart2,
            StandardCardsVampiresGroup3::registerPart3,
            StandardCardsVampiresGroup3::registerPart4,
            // Crypt — Group 4
            StandardCardsVampiresGroup4::registerPart1,
            StandardCardsVampiresGroup4::registerPart2,
            StandardCardsVampiresGroup4::registerPart3,
            StandardCardsVampiresGroup4::registerPart4,
            StandardCardsVampiresGroup4::registerPart5,
            StandardCardsVampiresGroup4::registerPart6,
            // Crypt — Group 5
            StandardCardsVampiresGroup5::registerPart1,
            StandardCardsVampiresGroup5::registerPart2,
            StandardCardsVampiresGroup5::registerPart3,
            StandardCardsVampiresGroup5::registerPart4,
            // Crypt — Group 6
            StandardCardsVampiresGroup6::registerPart1,
            StandardCardsVampiresGroup6::registerPart2,
            StandardCardsVampiresGroup6::registerPart3,
            StandardCardsVampiresGroup6::registerPart4,
            StandardCardsVampiresGroup6::registerPart5,
            // Crypt — Group 7 & Imbued
            StandardCardsVampiresGroup7::registerPart1,
            StandardCardsImbued::registerPart1,
            // Library — Masters
            StandardCardsMastersPart1::registerPart1,
            StandardCardsMastersPart1::registerPart2,
            StandardCardsMastersPart1::registerPart3,
            StandardCardsMastersPart1::registerPart4,
            StandardCardsMastersPart2::registerPart5,
            StandardCardsMastersPart2::registerPart6,
            StandardCardsMastersPart2::registerPart7,
            StandardCardsMastersPart2::registerPart8,
            StandardCardsMastersPart2::registerPart9,
            StandardCardsMastersPart3::registerPart10,
            StandardCardsMastersPart3::registerPart11,
            StandardCardsMastersPart3::registerPart12,
            StandardCardsMastersPart3::registerPart13,
            StandardCardsMastersPart3::registerPart14,
            // Library — Actions
            StandardCardsActionsPart1::registerPart1,
            StandardCardsActionsPart1::registerPart2,
            StandardCardsActionsPart1::registerPart3,
            StandardCardsActionsPart1::registerPart4,
            StandardCardsActionsPart2::registerPart5,
            StandardCardsActionsPart2::registerPart6,
            StandardCardsActionsPart2::registerPart7,
            StandardCardsActionsPart2::registerPart8,
            StandardCardsActionsPart3::registerPart9,
            StandardCardsActionsPart3::registerPart10,
            StandardCardsActionsPart3::registerPart11,
            StandardCardsActionsPart3::registerPart12,
            // Library — Action Modifiers
            StandardCardsActionModifiers::registerPart1,
            StandardCardsActionModifiers::registerPart2,
            StandardCardsActionModifiers::registerPart3,
            StandardCardsActionModifiers::registerPart4,
            StandardCardsActionModifiers::registerPart5,
            StandardCardsActionModifiers::registerPart6,
            StandardCardsActionModifiers::registerPart7,
            // Library — Reactions
            StandardCardsReactions::registerPart1,
            StandardCardsReactions::registerPart2,
            StandardCardsReactions::registerPart3,
            StandardCardsReactions::registerPart4,
            StandardCardsReactions::registerPart5,
            // Library — Combat
            StandardCardsCombatPart1::registerPart1,
            StandardCardsCombatPart1::registerPart2,
            StandardCardsCombatPart1::registerPart3,
            StandardCardsCombatPart1::registerPart4,
            StandardCardsCombatPart1::registerPart5,
            StandardCardsCombatPart2::registerPart6,
            StandardCardsCombatPart2::registerPart7,
            StandardCardsCombatPart2::registerPart8,
            StandardCardsCombatPart2::registerPart9,
            StandardCardsCombatPart2::registerPart10,
            // Library — Political Actions
            StandardCardsPoliticalActions::registerPart1,
            StandardCardsPoliticalActions::registerPart2,
            StandardCardsPoliticalActions::registerPart3,
            StandardCardsPoliticalActions::registerPart4,
            StandardCardsPoliticalActions::registerPart5,
            // Library — Equipment
            StandardCardsEquipment::registerPart1,
            StandardCardsEquipment::registerPart2,
            StandardCardsEquipment::registerPart3,
            StandardCardsEquipment::registerPart4,
            StandardCardsEquipment::registerPart5,
            // Library — Allies & Retainers
            StandardCardsAlliesAndRetainersPart1::registerPart1,
            StandardCardsAlliesAndRetainersPart1::registerPart2,
            StandardCardsAlliesAndRetainersPart1::registerPart3,
            StandardCardsAlliesAndRetainersPart2::registerPart4,
            StandardCardsAlliesAndRetainersPart2::registerPart5,
            // Library — Events & Others
            StandardCardsEventsAndOthers::registerPart1,
            StandardCardsEventsAndOthers::registerPart2);

    private StandardCards() {
    }

    /**
     * Initializes and returns a {@link Cards} repository containing all standard VTES cards.
     *
     * @return the populated standard cards repository
     */
    public static Cards create() {
        Map<String, Card> cards = new HashMap<>();
        runRegistrars(cards, REGISTRARS);
        return new CardsRepository(ImmutableMap.copyOf(cards));
    }

    /**
     * Executes each card registrar in order through a shared megamorphic dispatch loop so
     * GraalVM native-image single-callsite inlining does not collapse all card registrations
     * into a single oversized compiler graph, rejecting duplicate card IDs.
     *
     * @param cards      destination map keyed by card id
     * @param registrars ordered list of shard registrars to invoke
     */
    static void runRegistrars(Map<String, Card> cards, List<Consumer<Map<String, Card>>> registrars) {
        Map<String, Card> uniqueCards = new AbstractMap<>() {
            @Override
            public Card put(String key, Card value) {
                Card previous = cards.putIfAbsent(key, value);
                if (previous != null) {
                    throw new IllegalStateException("Duplicate standard card ID registered: " + key);
                }
                return null;
            }

            @Override
            public Set<Entry<String, Card>> entrySet() {
                return cards.entrySet();
            }
        };
        for (Consumer<Map<String, Card>> registrar : registrars) {
            registrar.accept(uniqueCards);
        }
    }
}
