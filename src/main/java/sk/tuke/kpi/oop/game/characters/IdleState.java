package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.Actor;

public class IdleState implements TurretState {
    private AlienTurret turret;
    private float rotation = 0;

    public IdleState(AlienTurret turret) {
        this.turret = turret;
    }

    @Override
    public void update() {
        rotation += 2;
        if (rotation > 45) rotation = -45;

        Actor target = turret.findTarget();
        if (target != null) {
            turret.setTarget(target);
            turret.setState(new ShootingState(turret));
        }
    }
}
