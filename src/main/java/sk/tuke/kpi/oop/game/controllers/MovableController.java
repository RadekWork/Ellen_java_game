package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.gamelib.Disposable;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.actions.Move;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MovableController implements KeyboardListener {

    private Movable actor;
    private Move<Movable> moveAction;
    private Set<Direction> pressedDirections;

    private Map<Input.Key, Direction> keyDirectionMap = Map.ofEntries(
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

    private void updateMovement() {
        if (moveAction != null) {
            moveAction.stop();
            moveAction = null;
        }

        if (pressedDirections.isEmpty()) {
            actor.stoppedMoving();
            return;
        }

        Direction currentDirection = Direction.NONE;
        for (Direction dir : pressedDirections) {
            currentDirection = currentDirection.combine(dir);
        }

        if (currentDirection != Direction.NONE) {
            moveAction = new Move<>(currentDirection, Float.MAX_VALUE);
            moveAction.scheduleFor(actor);
        } else {
            actor.stoppedMoving();
        }
    }
}
