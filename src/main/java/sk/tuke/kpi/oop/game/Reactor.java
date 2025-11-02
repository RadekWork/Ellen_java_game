package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.actions.PerpetualReactorHeating;

import java.util.HashSet;
import java.util.Set;

public class Reactor extends AbstractActor implements Switchable, EnergyConsumer, Repairable {

    /* ---------- state ---------- */
    private int temperature;      // 0 .. 6000
    private int damage;           // 0 .. 100
    private boolean running;      // on / off

    /* ---------- animations ---------- */
    private final Animation normalAnimation;
    private final Animation hotAnimation;
    private final Animation brokenAnimation;
    private final Animation offAnimation;

    /* ---------- energy consumers ---------- */
    private final Set<EnergyConsumer> devices = new HashSet<>();
    private Light legacyLight;   // optional backward compatibility

    /* ---------- heating action ---------- */
    private Disposable heatingAction; // scheduled PerpetualReactorHeating

    public Reactor() {
        temperature = 0;
        damage = 0;
        running = false;

        normalAnimation = new Animation("sprites/reactor_on.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        hotAnimation = new Animation("sprites/reactor_hot.png", 80, 80, 0.05f, Animation.PlayMode.LOOP_PINGPONG);
        brokenAnimation = new Animation("sprites/reactor_broken.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        offAnimation = new Animation("sprites/reactor.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);

        updateAnimation();
    }

    // -------- Switchable --------
    @Override
    public void turnOn() {
        if (damage < 100) {
            running = true;
            updateDevices();
            scheduleHeatingIfNeeded();      // ensure background heating gets scheduled
            updateAnimation();
        }
    }

    @Override
    public void turnOff() {
        running = false;
        updateDevices();
        updateAnimation();
    }

    @Override
    public boolean isOn() {
        return running;
    }

    // -------- EnergyConsumer (ignored; reactor is a source here) --------
    @Override
    public void setPowered(boolean powered) { }

    // -------- Repairable --------
    @Override
    public boolean repair() {
        if (damage == 0 || damage == 100) return false;

        damage = Math.max(damage - 50, 0);


        if (temperature > 2000) {
            temperature = 2000 + damage * 40;
        }

        updateDevices();
        updateAnimation();
        return true;
    }

    // -------- temperature control --------
    public void increaseTemperature(int increment) {
        if (increment < 0 || damage == 100 || !running) return;

        if (damage >= 66)      temperature += (int) Math.ceil(increment * 2.0);
        else if (damage >= 33) temperature += (int) Math.ceil(increment * 1.5);
        else                   temperature += increment;

        if (temperature > 2000) {
            int newDamage = (temperature - 2000) / 40;
            if (newDamage > damage) damage = Math.min(newDamage, 100);
        }

        if (temperature >= 6000) {
            damage = 100;
            running = false;
        }

        if (damage == 100) {
            updateDevices(); // ensure consumers lose power
        }
        updateAnimation();
    }
    public boolean extinguish() {
        if (damage == 100) return false;

        int before = temperature;

        temperature = Math.max(0, temperature - 400);

        updateAnimation();
        return temperature < before;
    }

    public void decreaseTemperature(int decrement) {
        if (decrement < 0 || damage == 100 || !running) return;
        if (damage >= 50) temperature -= decrement / 2;
        else              temperature -= decrement;
        if (temperature < 0) temperature = 0;
        updateAnimation();
    }

    public int getTemperature() {
        return temperature;
    }

    @SuppressWarnings("unused")
    public int getDamage() {
        return damage;
    }

    // ----- device connection --------
    public void addDevice(EnergyConsumer device) {
        devices.add(device);
        updateDevices();
    }

    @SuppressWarnings("unused")
    public void removeDevice(EnergyConsumer device) {
        if (device != null) device.setPowered(false); // notify immediately
        devices.remove(device);
        updateDevices();
    }

    @SuppressWarnings("unused")
    public void addLight(Light light) {
        legacyLight = light;
        updateDevices();
    }

    @SuppressWarnings("unused")
    public void removeLight() {
        if (legacyLight != null) {
            legacyLight.setPowered(false);
            legacyLight = null;
        }
    }

    // ----- helpers --------
    private void updateDevices() {
        boolean power = running && damage < 100;
        for (EnergyConsumer d : devices) {
            if (d != null) d.setPowered(power);
        }
        if (legacyLight != null) legacyLight.setPowered(power);
    }

    private void updateAnimation() {
        if (damage == 100) { setAnimation(brokenAnimation); return; }
        if (!running)      { setAnimation(offAnimation);    return; }
        if (temperature >= 4000) { setAnimation(hotAnimation); return; }
        setAnimation(normalAnimation);
    }

    private void scheduleHeatingIfNeeded() {
        // pass required step parameter (1) to the action constructor
        if (heatingAction == null && getScene() != null && running && temperature < 4000 && damage < 33) {
            heatingAction = new PerpetualReactorHeating(1).scheduleFor(this); // <-- fixed
        }
    }

    // --- optional tool helpers (compatibility only) ---
    @SuppressWarnings("unused")
    public void repairWith(sk.tuke.kpi.oop.game.tools.Hammer hammer) {
        if (hammer != null) hammer.useWith(this);
    }

    @SuppressWarnings("unused")
    public void extinguishWith(sk.tuke.kpi.oop.game.tools.FireExtinguisher extinguisher) {
        if (extinguisher != null) extinguisher.useWith(this);
    }

}
