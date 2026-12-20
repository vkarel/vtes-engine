package net.vekn.vtes.client;

/**
 * Controls whether client state projection outputs the complete visible game state
 * or only entities and player summaries affected since the last {@code clearDirty()}.
 */
public enum ClientSerializationMode {
    /**
     * Complete viewer-scoped snapshot suitable for initial sync or player reconnect.
     */
    ALL,

    /**
     * Incremental update scoped to dirty entities, removed visible IDs, and affected projections.
     */
    DIRTY
}
