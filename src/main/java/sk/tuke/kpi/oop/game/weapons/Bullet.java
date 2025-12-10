package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.characters.Alive;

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
        // Apply a 90-degree offset if the bullet sprite is horizontal at 0 rotation
        // and we want 0 degrees to be "up" for movement.
        // Gamelib: 0 degrees is up, positive values rotate clockwise.
        // If bullet.png is horizontal (pointing right) at 0 rotation,
        // then to point UP (0 degrees movement), we need to rotate it -90 degrees (or 270 degrees).
        // To point RIGHT (90 degrees movement), we need to rotate it 0 degrees.
        // So, the offset is (movement_angle - 90).
        float rotationOffset = -90f; // Assuming bullet.png is horizontal (right) at 0 rotation
        getAnimation().setRotation(direction.getAngle() + rotationOffset);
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

    public void update(float deltaTime) {
        Scene scene = getScene();
        if (scene != null) {
            for (Actor actor : scene.getActors()) {
                if (actor instanceof Alive && actor != this && intersects(actor)) {
                    ((Alive) actor).getHealth().drain(15);
                    scene.removeActor(this);
                    return;
                }
            }
        }
    }
}
