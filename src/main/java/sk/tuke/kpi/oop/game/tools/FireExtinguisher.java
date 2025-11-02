package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Reactor;

public class FireExtinguisher extends BreakableTool<Reactor> {

    public FireExtinguisher() {
        super(1);   // one use only
        setAnimation(new Animation("sprites/extinguisher.png"));
    }

    @Override
    public boolean useWith(Reactor reactor) {
        if (!consumeUse()) return false;          // already empty

        int oldTemp = reactor.getTemperature();
        reactor.decreaseTemperature(oldTemp - 4000);   // cool down to 4000 °C
        reactor.setPowered(true);                      // visual change
        return true;                                   // success
    }
}
