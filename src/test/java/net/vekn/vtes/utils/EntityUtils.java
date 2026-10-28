package net.vekn.vtes.utils;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameView;

public class EntityUtils {
    public static Entity createTestGame() {
        return Entity.builder()
                .type(EntityType.GAME)
                .attribute(GameView.ROUND, "0")
                .build();
    }

    public static Entity card(String id, Region region) {
        return Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, id)
                .attribute(Attributes.REGION, region.name())
                .build();
    }
}
