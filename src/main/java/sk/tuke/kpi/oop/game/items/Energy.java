package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Alive; // Corrected import to top-level package
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.oop.game.items.Usable; // Corrected import

public class Energy extends AbstractCollectible implements Usable<Alive> {

    public Energy() {
        super("Energy");
        setAnimation(new Animation("sprites/energy.png"));
    }

    @Override
    public void useWith(Alive actor) {
        if (actor != null && actor.getHealth().getValue() < 100) {
            actor.getHealth().restore();
            getScene().removeActor(this);
        }
    }

    @Override
    public Class<Alive> getUsingActorClass() {
        return Alive.class;
    }
}
