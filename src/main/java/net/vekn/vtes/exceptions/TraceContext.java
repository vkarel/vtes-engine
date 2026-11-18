package net.vekn.vtes.exceptions;

import java.util.function.Function;
import java.util.function.Supplier;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.model.Entity.Builder;
import net.vekn.vtes.model.GameProvider;
import net.vekn.vtes.model.IdProvider;
import net.vekn.vtes.utils.TextFormatter;

/**
 * Contextual trace entity used for structured diagnostic reporting and template
 * message formatting.
 */
public final class TraceContext {
    public static final String PREFIX = "[${game}]::[${this}] - ${fullClass}::${method} => ";

    private final TextFormatter textFormatter;
    private final Entity traceEntity;

    /**
     * Constructs a trace context with a custom text formatter, target instance, and
     * method name.
     *
     * @param textFormatter the text formatter
     * @param instance      the source instance
     * @param methodName    the executing method name
     */
    protected TraceContext(TextFormatter textFormatter, Object instance, String methodName) {
        this.textFormatter = textFormatter;

        Builder builder = Entity.builder()
                .type(EntityType.CONTEXT)
                .attribute("method", methodName)
                .attribute("class", instance.getClass().getSimpleName())
                .attribute("fullClass", instance.getClass().getName());
        if (instance instanceof GameProvider gameProvider) {
            builder.attribute("game", gameProvider.game().id());
        }
        if (instance instanceof IdProvider idProvider) {
            builder.attribute("this", idProvider.id());
        }
        this.traceEntity = builder.build();
    }

    /**
     * Constructs a trace context bound to a game provider instance and method name.
     *
     * @param gameProvider the game provider instance
     * @param methodName   the executing method name
     */
    protected TraceContext(GameProvider gameProvider, String methodName) {
        this(gameProvider.game().textFormatter(), gameProvider, methodName);
    }

    /**
     * Factory method creating a new {@link TraceContext} for a game provider and
     * method name.
     *
     * @param instance   the game provider instance
     * @param methodName the executing method name
     * @return a new trace context
     */
    public static TraceContext of(GameProvider instance, String methodName) {
        return new TraceContext(instance, methodName);
    }

    /**
     * Records an argument name and value for diagnostic tracing.
     *
     * @param name  the argument name
     * @param value the argument value, may be null
     * @return this trace context
     */
    public TraceContext argument(String name, Object value) {
        if (name != null) {
            traceEntity.set(name, value != null ? value.toString() : null);
        }
        return this;
    }

    /**
     * Returns the text formatter associated with this trace context.
     *
     * @return the text formatter
     */
    public TextFormatter textFormatter() {
        return textFormatter;
    }

    /**
     * Formats the given message template against the internal trace entity.
     *
     * @param message the message template
     * @return the formatted string
     */
    public String format(String message) {
        return textFormatter().format(message, traceEntity);
    }

    /**
     * Asserts that a value is non-null, throwing an {@link EngineInvalidArgument}
     * if null.
     *
     * @param value   the value to check
     * @param message the error message template
     */
    public TraceContext requireNonNull(Object value, String message) {
        return require(() -> value != null, message);
    }

    /**
     * Asserts that a condition is true, throwing an {@link EngineInvalidArgument}
     * if false.
     *
     * @param predicate the condition supplier
     * @param message   the error message template
     */
    public TraceContext require(Supplier<Boolean> predicate, String message) {
        if (!predicate.get()) {
            throw invalidArgument()
                    .message(format(PREFIX + message))
                    .build();
        }
        return this;
    }

    public EngineInvalidArgument.Builder invalidArgument() {
        return exception(EngineInvalidArgument::builder);
    }

    public <T extends EngineException, U extends EngineException.Builder<T>> U exception(
            Function<TraceContext, U> builderFunction) {
        return builderFunction.apply(this);
    }
}
