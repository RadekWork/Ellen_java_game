package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import java.util.function.BooleanSupplier;

public class WhenAction<A extends Actor> extends AbstractAction<A> {
    private final BooleanSupplier condition;
    private final AbstractAction<A> action;
    private boolean triggered = false;

    public WhenAction(BooleanSupplier condition, AbstractAction<A> action) {
        this.condition = condition;
        this.action   = action;
    }

    @Override
    public void execute(float deltaTime) {
        if (!triggered && condition.getAsBoolean()) {
            triggered = true;
            action.scheduleFor(getActor());
            setDone(true);
        }
    }
}
