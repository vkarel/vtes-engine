package net.vekn.vtes.effects;

import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

/**
 * Remaining trifle, Go Anarch discount, and contest-tax special-text rules delegated from {@link VampireSpecialRules}.
 */
final class VampireLifecycleRules {

    private VampireLifecycleRules() {
    }

    // =========================================================================
    // Event & State-Check Hooks (GameEventHandler)
    // =========================================================================

    /**
     * Tests whether {@code card} is treated as a trifle by a ready uncontested vampire in play
     * ({@code Reiner Stoschka}: master discipline cards can be played as trifles).
     *
     * @param game     current game instance
     * @param playerId Methuselah playing the card
     * @param card     master card definition
     * @return {@code true} if treated as a trifle
     */
    static boolean isCardTreatedAsTrifle(Game game, UUID playerId, Card card) {
        if (game == null || card == null) {
            return false;
        }
        // Reiner Stoschka (201177): while ready, master discipline cards can be played as trifles
        if ("Master".equalsIgnoreCase(card.get(Card.TYPE))
                && Boolean.parseBoolean(card.get(Attributes.DISCIPLINE_CARD))) {
            return game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && "201177".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        }
        return false;
    }

    /**
     * Tests whether {@code actor}'s controller controls a ready uncontested {@code Brunhilde (ADV)}
     * ({@code 200224}), reducing the Go Anarch blood cost to 0.
     *
     * @param game  current game instance
     * @param actor vampire considering or performing Go Anarch
     * @return {@code true} if Go Anarch costs 0 blood for {@code actor}
     */
    static boolean hasFreeGoAnarch(Game game, View actor) {
        if (game == null || actor == null) {
            return false;
        }
        UUID ctrlId = actor.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return false;
        }
        return game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "200224".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    // =========================================================================
    // Contest & As-Played Hooks
    // =========================================================================

    /**
     * Computes additional pool cost imposed on {@code contestedView}'s controller when paying to
     * avoid yielding a contested unique permanent ({@code Democritus} {@code 200335}: while ready,
     * any Methuselah contesting a card with Democritus's controller burns 1 extra pool).
     *
     * @param game          current game instance
     * @param contestedView contested permanent view being paid for
     * @return extra pool cost (non-negative)
     */
    static int extraPermanentContestPoolCost(Game game, View contestedView) {
        if (game == null || contestedView == null) {
            return 0;
        }
        String cardId = contestedView.optionalString(Attributes.CARD_ID).orElse(null);
        UUID payerId = contestedView.optionalId(Attributes.CONTROLLER).orElse(null);
        if (cardId == null || payerId == null) {
            return 0;
        }
        boolean democritusTax = game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200335".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(v -> v.optionalId(Attributes.CONTROLLER).orElse(null))
                .filter(ctrlId -> ctrlId != null && !ctrlId.equals(payerId))
                .anyMatch(demCtrlId -> game.views()
                        .filter(other -> !other.id().equals(contestedView.id()))
                        .filter(other -> demCtrlId.equals(other.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(other -> cardId.equals(other.optionalString(Attributes.CARD_ID).orElse(null)))
                        .anyMatch(other -> other.isInPlay()
                                || other.isAnyContested()
                                || (other.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                        && other.optionalCard().map(Card::isAlly).orElse(false))));
        return democritusTax ? 1 : 0;
    }
}
