package sk.tuke.kpi.oop.game.environment;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.items.StasysBomb;
import sk.tuke.kpi.oop.game.items.Medkit;

/**
 * Drops random items from destroyed gems.
 *
 * Drop rates:
 * - 25% nothing
 * - 40% Medkit (health restore)
 * - 35% Stasys Bomb (freeze)
 */
public class RandomDropStrategy implements GemDropStrategy {
    private static final int ITEM_OFFSET = 8; // Center 16x16 items in 32x32 tiles.

    @Override
    public void dropItems(Gem gem, Scene scene) {
        int random = (int)(Math.random() * 100);

        if (random < 25) {
            // 25% - Nothing drops
        } else if (random < 60) {
            // 40% - Medkit
            Medkit medkit = new Medkit();
            scene.addActor(medkit, gem.getPosX() + ITEM_OFFSET, gem.getPosY() + ITEM_OFFSET);
            System.out.println("  → Medkit dropped!");
        } else {
            // 40% - Stasys Bomb
            StasysBomb bomb = new StasysBomb();
            scene.addActor(bomb, gem.getPosX() + ITEM_OFFSET, gem.getPosY() + ITEM_OFFSET);
            System.out.println("  → Stasys Bomb dropped!");
        }
    }
}
