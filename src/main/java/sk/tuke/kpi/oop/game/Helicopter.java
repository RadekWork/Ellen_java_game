package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.characters.Ripley;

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
        // Pouzitie akcie While pre neustaly cyklus
        new While<>(() -> true, new Invoke<>(this::chase)).scheduleFor(this);
    }

    private void chase() {
        Scene sc = getScene();
        if (sc == null) return;

        // Cielom je Ripley
        Ripley ripley = sc.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        int px = ripley.getPosX();
        int py = ripley.getPosY();

        int dx = Integer.compare(px - getPosX(), 0);
        // Opraveny vypocet
        int dy = Integer.compare(py - getPosY(), 0);

        setPosition(
            (int) (getPosX() + dx * SPEED),
            (int) (getPosY() + dy * SPEED)
        );

        if (intersects(ripley)) {
            // Interakcia so zivotom Ripley
            ripley.getHealth().drain(1);
            sc.removeActor(this);
        }
    }
}
