package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.oop.game.actions.InvokeAction;
import sk.tuke.kpi.oop.game.actions.ActionSequence;
import sk.tuke.kpi.oop.game.actions.WaitAction;

import java.util.Random;

public class DefectiveLight extends Light implements Repairable {
    private final Random rnd = new Random();

    private Disposable flickerLoop;
    private Disposable relapseTimer;
    private boolean temporarilyFixed;

    private void randomFlick() {
        // ~5% chance
        if (rnd.nextInt(21) == 1) toggle();
    }

    private void startFlicker() {
        if (flickerLoop != null) flickerLoop.dispose();
        flickerLoop = new Loop<>(new InvokeAction<DefectiveLight>(dl -> this.randomFlick()))
            .scheduleFor(this);
    }

    private void stopFlicker() {
        if (flickerLoop != null) {
            flickerLoop.dispose();
            flickerLoop = null;
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startFlicker();
    }

    @Override
    public boolean repair() {
        // If it's already in the 10s repaired window, don't restart it
        if (temporarilyFixed) return false;

        temporarilyFixed = true;
        stopFlicker();  // stop the random toggling

        // After 10 seconds, the light becomes defective again (flicker resumes)
        relapseTimer = new ActionSequence<>(
            new WaitAction<DefectiveLight>(10f),
            new InvokeAction<DefectiveLight>(dl -> {
                temporarilyFixed = false;
                startFlicker();
            })
        ).scheduleFor(this);

        return true;
    }
}
