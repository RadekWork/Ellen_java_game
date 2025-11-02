package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.actions.InvokeAction;
import sk.tuke.kpi.gamelib.framework.actions.Loop;

import java.util.Random;


public class DefectiveLight extends Light {
    private final Random rnd = new Random();

    private void randomFlick() {
        if (rnd.nextInt(21) == 1) toggle(); // 5 % šanca na zmenu
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        new Loop<>(new InvokeAction<DefectiveLight>(dl -> this.randomFlick()))
            .scheduleFor(this);
    }
}
