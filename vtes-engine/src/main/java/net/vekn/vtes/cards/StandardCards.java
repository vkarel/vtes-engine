package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableMap;

/**
 * Factory and registry initializing the standard VTES card database.
 */
public final class StandardCards {
    private static final List<Consumer<Map<String, Card>>> REGISTRARS = List.of(
            StandardCardsVampiresGroup1::register,
            StandardCardsVampiresGroup2::register,
            StandardCardsVampiresGroup3::register,
            StandardCardsVampiresGroup4::register,
            StandardCardsVampiresGroup5::register,
            StandardCardsVampiresGroup6::register,
            StandardCardsVampiresGroup7::register,
            StandardCardsImbued::register,
            StandardCardsMasters::register,
            StandardCardsActions::register,
            StandardCardsActionModifiers::register,
            StandardCardsReactions::register,
            StandardCardsCombat::register,
            StandardCardsPoliticalActions::register,
            StandardCardsEquipment::register,
            StandardCardsAlliesAndRetainers::register,
            StandardCardsEventsAndOthers::register);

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
     * into a single oversized compiler graph.
     *
     * @param cards      destination map keyed by card id
     * @param registrars ordered list of shard registrars to invoke
     */
    static void runRegistrars(Map<String, Card> cards, List<Consumer<Map<String, Card>>> registrars) {
        for (Consumer<Map<String, Card>> registrar : registrars) {
            registrar.accept(cards);
        }
    }
}
