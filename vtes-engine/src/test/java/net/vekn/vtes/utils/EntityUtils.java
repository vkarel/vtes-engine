package net.vekn.vtes.utils;

import java.util.UUID;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.Attributes;

public class EntityUtils {
    public static Entity createTestGame() {
        UUID id = UUID.randomUUID();
        return createTestGame(id);
    }

    public static Entity createTestGame(UUID id) {
        return Entity.builder()
                .id(id)
                .type(EntityType.GAME)
                .attribute(Attributes.ROUND, "0")
                .attribute(Attributes.OWNER, id.toString())
                .attribute(Attributes.CONTROLLER, id.toString())
                .build();
    }

    public static Entity player(String name, UUID gameId) {
        return player(name, gameId, UUID.randomUUID());
    }

    public static Entity player(String name, UUID gameId, UUID externalId) {
        return Entity.builder()
                .type(EntityType.PLAYER)
                .attribute(Attributes.PLAYER_NAME, name)
                .attribute(Attributes.PLAYER_EXTERNAL_ID, externalId.toString())
                .attribute(Attributes.OWNER, gameId.toString())
                .attribute(Attributes.CONTROLLER, gameId.toString())
                .build();
    }

    public static Entity player(String name) {
        return player(name, UUID.randomUUID());
    }

    public static Entity card(String id, Region region) {
        return card(id, region, UUID.randomUUID());
    }

    public static Entity card(String id, Region region, UUID ownerId) {
        return Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, id)
                .attribute(Attributes.REGION, region.name())
                .attribute(Attributes.OWNER, ownerId.toString())
                .attribute(Attributes.CONTROLLER, ownerId.toString())
                .build();
    }

    public static Entity card(String id, Region region, UUID ownerId, UUID controllerId) {
        return Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, id)
                .attribute(Attributes.REGION, region.name())
                .attribute(Attributes.OWNER, ownerId.toString())
                .attribute(Attributes.CONTROLLER, controllerId.toString())
                .build();
    }
}
