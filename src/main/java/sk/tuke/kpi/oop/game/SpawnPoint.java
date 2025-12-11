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
    }

    @Override
    public int getWidth() {
        return 32;
    }

    @Override
    public int getHeight() {
        return 32;
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startSpawning();
    }

    private void startSpawning() {
        spawningTask = new Invoke<>(this::checkAndSpawn).scheduleFor(this);
    }

    private void checkAndSpawn() {
        if (!active || spawnedAliens >= spawnAliens) {
            if (spawningTask != null) {
                spawningTask.dispose();
                spawningTask = null;
            }
            return;
        }

        Scene scene = getScene();
        if (scene == null) return;

        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) {
            scheduleNextCheck(0.1f);
            return;
        }

        double distance = Math.hypot(
            getPosX() + getWidth() / 2.0 - (ripley.getPosX() + ripley.getWidth() / 2.0),
            getPosY() + getHeight() / 2.0 - (ripley.getPosY() + ripley.getHeight() / 2.0)
        );

        if (distance > 50) {
            scheduleNextCheck(0.1f);
            return;
        }

        spawnAlien(scene);
    }

    private void spawnAlien(Scene scene) {
        Alien alien = new Alien(new RandomlyMoving());
        scene.addActor(alien, getPosX(), getPosY());
        spawnedAliens++;

        if (spawnedAliens >= spawnAliens) {
            active = false;
            return;
        }

        scheduleNextCheck(3f);
    }

    private void scheduleNextCheck(float delay) {
        spawningTask = new ActionSequence<>(
            new Wait<>(delay),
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
