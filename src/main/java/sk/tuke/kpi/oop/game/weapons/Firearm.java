package sk.tuke.kpi.oop.game.weapons;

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

    protected abstract Fireable createBullet();

    public Fireable fire() {
        if (currentAmmo > 0) {
            currentAmmo--;
            return createBullet();
        }
        return null;
    }
}
