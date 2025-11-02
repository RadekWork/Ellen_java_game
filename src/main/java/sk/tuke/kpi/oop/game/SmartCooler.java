package sk.tuke.kpi.oop.game;

public class SmartCooler extends Cooler implements Switchable, EnergyConsumer, Repairable {

    private boolean powered = false;     // has electricity from reactor
    private boolean switchedOn = false;  // user toggled on

    public SmartCooler(Reactor reactor) {
        super(reactor);
    }

    /* ---------- Switchable ---------- */
    @Override
    public void turnOn()  { switchedOn = true;  setRunning(powered && switchedOn); }

    @Override
    public void turnOff() { switchedOn = false; setRunning(false); }

    @Override
    public boolean isOn() { return switchedOn; }

    /* ---------- EnergyConsumer ---------- */
    @Override
    public void setPowered(boolean powered) {
        this.powered = powered;
        setRunning(powered && switchedOn);
    }

    /* ---------- Repairable ---------- */
    @Override
    public boolean repair() {
        // Nothing to fix for cooler in this spec
        return false;
    }
}
