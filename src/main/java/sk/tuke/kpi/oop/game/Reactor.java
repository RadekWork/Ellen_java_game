package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Reactor extends AbstractActor {
    private int temperature;
    private int damage;
    private Animation normalA;
    private Animation hotA;
    private Animation brokenA;

    public Reactor() {
        // animácie
        normalA = new Animation("sprites/reactor_on.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        hotA = new Animation("sprites/reactor_hot.png", 80, 80, 0.05f, Animation.PlayMode.LOOP_PINGPONG);
        brokenA = new Animation("sprites/reactor_broken.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);

        // pociatocny stav
        temperature = 0;
        damage = 0;

        // nastavenie animácie
        setAnimation(normalA);
    }

    public int getTemperature() {
        return temperature;
    }

    public int getDamage() {
        return damage;
    }

    public void increaseTemperature(int increment) {
        if (increment < 0 || damage == 100) return;

        // Zvýšenie teploty podľa poškodenia
        if (damage >= 66) {
            temperature += Math.ceil(increment * 2.0);
        } else if (damage >= 33) {
            temperature += Math.ceil(increment * 1.5);
        } else {
            temperature += increment;
        }

        // Výpočet poškodenia
        if (temperature > 2000) {
            int newDamage = (int) (((temperature - 2000) / 4000.0) * 100);
            if (newDamage > damage) {
                damage = Math.min(newDamage, 100);
            }
        }

        // Aktualizácia animácie
        updateAnimation();
    }

    public void decreaseTemperature(int decrement) {
        if (decrement < 0 || damage == 100) return;

        // Zníženie teploty podľa poškodenia
        if (damage >= 50) {
            temperature -= decrement / 2;
        } else {
            temperature -= decrement;
        }

        // Teplota nesmie ísť pod 0
        if (temperature < 0) temperature = 0;

        // Aktualizácia animácie
        updateAnimation();
    }

    private void updateAnimation() {
        float frameDuration = 0.1f;
        if (damage > 66) {
            frameDuration = 0.05f;
        } else if (damage > 33) {
            frameDuration = 0.075f;
        }

        if (damage == 100) {
            brokenA = new Animation("sprites/reactor_broken.png", 80, 80, frameDuration, Animation.PlayMode.LOOP_PINGPONG);
            setAnimation(brokenA);
        } else if (temperature > 4000) {
            hotA = new Animation("sprites/reactor_hot.png", 80, 80, frameDuration, Animation.PlayMode.LOOP_PINGPONG);
            setAnimation(hotA);
        } else {
            normalA = new Animation("sprites/reactor_on.png", 80, 80, frameDuration, Animation.PlayMode.LOOP_PINGPONG);
            setAnimation(normalA);
        }
    }
}
