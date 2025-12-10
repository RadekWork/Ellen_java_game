package sk.tuke.kpi.oop.game.behaviours;

import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;

import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.actions.Move;

import java.util.Random;

/**
 * Správanie, ktoré zabezpečuje náhodný pohyb aktéra.
 */
public class RandomlyMoving implements Behaviour<Movable> {

    private final Random random = new Random();

    @Override
    public void setUp(Movable actor) {
        if (actor == null) return;
        // Ak aktér nie je v scéne, nemôžeme naplánovať akcie.
        if (actor.getScene() == null) return;

        scheduleRandomMove(actor);
    }

    /**
     * Naplánuje náhodný pohyb pre aktéra.
     *
     * @param actor Aktér, pre ktorého sa má naplánovať pohyb.
     */
    private void scheduleRandomMove(Movable actor) {
        // Kontrola, či je aktér stále v scéne pred plánovaním ďalšej akcie.
        if (actor.getScene() == null) return;

        // Používame len kardinálne smery, keďže diagonálne sú doplňujúca úloha.
        Direction[] cardinalDirections = new Direction[] {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
        };
        Direction randomDirection = cardinalDirections[random.nextInt(cardinalDirections.length)];

        new ActionSequence<>(
            new Move<>(randomDirection, 0.5f),
            new Wait<>(0.5f),
            new Invoke<>(() -> scheduleRandomMove(actor)) // Rekurzívne naplánovanie ďalšieho pohybu.
        ).scheduleFor(actor);
    }
}
