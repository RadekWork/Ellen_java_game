package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.items.Usable; // Corrected import
import sk.tuke.kpi.oop.game.tools.Hammer; // Example item to drop

/**
 * Trieda reprezentujúca skrinku, ktorá po použití "vypustí" kladivo.
 */
public class Locker extends AbstractActor implements Usable<Actor> {

    private boolean used = false;

    public Locker() {
        // Používa "switch.png" ako zástupný sprite pre chýbajúci "locker.png".
        setAnimation(new Animation("sprites/switch.png"));
    }

    @Override
    public void useWith(Actor actor) {
        // Skrinka sa dá použiť len raz.
        if (!used) {
            used = true;
            Scene scene = getScene();
            if (scene != null) {
                // Pri použití skrinky sa do scény pridá kladivo na rovnakej pozícii.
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
