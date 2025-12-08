package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.gamelib.Scene;

public class Move<T extends Movable> extends AbstractAction<T> {

    private Direction direction;
    private float duration;
    private float timeElapsed;
    private boolean isDone;
    private boolean started;

    public Move(Direction direction, float duration) {
        this.direction = direction;
        this.duration = duration;
        this.timeElapsed = 0;
        this.isDone = false;
        this.started = false;
    }

    public Move(Direction direction) {
        this(direction, 0); // For single step movement
    }

    @Override
    public void execute(float deltaTime) {
        if (isDone) {
            return;
        }

        T actor = getActor();
        if (actor == null) {
            isDone = true;
            return;
        }

        if (!started) {
            actor.startedMoving(direction);
            started = true;
        }

        timeElapsed += deltaTime;

        int dx = direction.getDx();
        int dy = direction.getDy();
        int speed = actor.getSpeed();

        int newX = actor.getPosX() + dx * speed;
        int newY = actor.getPosY() + dy * speed;

        Scene scene = actor.getScene();
        if (scene != null) {
            int originalX = actor.getPosX();
            int originalY = actor.getPosY();
            actor.setPosition(newX, newY);

            if (scene.getMap().intersectsWithWall(actor)) {
                actor.setPosition(originalX, originalY); // Revert position
                actor.collidedWithWall();
                // Don't stop the entire Move action, just this frame's movement
            }
        } else {
            actor.setPosition(newX, newY);
        }

        if (duration > 0 && timeElapsed >= duration) {
            actor.stoppedMoving();
            isDone = true;
        }
    }

    @Override
    public boolean isDone() {
        return isDone;
    }

    @Override
    public void reset() {
        timeElapsed = 0;
        isDone = false;
        started = false;
    }

    public void stop() {
        if (!isDone) {
            T actor = getActor();
            if (actor != null) {
                actor.stoppedMoving();
            }
            isDone = true;
        }
    }
}
