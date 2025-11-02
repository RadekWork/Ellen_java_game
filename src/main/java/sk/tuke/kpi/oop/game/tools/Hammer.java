package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Reactor;

public class Hammer extends BreakableTool<Reactor> {

    public Hammer() {
        super(1);                       // 1 use
        setAnimation(new Animation("sprites/hammer.png"));
    }

    @Override
    public boolean useWith(Reactor reactor) {
        if (!consumeUse()) return false;   // broken → fail
        return reactor.repair();           // reactor decides success
    }
}
