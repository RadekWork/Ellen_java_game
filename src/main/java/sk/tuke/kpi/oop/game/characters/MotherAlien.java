package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;

public class MotherAlien extends Alien {

    public MotherAlien() {
        this(new RandomlyMoving());
    }

    public MotherAlien(Behaviour<? super Alien> behaviour) {
        // Call the protected Alien constructor with specific health and behavior
        super(200, behaviour);

        // Using "alien.png" as a placeholder for the missing "mother.png"
        setAnimation(new Animation("sprites/alien.png", 32, 32, 0.2f, Animation.PlayMode.LOOP_PINGPONG));
        getAnimation().stop(); // Stop the animation initially
    }
}
