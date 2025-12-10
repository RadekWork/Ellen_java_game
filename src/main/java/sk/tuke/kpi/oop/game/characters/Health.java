package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.Disposable;

import java.util.ArrayList;
import java.util.List;

public class Health {

    private int value;
    private int maxHealth;
    private List<FatigueEffect> fatigueEffects;
    private boolean fatiguedTriggered = false;

    @FunctionalInterface
    public interface FatigueEffect {
        void apply();
    }

    public Health(int initialHealth, int maximumHealth) {
        int init = initialHealth;
        int max = maximumHealth;
        if (init < 0) init = 0;
        if (max < 0) max = 0;
        if (init > max) init = max;

        this.value = init;
        this.maxHealth = max;
        this.fatigueEffects = new ArrayList<>();
    }

    public Health(int initialAndMaxHealth) {
        this(initialAndMaxHealth, initialAndMaxHealth);
    }

    public int getValue() {
        return value;
    }

    public void refill(int amount) {
        if (amount < 0) return;
        value += amount;
        if (value > maxHealth) {
            value = maxHealth;
        }
    }

    public void restore() {
        value = maxHealth;
    }

    public void drain(int amount) {
        if (amount < 0) return;
        value -= amount;
        if (value < 0) {
            value = 0;
        }
        checkFatigue();
    }

    public void exhaust() {
        value = 0;
        checkFatigue();
    }

    // Zmenený návratový typ z Disposable na void, aby zodpovedal testom.
    public void onFatigued(FatigueEffect effect) {
        if (effect == null) return;
        fatigueEffects.add(effect);
    }

    private void checkFatigue() {
        if (value == 0 && !fatiguedTriggered) {
            fatiguedTriggered = true;
            for (FatigueEffect effect : new ArrayList<>(fatigueEffects)) {
                try {
                    effect.apply();
                } catch (RuntimeException ex) {
                    // swallow exceptions from callbacks to avoid breaking game loop
                }
            }
        } else if (value > 0) {
            fatiguedTriggered = false; // Reset if health recovers
        }
    }
}
