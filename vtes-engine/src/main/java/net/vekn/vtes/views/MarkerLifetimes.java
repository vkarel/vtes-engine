package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.MarkerLifetime;

/**
 * Generic lifecycle sweeper that expires self-describing temporary entity markers whose attribute
 * keys carry a {@link MarkerLifetime} prefix.
 */
public final class MarkerLifetimes {

    private MarkerLifetimes() {
    }

    /**
     * Clears all temporary markers matching {@code lifetime} across every entity view in {@code game}.
     *
     * @param game     current game instance, must not be null
     * @param lifetime lifetime boundary to expire, must not be null
     */
    public static void expireAll(Game game, MarkerLifetime lifetime) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(lifetime, "MarkerLifetime is null");
        String prefix = lifetime.prefix();
        game.views().toList().forEach(view -> clearPrefixedAttributes(view, prefix));
    }

    /**
     * Clears all temporary markers matching {@code lifetime} on {@code playerId}'s player view and
     * every entity view controlled by {@code playerId}.
     *
     * @param game     current game instance, must not be null
     * @param lifetime lifetime boundary to expire, must not be null
     * @param playerId target Methuselah UUID, must not be null
     */
    public static void expireForPlayer(Game game, MarkerLifetime lifetime, UUID playerId) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(lifetime, "MarkerLifetime is null");
        Objects.requireNonNull(playerId, "PlayerId is null");
        String prefix = lifetime.prefix();
        game.views()
                .filter(v -> playerId.equals(v.id())
                        || playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .toList()
                .forEach(view -> clearPrefixedAttributes(view, prefix));
    }

    /**
     * Clears all temporary markers matching {@code lifetime} on every entity view owned by
     * {@code ownerId}.
     *
     * @param game     current game instance, must not be null
     * @param lifetime lifetime boundary to expire, must not be null
     * @param ownerId  target owning Methuselah UUID, must not be null
     */
    public static void expireForOwner(Game game, MarkerLifetime lifetime, UUID ownerId) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(lifetime, "MarkerLifetime is null");
        Objects.requireNonNull(ownerId, "OwnerId is null");
        String prefix = lifetime.prefix();
        game.views()
                .filter(v -> ownerId.equals(v.optionalId(Attributes.OWNER).orElse(null)))
                .toList()
                .forEach(view -> clearPrefixedAttributes(view, prefix));
    }

    private static void clearPrefixedAttributes(View view, String prefix) {
        List<String> toClear = null;
        for (String key : view.getEntity().attributes().keySet()) {
            if (key.startsWith(prefix)) {
                if (toClear == null) {
                    toClear = new ArrayList<>();
                }
                toClear.add(key);
            }
        }
        if (toClear != null) {
            for (String key : toClear) {
                view.set(key, (String) null);
            }
        }
    }
}
