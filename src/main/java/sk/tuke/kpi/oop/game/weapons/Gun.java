package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.Actor;

public class Gun extends Firearm {

    public Gun(int initialAmmo, int maxAmmo) {
        super(initialAmmo, maxAmmo);
    }

    public Gun(int initialAndMaxAmmo) {
        super(initialAndMaxAmmo);
    }

    @Override
    protected Fireable createBullet(Actor shooter) {
        // Odovzda strelca do konstruktora Bullet
        return new Bullet(shooter);
    }
}
