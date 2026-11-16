package net.vekn.vtes.cards;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.View;

public final class CardBuilder {
    private final Map<String, String> attributes = new LinkedHashMap<>();
    private final List<String> gameActionIds = new ArrayList<>();
    private final List<AttributeEffect> attributeEffects = new ArrayList<>();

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

    public CardBuilder sect(Sect sect) {
        return withSect(sect);
    }

    public CardBuilder withTitle(Title title) {
        attributes.put(Card.TITLE, title.toString());
        return this;
    }

    public CardBuilder title(Title title) {
        return withTitle(title);
    }

    public CardBuilder withCity(String city) {
        attributes.put(Card.CITY, city);
        return this;
    }

    public CardBuilder city(String city) {
        return withCity(city);
    }

    public CardBuilder withGroup(int group) {
        attributes.put(Card.GROUP, Integer.toString(group));
        return this;
    }

    public CardBuilder withGroup(String group) {
        attributes.put(Card.GROUP, group);
        return this;
    }

    public CardBuilder group(int group) {
        return withGroup(group);
    }

    public CardBuilder group(String group) {
        return withGroup(group);
    }

    public CardBuilder withStrength(int strength) {
        attributes.put(Card.STRENGTH, Integer.toString(strength));
        return this;
    }

    public CardBuilder strength(int strength) {
        return withStrength(strength);
    }

    public CardBuilder withBleed(int bleed) {
        attributes.put(Card.BLEED, Integer.toString(bleed));
        return this;
    }

    public CardBuilder bleed(int bleed) {
        return withBleed(bleed);
    }

    public CardBuilder withCapacity(int capacity) {
        attributes.put(Card.CAPACITY, Integer.toString(capacity));
        return this;
    }

    public CardBuilder capacity(int capacity) {
        return withCapacity(capacity);
    }

    public CardBuilder withLife(int life) {
        attributes.put(Card.LIFE, Integer.toString(life));
        return this;
    }

    public CardBuilder life(int life) {
        return withLife(life);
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

    public CardBuilder disciplines(String disciplines) {
        return withDisciplines(disciplines);
    }

    public CardBuilder withDisciplines(List<DisciplineHelper.DisciplineEntry> disciplines) {
        if (disciplines != null) {
            disciplines.forEach(entry -> withDiscipline(entry.discipline(), entry.level()));
        }
        return this;
    }

    public CardBuilder withBloodCost(int cost) {
        attributes.put(Card.BLOOD_COST, Integer.toString(cost));
        return this;
    }

    public CardBuilder withBloodCost(String cost) {
        attributes.put(Card.BLOOD_COST, cost);
        return this;
    }

    public CardBuilder bloodCost(int cost) {
        return withBloodCost(cost);
    }

    public CardBuilder bloodCost(String cost) {
        return withBloodCost(cost);
    }

    public CardBuilder withPoolCost(int cost) {
        attributes.put(Card.POOL_COST, Integer.toString(cost));
        return this;
    }

    public CardBuilder withPoolCost(String cost) {
        attributes.put(Card.POOL_COST, cost);
        return this;
    }

    public CardBuilder poolCost(int cost) {
        return withPoolCost(cost);
    }

    public CardBuilder poolCost(String cost) {
        return withPoolCost(cost);
    }

    public CardBuilder withConvictionCost(int cost) {
        attributes.put(Card.CONVICTION_COST, Integer.toString(cost));
        return this;
    }

    public CardBuilder withConvictionCost(String cost) {
        attributes.put(Card.CONVICTION_COST, cost);
        return this;
    }

    public CardBuilder convictionCost(int cost) {
        return withConvictionCost(cost);
    }

    public CardBuilder convictionCost(String cost) {
        return withConvictionCost(cost);
    }

    public CardBuilder withBurnOption(boolean burnOption) {
        attributes.put(Card.BURN_OPTION, Boolean.toString(burnOption));
        return this;
    }

    public CardBuilder burnOption() {
        return withBurnOption(true);
    }

    public CardBuilder burnOption(boolean burnOption) {
        return withBurnOption(burnOption);
    }

    public CardBuilder withBanned(boolean banned) {
        attributes.put(Card.BANNED, Boolean.toString(banned));
        return this;
    }

    public CardBuilder banned() {
        return withBanned(true);
    }

    public CardBuilder banned(boolean banned) {
        return withBanned(banned);
    }

    public CardBuilder withGameAction(String gameAction) {
        this.gameActionIds.add(gameAction);
        return this;
    }

    public CardBuilder withAttributeEffect(AttributeEffect effect) {
        Objects.requireNonNull(effect, "effect is null");
        this.attributeEffects.add(effect);
        return this;
    }

    public CardBuilder attributeEffect(AttributeEffect effect) {
        return withAttributeEffect(effect);
    }

    public CardBuilder withAttributeEffect(String attribute, int delta) {
        return withAttributeEffect(attribute, delta, null);
    }

    public CardBuilder withAttributeEffect(String attribute, int delta, Predicate<View> condition) {
        String cardName = attributes.get(Card.NAME);
        String desc = (delta >= 0 ? "+" + delta : String.valueOf(delta)) + " " + attribute +
                (cardName != null ? " from " + cardName : "");
        return withAttributeEffect(NumericAttributeEffect.delta(attribute, delta, desc, condition));
    }

    public CardBuilder attributeEffect(String attribute, int delta) {
        return withAttributeEffect(attribute, delta);
    }

    public CardBuilder attributeEffect(String attribute, int delta, Predicate<View> condition) {
        return withAttributeEffect(attribute, delta, condition);
    }

    public <E extends Enum<E>> CardBuilder withAttributeEffect(String attribute, E enumValue) {
        return withAttributeEffect(attribute, enumValue, null);
    }

    public <E extends Enum<E>> CardBuilder withAttributeEffect(String attribute, E enumValue, Predicate<View> condition) {
        String cardName = attributes.get(Card.NAME);
        String desc = attribute + " set to " + enumValue +
                (cardName != null ? " by " + cardName : "");
        return withAttributeEffect(EnumAttributeEffect.set(attribute, enumValue, desc, condition));
    }

    public <E extends Enum<E>> CardBuilder attributeEffect(String attribute, E enumValue) {
        return withAttributeEffect(attribute, enumValue);
    }

    public <E extends Enum<E>> CardBuilder attributeEffect(String attribute, E enumValue, Predicate<View> condition) {
        return withAttributeEffect(attribute, enumValue, condition);
    }

    public CardBuilder withUnique(boolean unique) {
        this.attributes.put(Card.UNIQUE, String.valueOf(unique));
        return this;
    }

    public CardBuilder unique(boolean unique) {
        return withUnique(unique);
    }

    public CardBuilder unique() {
        return withUnique(true);
    }

    public CardBuilder nonUnique() {
        return withUnique(false);
    }

    public Card build() {
        return new CardImpl(attributes, gameActionIds, attributeEffects);
    }
}
