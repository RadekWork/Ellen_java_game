package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;

public class Cooler extends AbstractActor implements Switchable {

    private Reactor reactor;
    private boolean on = false;
    private Animation fanAnimation;

    public Cooler(Reactor reactor) {
        this.reactor = reactor;
        fanAnimation = new Animation("sprites/fan.png", 32, 32, 0.2f);
        setAnimation(fanAnimation);
        // Chladic zacina vo vypnutom stave
        fanAnimation.stop();
    }

    // Zmena na public
    public void coolReactor() {
        if (on && reactor != null) {
            reactor.decreaseTemperature(1);
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Pouzitie akcie While pre neustaly cyklus
        new While<>(() -> true, new Invoke<>(this::coolReactor)).scheduleFor(this);
    }

    @Override
    public void turnOn() {
        on = true;
        fanAnimation.play();
    }

    @Override
    public void turnOff() {
        on = false;
        fanAnimation.stop();
    }

    @Override
    public boolean isOn() {
        return on;
    }
}
