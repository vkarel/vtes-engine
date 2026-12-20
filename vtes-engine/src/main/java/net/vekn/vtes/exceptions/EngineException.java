package net.vekn.vtes.exceptions;

/**
 * Base abstract exception for domain rules engine errors.
 */
public abstract class EngineException extends RuntimeException {

    /**
     * Constructs a new engine exception with no detail message.
     */
    public EngineException() {
    }

    /**
     * Constructs a new engine exception with the specified detail message.
     *
     * @param message the detail message
     */
    public EngineException(String message) {
        super(message);
    }

    /**
     * Constructs a new engine exception with the specified cause.
     *
     * @param cause the root cause
     */
    public EngineException(Throwable cause) {
        super(cause);
    }

    /**
     * Constructs a new engine exception with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the root cause
     */
    public EngineException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Abstract builder for constructing {@link EngineException} instances with a {@link TraceContext}.
     *
     * @param <T> the concrete exception type
     */
    protected abstract static class Builder<T extends EngineException> {
        private final TraceContext traceContext;
        private String message;
        private Throwable cause;

        /**
         * Constructs a new builder bound to the given trace context.
         *
         * @param traceContext the trace context, must not be null
         */
        public Builder(TraceContext traceContext) {
            this.traceContext = traceContext;
        }

        /**
         * Returns the bound trace context.
         *
         * @return the trace context
         */
        protected TraceContext traceContext() {
            return traceContext;
        }

        /**
         * Returns the configured exception message.
         *
         * @return the message string
         */
        protected String message() {
            return message;
        }

        /**
         * Returns the configured exception cause.
         *
         * @return the throwable cause
         */
        protected Throwable cause() {
            return cause;
        }

        /**
         * Sets the exception message.
         *
         * @param message the detail message
         * @return this builder
         */
        public Builder<T> message(String message) {
            this.message = message;
            return this;
        }

        /**
         * Sets the exception cause.
         *
         * @param cause the root cause
         * @return this builder
         */
        public Builder<T> cause(Throwable cause) {
            this.cause = cause;
            return this;
        }

        /**
         * Builds the concrete {@link EngineException} instance.
         *
         * @return the constructed exception
         */
        public abstract T build();
    }
}
