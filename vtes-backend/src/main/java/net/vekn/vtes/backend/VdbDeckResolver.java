package net.vekn.vtes.backend;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.utils.Conversions;

/**
 * Resolves {@code vdb.im} deck share links (standard/TWDA IDs, precon IDs, query IDs, and
 * offline fragment deck-in-URL links) into validated {@link Deck} definitions backed by
 * {@code vtes-engine}'s card repository and {@link DeckValidator}.
 */
@ApplicationScoped
public class VdbDeckResolver {

    private static final String VDB_API_DECK_PREFIX = "https://vdb.im/api/deck/";
    private static final String ANY_GROUP = "ANY";
    private static final int MIN_CRYPT_SIZE = 12;
    private static final Pattern DECK_ID_PATTERN = Pattern.compile("[A-Za-z0-9:._-]+");
    private static final Pattern NUMERIC_ID_PATTERN = Pattern.compile("\\d+");

    /**
     * Transport abstraction for retrieving raw JSON from {@code https://vdb.im/api/deck/{deckId}}.
     */
    @FunctionalInterface
    public interface DeckHttpFetcher {

        /**
         * Fetches JSON body for the given VDB API URI.
         *
         * @param apiUri VDB API URI targeting {@code https://vdb.im/api/deck/...}
         * @return raw JSON payload string
         */
        String fetchJson(URI apiUri);
    }

    /**
     * Resolved and validated VDB deck metadata and card quantities.
     *
     * @param sourceUrl    normalized source URL supplied by the player
     * @param deckId       resolved VDB deck identifier (or {@code "url"} for offline fragment links)
     * @param name         deck display title
     * @param author       deck author name (empty string when omitted)
     * @param deck         validated {@link Deck} instance ready for game setup
     * @param cryptCount   total crypt card count
     * @param libraryCount total library card count
     */
    public record ResolvedDeck(
            String sourceUrl,
            String deckId,
            String name,
            String author,
            Deck deck,
            int cryptCount,
            int libraryCount) {
    }

    /**
     * Raised when {@code vdb.im} cannot be reached or returns an unexpected server failure.
     */
    public static final class VdbUnavailableException extends RuntimeException {

        /**
         * Constructs an exception describing the upstream VDB transport failure.
         *
         * @param message diagnostic detail message
         */
        public VdbUnavailableException(String message) {
            super(message);
        }

        /**
         * Constructs an exception describing the upstream VDB transport failure and cause.
         *
         * @param message diagnostic detail message
         * @param cause   underlying transport cause
         */
        public VdbUnavailableException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private sealed interface ParsedVdbReference permits RemoteDeckReference, FragmentDeckReference {
    }

    private record RemoteDeckReference(String normalizedUrl, String deckId) implements ParsedVdbReference {
    }

    private record FragmentDeckReference(
            String normalizedUrl,
            String name,
            String author,
            Map<String, Integer> cardCounts) implements ParsedVdbReference {
    }

    private final ObjectMapper objectMapper;
    private final DeckHttpFetcher fetcher;
    private final Counter resolvedOkCounter;
    private final Counter resolvedInvalidCounter;
    private final Counter resolvedErrorCounter;

    /**
     * Constructs the CDI-managed resolver using a standard JDK {@link HttpClient} and Micrometer
     * counters.
     *
     * @param objectMapper  JSON serializer/deserializer, must not be null
     * @param meterRegistry Micrometer registry for VDB resolution counters, must not be null
     */
    @Inject
    public VdbDeckResolver(ObjectMapper objectMapper, MeterRegistry meterRegistry) {
        this(objectMapper, defaultFetcher(), meterRegistry);
    }

    /**
     * Constructs a standalone resolver using a default {@link ObjectMapper} and
     * {@link SimpleMeterRegistry} (intended for tests).
     */
    public VdbDeckResolver() {
        this(new ObjectMapper(), defaultFetcher(), new SimpleMeterRegistry());
    }

