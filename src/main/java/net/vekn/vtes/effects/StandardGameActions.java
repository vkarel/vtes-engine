package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.views.PlayerView;

public final class StandardGameActions {
    public static final String DRAW_CARD = "draw_card";

    private StandardGameActions() {
    }

    public static GameActionDefinition drawCard() {
        return GameActionDefinitionBuilder.create(DRAW_CARD)
                .name("Draw Card")
                .use()
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.drawCard();
                })
                .build();
    }

    public static GameActionDefinitions create() {
        return new GameActionDefinitionsRepository(List.of(drawCard()));
    }
}

