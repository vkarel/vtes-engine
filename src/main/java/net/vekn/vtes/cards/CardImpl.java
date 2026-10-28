package net.vekn.vtes.cards;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.TitleUniqueness;
import net.vekn.vtes.utils.Conversions;

class CardImpl implements Card {
    private final Map<String, String> attributes;

    CardImpl(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    @Override
    public String id() {
        return attributes.get(Card.ID);
    }

    @Override
    public String name() {
        return attributes.get(Card.NAME);
    }

    @Override
    public String get(String key) {
        return attributes.get(key);
    }

    public int capacity() {
        return Conversions.toInteger(get(Card.CAPACITY));
    }

    @Override
    public String toString() {
        return "\"" + name() + "\" [" + id() + "] { " + titleString() + capacity() + "," + disciplineString() + " }";
    }

    private String titleString() {
        String titleAttr = get(Card.TITLE);
        if (titleAttr != null) {
            Title title = Title.valueOf(titleAttr);
            if (title.getUniqueness() == TitleUniqueness.PER_CITY)
                return title.getName() + " of " + get(Card.CITY);
            return title.getName();
        }
        return "";
    }

    private String disciplineString() {
        return DisciplineHelper.toDisciplineString(gatherDisciplines());
    }

    private Map<String, DisciplineLevel> gatherDisciplines() {
        Map<String, DisciplineLevel> disciplines = new LinkedHashMap<>();
        for (String discipline : Disciplines.ALL) {
            String value = get(discipline);
            if (value != null) {
                try {
                    DisciplineLevel level = DisciplineLevel.valueOf(value.toUpperCase(Locale.ROOT));
                    disciplines.put(discipline, level);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return disciplines;
    }
}
