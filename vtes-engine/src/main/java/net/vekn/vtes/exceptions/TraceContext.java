package net.vekn.vtes.exceptions;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.model.Entity.Builder;
import net.vekn.vtes.model.GameProvider;
import net.vekn.vtes.model.IdProvider;
import net.vekn.vtes.model.LoggerProvider;
import net.vekn.vtes.utils.TextFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Contextual trace entity used for structured diagnostic reporting and template
 * message formatting.
 */
public final class TraceContext {
    /**
     * Default message template prefix including game ID, entity ID, class, and method name.
     */
    public static final String PREFIX = "[${game}]::[${this}] - ${fullClass}::${method} => ";

    private final TextFormatter textFormatter;
    private final Entity traceEntity;
    private final Logger logger;
    private final List<String> arguments;

    /**
     * Constructs a trace context with a custom text formatter, target instance, and
     * method name.
     *
     * @param textFormatter the text formatter
     * @param instance      the source instance
     * @param methodName    the executing method name
     */
    protected TraceContext(TextFormatter textFormatter, Object instance, String methodName) {
        this.textFormatter = textFormatter != null ? textFormatter : TextFormatter.builder().build();
        this.arguments = new ArrayList<>();

        Builder builder = Entity.builder()
                .type(EntityType.CONTEXT)
                .attribute("method", methodName)
                .attribute("class", instance.getClass().getSimpleName())
                .attribute("fullClass", instance.getClass().getName());
        if (instance instanceof GameProvider gameProvider && gameProvider.game() != null) {
            builder.attribute("game", gameProvider.game().id());
        }
        if (instance instanceof IdProvider idProvider) {
            builder.attribute("this", idProvider.id());
        }
        if (instance instanceof LoggerProvider loggerProvider) {
            this.logger = loggerProvider.logger();
        } else {
            // probably something I want to get rid of
            this.logger = Logger.getLogger(instance.getClass().getName());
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
        this(gameProvider != null && gameProvider.game() != null ? gameProvider.game().textFormatter() : null,
                gameProvider, methodName);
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
            arguments.add(name);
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
     * Asserts that a value is non-null, throwing an
     * {@link EngineInvalidArgumentException}
     * if null.
     *
     * @param value   the value to check
     * @param message the error message template
     * @return this trace context
     * @throws EngineInvalidArgumentException if {@code value} is null
     */
    public TraceContext requireNonNull(Object value, String message) {
        if (value == null) {
            throw invalidArgument()
                    .message(format(PREFIX + message))
                    .build();
        }
        return this;
    }

    /**
     * Asserts that a condition is true, throwing an
     * {@link EngineInvalidArgumentException}
     * if false.
     *
     * @param predicate the condition supplier
     * @param message   the error message template
     * @return this trace context
     * @throws EngineInvalidArgumentException if the predicate evaluates to {@code false}
     */
    public TraceContext require(Supplier<Boolean> predicate, String message) {
        if (!predicate.get()) {
            throw invalidArgument()
                    .message(format(PREFIX + message))
                    .build();
        }
        return this;
    }

    /**
     * Logs an {@link Level#INFO} message formatted with the trace prefix.
     *
     * @param message the message template
     * @return this trace context
     */
    public TraceContext info(String message) {
        return log(Level.INFO, message);
    }

    /**
     * Logs a debug ({@link Level#FINE}) message formatted with the trace prefix.
     *
     * @param message the message template
     * @return this trace context
     */
    public TraceContext debug(String message) {
        return log(Level.FINE, message);
    }

    /**
     * Logs a {@link Level#FINE} message formatted with the trace prefix.
     *
     * @param message the message template
     * @return this trace context
     */
    public TraceContext fine(String message) {
        return log(Level.FINE, message);
    }

    /**
     * Logs a {@link Level#FINER} message formatted with the trace prefix.
     *
     * @param message the message template
     * @return this trace context
     */
    public TraceContext finer(String message) {
        return log(Level.FINER, message);
    }

    /**
     * Logs a {@link Level#FINEST} message formatted with the trace prefix.
     *
     * @param message the message template
     * @return this trace context
     */
    public TraceContext finest(String message) {
        return log(Level.FINEST, message);
    }

    /**
     * Logs a {@link Level#WARNING} message formatted with the trace prefix.
     *
     * @param message the message template
     * @return this trace context
     */
    public TraceContext warning(String message) {
        return log(Level.WARNING, message);
    }

    /**
     * Logs a {@link Level#SEVERE} error message formatted with the trace prefix.
     *
     * @param message the message template
     * @return this trace context
     */
    public TraceContext error(String message) {
        return log(Level.SEVERE, message);
    }

    /**
     * Logs a message at the specified level formatted with the trace prefix.
     *
     * @param level   the logging level
     * @param message the message template
     * @return this trace context
     */
    public TraceContext log(Level level, String message) {
        logger.log(level, format(PREFIX + message));
        return this;
    }

    /**
     * Logs method entry with recorded arguments at {@link Level#FINER}.
     *
     * @return this trace context
     */
    public TraceContext enter() {
        logger.log(Level.FINER, format(PREFIX + arguments()));
        return this;
    }

    /**
     * Logs void method exit at {@link Level#FINER}.
     */
    public void leave() {
        logger.log(Level.FINER, format(PREFIX + "void"));
    }

    /**
     * Logs method exit along with its return value at {@link Level#FINER}.
     *
     * @param <T>    the return value type
     * @param result the return value
     * @return the unchanged {@code result}
     */
    public <T> T leave(T result) {
        logger.log(Level.FINER, format(PREFIX + result));
        return result;
    }

    /**
     * Creates a new builder for constructing an
     * {@link EngineInvalidArgumentException}.
     *
     * @return an exception builder
     */
    public EngineInvalidArgumentException.Builder invalidArgument() {
        return exception(EngineInvalidArgumentException::builder);
    }

    /**
     * Creates a new builder for constructing an
     * {@link EngineInvalidArgumentException} with
     * a formatted message.
     *
     * @param message the error message template
     * @return an exception builder
     */
    public EngineInvalidArgumentException.Builder invalidArgument(String message) {
        return invalidArgument().message(format(PREFIX + message));
    }

    /**
     * Creates a new builder for constructing an
     * {@link EngineNoSuchElementException}.
     *
     * @return an exception builder
     */
    public EngineNoSuchElementException.Builder noSuchElement() {
        return exception(EngineNoSuchElementException::builder);
    }

    /**
     * Creates a new builder for constructing an
     * {@link EngineNoSuchElementException} with a formatted message.
     *
     * @param message the error message template
     * @return an exception builder
     */
    public EngineNoSuchElementException.Builder noSuchElement(String message) {
        return noSuchElement().message(format(PREFIX + message));
    }

    /**
     * Creates a new builder for constructing an
     * {@link EngineSerializationException}.
     *
     * @return an exception builder
     */
    public EngineSerializationException.Builder serialization() {
        return exception(EngineSerializationException::builder);
    }

    /**
     * Creates a new builder for constructing an
     * {@link EngineSerializationException} with a formatted message.
     *
     * @param message the error message template
     * @return an exception builder
     */
    public EngineSerializationException.Builder serialization(String message) {
        return serialization().message(format(PREFIX + message));
    }

    /**
     * Creates a new exception builder of the specified type bound to this trace
     * context.
     *
     * @param <T>             the exception type
     * @param <U>             the builder type
     * @param builderFunction the factory function producing the builder
     * @return the bound exception builder
     */
    public <T extends EngineException, U extends EngineException.Builder<T>> U exception(
            Function<TraceContext, U> builderFunction) {
        return builderFunction.apply(this);
    }

    /**
     * Formats the recorded argument templates for method entry tracing.
     *
     * @return the formatted argument template list enclosed in parentheses
     */
    protected String arguments() {
        return arguments.stream()
                .map(arg -> String.format("%s='${%s}'", arg, arg))
                .collect(Collectors.joining(",", "(", ")"));
    }
}
