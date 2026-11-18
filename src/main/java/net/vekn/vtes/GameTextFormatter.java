package net.vekn.vtes;

import net.vekn.vtes.utils.TextFormatter;

class GameTextFormatter {
    private GameTextFormatter() {
    }

    static TextFormatter create(Game game) {
        return TextFormatter.builder()
                .linkResolver(game::getEntity)
                .build();
    }
}
