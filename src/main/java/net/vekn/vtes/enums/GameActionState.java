package net.vekn.vtes.enums;

/**
 * Lifecycle states of an instantiated game action.
 */
public enum GameActionState {
    /**
     * Action is freshly created and awaiting initialization.
     */
    INITIALIZING,

    /**
     * Action is actively collecting required arguments from players.
     */
    GATHERING_ARGUMENTS,

    /**
     * All required arguments have been provided; action is ready to resolve or evaluate.
     */
    READY,

    /**
     * Action has successfully resolved.
     */
    RESOLVED,

    /**
     * Action has been cancelled or aborted.
     */
    CANCELLED
}
