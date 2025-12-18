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

// Spravuje sekvenciu vylepseni pre mimozemske veze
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

    // Prida vezu na vylepsenie
    public void addTurret(AlienTurret turret) {
        turrets.add(turret);
        System.out.println(" Turret added to upgrade queue at (" + turret.getPosX() + ", " + turret.getPosY() + ")");
    }

    // Spusti sekvenciu vylepseni pre vsetky veze
    public void startUpgradeSequence() {
        System.out.println(" Starting upgrade sequence for " + turrets.size() + " turrets");

        // Naplanovanie vylepsenia pre kazdu vezu
        float delayIncrement = 0f;
        for (AlienTurret turret : turrets) {
            scheduleUpgradeForTurret(turret, 10f + delayIncrement);
            // Posunutie dalsich vylepseni o 5 sekund
            delayIncrement += 5f;
        }
    }

    // Naplanuje vylepsenie pre konkretnu vezu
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

        System.out.println(" Upgrade scheduled for turret in " + delay + " seconds");
    }

    // Spawne zberaca mimozemstanov blizko veze
    private void spawnAlienCollector(AlienTurret turret) {
        if (turret == null || turret.getScene() == null) {
            System.out.println("✗ Cannot spawn alien - turret no longer exists");
            return;
        }

        if (turret.isUpgraded()) {
            System.out.println("✗ Turret already upgraded, skipping");
            return;
        }

        // Spawne vylepsovaciu pilulku na urcenom mieste
        UpgradePill pill = new UpgradePill();
        scene.addActor(pill, pillSpawnX, pillSpawnY);
        System.out.println(" Upgrade pill spawned at (" + pillSpawnX + ", " + pillSpawnY + ")");

        // Vypocet pozicie spawnu blizko veze
        int spawnX = turret.getPosX() + 32;
        int spawnY = turret.getPosY();

        // Spawne zberaca mimozemstanov na pozicii veze
        AlienPillCollector collector = new AlienPillCollector(turret, pill, pillSpawnX, pillSpawnY);
        scene.addActor(collector, spawnX, spawnY);

        System.out.println(" AlienPillCollector spawned near turret at (" + spawnX + ", " + spawnY + ")");
    }

    // Zastavi vsetky naplanovane vylepsenia
    public void stop() {
        System.out.println(" Stopping all upgrade sequences");
        for (Disposable action : spawnActions) {
            if (action != null) {
                action.dispose();
            }
        }
        spawnActions.clear();
    }

    // Vrati pocet vezi vo fronte na vylepsenie
    public int getTurretCount() {
        return turrets.size();
    }

    // Vrati pocet uz vylepsenych vezi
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
