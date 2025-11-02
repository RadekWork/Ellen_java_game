package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.tools.Hammer;

public class Reactor extends AbstractActor {
    /* --- stavové premenné ------------------------------------------- */
    private int temperature;      // 0 .. 6000
    private int damage;           // 0 .. 100
    private boolean running;      // true = zapnutý

    /* --- animácie -------------------------------------------------- */
    private final Animation normalAnimation;
    private final Animation hotAnimation;
    private final Animation brokenAnimation;
    private final Animation offAnimation;

    /* --- prepojenie so spotrebičom -------------------------------- */
    private Light connectedLight;

    /* --- konštruktor ---------------------------------------------- */
    public Reactor() {
        temperature = 0;
        damage      = 0;
        running     = false;                // podľa zadania začína vypnutý

        normalAnimation  = new Animation("sprites/reactor_on.png",        80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        hotAnimation     = new Animation("sprites/reactor_hot.png",       80, 80, 0.05f, Animation.PlayMode.LOOP_PINGPONG);
        brokenAnimation  = new Animation("sprites/reactor_broken.png",    80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        offAnimation     = new Animation("sprites/reactor.png",       80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);

        updateAnimation();
    }

    /* --- getery --------------------------------------------------- */
    public int getTemperature() { return temperature; }
    public int getDamage()      { return damage; }
    public boolean isRunning()  { return running; }

    /* --- zapínanie / vypínanie ------------------------------------ */
    public void turnOn() {
        if (damage < 100) {          // zničený reaktor už nenaštartuješ
            running = true;
            updateLightState();
            updateAnimation();
        }
    }

    public void turnOff() {
        running = false;
        updateLightState();
        updateAnimation();
    }

    /* --- teplota -------------------------------------------------- */
    public void increaseTemperature(int increment) {
        if (increment < 0 || damage == 100 || !running) return;

        // zrýchlenie ohrevu podľa poškodenia
        if (damage >= 66)      temperature += Math.ceil(increment * 2.0);
        else if (damage >= 33) temperature += Math.ceil(increment * 1.5);
        else                   temperature += increment;

        // poškodenie
        if (temperature > 2000) {
            int newDamage = (int)(((temperature - 2000) / 4000.0) * 100);
            damage = Math.min(Math.max(damage, newDamage), 100);
        }
        if (temperature >= 6000) {     // explózia
            damage = 100;
            running = false;           // vypne sa pri zničení
        }

        updateLightState();
        updateAnimation();
    }

    public void decreaseTemperature(int decrement) {
        if (decrement < 0 || damage == 100 || !running) return;

        // účinnosť ochladzovania klesá pri poškodení
        if (damage >= 50) temperature -= decrement / 2;
        else              temperature -= decrement;

        if (temperature < 0) temperature = 0;

        updateAnimation();
    }

    /* --- oprava kladivom ------------------------------------------ */
    public void repairWith(Hammer hammer) {
        if (hammer == null || damage == 0 || damage == 100) return;

        hammer.use();                  // spotrebuj kladivo
        int oldDamage = damage;
        damage = Math.max(damage - 50, 0);

        // úprava teploty podľa nového poškodenia (invertovaný vzťah)
        if (damage == 0) temperature = 0;
        else {
            int newTemp = (int)(2000 + (damage - 33) * 4000.0 / 67);
            if (newTemp < temperature) temperature = newTemp;
        }

        updateLightState();
        updateAnimation();
    }

    /* --- pripojenie svetla --------------------------------------- */
    public void addLight(Light light) {
        connectedLight = light;
        updateLightState();
    }

    public void removeLight() {
        if (connectedLight != null) {
            connectedLight.setElectricityFlow(false);
            connectedLight = null;
        }
    }

    private void updateLightState() {
        if (connectedLight != null) {
            boolean powered = running && damage < 100;
            connectedLight.setElectricityFlow(powered);
        }
    }

    /* --- interná aktualizácia animácie --------------------------- */
    private void updateAnimation() {
        if (damage == 100)            setAnimation(brokenAnimation);
        else if (!running)            setAnimation(offAnimation);
        else if (temperature > 4000)  setAnimation(hotAnimation);
        else                          setAnimation(normalAnimation);
    }
}
