package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.actions.Drop;
import sk.tuke.kpi.oop.game.actions.Shift;
import sk.tuke.kpi.oop.game.actions.Take;
import sk.tuke.kpi.oop.game.actions.Use;
import sk.tuke.kpi.oop.game.items.Collectible;
import sk.tuke.kpi.oop.game.tools.Usable;

public class KeeperController implements KeyboardListener {

    private Keeper actor;

    public KeeperController(Keeper actor) {
        this.actor = actor;
    }

    @Override
    public void keyPressed(Input.Key key) {
        if (key == Input.Key.ENTER) {
            new Take().scheduleFor(actor);
        } else if (key == Input.Key.BACKSPACE) {
            new Drop().scheduleFor(actor);
        } else if (key == Input.Key.S) { // Shift
            new Shift().scheduleFor(actor);
        } else if (key == Input.Key.U) { // Use item in scene
            // Find a usable item in the scene that intersects with the actor
            // and schedule a Use action for it.
            actor.getScene().getActors().stream()
                .filter(actor::intersects)
                .filter(a -> a instanceof Usable)
                .findFirst()
                .ifPresent(usableActor -> {
                    // Cast to Usable<?> to handle generic type
                    Usable<?> usable = (Usable<?>) usableActor;
                    new Use<>(usable).scheduleForIntersectingWith(actor);
                });
        } else if (key == Input.Key.B) { // Use item from backpack
            Collectible item = actor.getBackpack().peek();
            if (item instanceof Usable) {
                Usable<?> usable = (Usable<?>) item;
                new Use<>(usable).scheduleForIntersectingWith(actor);
            }
        }
    }

    @Override
    public void keyReleased(Input.Key key) {
        // No action on key release for keeper
    }
}
