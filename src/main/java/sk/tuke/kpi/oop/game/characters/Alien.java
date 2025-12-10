package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.Actor;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;
import sk.tuke.kpi.oop.game.characters.Alive; // Corrected import
import sk.tuke.kpi.oop.game.characters.Enemy; // Corrected import

/**
 * Trieda reprezentujúca votrelca v hre.
 */
public class Alien extends AbstractActor implements Movable, Alive, Enemy {

    private Health health;
    private int speed = 1;
    private Disposable runningAction;
    private Behaviour<? super Alien> behaviour;

    /**
     * Vytvorí nového votrelca s predvoleným zdravím a náhodným pohybom.
     */
    public Alien() {
        this(100, new RandomlyMoving());
    }

    /**
     * Vytvorí nového votrelca s predvoleným zdravím a špecifikovaným správaním.
     *
     * @param behaviour Správanie votrelca.
     */
    public Alien(Behaviour<? super Alien> behaviour) {
        this(100, behaviour);
    }

    /**
     * Chránený konštruktor pre votrelca, umožňuje špecifikovať počiatočné zdravie a správanie.
     *
     * @param healthValue Počiatočná hodnota zdravia.
     * @param behaviour Správanie votrelca.
     */
    protected Alien(int healthValue, Behaviour<? super Alien> behaviour) {
        super("Alien");
        this.health = new Health(healthValue);
        this.behaviour = behaviour;

        // Nastaví animáciu votrelca hneď v konštruktore, aby nebola nikdy null.
        setAnimation(new Animation("sprites/alien.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
        getAnimation().stop(); // Počiatočne zastaví animáciu.

        // Zaregistruje callback, ktorý sa vykoná, keď zdravie klesne na 0.
        health.onFatigued(() -> {
            Scene scene = getScene();
            if (scene != null) {
                scene.removeActor(this); // Odstráni votrelca zo scény.
            }
            if (runningAction != null) {
                runningAction.dispose(); // Zruší bežiace akcie.
            }
        });
    }

    @Override
    public int getSpeed() {
        return speed;
    }

    @Override
    public Health getHealth() {
        return health;
    }

    @Override
    public void startedMoving(Direction direction) {
        // Otočí animáciu v smere pohybu a spustí ju.
        if (getAnimation() != null) {
            getAnimation().setRotation(direction.getAngle());
            getAnimation().play();
        }
    }

    @Override
    public void stoppedMoving() {
        // Zastaví animáciu.
        if (getAnimation() != null) {
            getAnimation().stop();
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);

        // Ak má votrelec definované správanie, nastaví ho.
        if (behaviour != null) {
            behaviour.setUp(this);
        }

        // Naplánuje akciu na odoberanie zdravia iným aktérom, ktorí nie sú nepriatelia.
        runningAction = new While<>(() -> true, new Invoke<>(() -> {
            if (getScene() != null) {
                for (Actor actor : getScene().getActors()) {
                    // Ak je aktér živý, nie je to tento votrelec, pretína sa s votrelcom a nie je nepriateľ.
                    if (actor instanceof Alive && actor != this && intersects(actor) && !(actor instanceof Enemy)) {
                        ((Alive) actor).getHealth().drain(1); // Odoberie mu zdravie.
                    }
                }
            }
        })).scheduleFor(this);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        // Zruší bežiace akcie pri odstránení zo scény.
        if (runningAction != null) {
            runningAction.dispose();
        }
    }
}
