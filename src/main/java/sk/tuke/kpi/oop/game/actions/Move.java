package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.actions.Action; // Import Action interface
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.gamelib.Scene;

public class Move<T extends Movable> implements Action<T> { // Implement Action directly

    private Direction direction;
    private float duration;
    private float timeElapsed;
    private boolean isDone;
    private boolean started;
    private T actor; // Manually manage actor reference
    private static final float EPS = 1e-5f;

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

        if (actor == null) { // Check if actor is assigned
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
            }
        } else {
            actor.setPosition(newX, newY);
        }

        // If duration is zero or effectively zero, finish after a single execution
        if (duration <= EPS) {
            actor.stoppedMoving();
            isDone = true;
            return;
        }

        // For non-zero duration use epsilon comparison
        if (timeElapsed + EPS >= duration) {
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
        actor = null; // Reset actor reference as well
    }

    @Override
    public T getActor() { // Implement getActor
        return actor;
    }

    @Override
    public void setActor(T actor) { // Implement setActor
        this.actor = actor;
    }

    public void stop() {
        if (!isDone) {
            if (actor != null) {
                actor.stoppedMoving();
            }
            isDone = true;
        }
    }
}
