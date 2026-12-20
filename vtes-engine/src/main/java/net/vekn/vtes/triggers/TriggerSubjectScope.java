package net.vekn.vtes.triggers;

/**
 * Determines which entity becomes {@code trigger.subjectId()} when an in-play card registers
 * a {@link TriggerDefinition}.
 */
public enum TriggerSubjectScope {
    /**
     * The source card entity itself.
     */
    SELF,
    /**
     * The controlling player entity of the source card.
     */
    CONTROLLER,
    /**
     * The host permanent or minion entity to which the source card is attached.
     */
    ATTACHED_HOST,
    /**
     * The controlling player of the host permanent or minion to which the source card is attached.
     */
    ATTACHED_HOST_CONTROLLER
}
