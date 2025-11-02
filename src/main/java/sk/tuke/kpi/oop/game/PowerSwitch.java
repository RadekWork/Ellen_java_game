package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.graphics.Color;

public class PowerSwitch extends AbstractActor {
    private Switchable device; // may be null

   //creating switch then connect
    public PowerSwitch() {
        this(null);
    }

    public PowerSwitch(Switchable device) {
        this.device = device;
        setAnimation(new Animation("sprites/switch.png"));
        updateTint();
    }


    public Switchable getDevice() {
        return device;
    }

    public void setDevice(Switchable device) {
        this.device = device;
        updateTint();
    }

    public void switchOn() {
        if (device != null) device.turnOn();
        updateTint();
    }

    public void switchOff() {
        if (device != null) device.turnOff();
        updateTint();
    }

    private void updateTint() {
        boolean on = (device != null) && device.isOn();
        getAnimation().setTint(on ? Color.WHITE : Color.GRAY);
    }
}
