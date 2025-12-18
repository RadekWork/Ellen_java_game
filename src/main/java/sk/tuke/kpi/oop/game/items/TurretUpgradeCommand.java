package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.oop.game.characters.AlienTurret;

public class TurretUpgradeCommand implements UpgradeCommand {
    @Override
    public void execute(AlienTurret turret) {
        if (turret != null && !turret.isUpgraded()) {
            turret.upgrade();
        }
    }
}
