package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Collectible;

public class Drop extends AbstractAction<Keeper> {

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

        Collectible itemToDrop = keeper.getBackpack().peek();
        if (itemToDrop != null) {
            keeper.getBackpack().remove(itemToDrop);
            scene.addActor(itemToDrop, keeper.getPosX(), keeper.getPosY());
        }
        setDone(true);
    }

    @Override
    public void reset() {
        // No state to reset for this one-shot action
    }
}
