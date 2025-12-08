package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While; // Corrected import: using While for perpetual loop
import sk.tuke.kpi.gamelib.actions.ActionSequence; // Import ActionSequence
import sk.tuke.kpi.gamelib.actions.Wait; // Import Wait
import sk.tuke.kpi.gamelib.Disposable;

import java.util.Random;

public class DefectiveLight extends Light implements Repairable {

    private Disposable blinkingAction;
    private Random random = new Random();
    private boolean repaired = false;

    public DefectiveLight() {
        super();
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startBlinking();
    }

    private void startBlinking() {
        if (blinkingAction != null) {
            blinkingAction.dispose();
        }
        // Using While action with a predicate that always returns true for a perpetual loop
        blinkingAction = new While<>(() -> true, new Invoke<>(this::blink)).scheduleFor(this);
    }

    private void blink() {
        if (random.nextInt(20) == 0) { // 1 in 20 chance to toggle
            toggle();
        }
    }

    @Override
    public boolean repair() {
        if (!repaired) {
            repaired = true;
            if (blinkingAction != null) {
                blinkingAction.dispose();
            }
            turnOn(); // Turn on after repair
            // Schedule re-breaking after 10 seconds using ActionSequence and Wait
            new ActionSequence<>(
                new Wait<>(10f), // Wait for 10 seconds
                new Invoke<>(() -> {
                    repaired = false;
                    startBlinking();
                })
            ).scheduleFor(this);
            return true;
        }
        return false;
    }
}
