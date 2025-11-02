package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Reactor;

public class Hammer extends BreakableTool<Reactor> {

    public Hammer() {
        this(1);
    }

    protected Hammer(int uses) {
        super(uses);
        setAnimation(new Animation("sprites/hammer.png"));
    }

    @Override
    public void useWith(Reactor reactor) {
        super.useWith(reactor);      // consume & maybe remove
        if (reactor == null) return; // must not throw on null
        reactor.repair();            // repair()’s boolean return value is ignored by the tool API
    }
}
