package net.vekn.vtes.protocol;

/**
 * Well-known WebSocket control frame {@code type} constants exchanged between clients and
 * {@code vtes-frontend} alongside polymorphic engine game messages.
 */
public final class WsFrameTypes {
    /**
     * Client-to-frontend frame requesting initial sync / subscription to a game.
     */
    public static final String SUBSCRIBE_GAME = "SUBSCRIBE_GAME";

    /**
     * Client-to-frontend frame detaching from a game subscription.
     */
    public static final String UNSUBSCRIBE_GAME = "UNSUBSCRIBE_GAME";

    /**
     * Client-to-frontend keepalive ping frame.
     */
    public static final String PING = "PING";

    /**
     * Frontend-to-client keepalive pong frame.
     */
    public static final String PONG = "PONG";

    /**
     * Frontend-to-client structured error frame.
     */
    public static final String ERROR = "ERROR";

    private WsFrameTypes() {
    }
}
