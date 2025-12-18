package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.tools.Hammer;

// Trieda reprezentujuca skrinku
public class Locker extends AbstractActor implements Usable<Actor> {

    private boolean used = false;

    public Locker() {
        // Pouziva "switch.png" ako zastupny sprite
        setAnimation(new Animation("sprites/switch.png"));
    }

    @Override
    public void useWith(Actor actor) {
        // Skrinka sa da pouzit len raz
        if (!used) {
            used = true;
            Scene scene = getScene();
            if (scene != null) {
                // Pridanie kladiva do sceny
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
