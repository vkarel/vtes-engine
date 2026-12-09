package net.vekn.vtes.cards;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableMap;

import net.vekn.vtes.cards.crypt.CryptCardsAtoB;
import net.vekn.vtes.cards.crypt.CryptCardsCtoF;
import net.vekn.vtes.cards.crypt.CryptCardsGtoJ;
import net.vekn.vtes.cards.crypt.CryptCardsKtoM;
import net.vekn.vtes.cards.crypt.CryptCardsNtoR;
import net.vekn.vtes.cards.crypt.CryptCardsStoZ;
import net.vekn.vtes.cards.library.LibraryCardsA;
import net.vekn.vtes.cards.library.LibraryCardsB;
import net.vekn.vtes.cards.library.LibraryCardsC;
import net.vekn.vtes.cards.library.LibraryCardsDtoE;
import net.vekn.vtes.cards.library.LibraryCardsF;
import net.vekn.vtes.cards.library.LibraryCardsGtoH;
import net.vekn.vtes.cards.library.LibraryCardsItoL;
import net.vekn.vtes.cards.library.LibraryCardsMtoO;
import net.vekn.vtes.cards.library.LibraryCardsPtoQ;
import net.vekn.vtes.cards.library.LibraryCardsR;
import net.vekn.vtes.cards.library.LibraryCardsSaToSl;
import net.vekn.vtes.cards.library.LibraryCardsSmToSz;
import net.vekn.vtes.cards.library.LibraryCardsTtoU;
import net.vekn.vtes.cards.library.LibraryCardsVtoZ;

/**
 * Factory and registry initializing the standard VTES card database.
 */
public final class StandardCards {
    private static final List<Consumer<Map<String, Card>>> REGISTRARS = List.of(
            // Crypt (Vampires & Imbued) — alphabetical (ignoring leading "The ")
            CryptCardsAtoB::registerPart1,
            CryptCardsAtoB::registerPart2,
            CryptCardsAtoB::registerPart3,
            CryptCardsAtoB::registerPart4,
            CryptCardsAtoB::registerPart5,
            CryptCardsCtoF::registerPart1,
            CryptCardsCtoF::registerPart2,
            CryptCardsCtoF::registerPart3,
            CryptCardsCtoF::registerPart4,
            CryptCardsCtoF::registerPart5,
            CryptCardsCtoF::registerPart6,
            CryptCardsGtoJ::registerPart1,
            CryptCardsGtoJ::registerPart2,
            CryptCardsGtoJ::registerPart3,
            CryptCardsGtoJ::registerPart4,
            CryptCardsGtoJ::registerPart5,
            CryptCardsKtoM::registerPart1,
            CryptCardsKtoM::registerPart2,
            CryptCardsKtoM::registerPart3,
            CryptCardsKtoM::registerPart4,
            CryptCardsKtoM::registerPart5,
            CryptCardsKtoM::registerPart6,
            CryptCardsNtoR::registerPart1,
            CryptCardsNtoR::registerPart2,
            CryptCardsNtoR::registerPart3,
            CryptCardsNtoR::registerPart4,
            CryptCardsStoZ::registerPart1,
            CryptCardsStoZ::registerPart2,
            CryptCardsStoZ::registerPart3,
            CryptCardsStoZ::registerPart4,
            CryptCardsStoZ::registerPart5,
            CryptCardsStoZ::registerPart6,
            // Library — alphabetical (ignoring leading "The ")
            LibraryCardsA::registerPart1,
            LibraryCardsA::registerPart2,
            LibraryCardsA::registerPart3,
            LibraryCardsB::registerPart1,
            LibraryCardsB::registerPart2,
            LibraryCardsB::registerPart3,
            LibraryCardsB::registerPart4,
            LibraryCardsC::registerPart1,
            LibraryCardsC::registerPart2,
            LibraryCardsC::registerPart3,
            LibraryCardsC::registerPart4,
            LibraryCardsC::registerPart5,
            LibraryCardsDtoE::registerPart1,
            LibraryCardsDtoE::registerPart2,
            LibraryCardsDtoE::registerPart3,
            LibraryCardsDtoE::registerPart4,
            LibraryCardsDtoE::registerPart5,
            LibraryCardsF::registerPart1,
            LibraryCardsF::registerPart2,
            LibraryCardsF::registerPart3,
            LibraryCardsGtoH::registerPart1,
            LibraryCardsGtoH::registerPart2,
            LibraryCardsGtoH::registerPart3,
            LibraryCardsGtoH::registerPart4,
            LibraryCardsItoL::registerPart1,
            LibraryCardsItoL::registerPart2,
            LibraryCardsItoL::registerPart3,
            LibraryCardsItoL::registerPart4,
            LibraryCardsItoL::registerPart5,
            LibraryCardsMtoO::registerPart1,
            LibraryCardsMtoO::registerPart2,
            LibraryCardsMtoO::registerPart3,
            LibraryCardsMtoO::registerPart4,
            LibraryCardsMtoO::registerPart5,
            LibraryCardsPtoQ::registerPart1,
            LibraryCardsPtoQ::registerPart2,
            LibraryCardsPtoQ::registerPart3,
            LibraryCardsPtoQ::registerPart4,
            LibraryCardsPtoQ::registerPart5,
            LibraryCardsR::registerPart1,
            LibraryCardsR::registerPart2,
            LibraryCardsR::registerPart3,
            LibraryCardsR::registerPart4,
            LibraryCardsSaToSl::registerPart1,
            LibraryCardsSaToSl::registerPart2,
            LibraryCardsSaToSl::registerPart3,
            LibraryCardsSaToSl::registerPart4,
            LibraryCardsSmToSz::registerPart1,
            LibraryCardsSmToSz::registerPart2,
            LibraryCardsSmToSz::registerPart3,
            LibraryCardsTtoU::registerPart1,
            LibraryCardsTtoU::registerPart2,
            LibraryCardsTtoU::registerPart3,
            LibraryCardsTtoU::registerPart4,
            LibraryCardsVtoZ::registerPart1,
            LibraryCardsVtoZ::registerPart2,
            LibraryCardsVtoZ::registerPart3,
            LibraryCardsVtoZ::registerPart4);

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
