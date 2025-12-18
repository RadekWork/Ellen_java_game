package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Collectible;

// Akcia na zdvihnutie predmetu do batohu
public class Take<K extends Keeper> extends AbstractAction<K> {

    public Take() {
        // Konstruktor
    }

    @Override
    public void execute(float deltaTime) {
        K keeper = getActor();
        if (keeper == null) {
            setDone(true);
            return;
        }

        Scene scene = keeper.getScene();
        if (scene == null) {
            setDone(true);
            return;
        }

        // Najde prvy Collectible predmet v scene
        Collectible itemToTake = scene.getActors().stream()
            .filter(keeper::intersects)
            .filter(actor -> actor instanceof Collectible)
            .map(actor -> (Collectible) actor)
            .findFirst()
            .orElse(null);

        if (itemToTake != null) {
            try {
                // Prida predmet do batohu
                keeper.getBackpack().add(itemToTake);
                // Odstrani predmet zo sceny
                scene.removeActor(itemToTake);
            } catch (IllegalStateException e) {
                // Ak je batoh plny, zobrazi spravu
                scene.getGame().getOverlay().drawText(e.getMessage(), 10, scene.getGame().getWindowSetup().getHeight() - 100).showFor(2);
            }
        }
        // Akcia je jednorazova
        setDone(true);
    }
}
