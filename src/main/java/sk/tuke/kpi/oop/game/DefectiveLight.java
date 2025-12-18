package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;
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
        // Pouzitie akcie While pre neustaly cyklus
        blinkingAction = new While<>(() -> true, new Invoke<>(this::blink)).scheduleFor(this);
    }

    private void blink() {
        // Sanca 1 ku 20 na prepnutie
        if (random.nextInt(20) == 0) {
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
            // Zapnutie po oprave
            turnOn();
            // Planovanie opatovneho pokazenia po 10 sekundach
            new ActionSequence<>(
                // Cakanie 10 sekund
                new Wait<>(10f),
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
