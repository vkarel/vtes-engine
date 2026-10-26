package net.vekn.vtes.cards;

import java.util.Map;

import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.TitleUniqueness;
import net.vekn.vtes.utils.StringUtils;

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

    @Override
    public String toString() {
        return String.format("%s [" + StringUtils.mapToString(attributes) + "]", name());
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
}
