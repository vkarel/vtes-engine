package net.vekn.vtes.messages;

/**
 * Marker and contract interface for client-originated inbound {@link GameMessage}
 * instances dispatched into {@link GameMessageHandler}.
 */
public interface InboundGameMessage extends GameMessage {
    /**
     * Dispatches this inbound message to the appropriate handler method on
     * {@link GameMessageHandler}.
     *
     * @param handler the message handler
     */
    void handle(GameMessageHandler handler);

    /**
     * Base builder for constructing {@link InboundGameMessage} instances.
     *
     * @param <B> the self builder type
     */
    abstract class Builder<B extends Builder<B>> extends GameMessage.Builder<B> {
        /**
         * Protected default constructor for inbound message builder.
         */
        protected Builder() {
        }

        @Override
        public abstract InboundGameMessage build();
    }
}
