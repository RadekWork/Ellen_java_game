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
    private boolean hasCollided = false;

    public Bullet() {
        setAnimation(new Animation("sprites/bullet.png", 16, 16));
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
    public void collidedWithWall() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
    }

    public void update() {
        if (hasCollided) return;

        Scene scene = getScene();
        if (scene == null) return;

        for (Actor actor : scene.getActors()) {
            if (actor instanceof Alive && this.intersects(actor)) {
                ((Alive) actor).getHealth().drain(15);
                hasCollided = true;
                scene.removeActor(this);
                return;
            }
        }
    }
}
