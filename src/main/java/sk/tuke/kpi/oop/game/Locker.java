package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.tools.Usable;
import sk.tuke.kpi.oop.game.tools.Hammer; // Example item to drop

public class Locker extends AbstractActor implements Usable<Actor> {

    private boolean used = false;

    public Locker() {
        // Using "switch.png" as a placeholder for the missing "locker.png"
        setAnimation(new Animation("sprites/switch.png"));
    }

    @Override
    public void useWith(Actor actor) {
        if (!used) {
            used = true;
            Scene scene = getScene();
            if (scene != null) {
                // Drop a Hammer when used
                Hammer hammer = new Hammer();
                scene.addActor(hammer, getPosX(), getPosY());
            }
        }
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }
}
