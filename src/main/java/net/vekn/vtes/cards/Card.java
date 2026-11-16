package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.model.AttributeEffectProvider;
import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.GameActionProvider;

public interface Card extends AttributeProvider, GameActionProvider, AttributeEffectProvider {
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
    String UNIQUE = "unique";

    String id();

    String name();

    default boolean isBanned() {
        return Boolean.parseBoolean(get(BANNED));
    }

    default boolean isCrypt() {
        String type = get(TYPE);
        return "Vampire".equals(type) || "Imbued".equals(type) || get(GROUP) != null;
    }

    default boolean isUnique() {
        String uniqueAttr = get(UNIQUE);
        if (uniqueAttr != null) {
            return Boolean.parseBoolean(uniqueAttr);
        }
        return isCrypt();
    }

    @Override
    default List<AttributeEffect> attributeEffects() {
        return List.of();
    }
}
