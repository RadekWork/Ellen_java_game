package sk.tuke.kpi.oop.game;

public class SmartCooler extends Cooler {
    public SmartCooler(Reactor reactor) {
        super(reactor);
    }

    @Override
    public void coolReactor() {   // same visibility → legal override
        Reactor r = getReactor();
        if (r == null) return;

        int t = r.getTemperature();
        setRunning(t > 2500);
        if (t < 1500) setRunning(false);

        super.coolReactor();
    }
}
