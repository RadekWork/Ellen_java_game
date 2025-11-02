package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.graphics.Animation;

public class Mjolnir extends BreakableTool {
    public Mjolnir() {
        super(4); // 4 použitia = plná oprava 2 reaktorov
        setAnimation(new Animation("sprites/hammer.png")); // môžeš neskôr dať vlastný sprite
    }
}
