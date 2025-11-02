package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.actions.CoolerAction;

public class Cooler extends AbstractActor {
    private Reactor reactor;
    private boolean running = false;

    public Cooler(Reactor reactor) {
        this.reactor = reactor;
        setAnimation(new Animation("sprites/fan.png", 32, 32, 0.2f));
        getAnimation().pause();            // na začiatku vypnuté
    }

    public void setRunning(boolean running) {
        this.running = running;
        if (running) getAnimation().play();
        else getAnimation().pause();
    }

    public void coolReactor() {
        if (running && reactor != null) {
            reactor.decreaseTemperature(1);
        }
    }

    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        new Loop<>(new CoolerAction()).scheduleFor(this);
    }

    Reactor getReactor() {   // no modifier = package-private
        return reactor;
    }
}
