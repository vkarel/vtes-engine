package net.vekn.vtes.effects;

import net.vekn.vtes.effects.definitions.ActionContextCondition;

import java.util.Objects;
import java.util.function.IntUnaryOperator;

import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Conditional numeric {@link AttributeEffect} evaluated against an active {@link ActionView} and
 * its providing {@link ActionEffectView}, enabling dynamic action modifiers that re-evaluate when
 * action arguments or board state change.
 *
 * @param attribute   the target attribute name, must not be null
 * @param modifier    the integer modifier operation, must not be null
 * @param description explanatory text describing this effect
 * @param condition   optional live action-context condition predicate
 * @param effectLevel optional effect level marker required on the provider {@link ActionEffectView}
 */
public record ConditionalActionAttributeEffect(
        String attribute,
        IntUnaryOperator modifier,
        String description,
        ActionContextCondition condition,
        String effectLevel) implements AttributeEffect {

    /**
     * Compact constructor validating non-null attribute name and modifier operator.
     */
    public ConditionalActionAttributeEffect {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(modifier, "modifier is null");
    }

    /**
     * Creates a conditional delta effect for any play mode.
     *
     * @param attribute   the target attribute name, must not be null
     * @param delta       the integer delta to add
     * @param description explanatory description
     * @param condition   optional live action condition predicate
     * @return the conditional action attribute effect
     */
    public static ConditionalActionAttributeEffect delta(
            String attribute,
            int delta,
            String description,
            ActionContextCondition condition) {
        return new ConditionalActionAttributeEffect(attribute, val -> val + delta, description, condition, null);
    }

    /**
     * Creates a conditional delta effect gated by play-mode {@code effectLevel}.
     *
     * @param attribute   the target attribute name, must not be null
     * @param delta       the integer delta to add
     * @param description explanatory description
     * @param condition   optional live action condition predicate
     * @param effectLevel required effect level marker on the provider view, or {@code null}
     * @return the conditional action attribute effect
     */
    public static ConditionalActionAttributeEffect delta(
            String attribute,
            int delta,
            String description,
            ActionContextCondition condition,
            String effectLevel) {
        return new ConditionalActionAttributeEffect(attribute, val -> val + delta, description, condition, effectLevel);
    }

    @Override
    public boolean test(View host) {
        return condition == null;
    }

    @Override
    public boolean test(View provider, View host) {
        if (!matchesEffectLevel(provider)) {
            return false;
        }
        if (condition == null) {
            return true;
        }
        if (!(host instanceof ActionView action) || !(provider instanceof ActionEffectView effectView)) {
            return false;
        }
        return condition.test(action.game(), action, effectView);
    }

    @Override
    public Value<String> alter(Value<String> current) {
        int currentNum = 0;
        if (current != null && current.value() != null && !current.value().isBlank()) {
            currentNum = Conversions.optionalInteger(current.value()).orElse(0);
        }
        int alteredNum = modifier.applyAsInt(currentNum);
        return current != null ? current.alter(String.valueOf(alteredNum), description)
                : Value.of(String.valueOf(alteredNum), description);
    }
}
