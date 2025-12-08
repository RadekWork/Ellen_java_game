package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.items.Collectible;
import sk.tuke.kpi.oop.game.Repairable; // Corrected import
import sk.tuke.kpi.gamelib.Actor;

public class Hammer extends BreakableTool<Repairable> implements Collectible {

    public Hammer() {
        super(1); // Initial uses for Hammer
        setAnimation(new Animation("sprites/hammer.png"));
    }

    @Override
    public void useWith(Repairable actor) {
        if (actor != null && actor.repair()) {
            super.useWith(actor); // Decrement remainingUses and remove if 0
        }
    }

    @Override
    public Class<Repairable> getUsingActorClass() {
        return Repairable.class;
    }
}
