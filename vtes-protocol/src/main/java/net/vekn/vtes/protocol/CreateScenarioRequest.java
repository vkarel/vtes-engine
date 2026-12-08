package net.vekn.vtes.protocol;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Request payload for creating a custom playable scenario on a {@code vtes-backend} instance with
 * explicit game phase, active player, player attributes, and card/minion placements.
 *
 * @param gameId            optional explicit game UUID; generated if {@code null}
 * @param phase             starting turn phase name (defaults to {@code MINION} when blank/null)
 * @param activePlayerIndex zero-based index into {@code players} identifying the active player
 * @param round             starting round number (defaults to {@code 1} when non-positive)
 * @param gameAttributes    optional arbitrary attribute overrides applied to the {@code GAME} entity
 * @param players           ordered list of scenario players (minimum 2)
 */
public record CreateScenarioRequest(
        UUID gameId,
        String phase,
        int activePlayerIndex,
        int round,
        Map<String, String> gameAttributes,
        List<ScenarioPlayer> players) {

    /**
     * Validates and normalizes scenario creation fields.
     */
    public CreateScenarioRequest {
        Objects.requireNonNull(players, "players is null");
        if (players.size() < 2) {
            throw new IllegalArgumentException("At least 2 players are required in a scenario");
        }
        if (activePlayerIndex < 0 || activePlayerIndex >= players.size()) {
            throw new IllegalArgumentException("activePlayerIndex out of range: " + activePlayerIndex);
        }
        phase = (phase == null || phase.isBlank()) ? "MINION" : phase.trim().toUpperCase(Locale.ROOT);
        round = round <= 0 ? 1 : round;
        gameAttributes = gameAttributes == null ? Map.of() : Map.copyOf(gameAttributes);
        players = List.copyOf(players);
    }

    /**
     * Player seat definition within a custom scenario.
     *
     * @param playerExternalId     external client UUID controlling this player
     * @param name                 display name for this Methuselah
     * @param attributes           optional arbitrary attribute overrides on the {@code PLAYER} entity
     * @param cards                initial cards/minions placed under this player's control
     * @param preconstructedDeckId optional bundled preconstructed deck identifier (e.g. {@code V5:PV})
     *                             used to populate this player's deck alongside any explicit {@code cards}
     * @param dealStartingCards    when {@code preconstructedDeckId} is set, whether to automatically deal
     *                             starting cards up to hand size and 4 uncontrolled crypt cards
     *                             (defaults to {@code true} when {@code null})
     */
    public record ScenarioPlayer(
            UUID playerExternalId,
            String name,
            Map<String, String> attributes,
            List<ScenarioCard> cards,
            String preconstructedDeckId,
            Boolean dealStartingCards) {

        /**
         * Creates a {@link ScenarioPlayer} without a preconstructed deck.
         *
         * @param playerExternalId external client UUID controlling this player
         * @param name             display name for this Methuselah
         * @param attributes       optional arbitrary attribute overrides on the {@code PLAYER} entity
         * @param cards            initial cards/minions placed under this player's control
         */
        public ScenarioPlayer(
                UUID playerExternalId,
                String name,
                Map<String, String> attributes,
                List<ScenarioCard> cards) {
            this(playerExternalId, name, attributes, cards, null, null);
        }

        /**
         * Validates and normalizes scenario player fields.
         */
        public ScenarioPlayer {
            Objects.requireNonNull(playerExternalId, "playerExternalId is null");
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("player name is required");
            }
            name = name.trim();
            attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
            cards = cards == null ? List.of() : List.copyOf(cards);
            preconstructedDeckId = (preconstructedDeckId == null || preconstructedDeckId.isBlank())
                    ? null
                    : preconstructedDeckId.trim();
        }

        /**
         * Returns whether starting hand and uncontrolled crypt cards should be dealt automatically
         * when {@link #preconstructedDeckId()} is configured.
         *
         * @return {@code true} when {@link #dealStartingCards()} is {@code null} or {@code true}
         */
        public boolean shouldDealStartingCards() {
            return dealStartingCards == null || dealStartingCards;
        }
    }

    /**
     * Card or minion entity placement within a scenario player's state.
     *
     * @param cardId             KRCG card identifier
     * @param region             target {@code Region} enum name (e.g. {@code READY}, {@code HAND})
     * @param attributes         optional arbitrary attribute overrides on the {@code CARD} entity
     * @param clientId           optional client-local identifier used to reference this card as an
     *                           attachment target
     * @param attachedToClientId optional {@code clientId} of another card/permanent this card is
     *                           attached to
     */
    public record ScenarioCard(
            String cardId,
            String region,
            Map<String, String> attributes,
            String clientId,
            String attachedToClientId) {

        /**
         * Creates an unattached {@link ScenarioCard} without a {@code clientId}.
         *
         * @param cardId     KRCG card identifier
         * @param region     target {@code Region} enum name
         * @param attributes optional arbitrary attribute overrides
         */
        public ScenarioCard(String cardId, String region, Map<String, String> attributes) {
            this(cardId, region, attributes, null, null);
        }

        /**
         * Validates and normalizes scenario card placement fields.
         */
        public ScenarioCard {
            if (cardId == null || cardId.isBlank()) {
                throw new IllegalArgumentException("cardId is required");
            }
            if (region == null || region.isBlank()) {
                throw new IllegalArgumentException("region is required");
            }
            cardId = cardId.trim();
            region = region.trim().toUpperCase(Locale.ROOT);
            attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
            clientId = (clientId == null || clientId.isBlank()) ? null : clientId.trim();
            attachedToClientId = (attachedToClientId == null || attachedToClientId.isBlank())
                    ? null
                    : attachedToClientId.trim();
        }
    }
}
