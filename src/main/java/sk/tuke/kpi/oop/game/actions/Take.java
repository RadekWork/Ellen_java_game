package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.gamelib.Actor; // Import Actor

import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Collectible;

public class Take<K extends Keeper> extends AbstractAction<K> {

    public Take() {
        // constructor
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

        Collectible itemToTake = scene.getActors().stream()
            .filter(keeper::intersects)
            .filter(actor -> actor instanceof Collectible)
            .map(actor -> (Collectible) actor)
            .findFirst()
            .orElse(null);

        if (itemToTake != null) {
            try {
                keeper.getBackpack().add(itemToTake);
                scene.removeActor(itemToTake);
            } catch (IllegalStateException e) {
                scene.getGame().getOverlay().drawText(e.getMessage(), 10, scene.getGame().getWindowSetup().getHeight() - 100).showFor(2);
            }
        }
        setDone(true);
    }
}
