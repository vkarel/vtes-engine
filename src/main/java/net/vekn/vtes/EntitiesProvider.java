package net.vekn.vtes;

import java.util.Collection;
import java.util.stream.Stream;

import net.vekn.vtes.model.Entity;

public interface EntitiesProvider {
    Collection<Entity> entities();

    Stream<Entity> stream();
}
