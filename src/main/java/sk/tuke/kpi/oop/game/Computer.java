package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Computer extends AbstractActor implements EnergyConsumer {

    private boolean powered = false;

    public Computer() {
        Animation computerAnimation = new Animation("sprites/computer.png", 80, 48, 0.2f);
        setAnimation(computerAnimation);
    }

    public int add(int a, int b) {
        if (powered) {
            return a + b;
        }
        return 0;
    }

    public float add(float a, float b) {
        if (powered) {
            return a + b;
        }
        return 0;
    }

    public int sub(int a, int b) {
        if (powered) {
            return a - b;
        }
        return 0;
    }

    public float sub(float a, float b) {
        if (powered) {
            return a - b;
        }
        return 0;
    }

    @Override
    public void setPowered(boolean powered) {
        this.powered = powered;
        if (powered) {
            getAnimation().play();
        } else {
            getAnimation().stop();
        }
    }
}
