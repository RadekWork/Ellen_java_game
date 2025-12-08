package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.items.Collectible;
import sk.tuke.kpi.oop.game.Repairable;

public class Mjolnir extends BreakableTool<Repairable> implements Collectible {

    public Mjolnir() {
        super(4); // Mjolnir lasts for 4 uses
        setAnimation(new Animation("sprites/hammer.png")); // Using the same sprite as hammer for now
    }

    @Override
    public void useWith(Repairable actor) {
        if (actor != null && actor.repair()) {
            super.useWith(actor);
        }
    }

    @Override
    public Class<Repairable> getUsingActorClass() {
        return Repairable.class;
    }
}
