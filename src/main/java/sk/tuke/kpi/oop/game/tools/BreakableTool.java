package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.oop.game.items.Usable;

// Abstraktna trieda pre nastroje s obmedzenym poctom pouziti
public abstract class BreakableTool<A extends Actor> extends AbstractActor implements Usable<A> {

    private int remainingUses;
    // Tato premenna nie je pouzita, ale je deklarovana
    private Disposable disposable;

    public BreakableTool(int remainingUses) {
        this.remainingUses = remainingUses;
    }

    public int getRemainingUses() {
        return remainingUses;
    }

    @Override
    public void useWith(A actor) {
        // Znizi pocet zostavajucich pouziti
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

    // Abstraktna metoda, musi byt implementovana podtriedami
    @Override
    public abstract Class<A> getUsingActorClass();

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Ziadna specificka akcia pre BreakableTool
    }
}
