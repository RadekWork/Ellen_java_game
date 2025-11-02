package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Reactor;

public class Mjolnir extends BreakableTool<Reactor> {

    public Mjolnir() {
        super(4);                       // 4 uses = full repair of 2 reactors
        setAnimation(new Animation("sprites/hammer.png"));   // you can swap sprite later
    }

    @Override
    public boolean useWith(Reactor reactor) {
        if (!consumeUse()) return false;      // tool broken
        return reactor.repair();              // reactor decides success
    }
}
