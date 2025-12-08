package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While; // Corrected import: using While for perpetual loop
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.characters.Ripley; // Import Ripley

public class Helicopter extends AbstractActor {
    private static final float SPEED = 1.5f;

    public Helicopter() {
        setAnimation(new Animation(
            "sprites/heli.png",
            64, 64,
            0.15f,
            Animation.PlayMode.LOOP_PINGPONG
        ));
    }

    public void searchAndDestroy() {
        // Using While action with a predicate that always returns true for a perpetual loop
        new While<>(() -> true, new Invoke<>(this::chase)).scheduleFor(this);
    }

    private void chase() {
        Scene sc = getScene();
        if (sc == null) return;

        // Target Ripley as the player
        Ripley ripley = sc.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        int px = ripley.getPosX();
        int py = ripley.getPosY();

        int dx = Integer.compare(px - getPosX(), 0);
        int dy = Integer.compare(py - getPosY(), 0); // Corrected calculation

        setPosition(
            (int) (getPosX() + dx * SPEED),
            (int) (getPosY() + dy * SPEED)
        );

        if (intersects(ripley)) {
            ripley.getHealth().drain(1); // Interact with Ripley's Health
            sc.removeActor(this);
        }
    }
}
