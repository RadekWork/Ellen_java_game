package sk.tuke.kpi.oop.game.behaviours;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.messages.MessageBus;

import java.util.function.Predicate;

/**
 * Správanie, ktoré čaká na publikovanie špecifickej správy a potom deleguje
 * vykonanie iného správania.
 *
 * @param <A> Typ aktéra, pre ktorého je správanie aplikovateľné.
 * @param <T> Typ objektu posielaného v správach.
 */
public class Observing<A extends Actor, T> implements Behaviour<A> {

    private final Topic<T> topic;
    private final Predicate<T> predicate;
    private final Behaviour<A> delegate;
    private boolean triggered = false;

    public Observing(Topic<T> topic, Predicate<T> predicate, Behaviour<A> delegate) {
        this.topic = topic;
        this.predicate = predicate;
        this.delegate = delegate;
    }

    @Override
    public void setUp(A actor) {
        if (actor == null) return;
        Scene scene = actor.getScene();
        if (scene == null) {
            return;
        }
        MessageBus messageBus = scene.getMessageBus(); // Získanie MessageBus
        if (messageBus == null) { // Kontrola na null
            return;
        }

        messageBus.subscribe(topic, message -> {
            if (!triggered && predicate.test(message)) {
                triggered = true;
                if (delegate != null) {
                    delegate.setUp(actor);
                }
            }
        });
    }
}
