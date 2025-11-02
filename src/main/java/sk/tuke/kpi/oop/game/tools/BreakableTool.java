package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.oop.game.Usable;

public abstract class BreakableTool<A extends Actor>
    extends AbstractActor
    implements Usable<A> {

    private int remainingUses;

    protected BreakableTool(int uses) {
        this.remainingUses = uses;
    }

    public int getRemainingUses() {
        return remainingUses;
    }

    /* common "break after use" logic – returns true if still usable */
    protected boolean consumeUse() {
        if (remainingUses <= 0) return false;
        remainingUses--;
        if (remainingUses == 0 && getScene() != null) {
            getScene().removeActor(this);
        }
        return true;
    }

    /* subclasses implement this – signature uses the bound type A */
    public abstract boolean useWith(A actor);
}
