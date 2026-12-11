package net.vekn.vtes.cards;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.triggers.TriggerDefinition;

/**
 * In-memory repository implementing {@link Cards} backed by a map.
 */
public class CardsRepository implements Cards {
    private final Map<String, Card> cards;

    /**
     * Constructs a repository with a map of card definitions.
     *
     * @param cards the cards map
     */
    public CardsRepository(Map<String, Card> cards) {
        this.cards = cards;
    }

    @Override
    public Card byId(String id) {
        if (cards.containsKey(id)) {
            return cards.get(id);
        }
        throw new NoSuchElementException(String.format("Card '%s' not defined", id));
    }

    @Override
    public Collection<Card> all() {
        return cards.values();
    }

    @Override
    public List<GameActionDefinition> gameActionDefinitions() {
        return cards.values().stream()
                .flatMap(card -> card.definedGameActions().stream())
                .toList();
    }

    @Override
    public List<ActionDefinition> actionDefinitions() {
        return cards.values().stream()
                .flatMap(card -> card.definedActionDefinitions().stream())
                .toList();
    }

    @Override
    public List<ActionEffectDefinition> actionEffectDefinitions() {
        return cards.values().stream()
                .flatMap(card -> card.definedActionEffectDefinitions().stream())
                .toList();
    }

    @Override
    public List<ReferendumDefinition> referendumDefinitions() {
        return cards.values().stream()
                .flatMap(card -> card.definedReferendumDefinitions().stream())
                .toList();
    }

    @Override
    public List<CombatEffectDefinition> combatEffectDefinitions() {
        return cards.values().stream()
                .flatMap(card -> card.definedCombatEffectDefinitions().stream())
                .toList();
    }

    @Override
    public List<TriggerDefinition> triggerDefinitions() {
        return cards.values().stream()
                .flatMap(card -> card.definedTriggers().stream())
                .toList();
    }
}
