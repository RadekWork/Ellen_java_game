package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;

public abstract class BreakableTool<A extends Actor> extends AbstractActor implements Usable<A> {

    private int remainingUses;
    private Disposable disposable;

    public BreakableTool(int remainingUses) {
        this.remainingUses = remainingUses;
    }

    public int getRemainingUses() {
        return remainingUses;
    }

    @Override
    public void useWith(A actor) {
        if (remainingUses > 0) {
            remainingUses--;
            if (remainingUses == 0) {
                Scene scene = getScene();
                if (scene != null) {
                    scene.removeActor(this);
                }
            }
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // No specific action needed here for BreakableTool itself,
        // but subclasses might override this.
    }
}
