package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.Cooler;

public class CoolerAction extends AbstractAction<Cooler> {
    @Override
    public void execute(float deltaTime) {
        Cooler cooler = getActor();
        if (cooler != null) cooler.coolReactor();
    }
}
