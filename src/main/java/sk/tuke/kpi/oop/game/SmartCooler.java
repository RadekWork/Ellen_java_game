package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.graphics.Animation;


// SmartCooler priamo implementuje rozhrania
public class SmartCooler extends Cooler implements Switchable, EnergyConsumer, Repairable {

    private final Reactor reactor;
    private boolean powered = false;
    // Rozlisenie od super.on
    private boolean smartCoolerSwitchedOn = false;

    public SmartCooler(Reactor reactor) {
        super(reactor);
        this.reactor = reactor;
        // Odlišný sprite pre inteligentný chladič
        setAnimation(new Animation("sprites/fan.png", 32, 32, 0f, Animation.PlayMode.LOOP_PINGPONG));
        // Zabezpečenie, že chladič je na začiatku vypnutý
        super.turnOff();
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Periodická kontrola teploty reaktora
        new While<>(() -> true, new Invoke<>(this::autocontrol)).scheduleFor(this);
    }

    // Automatické ovládanie s hysterézou
    private void autocontrol() {
        if (reactor == null) return;
        int t = reactor.getTemperature();
        if (t > 2500) {
            // Zavolá turnOn() z SmartCooler
            turnOn();
        } else if (t < 1500) {
            // Zavolá turnOff() z SmartCooler
            turnOff();
        }
        // Medzi 1500–2500 sa zachováva aktuálny stav
    }

    // Prepisane z Cooler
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

    // Priamo implementovane v SmartCooler
    @Override
    public void setPowered(boolean powered) {
        this.powered = powered;
        updateCoolerState();
    }

    private void updateCoolerState() {
        if (powered && smartCoolerSwitchedOn) {
            // Zapne animáciu ventilátora a interný stav 'on' v Cooler
            super.turnOn();
        } else {
            // Vypne animáciu ventilátora a interný stav 'on' v Cooler
            super.turnOff();
        }
    }

    // Priamo implementovane v SmartCooler
    @Override
    public boolean repair() {
        // V tejto ulohe nie je co opravovat
        return false;
    }
}
