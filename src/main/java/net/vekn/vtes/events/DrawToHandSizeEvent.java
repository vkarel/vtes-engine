package net.vekn.vtes.events;

public class DrawToHandSizeEvent implements GameEvent {

    @Override
    public void handle(GameEventHandler handler) {
        handler.handleDrawToHandSize(this);
    }
}
