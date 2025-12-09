package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.oop.game.items.Usable; // Corrected import

/**
 * Abstraktná trieda pre nástroje, ktoré majú obmedzený počet použití.
 *
 * @param <A> Typ aktéra, s ktorým je nástroj kompatibilný.
 */
public abstract class BreakableTool<A extends Actor> extends AbstractActor implements Usable<A> {

    private int remainingUses;
    private Disposable disposable; // Táto premenná nie je použitá, ale je deklarovaná.

    public BreakableTool(int remainingUses) {
        this.remainingUses = remainingUses;
    }

    public int getRemainingUses() {
        return remainingUses;
    }

    @Override
    public void useWith(A actor) {
        // Zníži počet zostávajúcich použití. Ak klesne na 0, odstráni nástroj zo scény.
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
    public abstract Class<A> getUsingActorClass(); // Abstraktná metóda, musí byť implementovaná podtriedami.

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Žiadna špecifická akcia pre BreakableTool, podtriedy môžu prepísať.
    }
}
