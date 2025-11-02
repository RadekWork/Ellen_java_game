package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Light extends AbstractActor {
    private boolean isOn;
    private boolean isPowered;

    public Light() {
        isOn = false;
        isPowered = false;
        updateAnimation();
    }

    public void toggle() {
        isOn = !isOn;
        updateAnimation();
    }

    public void setElectricityFlow(boolean powered) {
        isPowered = powered;
        updateAnimation();
    }

    private void updateAnimation() {
        if (isOn && isPowered) {
            setAnimation(new Animation("sprites/light_on.png"));
        } else {
            setAnimation(new Animation("sprites/light_off.png"));
        }
    }
}
