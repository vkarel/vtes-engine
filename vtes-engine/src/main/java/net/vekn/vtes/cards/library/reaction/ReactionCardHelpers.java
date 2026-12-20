package net.vekn.vtes.cards.library.reaction;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.Objects;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Reaction library cards.
 */
public final class ReactionCardHelpers {

    private ReactionCardHelpers() {
    }

    static final String REACTION_TYPE = "Reaction";

    static BiPredicate<Game, View> actingMinionIsAllyOrYounger() {
        return (game, subject) -> game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(a -> isAlly().test(game, a) || LibraryCardSupport.isYoungerVampire(game, a, subject))
                .orElse(false);
    }

    static BiPredicate<Game, View> actingMinionMatches(BiPredicate<Game, View> predicate) {
        return (game, subject) -> game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(actor -> predicate.test(game, actor))
                .orElse(false);
    }

    static BiPredicate<Game, View> beforeAnyVotesOrBallotsCast() {
        return allOf(hasActiveReferendum(),
                anyOf(inReferendumState(ReferendumState.PRE_POLLING), inReferendumState(ReferendumState.POLLING)),
                (game, s) -> game.view().currentReferendum()
                        .map(r -> !r.optionalBoolean(Attributes.AUTO_PASSED, false)
                                && r.castVotes().isEmpty()
                                && r.castBallots().isEmpty())
                        .orElse(false));
    }

    static void burnPool(Game game, PlayerView player, int amount) {
        if (player != null && amount > 0) {
            int next = Math.max(0, player.pool() - amount);
            player.set(Attributes.POOL, next);
            if (next == 0) {
                game.queue().push(Events.playerOusted(player.id()));
            }
        }
    }

    static int capacityOrCostOf(Game game, View minion) {
        if (isVampire().test(game, minion) || isImbued().test(game, minion)) {
            return Math.max(0, minion.integerValue(Attributes.CAPACITY, 0).value());
        }
        return minion.optionalCard()
                .map(c -> {
                    String poolStr = c.get(Card.POOL_COST);
                    String bloodStr = c.get(Card.BLOOD_COST);
                    int pool = poolStr != null && !poolStr.isBlank() && !"X".equalsIgnoreCase(poolStr)
                            ? Conversions.toInteger(poolStr) : 0;
                    int blood = bloodStr != null && !bloodStr.isBlank() && !"X".equalsIgnoreCase(bloodStr)
                            ? Conversions.toInteger(bloodStr) : 0;
                    return Math.max(0, Math.max(pool, blood));
                })
                .orElse(0);
    }

    static boolean hasAttachedCardId(View host, String cardId) {
        return host != null && host.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    static CardBuilder reactionCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(REACTION_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    static void sendToTorpor(Game game, View vampire) {
        game.queue().push(Events.changeMinionRegion(
                vampire.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
    }

    static ActionEffectDefinition.Builder unlockAndAttemptBlockEffect() {
        return ActionEffectDefinition.reaction()
                .requiresBlock()
                .onAttach((game, action, eff) -> eff.subject()
                        .ifPresent(s -> s.set(Attributes.LOCKED, false)));
    }
}
