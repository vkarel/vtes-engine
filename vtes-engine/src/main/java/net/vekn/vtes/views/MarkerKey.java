package net.vekn.vtes.views;

import java.util.Objects;

import net.vekn.vtes.enums.MarkerLifetime;

/**
 * Typed key for a temporary entity attribute whose automatic expiration boundary is encoded
 * directly in its serialized attribute name via {@link MarkerLifetime}.
 *
 * @param name     base marker name (non-blank)
 * @param lifetime expiration boundary determining when {@link MarkerLifetimes} clears the marker
 */
public record MarkerKey(String name, MarkerLifetime lifetime) {

    /**
     * Validates non-null, non-blank arguments.
     */
    public MarkerKey {
        Objects.requireNonNull(name, "Marker name is null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Marker name must not be blank");
        }
        Objects.requireNonNull(lifetime, "MarkerLifetime is null");
    }

    /**
     * Returns the full serialized {@link net.vekn.vtes.model.Entity} attribute key carrying the
     * lifetime prefix.
     *
     * @return prefixed attribute key
     */
    public String attributeKey() {
        return lifetime.key(name);
    }

    /**
     * Creates a marker key that expires when the current minion action ends.
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#ACTION_END}
     */
    public static MarkerKey untilActionEnd(String name) {
        return new MarkerKey(name, MarkerLifetime.ACTION_END);
    }

    /**
     * Creates a marker key that expires when the current combat ends.
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#COMBAT_END}
     */
    public static MarkerKey untilCombatEnd(String name) {
        return new MarkerKey(name, MarkerLifetime.COMBAT_END);
    }

    /**
     * Creates a marker key that expires at the start of its controller's next unlock phase.
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#UNLOCK_PHASE_BEGIN_CONTROLLER}
     */
    public static MarkerKey untilControllerUnlock(String name) {
        return new MarkerKey(name, MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER);
    }

    /**
     * Creates a marker key that expires at the start of the next unlock phase (any Methuselah).
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#UNLOCK_PHASE_BEGIN_GLOBAL}
     */
    public static MarkerKey untilNextUnlock(String name) {
        return new MarkerKey(name, MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL);
    }

    /**
     * Creates a marker key that expires at the end of the current unlock phase.
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#UNLOCK_PHASE_END}
     */
    public static MarkerKey untilUnlockPhaseEnd(String name) {
        return new MarkerKey(name, MarkerLifetime.UNLOCK_PHASE_END);
    }

    /**
     * Creates a marker key that expires at the end of the active Methuselah's master phase.
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#MASTER_PHASE_END}
     */
    public static MarkerKey untilMasterPhaseEnd(String name) {
        return new MarkerKey(name, MarkerLifetime.MASTER_PHASE_END);
    }

    /**
     * Creates a marker key that expires on the active Methuselah and their controlled entities at
     * the end of the discard phase.
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#DISCARD_PHASE_END_ACTIVE}
     */
    public static MarkerKey untilActiveTurnEnd(String name) {
        return new MarkerKey(name, MarkerLifetime.DISCARD_PHASE_END_ACTIVE);
    }

    /**
     * Creates a marker key that expires on entities owned by the active Methuselah at the end of
     * the discard phase.
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#DISCARD_PHASE_END_OWNER}
     */
    public static MarkerKey untilOwnerTurnEnd(String name) {
        return new MarkerKey(name, MarkerLifetime.DISCARD_PHASE_END_OWNER);
    }

    /**
     * Creates a marker key that expires across all entities at the end of the current turn
     * (discard phase end).
     *
     * @param name base marker name
     * @return marker key with {@link MarkerLifetime#DISCARD_PHASE_END_GLOBAL}
     */
    public static MarkerKey untilTurnEnd(String name) {
        return new MarkerKey(name, MarkerLifetime.DISCARD_PHASE_END_GLOBAL);
    }
}
