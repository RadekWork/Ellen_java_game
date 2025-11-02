package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import java.util.Arrays;
import java.util.List;

public class ActionSequence<A extends Actor> extends AbstractAction<A> {
    private final List<AbstractAction<A>> actions;
    private int index = 0;

    @SafeVarargs
    public ActionSequence(AbstractAction<A>... acts) {
        actions = Arrays.asList(acts);
    }

    @Override
    public void execute(float deltaTime) {
        if (index < actions.size()) {
            AbstractAction<A> current = actions.get(index);
            if (!current.isDone()) {
                current.execute(deltaTime);
            }
            if (current.isDone()) index++;
        } else {
            setDone(true);
        }
    }
}
