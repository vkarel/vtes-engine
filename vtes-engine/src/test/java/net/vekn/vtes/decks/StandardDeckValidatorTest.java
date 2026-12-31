package net.vekn.vtes.decks;

import net.vekn.vtes.cards.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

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
                        "lib_1", 60))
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

    @Test
    void shouldEnforceLibrarySizeBoundsForStandardValidator() {
        Deck tooSmall = Deck.builder().card("vamp_g1", 12).card("lib_1", 59).build();
        assertThat(validator.validate(tooSmall, cards)).isFalse();
        assertThat(validator.validateWithReason(tooSmall, cards))
                .isPresent()
                .get()
                .asString()
                .contains("at least 60 library");

        Deck maxValid = Deck.builder().card("vamp_g1", 12).card("lib_1", 90).build();
        assertThat(validator.validate(maxValid, cards)).isTrue();

        Deck tooLarge = Deck.builder().card("vamp_g1", 12).card("lib_1", 91).build();
        assertThat(validator.validate(tooLarge, cards)).isFalse();
        assertThat(validator.validateWithReason(tooLarge, cards))
                .isPresent()
                .get()
                .asString()
                .contains("at most 90 library");
    }

    @Test
    void shouldValidateTeachingDecksWithSixCryptAndFortyToNinetyLibrary() {
        StandardDeckValidator teaching = StandardDeckValidator.teaching();

        Deck validNewBlood = Deck.builder().card("vamp_g1", 6).card("lib_1", 40).build();
        assertThat(teaching.validate(validNewBlood, cards)).isTrue();

        Deck tooFewCrypt = Deck.builder().card("vamp_g1", 5).card("lib_1", 40).build();
        assertThat(teaching.validate(tooFewCrypt, cards)).isFalse();

        Deck tooFewLibrary = Deck.builder().card("vamp_g1", 6).card("lib_1", 39).build();
        assertThat(teaching.validate(tooFewLibrary, cards)).isFalse();

        Deck tooManyLibrary = Deck.builder().card("vamp_g1", 6).card("lib_1", 91).build();
        assertThat(teaching.validate(tooManyLibrary, cards)).isFalse();
    }

    @Test
    void shouldValidateTwoPlayerDecksAndFormatBanlist() {
        Cards standardCards = StandardCards.create();
        StandardDeckValidator twoPlayer = StandardDeckValidator.twoPlayer();

        assertThat(StandardDeckValidator.TWO_PLAYER_ALLOWED_CARDS).hasSize(311);
        assertThat(StandardDeckValidator.TWO_PLAYER_ALLOWED_CARDS)
                .allSatisfy(id -> assertThat(standardCards.byId(id)).isNotNull());

        Deck validTwoPlayer = Deck.builder()
                .card("201591", 4)
                .card("201596", 4)
                .card("101850", 40)
                .build();
        assertThat(twoPlayer.validate(validTwoPlayer, standardCards)).isTrue();

        Deck tooFewCrypt = Deck.builder()
                .card("201591", 7)
                .card("101850", 40)
                .build();
        assertThat(twoPlayer.validate(tooFewCrypt, standardCards)).isFalse();

        Deck tooFewLibrary = Deck.builder()
                .card("201591", 8)
                .card("101850", 39)
                .build();
        assertThat(twoPlayer.validate(tooFewLibrary, standardCards)).isFalse();

        Deck maxLibrary = Deck.builder()
                .card("201591", 8)
                .card("101850", 60)
                .build();
        assertThat(twoPlayer.validate(maxLibrary, standardCards)).isTrue();

        Deck tooManyLibrary = Deck.builder()
                .card("201591", 8)
                .card("101850", 61)
                .build();
        assertThat(twoPlayer.validateWithReason(tooManyLibrary, standardCards))
                .isPresent()
                .get()
                .asString()
                .contains("at most 60 library");

        Deck disallowedCard = Deck.builder()
                .card("200016", 8)
                .card("101850", 40)
                .build();
        assertThat(twoPlayer.validateWithReason(disallowedCard, standardCards))
                .isPresent()
                .get()
                .asString()
                .contains("not allowed in this format");

        StandardDeckValidator withFormatBan = new StandardDeckValidator(8, 40, 90, Set.of("lib_1"));
        Deck bannedTestDeck = Deck.builder().card("vamp_g1", 8).card("lib_1", 40).build();
        assertThat(withFormatBan.validateWithReason(bannedTestDeck, cards))
                .isPresent()
                .get()
                .asString()
                .contains("banned card");
    }

    @Test
    void shouldDetectImplementedCardsAndRejectUnimplementedWhenConfigured() {
        Cards standardCards = StandardCards.create();
        assertThat(standardCards.byId("200016").isImplemented()).isTrue(); // Adrianne (vampire)
        assertThat(standardCards.byId("100266").isImplemented()).isTrue(); // Bum's Rush
        assertThat(standardCards.byId("100845").isImplemented()).isTrue(); // Govern the Unaligned
        assertThat(standardCards.byId("100114").isImplemented()).isTrue(); // Auspex
        assertThat(standardCards.byId("100256").isImplemented()).isTrue(); // Brother in Arms
        assertThat(standardCards.byId("100265").isImplemented()).isTrue(); // Bujo
        assertThat(standardCards.byId("100011").isImplemented()).isTrue();  // Absimiliard's Army (Event)
        assertThat(standardCards.byId("100217").isImplemented()).isTrue();  // Blood Weakens (Event)
        assertThat(standardCards.byId("100007").isImplemented()).isTrue();  // Abjure (Imbued Power)
        assertThat(standardCards.byId("100322").isImplemented()).isTrue();  // Champion (Imbued Power)

        // All standard library & crypt cards are implemented; verify validator enforcement with a synthetic stub
        Card syntheticStub = CardBuilder.create("999901")
                .name("Synthetic Stub Card")
                .type(CardTypes.ACTION)
                .gameAction(net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.create().action())
                .build();
        assertThat(syntheticStub.isImplemented()).isFalse();
        java.util.Map<String, Card> repoWithStub = new java.util.HashMap<>();
        standardCards.all().forEach(c -> repoWithStub.put(c.id(), c));
        repoWithStub.put(syntheticStub.id(), syntheticStub);
        Cards cardsWithStub = new CardsRepository(repoWithStub);

        Deck deckWithStub = Deck.builder()
                .card("200016", 12)
                .card("100845", 50)
                .card("999901", 10)
                .build();

        StandardDeckValidator strictValidator = StandardDeckValidator.standard().withRequireImplementedCards(true);
        assertThat(strictValidator.requiresImplementedCards()).isTrue();
        assertThat(strictValidator.findUnimplementedCards(deckWithStub, cardsWithStub))
                .extracting(Card::id)
                .containsExactly("999901");
        assertThat(strictValidator.validateWithReason(deckWithStub, cardsWithStub))
                .isPresent()
                .get()
                .asString()
                .contains("unimplemented card")
                .contains("Synthetic Stub Card");

        Deck implementedDeck = Deck.builder()
                .card("200016", 12)
                .card("100845", 60)
                .build();
        assertThat(strictValidator.findUnimplementedCards(implementedDeck, standardCards)).isEmpty();
        assertThat(strictValidator.validateWithReason(implementedDeck, standardCards)).isEmpty();

        // Implemented political & action cards vs requirement-only ActionDefinition / bare .political() stubs
        assertThat(standardCards.byId("100038").isImplemented()).isTrue(); // Alastor
        assertThat(standardCards.byId("101056").isImplemented()).isTrue(); // Kine Resources Contested
        assertThat(standardCards.byId("100131").isImplemented()).isTrue(); // Banishment
        assertThat(standardCards.byId("100904").isImplemented()).isTrue(); // Heart of the City
        assertThat(standardCards.byId("101517").isImplemented()).isTrue(); // Pulse of the Canaille

        net.vekn.vtes.cards.Card reqOnlyAction = net.vekn.vtes.cards.CardBuilder.create("999901")
                .name("Requirement Only Action")
                .type("Action")
                .gameAction(net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.create()
                        .action(net.vekn.vtes.effects.definitions.ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)))
                .build();
        assertThat(reqOnlyAction.isImplemented()).isFalse();

        net.vekn.vtes.cards.Card barePolitical = net.vekn.vtes.cards.CardBuilder.create("999902")
                .name("Bare Political Stub")
                .type("Political Action")
                .gameAction(net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.create()
                        .political())
                .build();
        assertThat(barePolitical.isImplemented()).isFalse();
    }
}

