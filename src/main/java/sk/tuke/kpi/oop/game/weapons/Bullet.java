package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor; // Import Actor

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.Alive; // Corrected import to top-level package

public class Bullet extends AbstractActor implements Movable, Fireable {

    private static final int SPEED = 4;

    public Bullet() {
        setAnimation(new Animation("sprites/bullet.png", 16, 16, 0.1f));
    }

    @Override
    public int getSpeed() {
        return SPEED;
    }

    @Override
    public void startedMoving(Direction direction) {
        getAnimation().setRotation(direction.getAngle());
    }

    @Override
    public void stoppedMoving() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
        }
    }

    @Override
    public void collidedWithWall() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Bullet movement will be scheduled by the Fire action.
    }

    // Removed @Override annotation
    public void update(float deltaTime) {
        Scene scene = getScene();
        if (scene != null) {
            // Corrected: get all actors and then filter by type
            for (Actor actor : scene.getActors()) {
                if (actor instanceof Alive && actor != this && intersects(actor)) { // Don't hit itself
                    ((Alive) actor).getHealth().drain(15);
                    scene.removeActor(this);
                    return;
                }
            }
        }
    }
}
