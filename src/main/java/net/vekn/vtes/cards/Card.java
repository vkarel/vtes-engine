package net.vekn.vtes.cards;

public interface Card {
    String ID = "id";
    String NAME = "name";
    String TYPE = "type";
    String CLAN = "clan";
    String SECT = "sect";
    String TITLE = "title";
    String CITY = "city";
    String GROUP = "group";
    String STRENGTH = "strength";
    String BLEED = "bleed";
    String CAPACITY = "capacity";
    String LIFE = "life";

    String id();

    String name();

    String get(String key);
}
