package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.views.PlayerView;

/**
 * Factory and registry of standard game actions defined by the VTES rules engine.
 */
public final class StandardGameActions {
    /**
     * Standard game action identifier for drawing a card from the library.
     */
    public static final String DRAW_CARD = "draw_card";

    private StandardGameActions() {
    }

    /**
     * Creates the definition for the standard draw card game action.
     *
     * @return the {@link GameActionDefinition} for drawing a card
     */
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

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game actions.
     *
     * @return the initialized standard game actions repository
     */
    public static GameActionDefinitions create() {
        return new GameActionDefinitionsRepository(List.of(drawCard()));
    }
}

