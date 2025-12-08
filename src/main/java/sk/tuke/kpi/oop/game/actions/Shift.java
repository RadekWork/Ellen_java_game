package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;

import sk.tuke.kpi.oop.game.Keeper;

public class Shift extends AbstractAction<Keeper> {

    @Override
    public void execute(float deltaTime) {
        Keeper keeper = getActor();
        if (keeper == null) {
            setDone(true);
            return;
        }

        keeper.getBackpack().shift();
        setDone(true);
    }

    @Override
    public void reset() {
        // No state to reset for this one-shot action
    }
}
