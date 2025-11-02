package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Actor;

public class WaitAction<A extends Actor> extends AbstractAction<A> {
    private final float duration;
    private float elapsed = 0;

    public WaitAction(float duration) { this.duration = duration; }

    @Override
    public void execute(float deltaTime) {
        elapsed += deltaTime;
        if (elapsed >= duration) setDone(true);
    }
}
