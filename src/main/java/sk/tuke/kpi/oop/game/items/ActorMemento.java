package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Movable;

/**
 * Memento class that stores the state of a Movable actor.
 * Used by StasysBomb to freeze and restore actors.
 */
public class ActorMemento {
    private final Movable actor;
    private final Animation animation;

    public ActorMemento(Movable actor) {
        this.actor = actor;
        this.animation = actor.getAnimation();
        if (this.animation != null) {
            this.animation.pause();
        }
    }

    /**
     * Restores the actor to its saved state.
     */
    public void restore() {
        if (animation != null) animation.play();
    }

    /**
     * Gets the actor this memento belongs to.
     */
    public Movable getActor() {
        return actor;
    }
}
