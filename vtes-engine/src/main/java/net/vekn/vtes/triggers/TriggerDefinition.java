package net.vekn.vtes.triggers;

import java.util.Optional;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Phase;

/**
 * Static definition describing when a reactive trigger listens, its subject scope, and its effect.
 */
public interface TriggerDefinition {

    /**
     * Unique definition identifier.
     *
     * @return trigger definition ID
     */
    String id();

    /**
     * Human-readable name for logging and UI inspection.
     *
     * @return trigger display name
     */
    default String name() {
        return id();
    }

    /**
     * Engine firing point type listened to by this definition.
     *
     * @return trigger type
     */
    TriggerType type();

    /**
     * Optional turn phase filter required for {@link TriggerType#PHASE_BEGIN} /
     * {@link TriggerType#PHASE_END} triggers.
     *
     * @return optional phase filter
     */
    default Optional<Phase> phase() {
        return Optional.empty();
    }

    /**
     * When {@code true}, fires only if {@code context.subjectId()} equals {@code trigger.subjectId()}.
     * Set to {@code false} for table-wide cards (such as Smiling Jack) watching every Methuselah.
     *
     * @return {@code true} if subject matching is required; {@code false} to match any subject
     */
    default boolean matchSubject() {
        return true;
    }

    /**
     * Scope determining how {@code trigger.subjectId()} is resolved when an in-play card registers
     * this trigger.
     *
     * @return subject scope
     */
    default TriggerSubjectScope subjectScope() {
        return TriggerSubjectScope.CONTROLLER;
    }

    /**
     * Whether executing this trigger is optional (may require Methuselah confirmation in future UI).
     *
     * @return {@code true} if optional, {@code false} if mandatory
     */
    default boolean optional() {
        return false;
    }

    /**
     * Optional effect-level gate (e.g. {@code "inferior"} or {@code "superior"}) matched
     * case-insensitively against the source view's {@code Attributes.EFFECT_LEVEL} when entering play.
     *
     * @return optional required effect level
     */
    default Optional<String> effectLevel() {
        return Optional.empty();
    }

    /**
     * Live predicate evaluated both when matching triggers and immediately prior to executing the
     * queued trigger effect.
     *
     * @return condition predicate receiving {@code (game, trigger)}
     */
    default BiPredicate<Game, Trigger> condition() {
        return (game, trigger) -> true;
    }

    /**
     * Registration scope determining which region and contest states register this trigger.
     * Defaults to {@link TriggerRegistrationScope#UNCONTESTED_IN_PLAY}.
     *
     * @return trigger registration scope
     */
    default TriggerRegistrationScope registrationScope() {
        return TriggerRegistrationScope.UNCONTESTED_IN_PLAY;
    }

    /**
     * Execution priority stage relative to built-in engine triggers firing at the same context.
     *
     * @return trigger priority stage (defaults to {@link TriggerPriority#AFTER_STANDARD})
     */
    default TriggerPriority priority() {
        return TriggerPriority.AFTER_STANDARD;
    }

    /**
     * Trigger execution callback.
     *
     * @return trigger effect function
     */
    TriggerFunction effect();
}
