package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.actions.Action;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.environment.Gem;
// Import Fireable na identifikaciu nabojov
import sk.tuke.kpi.oop.game.weapons.Fireable;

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

        // Vypocet potencialnej novej pozicie
        int newX = originalX + direction.getDx() * getActor().getSpeed();
        int newY = originalY + direction.getDy() * getActor().getSpeed();

        // Docasne nastavenie pozicie na kontrolu kolizii
        getActor().setPosition(newX, newY);

        boolean collisionDetected = false;

        // Kontrola kolizii so stenami mapy
        if (getActor().getScene() != null && getActor().getScene().getMap().intersectsWithWall(getActor())) {
            collisionDetected = true;
        } else {
            // Kontrola kolizii s Gem iba ak herec nie je naboj
            if (getActor().getScene() != null && !(getActor() instanceof Fireable)) {
                // Kontrola kolizii s inymi hercami (konkretne Gem)
                for (sk.tuke.kpi.gamelib.Actor otherActor : getActor().getScene().getActors()) {
                    // Zabezpecenie, ze nekontrolujeme koliziu so sebou samym
                    if (otherActor == getActor()) {
                        continue;
                    }

                    // Kontrola, ci je otherActor Gem a ci sa pretina s aktualnym hercom
                    if (otherActor instanceof Gem && getActor().intersects(otherActor)) {
                        collisionDetected = true;
                        // Nasli sme blokujuci Gem, nie je potrebne dalej kontrolovat
                        break;
                    }
                }
            }
        }

        if (collisionDetected) {
            // Vratenie pozicie, ak bola zistena kolizia
            getActor().setPosition(originalX, originalY);
            getActor().collidedWithWall();
        }

        // Ak je trvanie 0, akcia by mala byt hotova po prvom vykonani
        if (duration == 0) {
            stop();
            return;
        }

        // Pre akcie s trvanim, zastavime, ked uplynie cas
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
