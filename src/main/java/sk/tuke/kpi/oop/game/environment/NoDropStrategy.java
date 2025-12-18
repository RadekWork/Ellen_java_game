package sk.tuke.kpi.oop.game.environment;

import sk.tuke.kpi.gamelib.Scene;

public class NoDropStrategy implements GemDropStrategy {
    @Override
    public void dropItems(Gem gem, Scene scene) {
        // Drops nothing
    }
}
