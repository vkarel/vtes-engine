package net.vekn.vtes.backend;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import io.quarkus.runtime.annotations.RegisterForReflection;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.decks.StandardDeckValidator;
import net.vekn.vtes.protocol.GameLobby;

/**
 * Bundled catalog of official VTES preconstructed decks ({@code precon-decks.json}) supporting
 * format-filtered listing for the lobby UI and offline resolution of preconstructed {@code vdb.im}
 * deck URLs.
 */
@ApplicationScoped
public class PreconstructedDeckCatalog {

    /** Classpath resource containing bundled preconstructed decks in newest-first set order. */
    public static final String PRECON_DECKS_RESOURCE = "/net/vekn/vtes/backend/precon-decks.json";

    private static final String VDB_AUTHOR = "VTES Preconstructed";

    /**
     * Deserialized JSON entry for one bundled preconstructed deck.
     *
     * @param id      deck identifier (for example {@code 2P:BH} or {@code V5:PV})
     * @param setCode expansion or product set code
     * @param setName human-readable set name
     * @param name    deck title
     * @param vdbUrl  canonical {@code vdb.im} URL
     * @param cards   card ID to quantity map
     */
    @RegisterForReflection
    private record RawPreconEntry(
            String id,
            String setCode,
            String setName,
            String name,
            String vdbUrl,
            Map<String, Integer> cards) {
    }

    private record CatalogEntry(
            String id,
            String setCode,
            String setName,
            String name,
            String vdbUrl,
            Deck deck) {
    }

    private final List<CatalogEntry> entries;
    private final Map<String, CatalogEntry> byIdLower;

    /**
     * Constructs the CDI-managed preconstructed deck catalog using Quarkus's {@link ObjectMapper}.
     *
     * @param objectMapper JSON object mapper, must not be null
     */
    @Inject
    public PreconstructedDeckCatalog(ObjectMapper objectMapper) {
        Objects.requireNonNull(objectMapper, "objectMapper is null");
        List<RawPreconEntry> rawEntries = loadRawEntries(objectMapper);
        List<CatalogEntry> loaded = new ArrayList<>(rawEntries.size());
        Map<String, CatalogEntry> index = new LinkedHashMap<>(rawEntries.size());
        for (RawPreconEntry raw : rawEntries) {
            Deck deck = Deck.builder().cards(raw.cards()).build();
            CatalogEntry entry = new CatalogEntry(
                    raw.id(),
                    raw.setCode(),
                    raw.setName(),
                    raw.name(),
                    raw.vdbUrl(),
                    deck);
            loaded.add(entry);
            index.put(raw.id().toLowerCase(Locale.ROOT), entry);
        }
        this.entries = List.copyOf(loaded);
        this.byIdLower = Map.copyOf(index);
    }

    /**
     * Constructs a standalone {@link PreconstructedDeckCatalog} for unit testing.
     */
    public PreconstructedDeckCatalog() {
        this(JsonMapper.builder().build());
    }

    /**
     * Lists all bundled preconstructed decks that satisfy the rules of {@code validatorType}.
     *
     * @param validatorType target lobby deck validator type, must not be null
     * @param cards         engine card definitions repository, must not be null
     * @return immutable list of eligible {@link GameLobby.PreconstructedDeckSummary} entries
     */
    public List<GameLobby.PreconstructedDeckSummary> listForValidator(
            GameLobby.DeckValidatorType validatorType,
            Cards cards) {
        Objects.requireNonNull(validatorType, "validatorType is null");
        Objects.requireNonNull(cards, "cards is null");
        DeckValidator validator = validatorFor(validatorType);
        List<GameLobby.PreconstructedDeckSummary> result = new ArrayList<>();
        for (CatalogEntry entry : entries) {
            if (validator.validate(entry.deck(), cards)) {
                int[] counts = countCryptAndLibrary(entry.deck(), cards);
                result.add(new GameLobby.PreconstructedDeckSummary(
                        entry.id(),
                        entry.setCode(),
                        entry.setName(),
                        entry.name(),
                        entry.vdbUrl(),
                        counts[0],
                        counts[1]));
            }
        }
        return List.copyOf(result);
    }

    /**
     * Lists all bundled preconstructed decks regardless of format validator (used by the Scenario
     * Builder so any official precon can seed a scenario player).
     *
     * @param cards engine card definitions repository, must not be null
     * @return immutable list of all bundled {@link GameLobby.PreconstructedDeckSummary} entries
     */
    public List<GameLobby.PreconstructedDeckSummary> listAll(Cards cards) {
        Objects.requireNonNull(cards, "cards is null");
        List<GameLobby.PreconstructedDeckSummary> result = new ArrayList<>(entries.size());
        for (CatalogEntry entry : entries) {
            int[] counts = countCryptAndLibrary(entry.deck(), cards);
            result.add(new GameLobby.PreconstructedDeckSummary(
                    entry.id(),
                    entry.setCode(),
                    entry.setName(),
                    entry.name(),
                    entry.vdbUrl(),
                    counts[0],
                    counts[1]));
        }
        return List.copyOf(result);
    }

