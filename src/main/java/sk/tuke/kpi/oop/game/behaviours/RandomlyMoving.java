package sk.tuke.kpi.oop.game.behaviours;

import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.actions.While; // Corrected import: using While for perpetual loop

import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.actions.Move;

import java.util.Random;

public class RandomlyMoving implements Behaviour<Movable> {

    private Random random = new Random();

    @Override
    public void setUp(Movable actor) {
        // Using While action with a predicate that always returns true for a perpetual loop
        new While<>(() -> true, new ActionSequence<>(
            new Invoke<>(() -> {
                Direction[] directions = Direction.values();
                Direction randomDirection = directions[random.nextInt(directions.length - 1)]; // Exclude NONE
                new Move<>(randomDirection, 0.5f).scheduleFor(actor); // Move for 0.5 seconds
            }),
            new Wait<>(0.5f) // Wait for 0.5 seconds before next move
        )).scheduleFor(actor);
    }
}
