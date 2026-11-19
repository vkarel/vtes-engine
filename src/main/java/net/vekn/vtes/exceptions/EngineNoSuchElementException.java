package net.vekn.vtes.exceptions;

/**
 * Exception thrown when a requested element, entity, or view cannot be found in the engine.
 */
public class EngineNoSuchElementException extends EngineException {

    /**
     * Constructs a new engine no-such-element exception with no detail message or cause.
     */
    public EngineNoSuchElementException() {
    }

    /**
     * Constructs a new engine no-such-element exception with a detail message.
     *
     * @param message the detail message
     */
    public EngineNoSuchElementException(String message) {
        super(message);
    }

    /**
     * Constructs a new engine no-such-element exception with a message and cause.
     *
     * @param message the detail message
     * @param cause   the root cause
     */
    public EngineNoSuchElementException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new builder for constructing an {@link EngineNoSuchElementException}.
     *
     * @param traceContext the trace context
     * @return a new builder
     */
    public static Builder builder(TraceContext traceContext) {
        return new Builder(traceContext);
    }

    /**
     * Builder for constructing {@link EngineNoSuchElementException} instances.
     */
    public static class Builder extends EngineException.Builder<EngineNoSuchElementException> {

        /**
         * Constructs a builder bound to the given trace context.
         *
         * @param traceContext the trace context
         */
        public Builder(TraceContext traceContext) {
            super(traceContext);
        }

        /**
         * Sets the exception detail message.
         *
         * @param message the detail message
         * @return this builder
         */
        @Override
        public Builder message(String message) {
            super.message(message);
            return this;
        }

        /**
         * Sets the root cause of the exception.
         *
         * @param cause the root cause
         * @return this builder
         */
        @Override
        public Builder cause(Throwable cause) {
            super.cause(cause);
            return this;
        }

        /**
         * Builds the {@link EngineNoSuchElementException} instance.
         *
         * @return the constructed exception
         */
        @Override
        public EngineNoSuchElementException build() {
            return new EngineNoSuchElementException(message(), cause());
        }
    }
}
