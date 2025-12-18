package sk.tuke.kpi.oop.game.environment;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Usable;

public class Portal extends AbstractActor implements Usable<Actor> {
    public static final Topic<Portal> PORTAL_ACTIVATED = Topic.create("portal activated", Portal.class);

    private boolean active = false;
    private boolean hasKey = false;
    private Disposable checkAction;

    public Portal() {
        super("Portal");
        setAnimation(new Animation("sprites/portal.png", 16, 64, 0.15f, Animation.PlayMode.LOOP));
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startChecking();
    }

    private void startChecking() {
        checkAction = new ActionSequence<>(
            new Invoke<>(this::checkForPlayer),
            new Wait<>(0.2f),
            new Invoke<>(this::startChecking)
        ).scheduleFor(this);
    }

    private void checkForPlayer() {
        Scene scene = getScene();
        if (scene == null || !active) return;

        for (Actor actor : scene.getActors()) {
            if (actor instanceof Ripley && this.intersects(actor)) {
                activatePortal((Ripley) actor);
                return;
            }
        }
    }

    @Override
    public void useWith(Actor actor) {
        if (hasKey && !active) {
            activate();
        }
    }

    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
        if (hasKey) {
            activate();
        }
    }

    private void activate() {
        if (!active) {
            active = true;
            setAnimation(new Animation("sprites/portal.png", 16, 64, 0.1f, Animation.PlayMode.LOOP));
        }
    }

    private void activatePortal(Ripley ripley) {
        Scene scene = getScene();
        if (scene != null) {
            scene.getMessageBus().publish(PORTAL_ACTIVATED, this);
        }
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (checkAction != null) {
            checkAction.dispose();
        }
    }
}
