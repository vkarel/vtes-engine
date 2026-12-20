package net.vekn.vtes.enums;

import java.util.Objects;

/**
 * Automatic expiration boundary for self-describing temporary entity markers stored in
 * {@link net.vekn.vtes.model.Entity} attributes.
 * <p>
 * Each lifetime carries a unique key prefix ({@code "tmp:<scope>:"}) so that
 * {@link net.vekn.vtes.views.MarkerLifetimes} can sweep and clear expired markers generically
 * at each phase, action, or combat boundary without maintaining centralized marker lists.
 */
public enum MarkerLifetime {

    /**
     * Cleared across all entities when the current minion action ends.
     */
    ACTION_END("tmp:action:"),

    /**
     * Cleared across all entities when the current combat ends.
     */
    COMBAT_END("tmp:combat:"),

    /**
     * Cleared on the unlocking Methuselah and their controlled entities at the start of their unlock phase.
     */
    UNLOCK_PHASE_BEGIN_CONTROLLER("tmp:unlock_ctrl:"),

    /**
     * Cleared across all entities at the start of any Methuselah's unlock phase.
     */
    UNLOCK_PHASE_BEGIN_GLOBAL("tmp:unlock:"),

    /**
     * Cleared across all entities at the end of the unlock phase.
     */
    UNLOCK_PHASE_END("tmp:unlock_end:"),

    /**
     * Cleared on the active Methuselah and their controlled entities at the end of the master phase.
     */
    MASTER_PHASE_END("tmp:master_end:"),

    /**
     * Cleared on the active Methuselah and their controlled entities at the end of the discard phase.
     */
    DISCARD_PHASE_END_ACTIVE("tmp:eot_active:"),

    /**
     * Cleared on entities owned by the active Methuselah at the end of the discard phase.
     */
    DISCARD_PHASE_END_OWNER("tmp:eot_owner:"),

    /**
     * Cleared across all entities at the end of the discard phase.
     */
    DISCARD_PHASE_END_GLOBAL("tmp:eot:");

    private final String prefix;

    MarkerLifetime(String prefix) {
        this.prefix = prefix;
    }

    /**
     * Returns the serialized entity attribute key prefix for this lifetime.
     *
     * @return non-empty key prefix ending with {@code ':'}
     */
    public String prefix() {
        return prefix;
    }

    /**
     * Builds the full serialized entity attribute key for a temporary marker with this lifetime.
     *
     * @param name base marker name, must not be null or blank
     * @return prefixed attribute key (e.g. {@code "tmp:eot:marcelPoolReady"})
     */
    public String key(String name) {
        Objects.requireNonNull(name, "Marker name is null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Marker name must not be blank");
        }
        return prefix + name;
    }
}
