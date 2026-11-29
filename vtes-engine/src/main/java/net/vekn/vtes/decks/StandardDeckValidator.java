package net.vekn.vtes.decks;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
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
 *   <li>Minimum crypt size (12 standard, 6 teaching, 8 two-player).</li>
 *   <li>Library size bounds (60–90 standard, 40–90 teaching, 40–60 two-player).</li>
 *   <li>Vampire grouping compatibility (vampires may only span at most two consecutive groups, or ANY).</li>
 *   <li>No globally banned cards or format-specific banned cards.</li>
 *   <li>Optional format-specific card allowlist (used by the official two-player format).</li>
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
    public static final int TEACHING_MIN_CRYPT = 6;
    /** Minimum library size for teaching / New Blood VTES decks. */
    public static final int TEACHING_MIN_LIBRARY = 40;
    /** Maximum library size for teaching / New Blood VTES decks. */
    public static final int TEACHING_MAX_LIBRARY = 90;

    /** Minimum crypt size for two-player VTES decks. */
    public static final int TWO_PLAYER_MIN_CRYPT = 8;
    /** Minimum library size for two-player VTES decks. */
    public static final int TWO_PLAYER_MIN_LIBRARY = 40;
    /** Maximum library size for two-player VTES decks. */
    public static final int TWO_PLAYER_MAX_LIBRARY = 60;

    /** Classpath resource listing the 311 official VEKN two-player allowed card IDs. */
    public static final String TWO_PLAYER_ALLOWED_CARDS_RESOURCE =
            "/net/vekn/vtes/decks/two-player-allowed-cards.txt";

    /** Card IDs banned specifically in the two-player format. */
    public static final Set<String> TWO_PLAYER_BANNED_CARDS = Set.of();

    /** Official VEKN two-player format allowed card IDs (empty allowlist means all non-banned cards allowed). */
    public static final Set<String> TWO_PLAYER_ALLOWED_CARDS =
            loadAllowedCardIds(TWO_PLAYER_ALLOWED_CARDS_RESOURCE);

    private static final String ANY_GROUP = "ANY";

    private final int minCryptSize;
    private final int minLibrarySize;
    private final int maxLibrarySize;
    private final Set<String> formatBannedCardIds;
    private final Set<String> allowedCardIds;
    private final boolean requireImplementedCards;

    /**
     * Constructs a standard deck validator with official tournament rules (12+ crypt, 60–90 library).
     */
    public StandardDeckValidator() {
        this(STANDARD_MIN_CRYPT, STANDARD_MIN_LIBRARY, STANDARD_MAX_LIBRARY, Set.of(), Set.of());
    }

    /**
     * Constructs a parameterized VTES deck validator with no card allowlist restriction.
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
        this(minCryptSize, minLibrarySize, maxLibrarySize, formatBannedCardIds, Set.of());
    }

    /**
     * Constructs a parameterized VTES deck validator with optional format banlist and allowlist.
     *
     * @param minCryptSize        minimum number of crypt cards ({@code >= 0})
     * @param minLibrarySize      minimum number of library cards ({@code >= 0})
     * @param maxLibrarySize      maximum number of library cards ({@code >= minLibrarySize})
     * @param formatBannedCardIds additional format-specific banned card IDs, must not be null
     * @param allowedCardIds      optional format-specific allowed card IDs (empty disables allowlist check)
     */
    public StandardDeckValidator(
            int minCryptSize,
            int minLibrarySize,
            int maxLibrarySize,
            Set<String> formatBannedCardIds,
            Set<String> allowedCardIds) {
        this(minCryptSize, minLibrarySize, maxLibrarySize, formatBannedCardIds, allowedCardIds, false);
    }

    /**
     * Constructs a parameterized VTES deck validator with optional format banlist, allowlist,
     * and implemented-card enforcement.
     *
     * @param minCryptSize            minimum number of crypt cards ({@code >= 0})
     * @param minLibrarySize          minimum number of library cards ({@code >= 0})
     * @param maxLibrarySize          maximum number of library cards ({@code >= minLibrarySize})
     * @param formatBannedCardIds     additional format-specific banned card IDs, must not be null
     * @param allowedCardIds          optional format-specific allowed card IDs (empty disables allowlist check)
     * @param requireImplementedCards {@code true} to reject cards whose {@link Card#isImplemented()} is {@code false}
     */
    public StandardDeckValidator(
            int minCryptSize,
            int minLibrarySize,
            int maxLibrarySize,
            Set<String> formatBannedCardIds,
            Set<String> allowedCardIds,
            boolean requireImplementedCards) {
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
        Objects.requireNonNull(allowedCardIds, "allowedCardIds is null");
        this.minCryptSize = minCryptSize;
        this.minLibrarySize = minLibrarySize;
        this.maxLibrarySize = maxLibrarySize;
        this.formatBannedCardIds = Set.copyOf(formatBannedCardIds);
        this.allowedCardIds = Set.copyOf(allowedCardIds);
        this.requireImplementedCards = requireImplementedCards;
    }

    /**
     * Returns whether this validator rejects cards that do not yet have a meaningful engine
     * implementation ({@link Card#isImplemented()}).
     *
     * @return {@code true} if unimplemented cards are rejected
     */
    public boolean requiresImplementedCards() {
        return requireImplementedCards;
    }

    /**
     * Returns a copy of this validator configured to require or allow unimplemented cards.
     *
     * @param requireImplemented {@code true} to reject unimplemented cards
     * @return a configured validator instance
     */
    public StandardDeckValidator withRequireImplementedCards(boolean requireImplemented) {
        if (this.requireImplementedCards == requireImplemented) {
            return this;
        }
        return new StandardDeckValidator(
                minCryptSize,
                minLibrarySize,
                maxLibrarySize,
                formatBannedCardIds,
                allowedCardIds,
                requireImplemented);
    }

    /**
     * Returns all distinct cards in {@code deck} that exist in {@code cards} but do not yet have
     * a meaningful rules-engine implementation ({@link Card#isImplemented()} is {@code false}),
     * sorted by card name then ID.
     *
     * @param deck  the deck to inspect, may be {@code null}
     * @param cards the card definitions repository, may be {@code null}
     * @return unmodifiable list of unimplemented cards in the deck
     */
    public List<Card> findUnimplementedCards(Deck deck, Cards cards) {
        if (deck == null || cards == null) {
            return List.of();
        }
        List<Card> unimplemented = new ArrayList<>();
        for (String cardId : deck.cards().keySet()) {
            if (cardId == null) {
                continue;
            }
            try {
                Card card = cards.byId(cardId);
                if (card != null && !card.isImplemented()) {
                    unimplemented.add(card);
                }
            } catch (NoSuchElementException ignored) {
                // Unknown cards are reported by validateWithReason
            }
        }
        unimplemented.sort(Comparator.comparing(Card::name, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Card::id));
        return List.copyOf(unimplemented);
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
     * Returns a validator for teaching / New Blood preconstructed VTES decks (6+ crypt, 40–90 library).
     *
     * @return teaching deck validator
     */
    public static StandardDeckValidator teaching() {
        return new StandardDeckValidator(
                TEACHING_MIN_CRYPT,
                TEACHING_MIN_LIBRARY,
                TEACHING_MAX_LIBRARY,
                Set.of(),
                Set.of());
    }

    /**
     * Returns a validator for two-player VTES decks (8+ crypt, 40–60 library, restricted to
     * {@link #TWO_PLAYER_ALLOWED_CARDS}).
     *
     * @return two-player deck validator
     */
    public static StandardDeckValidator twoPlayer() {
        return new StandardDeckValidator(
                TWO_PLAYER_MIN_CRYPT,
                TWO_PLAYER_MIN_LIBRARY,
                TWO_PLAYER_MAX_LIBRARY,
                TWO_PLAYER_BANNED_CARDS,
                TWO_PLAYER_ALLOWED_CARDS);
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
            if (!allowedCardIds.isEmpty() && !allowedCardIds.contains(cardId)) {
                return Optional.of("Card is not allowed in this format: " + card.name() + " (" + cardId + ")");
            }
            if (requireImplementedCards && !card.isImplemented()) {
                return Optional.of("Deck contains unimplemented card: " + card.name() + " (" + cardId + ")");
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

    private static Set<String> loadAllowedCardIds(String resourcePath) {
        try (InputStream stream = StandardDeckValidator.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Missing deck validator resource: " + resourcePath);
            }
            Set<String> ids = new LinkedHashSet<>();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    int commentIdx = line.indexOf('#');
                    String cleaned = (commentIdx >= 0 ? line.substring(0, commentIdx) : line).trim();
                    if (!cleaned.isEmpty()) {
                        ids.add(cleaned);
                    }
                }
            }
            if (ids.isEmpty()) {
                throw new IllegalStateException("Deck validator resource is empty: " + resourcePath);
            }
            return Set.copyOf(ids);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load deck validator resource: " + resourcePath, e);
        }
    }
}