    /**
     * Looks up a bundled preconstructed {@link Deck} directly by its catalog identifier (for
     * example {@code V5:PV} or {@code 2P:BH}), matching case-insensitively.
     *
     * @param deckId preconstructed deck identifier, may be null or blank
     * @return matching {@link Deck}, or {@link Optional#empty()} if unknown
     */
    public Optional<Deck> findDeckById(String deckId) {
        if (deckId == null || deckId.isBlank()) {
            return Optional.empty();
        }
        CatalogEntry entry = byIdLower.get(deckId.trim().toLowerCase(Locale.ROOT));
        return entry == null ? Optional.empty() : Optional.of(entry.deck());
    }

    /**
     * Attempts to resolve a {@code vdb.im} preconstructed deck URL directly from the bundled
     * catalog and validates it against {@code validator}.
     *
     * @param rawUrl    player-submitted {@code vdb.im} deck URL
     * @param cards     engine card definitions repository, must not be null
     * @param validator active lobby deck validator, must not be null
     * @return resolved deck if {@code rawUrl} matches a bundled precon, or {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code rawUrl} matches a bundled precon that violates {@code validator}
     */
    public Optional<VdbDeckResolver.ResolvedDeck> resolveByUrl(
            String rawUrl,
            Cards cards,
            DeckValidator validator) {
        Objects.requireNonNull(cards, "cards is null");
        Objects.requireNonNull(validator, "validator is null");
        Optional<String> deckIdOpt = extractVdbDeckId(rawUrl);
        if (deckIdOpt.isEmpty()) {
            return Optional.empty();
        }
        CatalogEntry entry = byIdLower.get(deckIdOpt.get().toLowerCase(Locale.ROOT));
        if (entry == null) {
            return Optional.empty();
        }
        Optional<String> validationError = validator.validateWithReason(entry.deck(), cards);
        if (validationError.isPresent()) {
            throw new IllegalArgumentException(validationError.get());
        }
        int[] counts = countCryptAndLibrary(entry.deck(), cards);
        return Optional.of(new VdbDeckResolver.ResolvedDeck(
                entry.vdbUrl(),
                entry.id(),
                entry.name(),
                VDB_AUTHOR,
                entry.deck(),
                counts[0],
                counts[1]));
    }

    private static DeckValidator validatorFor(GameLobby.DeckValidatorType validatorType) {
        return switch (validatorType) {
            case STANDARD -> StandardDeckValidator.standard();
            case TEACHING -> StandardDeckValidator.teaching();
            case TWO_PLAYER -> StandardDeckValidator.twoPlayer();
        };
    }

    private static int[] countCryptAndLibrary(Deck deck, Cards cards) {
        int crypt = 0;
        int library = 0;
        for (Map.Entry<String, Integer> entry : deck.cards().entrySet()) {
            Card card = cards.byId(entry.getKey());
            if (card.isCrypt()) {
                crypt += entry.getValue();
            } else {
                library += entry.getValue();
            }
        }
        return new int[] { crypt, library };
    }

    private static Optional<String> extractVdbDeckId(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return Optional.empty();
        }
        URI uri;
        try {
            uri = URI.create(rawUrl.trim());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (scheme == null || (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme))) {
            return Optional.empty();
        }
        if (host == null || (!"vdb.im".equalsIgnoreCase(host) && !"www.vdb.im".equalsIgnoreCase(host))) {
            return Optional.empty();
        }
        String path = uri.getPath();
        if (path == null) {
            return Optional.empty();
        }
        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        if (!path.startsWith("/decks/")) {
            return Optional.empty();
        }
        String deckId = path.substring("/decks/".length());
        return deckId.isEmpty() ? Optional.empty() : Optional.of(deckId);
    }

    private static List<RawPreconEntry> loadRawEntries(ObjectMapper objectMapper) {
        try (InputStream stream = PreconstructedDeckCatalog.class.getResourceAsStream(PRECON_DECKS_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing precon catalog resource: " + PRECON_DECKS_RESOURCE);
            }
            return objectMapper.readValue(stream, new TypeReference<>() {
            });
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Failed to load precon catalog resource: " + PRECON_DECKS_RESOURCE, e);
        }
    }
}
