package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.actions.Action;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
// import sk.tuke.kpi.gamelib.Scene; // Removed unused import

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

        getActor().setPosition(originalX + direction.getDx() * getActor().getSpeed(), originalY + direction.getDy() * getActor().getSpeed());

        if (getActor().getScene() != null && getActor().getScene().getMap().intersectsWithWall(getActor())) {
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
