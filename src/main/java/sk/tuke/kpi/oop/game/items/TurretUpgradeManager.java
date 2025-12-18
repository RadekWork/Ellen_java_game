package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.characters.AlienPillCollector;
import java.util.List;
import java.util.ArrayList;

/**
 * Manages the upgrade sequence for alien turrets.
 * Spawns an alien near each turret after 10 seconds, which collects
 * an upgrade pill, transforms into a carrier, and upgrades the turret.
 */
public class TurretUpgradeManager {
    private Scene scene;
    private List<AlienTurret> turrets;
    private int pillSpawnX;
    private int pillSpawnY;
    private List<Disposable> spawnActions;

    public TurretUpgradeManager(Scene scene, int pillSpawnX, int pillSpawnY) {
        this.scene = scene;
        this.pillSpawnX = pillSpawnX;
        this.pillSpawnY = pillSpawnY;
        this.turrets = new ArrayList<>();
        this.spawnActions = new ArrayList<>();
    }

    /**
     * Adds a turret to be upgraded.
     */
    public void addTurret(AlienTurret turret) {
        turrets.add(turret);
        System.out.println("✓ Turret added to upgrade queue at (" + turret.getPosX() + ", " + turret.getPosY() + ")");
    }

    /**
     * Starts the upgrade sequence for all turrets.
     * Each turret will spawn an alien collector after 10 seconds.
     */
    public void startUpgradeSequence() {
        System.out.println("✓ Starting upgrade sequence for " + turrets.size() + " turrets");

        // Schedule an upgrade for each turret
        float delayIncrement = 0f; // All start after 10s, or stagger them
        for (AlienTurret turret : turrets) {
            scheduleUpgradeForTurret(turret, 10f + delayIncrement);
            delayIncrement += 5f; // Stagger subsequent upgrades by 5 seconds
        }
    }

    /**
     * Schedules an upgrade for a specific turret.
     */
    private void scheduleUpgradeForTurret(AlienTurret turret, float delay) {
        if (turret == null || turret.getScene() == null) {
            System.out.println("✗ Cannot schedule upgrade - turret not in scene");
            return;
        }

        Disposable action = new ActionSequence<>(
            new Wait<>(delay),
            new Invoke<>(() -> spawnAlienCollector(turret))
        ).scheduleFor(turret);

        spawnActions.add(action);

        System.out.println("✓ Upgrade scheduled for turret in " + delay + " seconds");
    }

    /**
     * Spawns an alien collector near the turret.
     */
    private void spawnAlienCollector(AlienTurret turret) {
        if (turret == null || turret.getScene() == null) {
            System.out.println("✗ Cannot spawn alien - turret no longer exists");
            return;
        }

        if (turret.isUpgraded()) {
            System.out.println("✗ Turret already upgraded, skipping");
            return;
        }

        // Spawn the upgrade pill at the designated location
        UpgradePill pill = new UpgradePill();
        scene.addActor(pill, pillSpawnX, pillSpawnY);
        System.out.println("✓ Upgrade pill spawned at (" + pillSpawnX + ", " + pillSpawnY + ")");

        // Calculate spawn position near the turret (offset by 32 pixels to the right)
        int spawnX = turret.getPosX() + 32;
        int spawnY = turret.getPosY();

        // Spawn the alien collector at the turret's position
        AlienPillCollector collector = new AlienPillCollector(turret, pill, pillSpawnX, pillSpawnY);
        scene.addActor(collector, spawnX, spawnY);

        System.out.println("✓ AlienPillCollector spawned near turret at (" + spawnX + ", " + spawnY + ")");
    }

    /**
     * Stops all scheduled upgrades.
     */
    public void stop() {
        System.out.println("✓ Stopping all upgrade sequences");
        for (Disposable action : spawnActions) {
            if (action != null) {
                action.dispose();
            }
        }
        spawnActions.clear();
    }

    /**
     * Gets the number of turrets in the upgrade queue.
     */
    public int getTurretCount() {
        return turrets.size();
    }

    /**
     * Gets the number of turrets that are already upgraded.
     */
    public int getUpgradedCount() {
        int count = 0;
        for (AlienTurret turret : turrets) {
            if (turret.isUpgraded()) {
                count++;
            }
        }
        return count;
    }
}
