package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import java.util.function.Consumer;

public class InvokeAction<A extends Actor> extends AbstractAction<A> {
    private final Consumer<A> job;

    public InvokeAction(Consumer<A> job) {
        this.job = job;
    }

    @Override
    public void execute(float deltaTime) {
        A actor = getActor();
        if (actor != null) job.accept(actor);
    }
}
