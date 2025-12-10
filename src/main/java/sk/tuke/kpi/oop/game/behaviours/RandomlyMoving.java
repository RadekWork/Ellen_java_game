package sk.tuke.kpi.oop.game.behaviours;

import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;

import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.actions.Move;

import java.util.Random;

public class RandomlyMoving implements Behaviour<Movable> {

    private Random random = new Random();

    @Override
    public void setUp(Movable actor) {
        if (actor == null) return;
        if (actor.getScene() == null) return;

        scheduleRandomMove(actor);
    }

    private void scheduleRandomMove(Movable actor) {
        Direction[] directions = new Direction[] {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST,
            Direction.NORTHEAST, Direction.NORTHWEST, Direction.SOUTHEAST, Direction.SOUTHWEST
        };
        Direction randomDirection = directions[random.nextInt(directions.length)];

        new ActionSequence<>(
            new Move<>(randomDirection, 0.5f),
            new Wait<>(0.5f),
            new Invoke<>(() -> scheduleRandomMove(actor))
        ).scheduleFor(actor);
    }
}
