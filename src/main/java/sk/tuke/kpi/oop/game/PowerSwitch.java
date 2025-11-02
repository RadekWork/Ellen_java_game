package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.graphics.Color;

public class PowerSwitch extends AbstractActor {
    private final Switchable device;

    public PowerSwitch(Switchable device) {
        this.device = device;
        setAnimation(new Animation("sprites/switch.png"));
        updateTint();
    }

    public Switchable getDevice() { return device; }

    public void switchOn()  { device.turnOn();  updateTint(); }
    public void switchOff() { device.turnOff(); updateTint(); }

    private void updateTint() {
        getAnimation().setTint(device.isOn() ? Color.WHITE : Color.GRAY);
    }
}