    /**
     * Constructs a resolver with a custom {@link DeckHttpFetcher} (intended for unit testing
     * without external network access).
     *
     * @param objectMapper  JSON serializer/deserializer, must not be null
     * @param fetcher       HTTP fetcher callback, must not be null
     * @param meterRegistry Micrometer registry, must not be null
     */
    public VdbDeckResolver(ObjectMapper objectMapper, DeckHttpFetcher fetcher, MeterRegistry meterRegistry) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
        this.fetcher = Objects.requireNonNull(fetcher, "fetcher is null");
        Objects.requireNonNull(meterRegistry, "meterRegistry is null");
        this.resolvedOkCounter = meterRegistry.counter("vtes.backend.vdb.decks.resolved", "outcome", "ok");
        this.resolvedInvalidCounter = meterRegistry.counter("vtes.backend.vdb.decks.resolved", "outcome", "invalid");
        this.resolvedErrorCounter = meterRegistry.counter("vtes.backend.vdb.decks.resolved", "outcome", "error");
    }

    /**
     * Parses a {@code vdb.im} deck URL, retrieves its decklist (or parses an offline Deck-in-URL
     * fragment), verifies every card against {@code cards}, and validates tournament legality via
     * {@code validator}.
     *
     * @param rawUrl    player-submitted {@code vdb.im} deck URL
     * @param cards     engine card definitions repository
     * @param validator deck legality validator
     * @return resolved deck metadata and validated {@link Deck}
     * @throws IllegalArgumentException if the URL, payload, card IDs, or deck rules are invalid
     * @throws VdbUnavailableException  if fetching from {@code vdb.im} fails due to network or 5xx errors
     */
    public ResolvedDeck resolveAndValidate(String rawUrl, Cards cards, DeckValidator validator) {
        Objects.requireNonNull(cards, "cards is null");
        Objects.requireNonNull(validator, "validator is null");

        ParsedVdbReference reference;
        try {
            reference = parseDeckReference(rawUrl);
        } catch (IllegalArgumentException e) {
            resolvedInvalidCounter.increment();
            throw e;
        }

        try {
            String deckId;
            String name;
            String author;
            Map<String, Integer> cardCounts;

            if (reference instanceof FragmentDeckReference fragmentRef) {
                deckId = "url";
                name = fragmentRef.name();
                author = fragmentRef.author();
                cardCounts = fragmentRef.cardCounts();
            } else {
                RemoteDeckReference remoteRef = (RemoteDeckReference) reference;
                deckId = remoteRef.deckId();
                URI apiUri = URI.create(VDB_API_DECK_PREFIX + encodeDeckIdSegment(deckId));
                String json = fetcher.fetchJson(apiUri);
                JsonNode root = parseJsonTree(json, deckId);
                cardCounts = extractCardCounts(root, deckId);
                name = Optional.ofNullable(root.path("name").asText(null))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .orElse("VDB Deck " + deckId);
                author = Optional.ofNullable(root.path("author").asText(null))
                        .map(String::trim)
                        .orElse("");
            }

            ResolvedDeck resolved = buildAndValidateDeck(
                    normalizedSourceUrl(reference),
                    deckId,
                    name,
                    author,
                    cardCounts,
                    cards,
                    validator);
            resolvedOkCounter.increment();
            return resolved;
        } catch (IllegalArgumentException e) {
            resolvedInvalidCounter.increment();
            throw e;
        } catch (VdbUnavailableException e) {
            resolvedErrorCounter.increment();
            throw e;
        }
    }

    private static String normalizedSourceUrl(ParsedVdbReference reference) {
        return switch (reference) {
            case RemoteDeckReference remote -> remote.normalizedUrl();
            case FragmentDeckReference fragment -> fragment.normalizedUrl();
        };
    }

