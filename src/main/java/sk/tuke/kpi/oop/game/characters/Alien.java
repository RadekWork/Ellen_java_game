package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.Actor;

import sk.tuke.kpi.oop.game.Alive;
import sk.tuke.kpi.oop.game.Enemy;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;

public class Alien extends AbstractActor implements Movable, Alive, Enemy {

    private Health health; // Changed to private
    private int speed = 1;
    private Disposable runningAction; // Changed to private
    private Behaviour<? super Alien> behaviour;

    public Alien() {
        this(100, new RandomlyMoving());
    }

    public Alien(Behaviour<? super Alien> behaviour) {
        this(100, behaviour);
    }

    protected Alien(int healthValue, Behaviour<? super Alien> behaviour) {
        super("Alien");
        this.health = new Health(healthValue);
        this.behaviour = behaviour;

        // Set animation in the constructor to ensure it's never null
        setAnimation(new Animation("sprites/alien.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
        getAnimation().stop();

        health.onFatigued(() -> {
            Scene scene = getScene();
            if (scene != null) {
                scene.removeActor(this);
            }
            if (runningAction != null) {
                runningAction.dispose();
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
        if (getAnimation() != null) {
            getAnimation().setRotation(direction.getAngle());
            getAnimation().play();
        }
    }

    @Override
    public void stoppedMoving() {
        if (getAnimation() != null) {
            getAnimation().stop();
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);

        if (behaviour != null) {
            behaviour.setUp(this);
        }

        runningAction = new While<>(() -> true, new Invoke<>(() -> {
            if (getScene() != null) {
                for (Actor actor : getScene().getActors()) {
                    if (actor instanceof Alive && actor != this && intersects(actor) && !(actor instanceof Enemy)) {
                        ((Alive) actor).getHealth().drain(1);
                    }
                }
            }
        })).scheduleFor(this);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (runningAction != null) {
            runningAction.dispose();
        }
    }
}
