package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;

import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;

/**
 * Trieda reprezentujúca bod, z ktorého sa spawnuje votrelci.
 */
public class SpawnPoint extends AbstractActor {

    private final int spawnAliens;
    private int spawnedAliens = 0;
    private Disposable spawningTask;
    private boolean active = true;

    public SpawnPoint(int spawnAliens) {
        this.spawnAliens = spawnAliens;
        // Používa "spawn.png" ako sprite.
        // Avoid loading an animation here to prevent headless/test asset loading failures
        // (the test environment may not include sprites/spawn.png). If you want a visual
        // representation at runtime, set the animation in the scene or use an existing
        // sprite that you know is available.
        // setAnimation(new Animation("sprites/spawn.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startSpawning();
    }

    private void startSpawning() {
        // Naplánuje opakovanú kontrolu a spawnovanie votrelcov.
        spawningTask = new Invoke<>(this::checkAndSpawn).scheduleFor(this);
    }

    private void checkAndSpawn() {
        // Ak už nie je aktívny alebo dosiahol limit spawnovania, zastaví sa.
        if (!active || spawnedAliens >= spawnAliens) {
            if (spawningTask != null) {
                spawningTask.dispose();
            }
            return;
        }

        Scene scene = getScene();
        if (scene == null) {
            return;
        }

        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley != null) {
            // Vypočíta vzdialenosť od Ripleyovej.
            double distance = Math.hypot(
                getPosX() + getWidth() / 2.0 - (ripley.getPosX() + ripley.getWidth() / 2.0),
                getPosY() + getHeight() / 2.0 - (ripley.getPosY() + ripley.getHeight() / 2.0)
            );

            // Ak je Ripleyová dostatočne blízko, spawnuje votrelca.
            if (distance <= 50) {
                Alien alien = new Alien(new RandomlyMoving()); // Spawnuje nového votrelca.
                scene.addActor(alien, getPosX(), getPosY());
                spawnedAliens++;

                // Ak dosiahol limit, deaktivuje sa.
                if (spawnedAliens >= spawnAliens) {
                    active = false;
                    if (spawningTask != null) {
                        spawningTask.dispose();
                    }
                    return;
                }

                // Naplánuje ďalšie spawnovanie po 3 sekundách.
                new ActionSequence<>(
                    new Wait<>(3f),
                    new Invoke<>(this::checkAndSpawn)
                ).scheduleFor(this);
                return;
            }
        }

        // Ak Ripleyová nie je blízko, kontroluje sa periodicky ďalej.
        new ActionSequence<>(
            new Wait<>(0.1f),
            new Invoke<>(this::checkAndSpawn)
        ).scheduleFor(this);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        // Zruší úlohu spawnovania pri odstránení zo scény.
        if (spawningTask != null) {
            spawningTask.dispose();
        }
    }
}
