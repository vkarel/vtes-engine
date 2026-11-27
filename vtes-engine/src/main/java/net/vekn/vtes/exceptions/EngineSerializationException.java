package net.vekn.vtes.exceptions;

/**
 * Exception thrown when serializing or deserializing game state to or from JSON fails.
 */
public class EngineSerializationException extends EngineException {

    /**
     * Constructs a new engine serialization exception with no detail message or cause.
     */
    public EngineSerializationException() {
    }

    /**
     * Constructs a new engine serialization exception with a detail message.
     *
     * @param message the detail message
     */
    public EngineSerializationException(String message) {
        super(message);
    }

    /**
     * Constructs a new engine serialization exception with a message and cause.
     *
     * @param message the detail message
     * @param cause   the root cause
     */
    public EngineSerializationException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new builder for constructing an {@link EngineSerializationException}.
     *
     * @param traceContext the trace context
     * @return a new builder
     */
    public static Builder builder(TraceContext traceContext) {
        return new Builder(traceContext);
    }

    /**
     * Builder for constructing {@link EngineSerializationException} instances.
     */
    public static class Builder extends EngineException.Builder<EngineSerializationException> {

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
         * Builds the {@link EngineSerializationException} instance.
         *
         * @return the constructed exception
         */
        @Override
        public EngineSerializationException build() {
            return new EngineSerializationException(message(), cause());
        }
    }
}
