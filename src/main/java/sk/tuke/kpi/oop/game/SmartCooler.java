package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While; // Corrected import: using While for perpetual loop
import sk.tuke.kpi.gamelib.graphics.Animation;


public class SmartCooler extends Cooler implements Switchable, EnergyConsumer, Repairable { // Re-added interfaces as SmartCooler implements them directly

    private final Reactor reactor;
    private boolean powered = false;
    private boolean smartCoolerSwitchedOn = false; // To distinguish from super.on

    public SmartCooler(Reactor reactor) {
        super(reactor);
        this.reactor = reactor;
        // Distinct sprite for smart cooler to avoid null animation
        setAnimation(new Animation("sprites/fan.png", 32, 32, 0f, Animation.PlayMode.LOOP_PINGPONG));
        super.turnOff(); // Ensure Cooler is off initially
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Periodically check reactor temperature and auto-toggle the switch.
        new While<>(() -> true, new Invoke<>(this::autocontrol)).scheduleFor(this); // Using While for perpetual loop
    }

    // Auto control with hysteresis: ON > 2500, OFF < 1500
    private void autocontrol() {
        if (reactor == null) return;
        int t = reactor.getTemperature();
        if (t > 2500) {
            turnOn(); // Call SmartCooler's turnOn
        } else if (t < 1500) {
            turnOff(); // Call SmartCooler's turnOff
        }
        // between 1500–2500 keep current state (hysteresis)
    }

    // ---------- Switchable (overridden from Cooler) ----------
    @Override
    public void turnOn() {
        smartCoolerSwitchedOn = true;
        updateCoolerState();
    }

    @Override
    public void turnOff() {
        smartCoolerSwitchedOn = false;
        updateCoolerState();
    }

    @Override
    public boolean isOn() {
        return smartCoolerSwitchedOn;
    }

    // ------- EnergyConsumer (implemented directly by SmartCooler) ----
    @Override
    public void setPowered(boolean powered) {
        this.powered = powered;
        updateCoolerState();
    }

    private void updateCoolerState() {
        if (powered && smartCoolerSwitchedOn) {
            super.turnOn(); // Turn on the fan animation and internal 'on' state of Cooler
        } else {
            super.turnOff(); // Turn off the fan animation and internal 'on' state of Cooler
        }
    }

    // ------ Repairable (implemented directly by SmartCooler) -----
    @Override
    public boolean repair() {
        // Nothing to fix for this cooler in current assignment
        return false;
    }
}
