package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.oop.game.Usable;


public abstract class BreakableTool<A extends Actor> extends AbstractActor implements Usable<A> {

    private int remainingUses;

    protected BreakableTool(int uses) {
        this.remainingUses = uses;
    }

    public int getRemainingUses() {
        return remainingUses;
    }

    protected boolean consumeUse() {
        if (remainingUses <= 0) return false;
        remainingUses--;
        return true;
    }

    @Override
    public void useWith(A actor) {
        if (!consumeUse()) return;               // no-op if already spent
        if (remainingUses == 0) {                // auto-remove on last use
            Scene sc = getScene();
            if (sc != null) sc.removeActor(this);
        }
    }
}
