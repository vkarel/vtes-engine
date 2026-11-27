package net.vekn.vtes.enums;

/**
 * Final outcome classification of a resolving minion action.
 */
public enum ActionOutcome {
    /**
     * Action proceeded unblocked to resolution without failing.
     */
    SUCCESSFUL,

    /**
     * Action was successfully blocked by a blocking minion.
     */
    BLOCKED,

    /**
     * Action failed to resolve unblocked (e.g. cancelled by a reaction or invalidated target).
     */
    FAILED
}
