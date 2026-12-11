package net.vekn.vtes.effects.definitions;

import java.util.Objects;

import net.vekn.vtes.enums.ActionResolutionTiming;

/**
 * Deferred resolution effect registered by a modifier or reaction definition and executed during
 * action resolution when the resolved outcome matches {@code timing}.
 *
 * @param timing the outcome timing condition governing execution, must not be null
 * @param effect the consumer executed when {@code timing} matches, must not be null
 */
public record ActionResolutionEffect(
        ActionResolutionTiming timing,
        ActionEffectConsumer effect) {

    /**
     * Compact constructor validating non-null timing and consumer.
     */
    public ActionResolutionEffect {
        Objects.requireNonNull(timing, "ActionResolutionTiming is null");
        Objects.requireNonNull(effect, "ActionEffectConsumer is null");
    }
}
