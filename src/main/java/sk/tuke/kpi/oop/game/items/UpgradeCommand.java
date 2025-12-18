package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.oop.game.characters.AlienTurret;

public interface UpgradeCommand {
    void execute(AlienTurret turret);
}
