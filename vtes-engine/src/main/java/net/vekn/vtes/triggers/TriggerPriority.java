package net.vekn.vtes.triggers;

/**
 * Ordering stage for simultaneous triggers firing at the same {@link TriggerContext}.
 * <p>
 * {@link #BEFORE_STANDARD} triggers always execute before {@link #STANDARD} built-in engine
 * triggers (for example, recording pre-unlock state such as {@code Club Zombie}), and
 * {@link #AFTER_STANDARD} triggers (the default for card-defined triggers) execute afterward
 * in VTES active-Methuselah turn order.
 */
public enum TriggerPriority {
    /**
     * Runs before built-in engine triggers (e.g. pre-unlock state checks).
     */
    BEFORE_STANDARD,
    /**
     * Built-in engine triggers (e.g. standard unlock step).
     */
    STANDARD,
    /**
     * Default stage for card-defined triggers; runs after built-in engine triggers.
     */
    AFTER_STANDARD
}
