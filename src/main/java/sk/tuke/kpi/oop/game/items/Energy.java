package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Alive;
import sk.tuke.kpi.oop.game.tools.Usable;
import sk.tuke.kpi.gamelib.Actor;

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
