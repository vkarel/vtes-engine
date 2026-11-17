package net.vekn.vtes.cards;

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
}
