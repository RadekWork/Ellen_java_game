package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.messages.Topic;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.characters.Alive;

/**
 * Trieda reprezentujúca vystrelený náboj.
 */
public class Bullet extends AbstractActor implements Movable, Fireable {

    public static final Topic<Bullet> BULLET_SHOT = new Topic<>("bullet shot", Bullet.class);
    private static final int SPEED = 4;
    private Disposable subscription;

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
    public void stoppedMoving() {
        // No action needed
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
        subscription = scene.getMessageBus().subscribe(BULLET_SHOT, this::handleCollision);
    }

    private void handleCollision(Bullet bullet) {
        if (bullet != this) return;

        Scene scene = getScene();
        if (scene == null) return;

        for (Actor actor : scene.getActors()) {
            if (actor instanceof Alive && this.intersects(actor)) {
                ((Alive) actor).getHealth().drain(15);
                scene.removeActor(this);
                return;
            }
        }
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (subscription != null) {
            subscription.dispose();
        }
    }
}
