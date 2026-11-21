package net.vekn.vtes.exceptions;

/**
 * Exception thrown when an argument passed to an engine operation or state
 * transition is invalid.
 */
public class EngineInvalidArgumentException extends EngineException {

    /**
     * Constructs a new engine invalid argument exception with a message and cause.
     *
     * @param message the detail message
     * @param cause   the root cause
     */
    public EngineInvalidArgumentException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new builder for constructing an
     * {@link EngineInvalidArgumentException}.
     *
     * @param traceContext the trace context
     * @return a new builder
     */
    public static Builder builder(TraceContext traceContext) {
        return new Builder(traceContext);
    }

    /**
     * Builder for constructing {@link EngineInvalidArgumentException} instances.
     */
    public static class Builder extends EngineException.Builder<EngineInvalidArgumentException> {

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

        @Override
        public EngineInvalidArgumentException build() {
            return new EngineInvalidArgumentException(message(), cause());
        }
    }
}
