package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Light extends AbstractActor implements Switchable, EnergyConsumer, Repairable {

    private boolean isOn;
    private boolean isPowered;
    private boolean wasJustRepaired = false;   // for DefectiveLight extension

    public Light() {
        isOn = false;
        isPowered = false;
        updateAnimation();
    }

    /* ---------- Switchable ---------- */
    @Override
    public void turnOn()  { isOn = true;  updateAnimation(); }

    @Override
    public void turnOff() { isOn = false; updateAnimation(); }

    @Override
    public boolean isOn() { return isOn; }

    /** Used by DefectiveLight to flicker */
    public void toggle() {
        if (isOn) turnOff();
        else      turnOn();
    }

    /* ---------- EnergyConsumer ---------- */
    @Override
    public void setPowered(boolean powered) {
        isPowered = powered;
        updateAnimation();
    }

    /* ---------- Repairable ---------- */
    @Override
    public boolean repair() {
        if (wasJustRepaired) return false;
        wasJustRepaired = true;
        isOn = true;
        isPowered = true;
        updateAnimation();
        return true;
    }

    /* ---------- helper ---------- */
    private void updateAnimation() {
        if (isOn && isPowered) setAnimation(new Animation("sprites/light_on.png"));
        else                   setAnimation(new Animation("sprites/light_off.png"));
    }

    /* ---------- for DefectiveLight override ---------- */
    protected void resetRepairFlag() { wasJustRepaired = false; }
}
