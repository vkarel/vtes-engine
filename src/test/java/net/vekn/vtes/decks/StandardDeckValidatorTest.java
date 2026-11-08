package net.vekn.vtes.decks;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardDeckValidatorTest {
    private Cards cards;
    private StandardDeckValidator validator;

    @BeforeEach
    void setUp() {
        Card vampG1 = CardBuilder.create("vamp_g1").name("Vamp G1").type("Vampire").group(1).capacity(5).build();
        Card vampG2 = CardBuilder.create("vamp_g2").name("Vamp G2").type("Vampire").group(2).capacity(6).build();
        Card vampG3 = CardBuilder.create("vamp_g3").name("Vamp G3").type("Vampire").group(3).capacity(7).build();
        Card vampAny = CardBuilder.create("vamp_any").name("Anarch Convert").type("Vampire").group("ANY").capacity(1).build();
        Card imbuedG4 = CardBuilder.create("imbued_g4").name("Imbued G4").type("Imbued").group(4).capacity(4).build();
        Card bannedVamp = CardBuilder.create("vamp_banned").name("Banned Vamp").type("Vampire").group(1).capacity(5).banned().build();
        Card libraryCard = CardBuilder.create("lib_1").name("Blood Doll").type("Master").build();
        Card bannedLibraryCard = CardBuilder.create("lib_banned").name("Banned Master").type("Master").banned(true).build();

        cards = new CardsRepository(Map.of(
                vampG1.id(), vampG1,
                vampG2.id(), vampG2,
                vampG3.id(), vampG3,
                vampAny.id(), vampAny,
                imbuedG4.id(), imbuedG4,
                bannedVamp.id(), bannedVamp,
                libraryCard.id(), libraryCard,
                bannedLibraryCard.id(), bannedLibraryCard));

        validator = new StandardDeckValidator();
    }

    @Test
    void shouldAcceptValidDeckWithSameGroupCryptAndLibraryCards() {
        Deck deck = Deck.builder()
                .card("vamp_g1", 12)
                .card("lib_1", 60)
                .build();

        assertThat(validator.validate(deck, cards)).isTrue();
    }

    @Test
    void shouldAcceptValidDeckWithTwoAdjacentGroupsAndAnyGroup() {
        Deck deck = Deck.builder()
                .cards(Map.of(
                        "vamp_g1", 6,
                        "vamp_g2", 5,
                        "vamp_any", 2,
                        "lib_1", 10))
                .build();

        assertThat(validator.validate(deck, cards)).isTrue();
    }

    @Test
    void shouldRejectDeckWithFewerThan12CryptCards() {
        Deck deck = Deck.builder()
                .card("vamp_g1", 11)
                .card("lib_1", 60)
                .build();

        assertThat(validator.validate(deck, cards)).isFalse();
    }

    @Test
    void shouldRejectDeckWithNonAdjacentCryptGroups() {
        Deck deckG1AndG3 = Deck.builder()
                .card("vamp_g1", 6)
                .card("vamp_g3", 6)
                .build();

        assertThat(validator.validate(deckG1AndG3, cards)).isFalse();

        Deck deckThreeGroups = Deck.builder()
                .card("vamp_g1", 4)
                .card("vamp_g2", 4)
                .card("vamp_g3", 4)
                .build();

        assertThat(validator.validate(deckThreeGroups, cards)).isFalse();
    }

    @Test
    void shouldRejectDeckContainingBannedCard() {
        Deck deckWithBannedLibrary = Deck.builder()
                .card("vamp_g1", 12)
                .card("lib_banned", 1)
                .build();

        assertThat(validator.validate(deckWithBannedLibrary, cards)).isFalse();

        Deck deckWithBannedCrypt = Deck.builder()
                .card("vamp_g1", 11)
                .card("vamp_banned", 1)
                .build();

        assertThat(validator.validate(deckWithBannedCrypt, cards)).isFalse();
    }

    @Test
    void shouldRejectNullOrUnknownCardsOrInvalidCounts() {
        assertThat(validator.validate(null, cards)).isFalse();

        Deck validDeck = Deck.builder().card("vamp_g1", 12).build();
        assertThat(validator.validate(validDeck, null)).isFalse();

        Deck unknownCardDeck = Deck.builder()
                .card("vamp_g1", 12)
                .card("unknown_id", 1)
                .build();
        assertThat(validator.validate(unknownCardDeck, cards)).isFalse();

        Deck zeroCountDeck = Deck.builder()
                .card("vamp_g1", 12)
                .card("lib_1", 0)
                .build();
        assertThat(validator.validate(zeroCountDeck, cards)).isFalse();

        assertThatThrownBy(() -> Deck.builder().card(null, 1))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("CardId is null");

        assertThatThrownBy(() -> Deck.builder().cards(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Cards is null");
    }
}

