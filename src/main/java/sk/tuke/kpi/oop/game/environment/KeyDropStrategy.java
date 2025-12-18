package sk.tuke.kpi.oop.game.environment;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.items.AccessCard;

public class KeyDropStrategy implements GemDropStrategy {
    private static final int ITEM_OFFSET = 8; // Assuming 16x16 items centered in 32x32 tiles

    @Override
    public void dropItems(Gem gem, Scene scene) {
        AccessCard key = new AccessCard();
        scene.addActor(key, gem.getPosX() + ITEM_OFFSET, gem.getPosY() + ITEM_OFFSET);
    }
}
