package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.DefectiveLight;

public class Wrench extends BreakableTool<DefectiveLight> {

    public Wrench() {
        super(2); // two uses
        setAnimation(new Animation("sprites/wrench.png"));
    }

    @Override
    public boolean useWith(DefectiveLight light) {
        if (light == null) return false;
        if (!consumeUse()) return false;           // no uses left → fail

        // Try to repair the light. If repair() returns false, this still consumes a use
        // (same semantics as other tools in your project).
        return light.repair();
    }
}
