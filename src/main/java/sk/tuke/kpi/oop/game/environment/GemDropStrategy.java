package sk.tuke.kpi.oop.game.environment;

import sk.tuke.kpi.gamelib.Scene;

/**
 * Strategy interface for determining what items drop when a Gem is destroyed.
 */
public interface GemDropStrategy {
    /**
     * Drops items at the gem's position when destroyed.
     *
     * @param gem The gem that was destroyed
     * @param scene The scene to add dropped items to
     */
    void dropItems(Gem gem, Scene scene);
}
