package net.vekn.vtes.cards;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.TitleUniqueness;
import net.vekn.vtes.utils.Conversions;

class CardImpl implements Card {
    private final Map<String, String> attributes;
    private final List<String> gameActionIds;
    private final List<AttributeEffect> attributeEffects;

    CardImpl(Map<String, String> attributes, List<String> gameActionIds) {
        this(attributes, gameActionIds, List.of());
    }

    CardImpl(Map<String, String> attributes, List<String> gameActionIds, List<AttributeEffect> attributeEffects) {
        this.attributes = Map.copyOf(attributes);
        this.gameActionIds = gameActionIds != null ? List.copyOf(gameActionIds) : List.of();
        this.attributeEffects = attributeEffects != null ? List.copyOf(attributeEffects) : List.of();
    }

    @Override
    public List<AttributeEffect> attributeEffects() {
        return attributeEffects;
    }

    @Override
    public List<String> gameActionIds() {
        return gameActionIds;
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

    public String bloodCost() {
        return get(Card.BLOOD_COST);
    }

    public String poolCost() {
        return get(Card.POOL_COST);
    }

    public String convictionCost() {
        return get(Card.CONVICTION_COST);
    }

    public boolean burnOption() {
        return Boolean.parseBoolean(get(Card.BURN_OPTION));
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
