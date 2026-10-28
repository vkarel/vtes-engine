package net.vekn.vtes.cards;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;

final class CardBuilder {
    private final Map<String, String> attributes = new LinkedHashMap<>();

    public static CardBuilder create() {
        return new CardBuilder();
    }

    public static CardBuilder create(String id) {
        return new CardBuilder().withId(id);
    }

    public CardBuilder withId(String id) {
        attributes.put(Card.ID, id);
        return this;
    }

    public CardBuilder id(String id) {
        return withId(id);
    }

    public CardBuilder withName(String name) {
        attributes.put(Card.NAME, name);
        return this;
    }

    public CardBuilder name(String name) {
        return withName(name);
    }

    public CardBuilder withType(String type) {
        attributes.put(Card.TYPE, type);
        return this;
    }

    public CardBuilder type(String type) {
        return withType(type);
    }

    public CardBuilder withClan(Clan clan) {
        attributes.put(Card.CLAN, clan.toString());
        return this;
    }

    public CardBuilder withClan(String clan) {
        attributes.put(Card.CLAN, clan);
        return this;
    }

    public CardBuilder clan(Clan clan) {
        return withClan(clan);
    }

    public CardBuilder clan(String clan) {
        return withClan(clan);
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

    public CardBuilder withDiscipline(String discipline, DisciplineLevel level) {
        attributes.put(discipline, level.toString());
        return this;
    }

    public CardBuilder withDisciplines(String disciplines) {
        if (disciplines != null && !disciplines.isBlank()) {
            DisciplineHelper.parse(disciplines).forEach(entry -> withDiscipline(entry.discipline(), entry.level()));
        }
        return this;
    }

    public CardBuilder withDisciplines(List<DisciplineHelper.DisciplineEntry> disciplines) {
        if (disciplines != null) {
            disciplines.forEach(entry -> withDiscipline(entry.discipline(), entry.level()));
        }
        return this;
    }

    public Card build() {
        return new CardImpl(attributes);
    }
}
