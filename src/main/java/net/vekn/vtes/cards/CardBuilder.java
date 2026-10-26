package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.Map;

import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;

final class CardBuilder {
    private final Map<String, String> attributes = new HashMap<>();

    public CardBuilder withId(String id) {
        attributes.put(Card.ID, id);
        return this;
    }

    public CardBuilder withName(String name) {
        attributes.put(Card.NAME, name);
        return this;
    }

    public CardBuilder withType(String type) {
        attributes.put(Card.TYPE, type);
        return this;
    }

    public CardBuilder withClan(Clan clan) {
        attributes.put(Card.CLAN, clan.toString());
        return this;
    }

    public CardBuilder withSect(Sect sect) {
        attributes.put(Card.SECT, sect.toString());
        return this;
    }

    public CardBuilder withTitle(Title title) {
        attributes.put(Card.TITLE, title.toString());
        return this;
    }

    public CardBuilder withCity(String city) {
        attributes.put(Card.CITY, city);
        return this;
    }

    public CardBuilder withGroup(int group) {
        attributes.put(Card.GROUP, Integer.toString(group));
        return this;
    }

    public CardBuilder withStrength(int strength) {
        attributes.put(Card.STRENGTH, Integer.toString(strength));
        return this;
    }

    public CardBuilder withBleed(int bleed) {
        attributes.put(Card.BLEED, Integer.toString(bleed));
        return this;
    }

    public CardBuilder withCapacity(int capacity) {
        attributes.put(Card.CAPACITY, Integer.toString(capacity));
        return this;
    }

    public CardBuilder withLife(int life) {
        attributes.put(Card.LIFE, Integer.toString(life));
        return this;
    }

    public Card build() {
        throw new UnsupportedOperationException("Not implemented");
    }
}
