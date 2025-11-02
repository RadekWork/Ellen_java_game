package sk.tuke.kpi.oop.game;

import org.jetbrains.annotations.NotNull;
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
    private boolean temporarilyFixed;

    private void randomFlick() {
        if (!temporarilyFixed && isOn() && rnd.nextInt(21) == 1) {
            toggle();
        }
    }

    private void startFlicker() {
        if (flickerLoop != null) flickerLoop.dispose();
        flickerLoop = new Loop<>(new InvokeAction<>(dl -> randomFlick())).scheduleFor(this);
    }

    private void stopFlicker() {
        if (flickerLoop != null) {
            flickerLoop.dispose();
            flickerLoop = null;
        }
    }

    @Override
    public void addedToScene(@NotNull Scene scene) {
        super.addedToScene(scene);
        startFlicker();
    }

    @Override
    public boolean repair() {
        if (temporarilyFixed) return false;

        temporarilyFixed = true;
        stopFlicker();

        // schedule re-flicker after 10 s
        new ActionSequence<>(
            new WaitAction<DefectiveLight>(10f),
            new InvokeAction<DefectiveLight>(dl -> {
                temporarilyFixed = false;
                startFlicker();     // <-- ensure flickering resumes
            })
        ).scheduleFor(this);

        return true;
    }
}
