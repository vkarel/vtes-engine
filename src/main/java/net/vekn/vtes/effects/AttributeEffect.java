package net.vekn.vtes.effects;

import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Functional interface for dynamically altering attribute {@link Value}s on a {@link View}.
 */
@FunctionalInterface
public interface AttributeEffect {

    /**
     * Alters the current attribute value, returning the updated value and explanation.
     *
     * @param current the current attribute value
     * @return the transformed attribute value
     */
    Value<String> alter(Value<String> current);

    /**
     * The name of the specific attribute targeted by this effect, or {@code null} if generic.
     *
     * @return the target attribute name
     */
    default String attribute() {
        return null;
    }

    /**
     * Evaluates a predicate condition against the host view where this effect is attached.
     *
     * @param host the view possessing or hosting the effect
     * @return {@code true} if condition is satisfied, {@code false} otherwise
     */
    default boolean test(View host) {
        return true;
    }

    /**
     * Tests whether this effect applies to the given attribute name on the specified host view.
     *
     * @param attribute the attribute name being resolved
     * @param host      the host view
     * @return {@code true} if this effect applies, {@code false} otherwise
     */
    default boolean appliesTo(String attribute, View host) {
        String target = attribute();
        return (target == null || target.equals(attribute)) && test(host);
    }

    /**
     * Tests whether this effect applies to the given attribute name regardless of host.
     *
     * @param attribute the attribute name being resolved
     * @return {@code true} if this effect applies, {@code false} otherwise
     */
    default boolean appliesTo(String attribute) {
        return appliesTo(attribute, null);
    }
}

