package net.vekn.vtes;

import net.vekn.vtes.model.Entity;

import java.util.Collection;
import java.util.stream.Stream;

/**
 * Provider interface for accessing the collection of game entities.
 */
public interface EntitiesProvider {
    /**
     * Returns an unmodifiable collection of all entities in the game.
     *
     * @return collection of all entities
     */
    Collection<Entity> entities();

    /**
     * Returns a sequential stream over all entities in the game.
     *
     * @return stream of entities
     */
    Stream<Entity> stream();
}
