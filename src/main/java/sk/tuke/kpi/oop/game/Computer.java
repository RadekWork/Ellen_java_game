package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Computer extends AbstractActor implements EnergyConsumer {
    private boolean powered;
    private final Animation animation;

    public Computer() {
        animation = new Animation("sprites/computer.png", 80, 48, 0.2f);
        setAnimation(animation);
        powered = false;
        animation.pause(); // start paused until powered
    }

    /* ---------- EnergyConsumer ---------- */
    @Override
    public void setPowered(boolean powered) {
        this.powered = powered;
        if (powered) animation.play();
        else animation.pause();
    }

    /* ---------- operations (return 0 when unpowered) ---------- */
    public int add(int a, int b) {
        return powered ? a + b : 0;
    }

    public float add(float a, float b) {
        return powered ? a + b : 0f;
    }

    public int sub(int a, int b) {
        return powered ? a - b : 0;
    }

    public float sub(float a, float b) {
        return powered ? a - b : 0f;
    }
}
