package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.actions.While; // Corrected import: using While for perpetual loop

import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;

public class SpawnPoint extends AbstractActor {

    private int maxAliens;
    private int spawnedAliens = 0;
    private Disposable spawningLoop;
    private boolean active = true;

    public SpawnPoint(int maxAliens) {
        this.maxAliens = maxAliens;
        // Using "bomb.png" as a placeholder for the missing "spawn.png"
        setAnimation(new Animation("sprites/bomb.png"));
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);

        // Using While action with a predicate that always returns true for a perpetual loop
        spawningLoop = new While<>(() -> true, new Invoke<>(() -> {
            if (!active) {
                if (spawningLoop != null) {
                    spawningLoop.dispose();
                }
                return;
            }

            Ripley ripley = scene.getFirstActorByType(Ripley.class);
            if (ripley != null && intersects(ripley) && spawnedAliens < maxAliens) {
                // Check distance to Ripley (center to center)
                double distance = Math.sqrt(
                    Math.pow(getPosX() + getWidth() / 2 - (ripley.getPosX() + ripley.getWidth() / 2), 2) +
                    Math.pow(getPosY() + getHeight() / 2 - (ripley.getPosY() + ripley.getHeight() / 2), 2)
                );

                if (distance <= 50) {
                    Alien alien = new Alien(new RandomlyMoving());
                    scene.addActor(alien, getPosX(), getPosY());
                    spawnedAliens++;

                    if (spawnedAliens >= maxAliens) {
                        active = false;
                    }

                    // Pause spawning for 3 seconds
                    if (spawningLoop != null) {
                        spawningLoop.dispose();
                    }
                    spawningLoop = new ActionSequence<>(
                        new Wait<>(3f),
                        new Invoke<>(() -> {
                            if (active) { // Only restart if still active
                                addedToScene(scene); // Re-schedule the loop
                            }
                        })
                    ).scheduleFor(this);
                }
            }
        })).scheduleFor(this);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (spawningLoop != null) {
            spawningLoop.dispose();
        }
    }
}
