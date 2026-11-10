package net.vekn.vtes.cards;

import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.GameActionProvider;

public interface Card extends AttributeProvider, GameActionProvider {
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
    String BLOOD_COST = "bloodCost";
    String POOL_COST = "poolCost";
    String CONVICTION_COST = "convictionCost";
    String BURN_OPTION = "burnOption";
    String BANNED = "banned";

    String id();

    String name();

    default boolean isBanned() {
        return Boolean.parseBoolean(get(BANNED));
    }

    default boolean isCrypt() {
        String type = get(TYPE);
        return "Vampire".equals(type) || "Imbued".equals(type) || get(GROUP) != null;
    }
}
