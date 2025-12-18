package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Movable;

// Memento, ktore uklada stav Movable herca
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

    // Obnovi herca do ulozeneho stavu
    public void restore() {
        if (animation != null) animation.play();
    }

    // Vrati herca, ktoremu toto memento patri
    public Movable getActor() {
        return actor;
    }
}
