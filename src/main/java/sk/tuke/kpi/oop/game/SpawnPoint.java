package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;

import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;

public class SpawnPoint extends AbstractActor {

    private final int spawnAliens;
    private int spawnedAliens = 0;
    private Disposable spawningTask;
    private boolean active = true;

    public SpawnPoint(int spawnAliens) {
        this.spawnAliens = spawnAliens;
        setAnimation(new Animation("sprites/spawn.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startSpawning();
    }

    private void startSpawning() {
        spawningTask = new Invoke<>(() -> {
            checkAndSpawn();
        }).scheduleFor(this);
    }

    private void checkAndSpawn() {
        if (!active || spawnedAliens >= spawnAliens) {
            return;
        }

        Scene scene = getScene();
        if (scene == null) {
            return;
        }

        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley != null) {
            double distance = Math.hypot(
                getPosX() + getWidth() / 2.0 - (ripley.getPosX() + ripley.getWidth() / 2.0),
                getPosY() + getHeight() / 2.0 - (ripley.getPosY() + ripley.getHeight() / 2.0)
            );

            if (distance <= 50) {
                // Spawn an alien using the public constructor
                Alien alien = new Alien(new RandomlyMoving());
                scene.addActor(alien, getPosX(), getPosY());
                spawnedAliens++;

                if (spawnedAliens >= spawnAliens) {
                    active = false;
                    return;
                }

                // Schedule next spawn after 3 seconds
                new ActionSequence<>(
                    new Wait<>(3f),
                    new Invoke<>(this::checkAndSpawn)
                ).scheduleFor(this);
                return;
            }
        }

        // Keep checking periodically
        new ActionSequence<>(
            new Wait<>(0.1f),
            new Invoke<>(this::checkAndSpawn)
        ).scheduleFor(this);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (spawningTask != null) {
            spawningTask.dispose();
        }
    }
}
