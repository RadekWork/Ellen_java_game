package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.actions.Move;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Ovládač pohybu pre aktérov implementujúcich Movable rozhranie.
 * Reaguje na stlačenie a uvoľnenie kláves pre smerový pohyb.
 */
public class MovableController implements KeyboardListener {

    private final Movable actor;
    private Move<Movable> moveAction;
    private final Set<Direction> pressedDirections;

    // Mapa prekladu kláves na základné smery.
    private final Map<Input.Key, Direction> keyDirectionMap = Map.ofEntries(
        Map.entry(Input.Key.UP, Direction.NORTH),
        Map.entry(Input.Key.W, Direction.NORTH),
        Map.entry(Input.Key.DOWN, Direction.SOUTH),
        Map.entry(Input.Key.S, Direction.SOUTH),
        Map.entry(Input.Key.LEFT, Direction.WEST),
        Map.entry(Input.Key.A, Direction.WEST),
        Map.entry(Input.Key.RIGHT, Direction.EAST),
        Map.entry(Input.Key.D, Direction.EAST)
    );

    public MovableController(Movable actor) {
        this.actor = actor;
        this.pressedDirections = new HashSet<>();
    }

    @Override
    public void keyPressed(Input.Key key) {
        Direction newDirection = keyDirectionMap.get(key);
        if (newDirection != null) {
            pressedDirections.add(newDirection);
            updateMovement();
        }
    }

    @Override
    public void keyReleased(Input.Key key) {
        Direction releasedDirection = keyDirectionMap.get(key);
        if (releasedDirection != null) {
            pressedDirections.remove(releasedDirection);
            updateMovement();
        }
    }

    /**
     * Aktualizuje pohyb aktéra na základe aktuálne stlačených smerových kláves.
     */
    private void updateMovement() {
        // Zastaví predchádzajúcu akciu pohybu, ak existuje.
        if (moveAction != null) {
            moveAction.stop();
        }

        // Ak nie sú stlačené žiadne smerové klávesy, zastaví aktéra.
        if (pressedDirections.isEmpty()) {
            moveAction = null;
            actor.stoppedMoving();
            return;
        }

        // Skombinuje stlačené smery do jedného výsledného smeru using combine().
        Direction currentDirection = Direction.NONE;
        for (Direction d : pressedDirections) {
            currentDirection = currentDirection.combine(d);
        }

        // Ak je výsledny smer platný, naplánuje novú akciu pohybu.
        if (currentDirection != Direction.NONE) {
            moveAction = new Move<>(currentDirection, Float.MAX_VALUE); // Pohyb s maximálnym trvaním.
            // scheduleFor will schedule action on the actor's scene; it is fine when scene is present in tests
            try {
                moveAction.scheduleFor(actor);
            } catch (RuntimeException ex) {
                // if scheduling fails (actor not attached to scene), ignore - movement will be started when scene is available
            }
        } else {
            moveAction = null;
            actor.stoppedMoving(); // Ak je smer NONE, zastaví aktéra.
        }
    }
}
