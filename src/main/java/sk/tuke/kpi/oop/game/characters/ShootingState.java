package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.Actor;

public class ShootingState implements TurretState {
    private AlienTurret turret;
    private float timeSinceLastShot = 0;

    public ShootingState(AlienTurret turret) {
        this.turret = turret;
    }

    @Override
    public void update() {
        Actor target = turret.getTarget();

        if (target == null || target.getScene() == null) {
            turret.setState(new IdleState(turret));
            return;
        }

        if (target instanceof Alive) {
            Alive aliveTarget = (Alive) target;
            if (aliveTarget.getHealth().getValue() <= 0) {
                turret.setState(new IdleState(turret));
                return;
            }
        }

        timeSinceLastShot += 0.1f;
        float shootInterval = 1.0f / turret.getFireRate();

        if (timeSinceLastShot >= shootInterval) {
            turret.shootAt(target);
            timeSinceLastShot = 0;
        }

        Actor newTarget = turret.findTarget();
        if (newTarget == null) {
            turret.setState(new IdleState(turret));
        }
    }
}