    private ParsedVdbReference parseDeckReference(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalArgumentException("Deck URL must not be blank");
        }
        String trimmed = rawUrl.trim();
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid deck URL syntax", e);
        }

        String scheme = uri.getScheme();
        if (scheme == null
                || (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException("Only http/https vdb.im deck URLs are supported");
        }
        if (uri.getRawUserInfo() != null || uri.getPort() != -1) {
            throw new IllegalArgumentException("Only standard vdb.im deck URLs are supported");
        }
        String host = uri.getHost();
        if (host == null
                || (!"vdb.im".equalsIgnoreCase(host) && !"www.vdb.im".equalsIgnoreCase(host))) {
            throw new IllegalArgumentException("Only vdb.im deck URLs are supported");
        }

        String rawPath = uri.getPath();
        if (rawPath == null) {
            throw new IllegalArgumentException("Invalid vdb.im deck path");
        }
        String path = stripTrailingSlashes(rawPath);
        if ("/decks/deck".equals(path) || "/decks".equals(path)) {
            String rawFragment = uri.getRawFragment();
            if (rawFragment != null && !rawFragment.isBlank()) {
                return parseFragmentDeck(trimmed, rawFragment);
            }
            String queryDeckId = extractQueryParam(uri.getRawQuery(), "id");
            if (queryDeckId != null) {
                validateDeckId(queryDeckId);
                return new RemoteDeckReference(trimmed, queryDeckId);
            }
            throw new IllegalArgumentException("Missing deck id or deck fragment in vdb.im URL");
        }

        if (path.startsWith("/decks/")) {
            String deckId = path.substring("/decks/".length());
            validateDeckId(deckId);
            return new RemoteDeckReference(trimmed, deckId);
        }

        throw new IllegalArgumentException("URL path must reference /decks/<id> on vdb.im");
    }

    private static FragmentDeckReference parseFragmentDeck(String sourceUrl, String rawFragment) {
        Map<String, Integer> cardCounts = new LinkedHashMap<>();
        String name = "VDB URL Deck";
        String author = "";

        for (String part : rawFragment.split("&")) {
            if (part.isEmpty()) {
                continue;
            }
            int eq = part.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = decodeUrlComponent(part.substring(0, eq)).trim();
            String value = decodeUrlComponent(part.substring(eq + 1)).trim();
            if ("name".equals(key) && !value.isEmpty()) {
                name = value;
            } else if ("author".equals(key) && !value.isEmpty()) {
                author = value;
            } else if (NUMERIC_ID_PATTERN.matcher(key).matches()) {
                int count;
                try {
                    count = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid card quantity in vdb.im fragment for card " + key);
                }
                if (count < 0) {
                    throw new IllegalArgumentException("Negative card quantity in vdb.im fragment for card " + key);
                }
                if (count > 0) {
                    cardCounts.merge(key, count, Integer::sum);
                }
            }
        }

        if (cardCounts.isEmpty()) {
            throw new IllegalArgumentException("No card entries found in vdb.im deck fragment");
        }
        return new FragmentDeckReference(sourceUrl, name, author, cardCounts);
    }

    private JsonNode parseJsonTree(String json, String deckId) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Empty response from vdb.im for deck " + deckId);
        }
        try {
            JsonNode root = objectMapper.readTree(json);
            if (!root.isObject()) {
                throw new IllegalArgumentException("Unexpected JSON payload from vdb.im for deck " + deckId);
            }
            return root;
        } catch (IOException e) {
            throw new IllegalArgumentException("Malformed JSON payload from vdb.im for deck " + deckId, e);
        }
    }

    private static Map<String, Integer> extractCardCounts(JsonNode root, String deckId) {
        JsonNode cardsNode = root.get("cards");
        if (cardsNode == null || !cardsNode.isObject()) {
            throw new IllegalArgumentException("Missing 'cards' object in vdb.im response for deck " + deckId);
        }
        Map<String, Integer> cardCounts = new LinkedHashMap<>();
        Iterator<Map.Entry<String, JsonNode>> fields = cardsNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String cardId = entry.getKey() != null ? entry.getKey().trim() : "";
            JsonNode countNode = entry.getValue();
            if (cardId.isEmpty() || !countNode.isIntegralNumber()) {
                throw new IllegalArgumentException(
                        "Invalid card entry '" + cardId + "' in vdb.im deck " + deckId);
            }
            int count = countNode.asInt();
            if (count < 0) {
                throw new IllegalArgumentException(
                        "Negative card count for card " + cardId + " in vdb.im deck " + deckId);
            }
            if (count > 0) {
                cardCounts.merge(cardId, count, Integer::sum);
            }
        }
        if (cardCounts.isEmpty()) {
            throw new IllegalArgumentException("vdb.im deck " + deckId + " contains no cards");
        }
        return cardCounts;
    }

    private static ResolvedDeck buildAndValidateDeck(
            String sourceUrl,
            String deckId,
            String name,
            String author,
            Map<String, Integer> cardCounts,
            Cards cards,
            DeckValidator validator) {
        List<String> unknownIds = new ArrayList<>();
        int cryptCount = 0;
        int libraryCount = 0;

        for (Map.Entry<String, Integer> entry : cardCounts.entrySet()) {
            String cardId = entry.getKey();
            int count = entry.getValue();
            Card card;
            try {
                card = cards.byId(cardId);
            } catch (NoSuchElementException e) {
                if (unknownIds.size() < 5) {
                    unknownIds.add(cardId);
                }
                continue;
            }
            if (card == null) {
                if (unknownIds.size() < 5) {
                    unknownIds.add(cardId);
                }
                continue;
            }
            if (card.isCrypt()) {
                cryptCount += count;
            } else {
                libraryCount += count;
            }
        }

        if (!unknownIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Deck contains unknown card ID(s): " + String.join(", ", unknownIds));
        }

        Deck deck = Deck.builder().cards(cardCounts).build();
        if (!validator.validate(deck, cards)) {
            throw new IllegalArgumentException(diagnoseDeckValidationFailure(cardCounts, cards, cryptCount));
        }

        return new ResolvedDeck(sourceUrl, deckId, name, author, deck, cryptCount, libraryCount);
    }

    private static String diagnoseDeckValidationFailure(
            Map<String, Integer> cardCounts,
            Cards cards,
            int cryptCount) {
        int minGroup = Integer.MAX_VALUE;
        int maxGroup = Integer.MIN_VALUE;
        for (String cardId : cardCounts.keySet()) {
            Card card = cards.byId(cardId);
            if (card.isBanned()) {
                return "Deck contains banned card: " + card.name() + " (" + cardId + ")";
            }
            if (card.isCrypt()) {
                String groupStr = card.get(Card.GROUP);
                if (groupStr != null && !ANY_GROUP.equalsIgnoreCase(groupStr)) {
                    Optional<Integer> group = Conversions.optionalInteger(groupStr);
                    if (group.isEmpty()) {
                        return "Deck crypt card has invalid group '" + groupStr + "': " + card.name();
                    }
                    minGroup = Math.min(minGroup, group.get());
                    maxGroup = Math.max(maxGroup, group.get());
                }
            }
        }
        if (cryptCount < MIN_CRYPT_SIZE) {
            return "Deck must contain at least " + MIN_CRYPT_SIZE + " crypt cards (found " + cryptCount + ")";
        }
        if (minGroup != Integer.MAX_VALUE && (maxGroup - minGroup) > 1) {
            return "Deck crypt groups are incompatible (span groups " + minGroup + ".." + maxGroup + ")";
        }
        return "Deck failed VTES validation rules";
    }

    private static void validateDeckId(String deckId) {
        if (deckId == null
                || deckId.isEmpty()
                || deckId.contains("..")
                || !DECK_ID_PATTERN.matcher(deckId).matches()) {
            throw new IllegalArgumentException("Invalid vdb.im deck identifier");
        }
    }

    private static String encodeDeckIdSegment(String deckId) {
        return URLEncoder.encode(deckId, StandardCharsets.UTF_8).replace("%3A", ":");
    }

    private static String stripTrailingSlashes(String path) {
        int end = path.length();
        while (end > 1 && path.charAt(end - 1) == '/') {
            end--;
        }
        return path.substring(0, end);
    }

    private static String extractQueryParam(String rawQuery, String paramName) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }
        for (String part : rawQuery.split("&")) {
            int eq = part.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = decodeUrlComponent(part.substring(0, eq));
            if (paramName.equals(key)) {
                String val = decodeUrlComponent(part.substring(eq + 1)).trim();
                return val.isEmpty() ? null : val;
            }
        }
        return null;
    }

    private static String decodeUrlComponent(String raw) {
        try {
            return URLDecoder.decode(raw, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid percent-encoding in vdb.im URL", e);
        }
    }

    private static DeckHttpFetcher defaultFetcher() {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        return apiUri -> {
            HttpRequest request = HttpRequest.newBuilder(apiUri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();
                if (status >= 200 && status < 300) {
                    return response.body();
                }
                if (status == 400 || status == 404) {
                    throw new IllegalArgumentException("vdb.im deck not found or invalid (HTTP " + status + ")");
                }
                throw new VdbUnavailableException(
                        "vdb.im returned HTTP " + status + " for " + apiUri.getPath().toLowerCase(Locale.ROOT));
            } catch (IOException e) {
                throw new VdbUnavailableException("Failed to fetch deck from vdb.im: " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new VdbUnavailableException("Interrupted while fetching deck from vdb.im", e);
            }
        };
    }
}
