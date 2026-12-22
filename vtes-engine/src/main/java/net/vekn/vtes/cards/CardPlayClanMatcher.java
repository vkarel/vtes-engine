package net.vekn.vtes.cards;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.views.View;

import java.util.UUID;

/**
 * Functional hook declared on a {@link Card} indicating that a minion backed by that card
 * satisfies a specific {@link Clan} requirement when playing cards (for example,
 * merged {@code Kemintiri (ADV)} playing Ventrue minion cards, {@code Petaniqua (ADV)}
 * recruiting Werewolf allies, {@code Winterlich} recruiting Changeling allies, or
 * {@code Vidal Jarbeaux} meeting a claimed clan requirement).
 */
@FunctionalInterface
public interface CardPlayClanMatcher {

    /**
     * Active card-play evaluation context propagated while testing assignability/usability
     * of a card being played.
     *
     * @param subjectId  entity ID of the player or minion playing the card
     * @param card       card definition being played
     * @param actionType action type under which the card is being played
     */
    record CardPlayContext(UUID subjectId, Card card, GameActionType actionType) {

        /**
         * Returns {@code true} if this context represents a non-Master, non-Event, non-crypt
         * minion card being played directly by {@code subject}.
         *
         * @param subject candidate acting minion view
         * @return {@code true} when {@code subject} is playing a minion library card
         */
        public boolean isMinionCardBy(View subject) {
            if (subject == null || card == null || card.isCrypt() || !subject.id().equals(subjectId)) {
                return false;
            }
            String type = card.get(Card.TYPE);
            return !"Master".equalsIgnoreCase(type) && !"Event".equalsIgnoreCase(type);
        }

        /**
         * Returns {@code true} if this context represents {@code subject} recruiting a library
         * Ally card with the specified {@code subtype}.
         *
         * @param subject candidate recruiting minion view
         * @param subtype required ally subtype (e.g., {@code "Werewolf"}, {@code "Changeling"})
         * @return {@code true} when {@code subject} is recruiting a matching ally
         */
        public boolean isAllyWithSubtypeBy(View subject, String subtype) {
            return subject != null
                    && card != null
                    && !card.isCrypt()
                    && "Ally".equalsIgnoreCase(card.get(Card.TYPE))
                    && card.hasSubtype(subtype)
                    && subject.id().equals(subjectId);
        }
    }

    /**
     * Tests whether {@code subject} satisfies {@code requiredClan} through this card's
     * special card-play clan override.
     *
     * @param game         current game instance, may be {@code null}
     * @param subject      candidate minion view, never {@code null}
     * @param requiredClan required clan being tested, never {@code null}
     * @param activePlay   active card-play context, or {@code null} outside card-play evaluation
     * @return {@code true} if this override satisfies {@code requiredClan}
     */
    boolean matches(Game game, View subject, Clan requiredClan, CardPlayContext activePlay);
}
