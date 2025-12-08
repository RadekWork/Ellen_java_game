package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;

import java.util.HashSet;
import java.util.Set;

public class Reactor extends AbstractActor implements Switchable, Repairable {

    private int temperature;
    private int damage;
    private Animation normalAnimation;
    private Animation hotAnimation;
    private Animation brokenAnimation;
    private Animation offAnimation;
    private Animation extinguishedAnimation; // New animation for extinguished state
    private boolean running;
    private Set<EnergyConsumer> devices;

    public Reactor() {
        temperature = 0;
        damage = 0;
        running = false;
        devices = new HashSet<>();

        normalAnimation = new Animation("sprites/reactor_on.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        hotAnimation = new Animation("sprites/reactor_hot.png", 80, 80, 0.05f, Animation.PlayMode.LOOP_PINGPONG);
        brokenAnimation = new Animation("sprites/reactor_broken.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        offAnimation = new Animation("sprites/reactor.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        extinguishedAnimation = new Animation("sprites/reactor_extinguished.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG); // Initialize new animation

        setAnimation(offAnimation); // Reactor starts in off state
    }

    public int getTemperature() {
        return temperature;
    }

    public int getDamage() {
        return damage;
    }

    public void increaseTemperature(int increment) {
        if (increment < 0 || damage == 100 || !running) {
            return;
        }

        float effectiveIncrement = increment;
        if (damage >= 33 && damage < 66) {
            effectiveIncrement *= 1.5;
        } else if (damage >= 66) {
            effectiveIncrement *= 2;
        }

        temperature += Math.ceil(effectiveIncrement);

        if (temperature > 2000) {
            int newDamage = (int) Math.floor((temperature - 2000) / 40.0);
            if (newDamage > damage) {
                damage = newDamage;
            }
        }

        if (temperature >= 6000) {
            damage = 100;
            turnOff(); // Reactor is destroyed, turn off
        }

        updateAnimation();
        updatePoweredDevices();
    }

    public void decreaseTemperature(int decrement) {
        if (decrement < 0 || damage == 100 || !running) {
            return;
        }

        if (damage >= 50) {
            decrement /= 2;
        }

        temperature -= decrement;
        if (temperature < 0) {
            temperature = 0;
        }

        updateAnimation();
        updatePoweredDevices();
    }

    private void updateAnimation() {
        if (damage == 100) {
            setAnimation(brokenAnimation);
            brokenAnimation.play();
            normalAnimation.stop();
            hotAnimation.stop();
            offAnimation.stop();
            extinguishedAnimation.stop(); // Stop extinguished animation
        } else if (temperature >= 4000) {
            setAnimation(hotAnimation);
            hotAnimation.play();
            normalAnimation.stop();
            brokenAnimation.stop();
            offAnimation.stop();
            extinguishedAnimation.stop(); // Stop extinguished animation
        } else if (running) {
            setAnimation(normalAnimation);
            normalAnimation.play();
            hotAnimation.stop();
            brokenAnimation.stop();
            offAnimation.stop();
            extinguishedAnimation.stop(); // Stop extinguished animation
        } else {
            setAnimation(offAnimation);
            offAnimation.play();
            normalAnimation.stop();
            hotAnimation.stop();
            brokenAnimation.stop();
            extinguishedAnimation.stop(); // Stop extinguished animation
        }

        // Doplňujúca úloha A.2: rýchlosť pulzovania animácie závisí od poškodenia
        if (damage < 33) {
            normalAnimation.setFrameDuration(0.1f);
            hotAnimation.setFrameDuration(0.05f);
        } else if (damage < 66) {
            normalAnimation.setFrameDuration(0.05f);
            hotAnimation.setFrameDuration(0.025f);
        } else {
            normalAnimation.setFrameDuration(0.025f);
            hotAnimation.setFrameDuration(0.0125f);
        }
    }

    @Override
    public void turnOn() {
        if (damage < 100) {
            running = true;
            updateAnimation();
            updatePoweredDevices();
        }
    }

    @Override
    public void turnOff() {
        running = false;
        updateAnimation();
        updatePoweredDevices();
    }

    @Override
    public boolean isOn() {
        return running;
    }

    @Override
    public boolean repair() {
        if (damage > 0 && damage < 100) {
            damage -= 50;
            if (damage < 0) {
                damage = 0;
            }
            updateAnimation();

            // Doplňujúca úloha A.1 (Cvičenie 2): úprava teploty pri oprave
            int oldTemperature = temperature;
            if (damage == 0) {
                temperature = 0;
            } else {
                int newTemperature = damage * 40 + 2000;
                if (newTemperature < oldTemperature) {
                    temperature = newTemperature;
                }
            }
            return true;
        }
        return false;
    }

    // New method for extinguishing the reactor
    public void extinguish() {
        temperature = 4000;
        setAnimation(extinguishedAnimation);
        extinguishedAnimation.play();
        normalAnimation.stop();
        hotAnimation.stop();
        brokenAnimation.stop();
        offAnimation.stop();
        updatePoweredDevices(); // Update devices as reactor state changed
    }

    public void addDevice(EnergyConsumer device) {
        devices.add(device);
        if (running && damage < 100) {
            device.setPowered(true);
        } else {
            device.setPowered(false);
        }
    }

    public void removeDevice(EnergyConsumer device) {
        devices.remove(device);
        device.setPowered(false);
    }

    private void updatePoweredDevices() {
        boolean powered = running && damage < 100;
        for (EnergyConsumer device : devices) {
            device.setPowered(powered);
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // new PerpetualReactorHeating(1).scheduleFor(this); // This will be handled by scenario
    }
}
