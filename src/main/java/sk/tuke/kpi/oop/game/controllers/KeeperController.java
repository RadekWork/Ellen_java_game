package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.actions.Drop;
import sk.tuke.kpi.oop.game.actions.Shift;
import sk.tuke.kpi.oop.game.actions.Take;
import sk.tuke.kpi.oop.game.actions.Use;
import sk.tuke.kpi.oop.game.items.Collectible;
import sk.tuke.kpi.oop.game.items.Usable;

/**
 * Ovládač pre aktéra typu Keeper, ktorý umožňuje interakciu s predmetmi
 * v batohu a v scéne pomocou klávesnice.
 */
public class KeeperController implements KeyboardListener {

    private final Keeper actor;

    public KeeperController(Keeper actor) {
        this.actor = actor;
    }

    @Override
    public void keyPressed(Input.Key key) {
        if (key == Input.Key.ENTER) {
            new Take<Keeper>().scheduleFor(actor); // Pridaný typový argument
        } else if (key == Input.Key.BACKSPACE) {
            new Drop<Keeper>().scheduleFor(actor); // Pridaný typový argument
        } else if (key == Input.Key.S) { // Shift (posunutie predmetov v batohu)
            new Shift<Keeper>().scheduleFor(actor); // Pridaný typový argument
        } else if (key == Input.Key.U) { // Use item in scene (použitie predmetu v scéne)
            // Nájde prvý použiteľný predmet v scéne, ktorý sa pretína s aktérom.
            actor.getScene().getActors().stream()
                .filter(actor::intersects)
                .filter(a -> a instanceof Usable)
                .findFirst()
                .ifPresent(usableActor -> {
                    // Pretypovanie na Usable<?> pre spracovanie generického typu.
                    Usable<?> usable = (Usable<?>) usableActor;
                    new Use<>(usable).scheduleForIntersectingWith(actor); // Naplánuje akciu použitia.
                });
        } else if (key == Input.Key.B) { // Use item from backpack (použitie predmetu z batohu)
            Collectible item = actor.getBackpack().peek(); // Získa predmet z vrchu batohu.
            if (item instanceof Usable) {
                Usable<?> usable = (Usable<?>) item;
                new Use<>(usable).scheduleForIntersectingWith(actor); // Naplánuje akciu použitia.
            }
        }
    }

    @Override
    public void keyReleased(Input.Key key) {
        // Žiadna akcia pri uvoľnení klávesy pre tento ovládač.
    }
}
