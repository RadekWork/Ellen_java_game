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

    public Health(int initialHealth, int maxHealth) {
        if (initialHealth < 0) initialHealth = 0;
        if (maxHealth < 0) maxHealth = 0;
        if (initialHealth > maxHealth) initialHealth = maxHealth;

        this.value = initialHealth;
        this.maxHealth = maxHealth;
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

    public Disposable onFatigued(FatigueEffect effect) {
        fatigueEffects.add(effect);
        return () -> fatigueEffects.remove(effect);
    }

    private void checkFatigue() {
        if (value == 0 && !fatiguedTriggered) {
            fatiguedTriggered = true;
            for (FatigueEffect effect : fatigueEffects) {
                effect.apply();
            }
        } else if (value > 0) {
            fatiguedTriggered = false; // Reset if health recovers
        }
    }
}
