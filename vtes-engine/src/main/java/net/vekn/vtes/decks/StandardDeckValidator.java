package net.vekn.vtes.decks;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.utils.Conversions;

/**
 * Configurable {@link DeckValidator} enforcing VTES deck construction rules:
 * <ul>
 *   <li>Minimum crypt size (12 standard, 7 teaching, 8 two-player).</li>
 *   <li>Library size bounds (60–90 standard, 40–90 teaching and two-player).</li>
 *   <li>Vampire grouping compatibility (vampires may only span at most two consecutive groups, or ANY).</li>
 *   <li>No globally banned cards or format-specific banned cards.</li>
 *   <li>All card IDs must exist in the card repository and have positive quantities.</li>
 * </ul>
 */
public class StandardDeckValidator implements DeckValidator {
    /** Minimum crypt size for standard VTES decks. */
    public static final int STANDARD_MIN_CRYPT = 12;
    /** Minimum library size for standard VTES decks. */
    public static final int STANDARD_MIN_LIBRARY = 60;
    /** Maximum library size for standard VTES decks. */
    public static final int STANDARD_MAX_LIBRARY = 90;

    /** Minimum crypt size for teaching / New Blood VTES decks. */
    public static final int TEACHING_MIN_CRYPT = 7;
    /** Minimum library size for teaching / New Blood VTES decks. */
    public static final int TEACHING_MIN_LIBRARY = 40;
    /** Maximum library size for teaching / New Blood VTES decks. */
    public static final int TEACHING_MAX_LIBRARY = 90;

    /** Minimum crypt size for two-player VTES decks. */
    public static final int TWO_PLAYER_MIN_CRYPT = 8;
    /** Minimum library size for two-player VTES decks. */
    public static final int TWO_PLAYER_MIN_LIBRARY = 40;
    /** Maximum library size for two-player VTES decks. */
    public static final int TWO_PLAYER_MAX_LIBRARY = 90;

    /** Card IDs banned specifically in the two-player format. */
    public static final Set<String> TWO_PLAYER_BANNED_CARDS = Set.of();

    private static final String ANY_GROUP = "ANY";

    private final int minCryptSize;
    private final int minLibrarySize;
    private final int maxLibrarySize;
    private final Set<String> formatBannedCardIds;

    /**
     * Constructs a standard deck validator with official tournament rules (12+ crypt, 60–90 library).
     */
    public StandardDeckValidator() {
        this(STANDARD_MIN_CRYPT, STANDARD_MIN_LIBRARY, STANDARD_MAX_LIBRARY, Set.of());
    }

    /**
     * Constructs a parameterized VTES deck validator.
     *
     * @param minCryptSize        minimum number of crypt cards ({@code >= 0})
     * @param minLibrarySize      minimum number of library cards ({@code >= 0})
     * @param maxLibrarySize      maximum number of library cards ({@code >= minLibrarySize})
     * @param formatBannedCardIds additional format-specific banned card IDs, must not be null
     */
    public StandardDeckValidator(
            int minCryptSize,
            int minLibrarySize,
            int maxLibrarySize,
            Set<String> formatBannedCardIds) {
        if (minCryptSize < 0) {
            throw new IllegalArgumentException("minCryptSize must be >= 0");
        }
        if (minLibrarySize < 0) {
            throw new IllegalArgumentException("minLibrarySize must be >= 0");
        }
        if (maxLibrarySize < minLibrarySize) {
            throw new IllegalArgumentException("maxLibrarySize must be >= minLibrarySize");
        }
        Objects.requireNonNull(formatBannedCardIds, "formatBannedCardIds is null");
        this.minCryptSize = minCryptSize;
        this.minLibrarySize = minLibrarySize;
        this.maxLibrarySize = maxLibrarySize;
        this.formatBannedCardIds = Set.copyOf(formatBannedCardIds);
    }

    /**
     * Returns a validator for official standard VTES decks (12+ crypt, 60–90 library).
     *
     * @return standard deck validator
     */
    public static StandardDeckValidator standard() {
        return new StandardDeckValidator();
    }

    /**
     * Returns a validator for teaching / New Blood preconstructed VTES decks (7+ crypt, 40–90 library).
     *
     * @return teaching deck validator
     */
    public static StandardDeckValidator teaching() {
        return new StandardDeckValidator(
                TEACHING_MIN_CRYPT,
                TEACHING_MIN_LIBRARY,
                TEACHING_MAX_LIBRARY,
                Set.of());
    }

    /**
     * Returns a validator for two-player VTES decks (8+ crypt, 40–90 library, plus 2-player banlist).
     *
     * @return two-player deck validator
     */
    public static StandardDeckValidator twoPlayer() {
        return new StandardDeckValidator(
                TWO_PLAYER_MIN_CRYPT,
                TWO_PLAYER_MIN_LIBRARY,
                TWO_PLAYER_MAX_LIBRARY,
                TWO_PLAYER_BANNED_CARDS);
    }

    @Override
    public boolean validate(Deck deck, Cards cards) {
        return validateWithReason(deck, cards).isEmpty();
    }

    @Override
    public Optional<String> validateWithReason(Deck deck, Cards cards) {
        if (deck == null || cards == null) {
            return Optional.of("Deck and cards repository must not be null");
        }

        int cryptCount = 0;
        int libraryCount = 0;
        int minGroup = Integer.MAX_VALUE;
        int maxGroup = Integer.MIN_VALUE;

        for (Map.Entry<String, Integer> entry : deck.cards().entrySet()) {
            String cardId = entry.getKey();
            Integer count = entry.getValue();
            if (cardId == null || count == null || count <= 0) {
                return Optional.of("Deck contains invalid card quantity for card ID " + cardId);
            }

            Card card;
            try {
                card = cards.byId(cardId);
            } catch (NoSuchElementException e) {
                return Optional.of("Deck contains unknown card ID: " + cardId);
            }
            if (card == null) {
                return Optional.of("Deck contains unknown card ID: " + cardId);
            }
            if (card.isBanned() || formatBannedCardIds.contains(cardId)) {
                return Optional.of("Deck contains banned card: " + card.name() + " (" + cardId + ")");
            }

            if (card.isCrypt()) {
                cryptCount += count;
                String groupStr = card.get(Card.GROUP);
                if (groupStr != null && !ANY_GROUP.equalsIgnoreCase(groupStr)) {
                    Optional<Integer> optGroup = Conversions.optionalInteger(groupStr);
                    if (optGroup.isEmpty()) {
                        return Optional.of("Deck crypt card has invalid group '" + groupStr + "': " + card.name());
                    }
                    int group = optGroup.get();
                    minGroup = Math.min(minGroup, group);
                    maxGroup = Math.max(maxGroup, group);
                }
            } else {
                libraryCount += count;
            }
        }

        if (cryptCount < minCryptSize) {
            return Optional.of(
                    "Deck must contain at least " + minCryptSize + " crypt cards (found " + cryptCount + ")");
        }
        if (libraryCount < minLibrarySize) {
            return Optional.of(
                    "Deck must contain at least " + minLibrarySize + " library cards (found " + libraryCount + ")");
        }
        if (libraryCount > maxLibrarySize) {
            return Optional.of(
                    "Deck must contain at most " + maxLibrarySize + " library cards (found " + libraryCount + ")");
        }
        if (minGroup != Integer.MAX_VALUE && (maxGroup - minGroup) > 1) {
            return Optional.of(
                    "Deck crypt groups are incompatible (span groups " + minGroup + ".." + maxGroup + ")");
        }

        return Optional.empty();
    }
}
