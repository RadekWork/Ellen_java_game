package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.characters.Alive; // Corrected import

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
        // Aplikuje offset rotácie, ak je sprite náboja horizontálny pri 0 rotácii.
        // Gamelib: 0 stupňov je hore, kladné hodnoty otáčajú v smere hodinových ručičiek.
        // Ak je bullet.png horizontálny (smeruje doprava) pri 0 rotácii,
        // potom pre smer HORE (0 stupňov pohybu) potrebujeme otočiť o -90 stupňov.
        float rotationOffset = -90f;
        getAnimation().setRotation(direction.getAngle() + rotationOffset);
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
