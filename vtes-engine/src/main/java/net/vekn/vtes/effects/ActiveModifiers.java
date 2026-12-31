package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.views.View;

import java.util.*;
import java.util.function.*;

/**
 * Shared traversal helpers for evaluating card-provided modifiers ({@link ActionModifier},
 * {@link CombatModifier}, {@link ReferendumModifier}, {@link CostModifier},
 * {@link AlternateCostSource}) across active in-play views and their primary + merged cards.
 */
public final class ActiveModifiers {
    private ActiveModifiers() {
    }

    /**
     * Collects modifiers from {@code source}'s effective cards (primary card plus distinct merged
     * base card), avoiding list allocation when only a single card contributes.
     *
     * @param <M>       modifier type
     * @param source    source view
     * @param extractor function extracting modifiers from a {@link Card}
     * @return list of modifiers attached to {@code source}'s effective cards
     */
    public static <M> List<M> of(View source, Function<Card, List<M>> extractor) {
        if (source == null) {
            return List.of();
        }
        List<Card> cards = source.effectiveCards();
        if (cards.isEmpty()) {
            return List.of();
        }
        if (cards.size() == 1) {
            return extractor.apply(cards.getFirst());
        }
        List<M> first = extractor.apply(cards.get(0));
        List<M> second = extractor.apply(cards.get(1));
        if (second.isEmpty()) {
            return first;
        }
        if (first.isEmpty()) {
            return second;
        }
        List<M> combined = new ArrayList<>(first.size() + second.size());
        combined.addAll(first);
        combined.addAll(second);
        return combined;
    }

    /**
     * Returns {@code true} if any modifier on any active in-play view satisfies {@code predicate}.
     *
     * @param <M>       modifier type
     * @param game      current game instance
     * @param extractor card modifier extractor
     * @param predicate predicate receiving {@code (sourceView, modifier)}
     * @return {@code true} on first match
     */
    public static <M> boolean anyMatch(
            Game game,
            Function<Card, List<M>> extractor,
            BiPredicate<View, M> predicate) {
        return anyMatch(game, View::isActiveInPlay, extractor, predicate);
    }

    /**
     * Returns {@code true} if any modifier on any view matching {@code sourceFilter} satisfies
     * {@code predicate}.
     *
     * @param <M>          modifier type
     * @param game         current game instance
     * @param sourceFilter predicate determining whether a view is an active modifier source
     * @param extractor    card modifier extractor
     * @param predicate    predicate receiving {@code (sourceView, modifier)}
     * @return {@code true} on first match
     */
    public static <M> boolean anyMatch(
            Game game,
            Predicate<View> sourceFilter,
            Function<Card, List<M>> extractor,
            BiPredicate<View, M> predicate) {
        for (View source : game.views().toList()) {
            if (!sourceFilter.test(source)) {
                continue;
            }
            for (M mod : of(source, extractor)) {
                if (predicate.test(source, mod)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Sums integer contributions across all active in-play views and their modifiers.
     *
     * @param <M>       modifier type
     * @param game      current game instance
     * @param extractor card modifier extractor
     * @param mapper    signed delta function receiving {@code (sourceView, modifier)}
     * @return cumulative integer sum
     */
    public static <M> int sumInt(
            Game game,
            Function<Card, List<M>> extractor,
            ToIntBiFunction<View, M> mapper) {
        return sumInt(game, View::isActiveInPlay, extractor, mapper);
    }

    /**
     * Sums integer contributions across all views matching {@code sourceFilter} and their
     * modifiers.
     *
     * @param <M>          modifier type
     * @param game         current game instance
     * @param sourceFilter predicate determining whether a view is an active modifier source
     * @param extractor    card modifier extractor
     * @param mapper       signed delta function receiving {@code (sourceView, modifier)}
     * @return cumulative integer sum
     */
    public static <M> int sumInt(
            Game game,
            Predicate<View> sourceFilter,
            Function<Card, List<M>> extractor,
            ToIntBiFunction<View, M> mapper) {
        int total = 0;
        for (View source : game.views().toList()) {
            if (!sourceFilter.test(source)) {
                continue;
            }
            for (M mod : of(source, extractor)) {
                total += mapper.applyAsInt(source, mod);
            }
        }
        return total;
    }

    /**
     * Returns the first non-empty {@link Optional} produced by {@code mapper} across active
     * in-play views and their modifiers.
     *
     * @param <M>       modifier type
     * @param <R>       result type
     * @param game      current game instance
     * @param extractor card modifier extractor
     * @param mapper    function receiving {@code (sourceView, modifier)}
     * @return first non-empty result, or empty
     */
    public static <M, R> Optional<R> firstPresent(
            Game game,
            Function<Card, List<M>> extractor,
            BiFunction<View, M, Optional<R>> mapper) {
        return firstPresent(game, View::isActiveInPlay, extractor, mapper);
    }

    /**
     * Returns the first non-empty {@link Optional} produced by {@code mapper} across views
     * matching {@code sourceFilter} and their modifiers.
     *
     * @param <M>          modifier type
     * @param <R>          result type
     * @param game         current game instance
     * @param sourceFilter predicate determining whether a view is an active modifier source
     * @param extractor    card modifier extractor
     * @param mapper       function receiving {@code (sourceView, modifier)}
     * @return first non-empty result, or empty
     */
    public static <M, R> Optional<R> firstPresent(
            Game game,
            Predicate<View> sourceFilter,
            Function<Card, List<M>> extractor,
            BiFunction<View, M, Optional<R>> mapper) {
        for (View source : game.views().toList()) {
            if (!sourceFilter.test(source)) {
                continue;
            }
            for (M mod : of(source, extractor)) {
                Optional<R> result = mapper.apply(source, mod);
                if (result != null && result.isPresent()) {
                    return result;
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Invokes {@code consumer} for every modifier on every active in-play view.
     *
     * @param <M>       modifier type
     * @param game      current game instance
     * @param extractor card modifier extractor
     * @param consumer  callback receiving {@code (sourceView, modifier)}
     */
    public static <M> void forEach(
            Game game,
            Function<Card, List<M>> extractor,
            BiConsumer<View, M> consumer) {
        forEach(game, View::isActiveInPlay, extractor, consumer);
    }

    /**
     * Invokes {@code consumer} for every modifier on every view matching {@code sourceFilter}.
     *
     * @param <M>          modifier type
     * @param game         current game instance
     * @param sourceFilter predicate determining whether a view is an active modifier source
     * @param extractor    card modifier extractor
     * @param consumer     callback receiving {@code (sourceView, modifier)}
     */
    public static <M> void forEach(
            Game game,
            Predicate<View> sourceFilter,
            Function<Card, List<M>> extractor,
            BiConsumer<View, M> consumer) {
        for (View source : game.views().toList()) {
            if (!sourceFilter.test(source)) {
                continue;
            }
            for (M mod : of(source, extractor)) {
                consumer.accept(source, mod);
            }
        }
    }
}
