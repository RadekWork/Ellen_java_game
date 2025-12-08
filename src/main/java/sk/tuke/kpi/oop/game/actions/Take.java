package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.messages.Topic;

import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Collectible;

public class Take extends AbstractAction<Keeper> {

    public static final Topic<String> ITEM_TAKEN = Topic.create("item taken", String.class);

    @Override
    public void execute(float deltaTime) {
        Keeper keeper = getActor();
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
                scene.getMessageBus().publish(ITEM_TAKEN, itemToTake.getClass().getSimpleName() + " taken by " + keeper.getClass().getSimpleName());
            } catch (IllegalStateException e) {
                scene.getGame().getOverlay().drawText(e.getMessage(), 10, scene.getGame().getWindowSetup().getHeight() - 100).showFor(2);
            }
        }
        setDone(true);
    }

    @Override
    public void reset() {
        // No state to reset for this one-shot action
    }
}
