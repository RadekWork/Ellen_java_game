package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.Actor;
import java.util.HashMap;
import java.util.Map;

/**
 * Caretaker in the Memento pattern.
 * Manages mementos for actors frozen by stasis bomb.
 */
public class StasisCaretaker {
    private Map<Actor, ActorMemento> mementos;

    public StasisCaretaker() {
        this.mementos = new HashMap<>();
    }

    public void saveMemento(Actor actor, ActorMemento memento) {
        mementos.put(actor, memento);
    }

    public ActorMemento getMemento(Actor actor) {
        return mementos.get(actor);
    }

    public void clear() {
        mementos.clear();
    }
}
