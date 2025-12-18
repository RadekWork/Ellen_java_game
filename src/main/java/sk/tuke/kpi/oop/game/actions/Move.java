package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.actions.Action;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.environment.Gem;
import sk.tuke.kpi.oop.game.weapons.Fireable; // Import Fireable to identify bullets

public class Move<A extends Movable> implements Action<A> {

    private A actor;
    private final Direction direction;
    private final float duration;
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
        this(direction, 0);
    }

    @Override
    public void execute(float deltaTime) {
        if (isDone()) {
            return;
        }

        if (getActor() == null) {
            setDone(true);
            return;
        }

        if (!started) {
            getActor().startedMoving(direction);
            started = true;
        }

        timeElapsed += deltaTime;

        int originalX = getActor().getPosX();
        int originalY = getActor().getPosY();

        // Calculate potential new position
        int newX = originalX + direction.getDx() * getActor().getSpeed();
        int newY = originalY + direction.getDy() * getActor().getSpeed();

        // Temporarily set position to check for collisions
        getActor().setPosition(newX, newY);

        boolean collisionDetected = false;

        // Check for map wall collisions
        if (getActor().getScene() != null && getActor().getScene().getMap().intersectsWithWall(getActor())) {
            collisionDetected = true;
        } else {
            // FIXED: Only check for Gem collisions if actor is NOT a bullet
            // Bullets should be able to pass through Gems so they can hit them
            if (getActor().getScene() != null && !(getActor() instanceof Fireable)) {
                // Check for collisions with other actors (specifically Gems)
                for (sk.tuke.kpi.gamelib.Actor otherActor : getActor().getScene().getActors()) {
                    // Ensure we don't check collision with self
                    if (otherActor == getActor()) {
                        continue;
                    }

                    // Check if the otherActor is a Gem and if it intersects with the current actor
                    if (otherActor instanceof Gem && getActor().intersects(otherActor)) {
                        collisionDetected = true;
                        break; // Found a blocking Gem, no need to check further
                    }
                }
            }
        }

        if (collisionDetected) {
            // Revert position if collision detected
            getActor().setPosition(originalX, originalY);
            getActor().collidedWithWall();
        }

        // Ak je trvanie 0, akcia by mala byť hotová po prvom vykonaní.
        if (duration == 0) {
            stop();
            return;
        }

        // Pre akcie s trvaním, zastavíme, keď uplynie čas.
        if (timeElapsed >= duration) {
            stop();
        }
    }

    @Override
    public boolean isDone() {
        return isDone;
    }

    private void setDone(boolean done) {
        this.isDone = done;
    }

    @Override
    public void reset() {
        timeElapsed = 0;
        isDone = false;
        started = false;
    }

    @Override
    public A getActor() {
        return actor;
    }

    @Override
    public void setActor(A actor) {
        this.actor = actor;
    }

    public void stop() {
        if (!isDone()) {
            if (getActor() != null) {
                getActor().stoppedMoving();
            }
            setDone(true);
        }
    }
}
