package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.oop.game.Movable;

// Stasis bomba s pouzitim Memento patternu
public class StasysBomb extends AbstractActor implements Usable<Actor>, Collectible {
    private boolean placed = false;
    private boolean detonated = false;
    private float radius = 100f;
    private Disposable detonationSequence;

    public StasysBomb() {
        super("StasysBomb");
        setAnimation(new Animation("sprites/stasysboom.png", 16, 16));
    }

    @Override
    public void useWith(Actor actor) {
        if (!placed) {
            placed = true;
            // Spustenie odpocitavania bomby
            System.out.println(" Stasis bomb placed - detonating in 3 seconds");

            detonationSequence = new ActionSequence<>(
                new Wait<>(3f),
                new Invoke<>(this::detonate)
            ).scheduleFor(this);
        }
    }

    private void detonate() {
        if (detonated) return;
        detonated = true;

        Scene scene = getScene();
        if (scene == null) return;

        System.out.println(" Stasis bomb detonated - freezing actors in radius " + radius);

        // MEMENTO: Caretaker spravuje mementa
        StasisCaretaker caretaker = new StasisCaretaker();

        // Ulozenie stavu ovplyvnenych hercov
        for (Actor actor : scene.getActors()) {
            if (actor != this && isInRadius(actor) && actor instanceof Movable) {
                Movable movableActor = (Movable) actor;

                // Vytvorenie mementa (ulozenie stavu)
                ActorMemento memento = new ActorMemento(movableActor);

                // Ulozenie do caretaker-a
                caretaker.saveMemento(actor, memento);

                // Zmrazenie herca
                freezeActor(movableActor);

                System.out.println("  - Frozen: " + actor.getClass().getSimpleName());
            }
        }

        // Zmena animacie na vybuch
        setAnimation(new Animation("sprites/stasysboom.png", 32, 32, 0.1f, Animation.PlayMode.LOOP));

        // Planovanie obnovy po 10 sekundach
        new ActionSequence<>(
            new Wait<>(10f),
            new Invoke<>(() -> restoreActors(caretaker)),
            new Invoke<>(this::cleanup)
        ).scheduleFor(this);
    }

    private boolean isInRadius(Actor actor) {
        int dx = actor.getPosX() - getPosX();
        int dy = actor.getPosY() - getPosY();
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        return distance <= radius;
    }

    private void freezeActor(Movable actor) {
        // Zastavenie animacie pre efekt zmrazenia
        if (actor.getAnimation() != null) {
            actor.getAnimation().stop();
        }
    }

    private void restoreActors(StasisCaretaker caretaker) {
        Scene scene = getScene();
        if (scene == null) return;

        System.out.println(" Stasis effect ended - restoring actors");

        // MEMENTO: Obnova stavu hercov
        for (Actor actor : scene.getActors()) {
            ActorMemento memento = caretaker.getMemento(actor);
            if (memento != null) {
                // Obnovenie stavu z mementa
                memento.restore();
                System.out.println("  - Restored: " + actor.getClass().getSimpleName());
            }
        }

        caretaker.clear();
    }

    private void cleanup() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
        }
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (detonationSequence != null) {
            detonationSequence.dispose();
        }
    }
}
