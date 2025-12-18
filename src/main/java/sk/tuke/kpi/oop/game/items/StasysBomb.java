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

/**
 * Stasis bomb using proper Memento design pattern.
 *
 * Pattern components:
 * - Originator: Movable actors (their state is saved)
 * - Memento: ActorMemento (stores actor state)
 * - Caretaker: StasisCaretaker (manages mementos)
 */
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
            System.out.println("✓ Stasis bomb placed - detonating in 3 seconds");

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

        System.out.println("✓ Stasis bomb detonated - freezing actors in radius " + radius);

        // MEMENTO PATTERN: Caretaker manages all mementos
        StasisCaretaker caretaker = new StasisCaretaker();

        // Save state of all affected actors (Originator → Memento → Caretaker)
        for (Actor actor : scene.getActors()) {
            if (actor != this && isInRadius(actor) && actor instanceof Movable) {
                Movable movableActor = (Movable) actor;

                // Create memento (save state)
                ActorMemento memento = new ActorMemento(movableActor);

                // Store in caretaker
                caretaker.saveMemento(actor, memento);

                // Freeze the actor
                freezeActor(movableActor);

                System.out.println("  - Frozen: " + actor.getClass().getSimpleName());
            }
        }

        // Change to explosion animation
        setAnimation(new Animation("sprites/stasysboom.png", 32, 32, 0.1f, Animation.PlayMode.LOOP));

        // Schedule restoration after 10 seconds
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
        // Stop animation to create "frozen" effect
        if (actor.getAnimation() != null) {
            actor.getAnimation().stop();
        }
    }

    private void restoreActors(StasisCaretaker caretaker) {
        Scene scene = getScene();
        if (scene == null) return;

        System.out.println("✓ Stasis effect ended - restoring actors");

        // MEMENTO PATTERN: Caretaker → Memento → Originator
        for (Actor actor : scene.getActors()) {
            ActorMemento memento = caretaker.getMemento(actor);
            if (memento != null) {
                // Restore actor state from memento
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
