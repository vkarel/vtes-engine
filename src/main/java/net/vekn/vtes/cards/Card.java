package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.GameActionProvider;
import net.vekn.vtes.model.AttributeProvider;

public interface Card extends AttributeProvider {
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

    String id();

    String name();

    default List<GameActionProvider> actionProviders() {
        return List.of();
    }
}
