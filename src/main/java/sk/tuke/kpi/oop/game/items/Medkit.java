package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.oop.game.characters.Alive;
import sk.tuke.kpi.oop.game.characters.Ripley;

// Medkit, ktory automaticky lieci pri kontakte
public class Medkit extends AbstractActor implements Usable<Alive> {
    private boolean consumed = false;
    private Disposable collisionCheckAction;

    public Medkit() {
        super("Medkit");
        // Pouzitie energy sprite ako medkit sprite
        setAnimation(new Animation("sprites/energy.png", 16, 16));
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startCollisionCheck();
    }

    private void startCollisionCheck() {
        collisionCheckAction = new While<>(
            () -> !consumed,
            new ActionSequence<>(
                new Invoke<>(this::checkAliveContact),
                new Wait<>(0.05f)
            )
        ).scheduleFor(this);
    }

    private void checkAliveContact() {
        Scene scene = getScene();
        if (scene == null || consumed) return;

        for (Actor actor : scene.getActors()) {
            // Kontrola akehokolvek ziveho herca
            if (actor instanceof Alive && this.intersects(actor)) {
                useWith((Alive) actor);
                return;
            }
        }
    }

    @Override
    public void useWith(Alive actor) {
        if (actor == null || consumed) return;

        // Liecenie iba ak nie je plne zdravie
        if (actor.getHealth().getValue() < 100) {
            consumed = true;

            int oldHealth = actor.getHealth().getValue();
            actor.getHealth().restore();
            int newHealth = actor.getHealth().getValue();

            System.out.println("✓ Medkit used! Health: " + oldHealth + " → " + newHealth);

            Scene scene = getScene();
            if (scene != null) {
                scene.removeActor(this);
            }

            if (collisionCheckAction != null) {
                collisionCheckAction.dispose();
            }
        }
    }

    @Override
    public Class<Alive> getUsingActorClass() {
        return Alive.class;
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (collisionCheckAction != null) {
            collisionCheckAction.dispose();
        }
    }
}
