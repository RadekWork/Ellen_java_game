package sk.tuke.kpi.oop.game.scenarios;

import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.environment.AlienSpawnPoint;
import sk.tuke.kpi.oop.game.environment.Gem;
import sk.tuke.kpi.oop.game.items.UpgradePill;
import java.util.ArrayList;
import java.util.List;

/**
 * Container class holding references to all spawned objects from the map.
 * This allows easy access to spawned actors for game logic.
 */
public class SpawnedObjects {
    public List<AlienTurret> turrets;
    public List<AlienSpawnPoint> alienSpawns;
    public List<Gem> gems;
    public List<UpgradePill> upgradePills;

    public SpawnedObjects() {
        turrets = new ArrayList<>();
        alienSpawns = new ArrayList<>();
        gems = new ArrayList<>();
        upgradePills = new ArrayList<>();
    }

    public void printSummary() {
        System.out.println("=== Spawned Objects Summary ===");
        System.out.println("Turrets: " + turrets.size());
        System.out.println("Alien Spawns: " + alienSpawns.size());
        System.out.println("Gems: " + gems.size());
        System.out.println("Upgrade Pills: " + upgradePills.size());
        System.out.println("==============================");
    }
}
