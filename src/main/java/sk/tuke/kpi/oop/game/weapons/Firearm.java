package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.Actor;

public abstract class Firearm {

    private int currentAmmo;
    private int maxAmmo;

    public Firearm(int initialAmmo, int maxAmmo) {
        this.currentAmmo = initialAmmo;
        this.maxAmmo = maxAmmo;
    }

    public Firearm(int initialAndMaxAmmo) {
        this(initialAndMaxAmmo, initialAndMaxAmmo);
    }

    public int getAmmo() {
        return currentAmmo;
    }

    public void reload(int newAmmo) {
        currentAmmo += newAmmo;
        if (currentAmmo > maxAmmo) {
            currentAmmo = maxAmmo;
        }
    }

    // FIXED: Now accepts shooter parameter
    protected abstract Fireable createBullet(Actor shooter);

    // FIXED: Pass shooter to createBullet
    public Fireable fire(Actor shooter) {
        if (currentAmmo > 0) {
            currentAmmo--;
            return createBullet(shooter);
        }
        return null;
    }

    // Keep backward compatibility for code that doesn't pass shooter
    public Fireable fire() {
        return fire(null);
    }
}
