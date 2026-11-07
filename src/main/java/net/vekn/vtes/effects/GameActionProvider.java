package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.View;

@FunctionalInterface
public interface GameActionProvider {
    List<GameActionDefinition> getActions(Game game, View sourceView);
}
