package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.oop.game.actions.InvokeAction;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Actor;

public class Helicopter extends AbstractActor {
    private static final float SPEED = 1.5f;

    public Helicopter() {
        setAnimation(new Animation("sprites/heli.png", 64, 64, 0.15f,
            Animation.PlayMode.LOOP_PINGPONG));
    }

    /* start hunting – call from Inspector */
    public void searchAndDestroy() {
        new Loop<>(new InvokeAction<>(this::chase)).scheduleFor(this);
    }

    /* executed every frame – moves 1 px towards Player */
    private void chase(Helicopter self) {
        Actor p = getScene().getFirstActorByName("Player");
        if (p == null) return;

        int px = (int) invoke(p, "getPosX");
        int py = (int) invoke(p, "getPosY");

        int dx = Integer.compare(px - getPosX(), 0);
        int dy = Integer.compare(py - getPosY(), 0);
        setPosition((int) (getPosX() + dx * SPEED), (int) (getPosY() + dy * SPEED));

        if (intersects(p)) {
            int energy = (int) invoke(p, "getEnergy");
            invoke(p, "setEnergy", energy - 1);
            getScene().removeActor(this);   // or fly away
        }
    }

    /* universal helper – calls any zero-arg / one-arg int method */
    private Object invoke(Object obj, String methodName, Object... args) {
        try {
            Class<?>[] argTypes = new Class[args.length];
            for (int i = 0; i < args.length; i++) argTypes[i] = int.class;
            return obj.getClass().getMethod(methodName, argTypes).invoke(obj, args);
        } catch (Exception e) {
            throw new RuntimeException("Reflection call failed: " + methodName, e);
        }
    }

    private boolean intersects(Object p) {
        int px = (int) invoke(p, "getPosX");
        int py = (int) invoke(p, "getPosY");
        int pw = (int) invoke(p, "getWidth");
        int ph = (int) invoke(p, "getHeight");
        return getPosX() < px + pw && getPosX() + getWidth() > px &&
            getPosY() < py + ph && getPosY() + getHeight() > py;
    }
}
