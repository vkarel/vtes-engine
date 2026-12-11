package net.vekn.vtes.cards;

import java.util.Collection;
import java.util.List;

import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.triggers.TriggerDefinition;

/**
 * Registry interface for retrieving card definitions by ID.
 */
public interface Cards {

    /**
     * Looks up a card definition by its identifier.
     *
     * @param id card id
     * @return the card definition
     */
    Card byId(String id);

    /**
     * Returns all card definitions registered in this repository.
     *
     * @return collection of all registered cards
     */
    default Collection<Card> all() {
        return List.of();
    }

    /**
     * Returns all {@link GameActionDefinition} instances declared directly by
     * cards stored in this repository.
     *
     * @return list of card-defined game action definitions
     */
    default List<GameActionDefinition> gameActionDefinitions() {
        return List.of();
    }

    /**
     * Returns all {@link ActionDefinition} instances declared directly by
     * cards stored in this repository.
     *
     * @return list of card-defined ongoing action definitions
     */
    default List<ActionDefinition> actionDefinitions() {
        return List.of();
    }

    /**
     * Returns all {@link ActionEffectDefinition} instances declared directly by
     * cards stored in this repository.
     *
     * @return list of card-defined action effect definitions
     */
    default List<ActionEffectDefinition> actionEffectDefinitions() {
        return List.of();
    }

    /**
     * Returns all {@link ReferendumDefinition} instances declared directly by
     * cards stored in this repository.
     *
     * @return list of card-defined referendum definitions
     */
    default List<ReferendumDefinition> referendumDefinitions() {
        return List.of();
    }

    /**
     * Returns all {@link CombatEffectDefinition} instances declared directly by
     * cards stored in this repository.
     *
     * @return list of card-defined combat effect definitions
     */
    default List<CombatEffectDefinition> combatEffectDefinitions() {
        return List.of();
    }

    /**
     * Returns all {@link TriggerDefinition} instances declared directly by
     * cards stored in this repository.
     *
     * @return list of card-defined trigger definitions
     */
    default List<TriggerDefinition> triggerDefinitions() {
        return List.of();
    }
}
