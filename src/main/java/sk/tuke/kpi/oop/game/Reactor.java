package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.tools.Hammer;
import sk.tuke.kpi.oop.game.tools.FireExtinguisher;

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
    private Light legacyLight;   // backward compatibility with Light

    /* ---------- construction ---------- */
    public Reactor() {
        temperature = 0;
        damage      = 0;
        running     = false;

        normalAnimation  = new Animation("sprites/reactor_on.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        hotAnimation     = new Animation("sprites/reactor_hot.png", 80, 80, 0.05f, Animation.PlayMode.LOOP_PINGPONG);
        brokenAnimation  = new Animation("sprites/reactor_broken.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        offAnimation     = new Animation("sprites/reactor.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);

        updateAnimation();
    }

    /* ---------- Switchable ---------- */
    @Override
    public void turnOn() {
        if (damage < 100) {
            running = true;
            updateDevices();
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

    /* ---------- EnergyConsumer ---------- */
    @Override
    public void setPowered(boolean powered) {
        // Reactor doesn’t consume external power
    }

    /* ---------- Repairable ---------- */
    @Override
    public boolean repair() {
        if (damage == 0 || damage == 100) return false;
        damage = Math.max(damage - 50, 0);
        updateDevices();
        updateAnimation();
        return true;
    }

    /* ---------- temperature ---------- */
    public void increaseTemperature(int increment) {
        if (increment < 0 || damage == 100 || !running) return;

        if (damage >= 66)      temperature += Math.ceil(increment * 2.0);
        else if (damage >= 33) temperature += Math.ceil(increment * 1.5);
        else                   temperature += increment;

        if (temperature > 2000) {
            int newDamage = (int) (((temperature - 2000) / 4000.0) * 100);
            damage = Math.min(Math.max(damage, newDamage), 100);
        }
        if (temperature >= 6000) {
            damage = 100;
            running = false;
        }

        updateDevices();
        updateAnimation();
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

    public int getDamage() {
        return damage;
    }

    /* ---------- device connection ---------- */
    public void addDevice(EnergyConsumer device) {
        devices.add(device);
        updateDevices();
    }

    public void removeDevice(EnergyConsumer device) {
        devices.remove(device);
        updateDevices();
    }

    /* ---------- legacy Light support ---------- */
    public void addLight(Light light) {
        legacyLight = light;
        updateDevices();
    }

    public void removeLight() {
        if (legacyLight != null) {
            legacyLight.setPowered(false);
            legacyLight = null;
        }
    }

    /* ---------- helpers ---------- */
    private void updateDevices() {
        boolean power = running && damage < 100;
        // power all registered EnergyConsumer devices
        for (EnergyConsumer d : devices) {
            if (d != null) d.setPowered(power);
        }
        // legacy Light support
        if (legacyLight != null) legacyLight.setPowered(power);
    }

    private void updateAnimation() {
        if (!running) {
            setAnimation(offAnimation);
            return;
        }
        if (damage == 100) {
            setAnimation(brokenAnimation);
            return;
        }
        if (temperature >= 4000) {
            setAnimation(hotAnimation);
            return;
        }
        setAnimation(normalAnimation);
    }

    /* ---------- interactions with tools ---------- */
    public boolean repairWith(Hammer hammer) {
        if (hammer == null) return false;
        // Delegate to hammer's own durability logic
        return hammer.useWith(this);
    }

    public void extinguishWith(FireExtinguisher extinguisher) {
        if (extinguisher != null) extinguisher.useWith(this);
    }
}
