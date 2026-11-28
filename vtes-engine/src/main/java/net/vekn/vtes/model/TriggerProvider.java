package net.vekn.vtes.model;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import net.vekn.vtes.Game;
import net.vekn.vtes.triggers.TriggerDefinition;

/**
 * Provider interface for objects (such as cards) that declare reactive triggers registered
 * when entering uncontested play.
 */
public interface TriggerProvider {

    /**
     * Returns the list of trigger definition identifiers declared by this provider.
     *
     * @return list of trigger definition IDs
     */
    default List<String> triggerIds() {
        return List.of();
    }

    /**
     * Returns any inline {@link TriggerDefinition} instances declared directly on this provider.
     *
     * @return unmodifiable list of inline trigger definitions
     */
    default List<TriggerDefinition> definedTriggers() {
        return List.of();
    }

    /**
     * Resolves and returns a stream of {@link TriggerDefinition} instances for this object within
     * the specified game, looking up repository definitions first and falling back to inline
     * {@link #definedTriggers()}.
     *
     * @param game the game context used to resolve trigger definitions
     * @return stream of resolved trigger definitions
     */
    default Stream<TriggerDefinition> triggers(Game game) {
        return triggerIds().stream()
                .map(id -> findTrigger(game, id))
                .flatMap(Optional::stream);
    }

    private Optional<TriggerDefinition> findTrigger(Game game, String triggerId) {
        if (triggerId == null) {
            return Optional.empty();
        }
        Optional<TriggerDefinition> fromRepo = (game != null && game.triggerDefinitions() != null)
                ? game.triggerDefinitions().findById(triggerId)
                : Optional.empty();
        if (fromRepo.isPresent()) {
            return fromRepo;
        }
        return definedTriggers().stream()
                .filter(def -> triggerId.equals(def.id()))
                .findFirst();
    }
}
