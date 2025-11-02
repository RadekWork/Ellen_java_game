package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.oop.game.actions.InvokeAction;
import sk.tuke.kpi.gamelib.graphics.Animation;


public class SmartCooler extends Cooler implements Switchable, EnergyConsumer, Repairable {

    private final Reactor reactor;      // explicit reference for control loop
    private boolean powered = false;    // from EnergyConsumer
    private boolean switchedOn = false; // switch state (independent of power)

    public SmartCooler(Reactor reactor) {
        super(reactor);
        this.reactor = reactor;
        // Distinct sprite for smart cooler to avoid null animation
        setAnimation(new Animation("sprites/fan.png", 32, 32, 0f, Animation.PlayMode.LOOP_PINGPONG));
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Periodically check reactor temperature and auto-toggle the switch.
        new Loop<>(new InvokeAction<SmartCooler>(s -> s.autocontrol())).scheduleFor(this);
    }

    // Auto control with hysteresis: ON > 2500, OFF < 1500
    private void autocontrol() {
        if (reactor == null) return;
        int t = reactor.getTemperature();
        if (t > 2500) {
            turnOn();
        } else if (t < 1500) {
            turnOff();
        }
        // between 1500–2500 keep current state (hysteresis)
    }

    // ---------- Switchable ----------
    @Override
    public void turnOn() {
        switchedOn = true;
        // run only if we have power
        setRunning(powered);
    }

    @Override
    public void turnOff() {
        switchedOn = false;
        setRunning(false);
    }

    @Override
    public boolean isOn() {
        return switchedOn;
    }

    // ------- EnergyConsumer ----
    @Override
    public void setPowered(boolean powered) {
        this.powered = powered;
        // running depends on both power and switch
        setRunning(powered && switchedOn);
    }

    // ------ Repairable -----
    @Override
    public boolean repair() {
        // Nothing to fix for this cooler in current assignment
        return false;
    }
}
