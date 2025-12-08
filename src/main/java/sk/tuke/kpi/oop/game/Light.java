package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Light extends AbstractActor implements Switchable, EnergyConsumer {

    private boolean electricityFlow = false;
    private boolean on = false;
    private Animation lightOnAnimation;
    private Animation lightOffAnimation;

    public Light() {
        lightOnAnimation = new Animation("sprites/light_on.png");
        lightOffAnimation = new Animation("sprites/light_off.png");
        setAnimation(lightOffAnimation);
    }

    public void toggle() {
        on = !on;
        updateAnimation();
    }

    @Override
    public void setPowered(boolean electricityFlow) {
        this.electricityFlow = electricityFlow;
        updateAnimation();
    }

    private void updateAnimation() {
        if (on && electricityFlow) {
            setAnimation(lightOnAnimation);
        } else {
            setAnimation(lightOffAnimation);
        }
    }

    @Override
    public void turnOn() {
        on = true;
        updateAnimation();
    }

    @Override
    public void turnOff() {
        on = false;
        updateAnimation();
    }

    @Override
    public boolean isOn() {
        return on;
    }
}
