package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.characters.Alive;

/**
 * Trieda reprezentujúca vystrelený náboj.
 */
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
        // Gamelib: 0 degrees is UP, positive values rotate CLOCKWISE.
        // Assuming bullet.png is drawn facing RIGHT at 0 rotation.
        // The rotation values are directly taken from the Direction.getAngle()
        // which has been adjusted to match the visual output.
        // Based on the new Direction.getAngle() values:
        // NORTH (0 movement) -> 0 degrees (sprite needs to rotate 270)
        // EAST (270 movement) -> 270 degrees (sprite needs to rotate 0)
        // SOUTH (180 movement) -> 180 degrees (sprite needs to rotate 90)
        // WEST (90 movement) -> 90 degrees (sprite needs to rotate 180)
        // This means the bullet rotation should be:
        // NORTH: 270
        // EAST: 0
        // SOUTH: 90
        // WEST: 180
        // This is exactly the same as the getAngle() values if we assume bullet.png is drawn facing RIGHT at 0 rotation.
        // So, we can use direction.getAngle() directly.
        getAnimation().setRotation(direction.getAngle());
    }

    @Override
    public void stoppedMoving() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this); // Odstráni náboj zo scény, keď sa zastaví.
        }
    }

    @Override
    public void collidedWithWall() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this); // Odstráni náboj zo scény pri kolízii so stenou.
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Pohyb náboja bude naplánovaný akciou Fire.
    }

    public void update(float deltaTime) {
        Scene scene = getScene();
        if (scene != null) {
            for (Actor actor : scene.getActors()) {
                // Ak sa náboj pretína s Alive aktérom (ktorý nie je samotný náboj).
                if (actor instanceof Alive && actor != this && intersects(actor)) {
                    ((Alive) actor).getHealth().drain(15); // Zníži zdravie aktéra.
                    scene.removeActor(this); // Odstráni náboj zo scény.
                    return; // Ukončí cyklus, náboj už neexistuje.
                }
            }
        }
    }
}
