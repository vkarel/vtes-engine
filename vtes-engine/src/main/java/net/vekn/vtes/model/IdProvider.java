package net.vekn.vtes.model;

import java.util.UUID;

/**
 * Interface for domain objects that expose a unique identifier.
 */
public interface IdProvider {

    /**
     * Returns the unique identifier of this object.
     *
     * @return the UUID
     */
    UUID id();
}
