package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;


public class Cooler extends AbstractActor implements Switchable {

    private final Reactor reactor;   // may be null
    private boolean on;              // switch state

    public Cooler(Reactor reactor) {
        this.reactor = reactor;
        this.on = false;
        // Set a default sprite so rendering never NPEs.
        // Use the standard assignment image name:
        setAnimation(new Animation("sprites/fan.png", 32, 32, 0f, Animation.PlayMode.LOOP_PINGPONG));
    }

    public void coolReactor() {
        if (!on || reactor == null) return;
        reactor.decreaseTemperature(1);
    }

    // -------- Switchable --------
    @Override
    public void turnOn() {
        on = true;
    }

    @Override
    public void turnOff() {
        on = false;
    }

    @Override
    public boolean isOn() {
        return on;
    }

    @Deprecated
    public void setRunning(boolean running) {
        if (running) turnOn();
        else turnOff();
    }
}
