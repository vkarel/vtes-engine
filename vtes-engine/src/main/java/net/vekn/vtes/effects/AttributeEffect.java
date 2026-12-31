package net.vekn.vtes.effects;

import net.vekn.vtes.effects.definitions.ActionContextCondition;
import net.vekn.vtes.views.*;

import java.util.Objects;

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
     * Host-aware variant of {@link #alter(Value)}, defaulting to {@link #alter(Value)}.
     *
     * @param host    the view whose attribute is being evaluated
     * @param current the current attribute value
     * @return the transformed attribute value
     */
    default Value<String> alter(View host, Value<String> current) {
        return alter(current);
    }

    /**
     * Provider- and host-aware variant of {@link #alter(View, Value)}, defaulting to
     * {@link #alter(View, Value)}.
     *
     * @param provider the view providing this effect (e.g. an in-play Master or location)
     * @param host     the view whose attribute is being evaluated
     * @param current  the current attribute value
     * @return the transformed attribute value
     */
    default Value<String> alter(View provider, View host, Value<String> current) {
        return alter(host, current);
    }

    /**
     * Returns {@code true} if this effect applies table-wide from any uncontested in-play card
     * rather than only to the card itself or its direct host. Global effects must return a
     * non-null {@link #attribute()} name and are evaluated in {@link View#value(String, String)}.
     *
     * @return {@code true} if this effect is evaluated globally from in-play cards
     */
    default boolean isGlobal() {
        return false;
    }

    /**
     * Returns {@code true} if this player-level passive attribute effect (e.g., {@link Attributes#HAND_SIZE})
     * provided by a minion still applies while that minion is in {@link net.vekn.vtes.enums.Region#TORPOR}
     * (per {@code [LSJ 20011022]}, e.g., {@code Khin Aye} {@code 201760}).
     *
     * @return {@code true} if active in torpor as well as ready
     */
    default boolean appliesInTorpor() {
        return false;
    }

    /**
     * The name of the specific attribute targeted by this effect, or {@code null} if generic.
     *
     * @return the target attribute name
     */
    default String attribute() {
        return null;
    }

    /**
     * Returns the optional effect level marker required on the providing view
     * (e.g. {@link Attributes#EFFECT_LEVEL_INFERIOR} or {@link Attributes#EFFECT_LEVEL_SUPERIOR}),
     * or {@code null} if this effect applies regardless of effect level.
     *
     * @return required effect level marker, or {@code null}
     */
    default String effectLevel() {
        return null;
    }

    /**
     * Tests whether the providing view's {@link Attributes#EFFECT_LEVEL} attribute
     * matches {@link #effectLevel()}.
     *
     * @param provider the view providing this effect
     * @return {@code true} if no effect level is required or if the provider matches
     */
    default boolean matchesEffectLevel(View provider) {
        String required = effectLevel();
        if (required == null) {
            return true;
        }
        return provider != null && required.equalsIgnoreCase(provider.get(Attributes.EFFECT_LEVEL));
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
     * Evaluates both the providing view's effect level requirement and the host condition.
     *
     * @param provider the view providing this effect
     * @param host     the host view receiving this effect
     * @return {@code true} if both provider effect level and host condition are satisfied
     */
    default boolean test(View provider, View host) {
        return matchesEffectLevel(provider) && test(host);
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
     * Tests whether this effect applies to the given attribute name for a provider and host view pair.
     *
     * @param attribute the attribute name being resolved
     * @param provider  the view providing this effect
     * @param host      the host view receiving this effect
     * @return {@code true} if this effect applies, {@code false} otherwise
     */
    default boolean appliesTo(String attribute, View provider, View host) {
        String target = attribute();
        return (target == null || target.equals(attribute)) && test(provider, host);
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

    /**
     * Returns an {@link AttributeEffect} that delegates value transformation, attribute targeting,
     * and effect level matching to this effect, while additionally requiring an {@link ActionEffectView}
     * provider and {@link ActionView} host satisfying {@code condition}.
     *
     * @param condition live action-context condition predicate, must not be null
     * @return context-scoped attribute effect
     * @throws NullPointerException if {@code condition} is null
     */
    default AttributeEffect when(ActionContextCondition condition) {
        Objects.requireNonNull(condition, "condition is null");
        AttributeEffect delegate = this;
        return new AttributeEffect() {
            @Override
            public Value<String> alter(Value<String> current) {
                return delegate.alter(current);
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                return delegate.alter(host, current);
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                return delegate.alter(provider, host, current);
            }

            @Override
            public String attribute() {
                return delegate.attribute();
            }

            @Override
            public String effectLevel() {
                return delegate.effectLevel();
            }

            @Override
            public boolean test(View host) {
                return false;
            }

            @Override
            public boolean test(View provider, View host) {
                return delegate.test(provider, host)
                        && host instanceof ActionView action
                        && provider instanceof ActionEffectView effectView
                        && condition.test(action.game(), action, effectView);
            }
        };
    }

    /**
     * Creates a numeric delta {@link AttributeEffect} gated by a provider/host predicate.
     *
     * @param attribute   target attribute name, must not be null
     * @param delta       signed numeric delta
     * @param description explanation string recorded on {@link Value}
     * @param test        predicate receiving {@code (provider, host)}, or {@code null} for always
     * @return numeric attribute effect
     */
    static AttributeEffect numericDelta(
            String attribute,
            int delta,
            String description,
            java.util.function.BiPredicate<View, View> test) {
        Objects.requireNonNull(attribute, "attribute is null");
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public boolean test(View provider, View host) {
                return matchesEffectLevel(provider) && (test == null || test.test(provider, host));
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int base = current != null && current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value())
                        : 0;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + delta), description);
            }
        };
    }

    /**
     * Creates a table-wide global numeric delta {@link AttributeEffect} ({@link #isGlobal()} =
     * {@code true}) automatically guarded by {@code provider.isActiveInPlay() && host.isActiveInPlay()}.
     *
     * @param attribute   target attribute name, must not be null
     * @param delta       signed numeric delta
     * @param description explanation string recorded on {@link Value}
     * @param test        additional predicate receiving {@code (provider, host)}, or {@code null}
     * @return global numeric attribute effect
     */
    static AttributeEffect globalNumericDelta(
            String attribute,
            int delta,
            String description,
            java.util.function.BiPredicate<View, View> test) {
        Objects.requireNonNull(attribute, "attribute is null");
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public boolean test(View provider, View host) {
                return provider != null && host != null
                        && provider.isActiveInPlay()
                        && host.isActiveInPlay()
                        && (test == null || test.test(provider, host));
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int base = current != null && current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value())
                        : 0;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + delta), description);
            }
        };
    }

    /**
     * Creates an {@link AttributeEffect} setting a boolean attribute to {@code "true"}.
     *
     * @param attribute   target attribute name, must not be null
     * @param description explanation string recorded on {@link Value}
     * @return boolean-true attribute effect
     */
    static AttributeEffect booleanTrue(String attribute, String description) {
        return stringValue(attribute, "true", description, null);
    }

    /**
     * Creates a conditional {@link AttributeEffect} setting a boolean attribute to {@code "true"}.
     *
     * @param attribute   target attribute name, must not be null
     * @param description explanation string recorded on {@link Value}
     * @param test        predicate receiving {@code (provider, host)}, or {@code null}
     * @return boolean-true attribute effect
     */
    static AttributeEffect booleanTrue(
            String attribute, String description, java.util.function.BiPredicate<View, View> test) {
        return stringValue(attribute, "true", description, test);
    }

    /**
     * Creates an {@link AttributeEffect} setting {@code attribute} to a fixed {@code value}.
     *
     * @param attribute   target attribute name, must not be null
     * @param value       override value string
     * @param description explanation string recorded on {@link Value}
     * @param test        predicate receiving {@code (provider, host)}, or {@code null}
     * @return string-override attribute effect
     */
    static AttributeEffect stringValue(
            String attribute,
            String value,
            String description,
            java.util.function.BiPredicate<View, View> test) {
        Objects.requireNonNull(attribute, "attribute is null");
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public boolean test(View provider, View host) {
                return matchesEffectLevel(provider) && (test == null || test.test(provider, host));
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return (current != null ? current : Value.<String>of(null)).alter(value, description);
            }
        };
    }
}

