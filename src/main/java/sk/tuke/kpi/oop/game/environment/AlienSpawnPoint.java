package sk.tuke.kpi.oop.game.environment;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;

public class AlienSpawnPoint extends AbstractActor {
    private int maxAliens = 3;
    private int currentAliens = 0;
    private float spawnInterval = 10f;
    private Disposable spawnAction;
    private boolean active = true;

    public AlienSpawnPoint() {
        super("Spawn Point");
        Animation spawnAnimation = new Animation("sprites/spawn.png", 32, 32);
        // Set play mode to ONCE_REVERSED to play from last frame to first
        spawnAnimation.setPlayMode(Animation.PlayMode.ONCE_REVERSED);
        // Calling stop() will reset animationPlayTime to 0 (effectively)
        // For ONCE_REVERSED mode, playTime = 0 corresponds to the last frame.
        spawnAnimation.stop();
        setAnimation(spawnAnimation);
    }

    public AlienSpawnPoint(int maxAliens, float spawnInterval) {
        this();
        this.maxAliens = maxAliens;
        this.spawnInterval = spawnInterval;
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startSpawning();
    }

    private void startSpawning() {
        if (!active) return;

        float preSpawnAnimDuration = 1.0f; // Animation plays for 1 second before spawn
        float initialWait = spawnInterval - preSpawnAnimDuration;

        // Ensure initialWait is not negative
        if (initialWait < 0) {
            initialWait = 0;
            preSpawnAnimDuration = spawnInterval; // If interval is less than 1s, animation plays for the whole interval
        }

        spawnAction = new ActionSequence<>(
            new Wait<>(initialWait), // Wait for most of the interval
            new Invoke<>(() -> getAnimation().play()), // Start animation
            new Wait<>(preSpawnAnimDuration), // Animation plays for this duration
            new Invoke<>(this::spawnAlien), // Spawn alien
            new Invoke<>(() -> getAnimation().stop()), // Stop animation and reset to initial (last) frame
            new Invoke<>(this::startSpawning) // Schedule next spawn
        ).scheduleFor(this);
    }

    private void spawnAlien() {
        Scene scene = getScene();
        if (scene == null || !active) return;

        if (currentAliens < maxAliens) {
            Alien alien = new Alien(new RandomlyMoving());
            scene.addActor(alien, getPosX(), getPosY());
            currentAliens++;

            alien.getHealth().onFatigued(() -> {
                currentAliens--;
            });
        }
    }

    public void activate() {
        if (!active) {
            active = true;
            startSpawning();
        }
    }

    public void deactivate() {
        active = false;
        if (spawnAction != null) {
            spawnAction.dispose();
        }
    }

    public void setMaxAliens(int maxAliens) {
        this.maxAliens = maxAliens;
    }

    public void setSpawnInterval(float spawnInterval) {
        this.spawnInterval = spawnInterval;
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (spawnAction != null) {
            spawnAction.dispose();
        }
    }
}
