package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.graphics.Color;

public class PowerSwitch extends AbstractActor {

    private Switchable device;

    public PowerSwitch(Switchable device) {
        this.device = device;
        Animation switchAnimation = new Animation("sprites/switch.png");
        setAnimation(switchAnimation);
        updateColor();
    }

    public Switchable getDevice() {
        return device;
    }

    public void switchOn() {
        if (device != null) {
            device.turnOn();
            updateColor();
        }
    }

    public void switchOff() {
        if (device != null) {
            device.turnOff();
            updateColor();
        }
    }

    public void toggle() {
        if (device != null) {
            if (device.isOn()) {
                device.turnOff();
            } else {
                device.turnOn();
            }
            updateColor();
        }
    }

    private void updateColor() {
        if (device != null && device.isOn()) {
            getAnimation().setTint(Color.WHITE);
        } else {
            getAnimation().setTint(Color.GRAY);
        }
    }
}
