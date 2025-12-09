package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Scene;

import sk.tuke.kpi.oop.game.Armed;
import sk.tuke.kpi.oop.game.weapons.Fireable;
import sk.tuke.kpi.oop.game.weapons.Firearm;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;

/**
 * Akcia, ktorá zabezpečuje vystrelenie náboja z ozbrojeného aktéra.
 *
 * @param <A> Typ ozbrojeného aktéra, ktorý vykonáva akciu.
 */
public class Fire<A extends Armed> extends AbstractAction<A> {

    public Fire() {
        // Konštruktor akcie Fire.
    }

    @Override
    public void execute(float deltaTime) {
        A actor = getActor();
        // Ak nie je priradený žiadny aktér, akcia je hotová.
        if (actor == null) {
            setDone(true);
            return;
        }

        Firearm firearm = actor.getFirearm();
        // Ak aktér nemá zbraň, akcia je hotová.
        if (firearm == null) {
            setDone(true);
            return;
        }

        Fireable bullet = firearm.fire();
        // Ak sa podarilo vystreliť náboj (zbraň mala náboje).
        if (bullet != null) {
            Scene scene = actor.getScene();
            // Ak je aktér v scéne, pridáme náboj do scény a naplánujeme jeho pohyb.
            if (scene != null) {
                spawnBullet(scene, actor, bullet);
            }
        }
        setDone(true); // Akcia je jednorazová, po vykonaní je hotová.
    }

    /**
     * Pomocná metóda na umiestnenie a naplánovanie pohybu náboja v scéne.
     *
     * @param scene Scéna, do ktorej sa náboj pridá.
     * @param shooter Aktér, ktorý vystrelil.
     * @param bullet Vystrelený náboj.
     */
    private void spawnBullet(Scene scene, A shooter, Fireable bullet) {
        // Určí smer náboja na základe rotácie strelca.
        Direction direction = Direction.fromAngle(shooter.getAnimation().getRotation());
        // Vypočíta počiatočnú pozíciu náboja.
        int bulletX = calculateBulletX(shooter, bullet, direction);
        int bulletY = calculateBulletY(shooter, bullet, direction);

        bullet.setPosition(bulletX, bulletY);
        scene.addActor(bullet);
        // Naplánuje nekonečný pohyb náboja v danom smere.
        new Move<>(direction, Float.MAX_VALUE).scheduleFor((Movable) bullet);
    }

    /**
     * Vypočíta počiatočnú X-ovú súradnicu náboja.
     *
     * @param shooter Aktér, ktorý vystrelil.
     * @param bullet Vystrelený náboj.
     * @param direction Smer streľby.
     * @return Počiatočná X-ová súradnica náboja.
     */
    private int calculateBulletX(A shooter, Fireable bullet, Direction direction) {
        if (direction == Direction.EAST || direction == Direction.NORTH_EAST || direction == Direction.SOUTH_EAST) {
            return shooter.getPosX() + shooter.getWidth();
        } else if (direction == Direction.WEST || direction == Direction.NORTH_WEST || direction == Direction.SOUTH_WEST) {
            return shooter.getPosX() - bullet.getWidth();
        } else {
            return shooter.getPosX() + (shooter.getWidth() / 2) - (bullet.getWidth() / 2);
        }
    }

    /**
     * Vypočíta počiatočnú Y-ovú súradnicu náboja.
     *
     * @param shooter Aktér, ktorý vystrelil.
     * @param bullet Vystrelený náboj.
     * @param direction Smer streľby.
     * @return Počiatočná Y-ová súradnica náboja.
     */
    private int calculateBulletY(A shooter, Fireable bullet, Direction direction) {
        if (direction == Direction.NORTH || direction == Direction.NORTH_EAST || direction == Direction.NORTH_WEST) {
            return shooter.getPosY() + shooter.getHeight();
        } else if (direction == Direction.SOUTH || direction == Direction.SOUTH_EAST || direction == Direction.SOUTH_WEST) {
            return shooter.getPosY() - bullet.getHeight();
        } else {
            return shooter.getPosY() + (shooter.getHeight() / 2) - (bullet.getHeight() / 2);
        }
    }
}
