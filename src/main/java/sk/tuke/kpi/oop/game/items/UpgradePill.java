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
import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.characters.Ripley;

/**
 * Upgrade pill with STACKABLE effects!
 * Auto-consumes on contact with Ripley.
 * Each pill adds +0.5x fire rate (no limit).
 */
public class UpgradePill extends AbstractActor implements Usable<Actor> {
    private static final float FIRE_RATE_BOOST = 0.5f;
    private UpgradeCommand command;
    private boolean consumed = false;
    private Disposable collisionCheckAction;

    public UpgradePill() {
        super("UpgradePill");
        setAnimation(new Animation("sprites/pill.png", 32, 32));
        this.command = new TurretUpgradeCommand();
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
                new Invoke<>(this::checkRipleyContact),
                new Wait<>(0.05f)
            )
        ).scheduleFor(this);
    }

    private void checkRipleyContact() {
        Scene scene = getScene();
        if (scene == null || consumed) return;

        for (Actor actor : scene.getActors()) {
            if (actor instanceof Ripley && this.intersects(actor)) {
                consumePill((Ripley) actor);
                return;
            }
        }
    }

    private void consumePill(Ripley ripley) {
        if (consumed) return;
        consumed = true;

        float oldRate = ripley.getFireRate();
        ripley.upgradeFireRate(FIRE_RATE_BOOST);
        float newRate = ripley.getFireRate();

        System.out.println("✓ Pill consumed! Fire rate: " + oldRate + "x → " + newRate + "x");

        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
        }

        if (collisionCheckAction != null) {
            collisionCheckAction.dispose();
        }
    }

    @Override
    public void useWith(Actor actor) {
        Scene scene = getScene();

        if (actor instanceof Ripley) {
            consumePill((Ripley) actor);
        }
        else if (actor instanceof AlienTurret) {
            AlienTurret turret = (AlienTurret) actor;
            turret.upgrade(FIRE_RATE_BOOST);

            if (scene != null) {
                scene.removeActor(this);
            }
        }
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }

    public void setCommand(UpgradeCommand command) {
        this.command = command;
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (collisionCheckAction != null) {
            collisionCheckAction.dispose();
        }
    }
}
