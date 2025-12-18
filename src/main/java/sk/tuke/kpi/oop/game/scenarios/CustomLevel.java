package sk.tuke.kpi.oop.game.scenarios;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.When;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.environment.*;
import sk.tuke.kpi.oop.game.items.*;
import sk.tuke.kpi.oop.game.openables.Door;
import sk.tuke.kpi.oop.game.openables.LockedDoor;
import sk.tuke.kpi.oop.game.items.TurretUpgradeManager;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.ShooterController;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

/**
 * Custom level with hybrid spawning:
 * - Tries to load from TMX first
 * - Falls back to hardcoded positions if TMX fails
 * - Always spawns 10 upgrade pills procedurally
 */
public class CustomLevel extends AbstractActor implements SceneListener {

    private static final String MAP_PATH = "maps/ownlvl.tmx";
    private static final int MAP_WIDTH = 25 * 16;
    private static final int MAP_HEIGHT = 25 * 16;
    private static final int UPGRADE_PILL_COUNT = 10;
    private static final int MIN_DISTANCE = 40;

    private Ripley ripley;
    private List<AlienTurret> turrets;
    private List<Gem> gems;
    private List<AlienSpawnPoint> alienSpawns;
    private List<UpgradePill> upgradePills;

    private Portal portal;
    private LockedDoor exitDoor;
    private boolean keyObtained = false;
    private Random random = new Random();

    private Disposable movableControllerDisposable;
    private Disposable keeperControllerDisposable;
    private Disposable shooterControllerDisposable;
    private TurretUpgradeManager upgradeManager;

    @Override
    public void sceneInitialized(Scene scene) {
        turrets = new ArrayList<>();
        gems = new ArrayList<>();
        alienSpawns = new ArrayList<>();
        upgradePills = new ArrayList<>();

        System.out.println("=== Setting up Custom Level ===");


        createHardcodedObjects(scene);


        // Setup game elements
        createRipley(scene);
        setupKeyGem();
        createDoor(scene);
        createPortal(scene);
        spawnUpgradePills(scene);
        setupUpgradeSystem(scene);

        // Setup controllers
        setupControllers(scene);
        scene.getGame().pushActorContainer(ripley.getBackpack());

        // Monitor game events
        monitorKeyPickup(scene);
        subscribeToEvents(scene);

        logLoadedActors();
    }

    /**
     * Attempts to load objects from TMX file.
     * Returns true if successful, false otherwise.
     */


    /**
     * Creates objects using hardcoded positions (fallback).
     * Based on the TMX object layer data.
     */
    private void createHardcodedObjects(Scene scene) {
        // Turret positions from TMX (adjusted with offsets)
        int[][] turretPositions = {
            {250, 50},
            {120, 120},
            {250, 280},
            {110, 300}
        };

        for (int[] pos : turretPositions) {
            AlienTurret turret = new AlienTurret();
            scene.addActor(turret, pos[0], pos[1]);
            turrets.add(turret);
        }
        System.out.println("✓ Created " + turrets.size() + " turrets (hardcoded)");

        // Alien spawn positions from TMX
        int[][] spawnPositions = {
            {240, 190},
            {180, 90},
            {120, 170}
        };

        for (int[] pos : spawnPositions) {
            AlienSpawnPoint spawn = new AlienSpawnPoint(2, 15f);
            scene.addActor(spawn, pos[0], pos[1]);
            alienSpawns.add(spawn);
        }
        System.out.println("✓ Created " + alienSpawns.size() + " alien spawns (hardcoded)");

        // Gem positions from TMX
        int[][] gemPositions = {
            {350 + 13, 20 + 12},  // object id="35"
            {350 + 13, 55 + 12},  // object id="36"
            {348 + 13, 89 + 12},  // object id="37"
            {346 + 13, 347 + 12}, // object id="38"
            {347 + 13, 309 + 12}, // object id="39"
            {108 + 13, 350 + 12}, // object id="40"
            {154 + 13, 349 + 12}, // object id="41"
            {102 + 13, 19 + 12},  // object id="42"
            {140 + 13, 19 + 12}   // object id="43"
        };

        for (int[] pos : gemPositions) {
            Gem gem = new Gem(new RandomDropStrategy());
            scene.addActor(gem, pos[0], pos[1]);
            gems.add(gem);
        }
        System.out.println("✓ Created " + gems.size() + " gems (hardcoded)");
    }

    @Override
    public void sceneUpdating(Scene scene) {
        if (ripley != null) {
            ripley.showRipleyState();
        }
    }

    private void createRipley(Scene scene) {
        ripley = scene.getActors().stream()
            .filter(Ripley.class::isInstance)
            .map(Ripley.class::cast)
            .findFirst()
            .orElse(null);

        if (ripley == null) {
            ripley = new Ripley();
            scene.addActor(ripley, 25, 25);
            System.out.println("✓ Created Ripley at (24, 343)");
        } else {
            System.out.println("✓ Found Ripley from map");
        }
    }

    private void setupKeyGem() {
        if (gems.isEmpty()) {
            System.out.println("⚠ No gems available for key drop");
            return;
        }

        int keyGemIndex = random.nextInt(gems.size());
        Gem keyGem = gems.get(keyGemIndex);
        keyGem.setDropStrategy(new KeyDropStrategy());

        System.out.println("✓ Key will drop from gem #" + (keyGemIndex + 1));
    }

    private void createDoor(Scene scene) {
        exitDoor = new LockedDoor("Exit Door", Door.Orientation.HORIZONTAL);
        scene.addActor(exitDoor, 160, 78);
        System.out.println("✓ Created locked door");
    }

    private void createPortal(Scene scene) {
        portal = new Portal();
        System.out.println("✓ Portal created (spawns on key pickup)");
    }

    private void spawnUpgradePills(Scene scene) {
        List<Position> occupiedPositions = getOccupiedPositions();
        List<Position> pillPositions = new ArrayList<>();
        int attempts = 0;
        int maxAttempts = 1000;

        System.out.println("✓ Spawning " + UPGRADE_PILL_COUNT + " upgrade pills...");

        while (pillPositions.size() < UPGRADE_PILL_COUNT && attempts < maxAttempts) {
            attempts++;

            int x = 32 + random.nextInt(MAP_WIDTH - 64);
            int y = 32 + random.nextInt(MAP_HEIGHT - 64);

            Position candidate = new Position(x, y);

            if (isValidPosition(candidate, occupiedPositions, pillPositions)) {
                UpgradePill pill = new UpgradePill();
                scene.addActor(pill, x, y);
                pillPositions.add(candidate);
                upgradePills.add(pill);
            }
        }

        System.out.println("✓ Spawned " + pillPositions.size() + "/" + UPGRADE_PILL_COUNT + " upgrade pills");
    }

    private List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>();

        for (AlienTurret turret : turrets) {
            positions.add(new Position(turret.getPosX(), turret.getPosY()));
        }

        for (AlienSpawnPoint spawn : alienSpawns) {
            positions.add(new Position(spawn.getPosX(), spawn.getPosY()));
        }

        for (Gem gem : gems) {
            positions.add(new Position(gem.getPosX(), gem.getPosY()));
        }

        if (ripley != null) {
            positions.add(new Position(ripley.getPosX(), ripley.getPosY()));
        }

        if (exitDoor != null) {
            positions.add(new Position(exitDoor.getPosX(), exitDoor.getPosY()));
        }

        return positions;
    }

    private boolean isValidPosition(Position candidate, List<Position> occupied, List<Position> otherPills) {
        for (Position pos : occupied) {
            if (candidate.distanceTo(pos) < MIN_DISTANCE) {
                return false;
            }
        }

        for (Position pos : otherPills) {
            if (candidate.distanceTo(pos) < MIN_DISTANCE) {
                return false;
            }
        }

        return true;
    }

    private void setupControllers(Scene scene) {
        if (ripley == null) return;

        MovableController movableController = new MovableController(ripley);
        movableControllerDisposable = scene.getInput().registerListener(movableController);

        KeeperController keeperController = new KeeperController(ripley);
        keeperControllerDisposable = scene.getInput().registerListener(keeperController);

        ShooterController shooterController = new ShooterController(ripley);
        shooterControllerDisposable = scene.getInput().registerListener(shooterController);
    }
    private void setupUpgradeSystem(Scene scene) {
        if (turrets.isEmpty()) return;

        int pillSpawnX = 259;
        int pillSpawnY = 194;

        upgradeManager = new TurretUpgradeManager(scene, pillSpawnX, pillSpawnY);

        for (AlienTurret turret : turrets) {
            upgradeManager.addTurret(turret);
        }

        upgradeManager.startUpgradeSequence();

        System.out.println("✓ Upgrade system active");
    }

    private void monitorKeyPickup(Scene scene) {
        if (ripley == null || portal == null) return;

        new When<>(
            () -> ripley.getBackpack() != null &&
                ripley.getBackpack().peek() instanceof AccessCard,
            new Invoke<>(() -> {
                if (!keyObtained) {
                    keyObtained = true;
                    scene.addActor(portal, 121, 240);
                    portal.setHasKey(true);

                    if (exitDoor != null) {
                        exitDoor.unlock();
                    }

                    System.out.println("✓ Key obtained! Portal activated!");
                }
            })
        ).scheduleFor(ripley);
    }

    private void subscribeToEvents(Scene scene) {
        scene.getMessageBus().subscribe(Ripley.RIPLEY_DIED, r -> {
            disposeControllers();
        });

        scene.getMessageBus().subscribe(Portal.PORTAL_ACTIVATED, p -> {
            disposeControllers();

            List<Actor> actorsToRemove = new ArrayList<>(scene.getActors());
            for (Actor actor : actorsToRemove) {
                scene.removeActor(actor);
            }

            Animation endAnimation = new Animation(
                "sprites/game_end.png",
                288, 85,
                0.2f,
                Animation.PlayMode.ONCE
            );
            endAnimation.setPlayMode(Animation.PlayMode.ONCE_REVERSED);

            Actor endScreen = new AbstractActor() {
                { setAnimation(endAnimation); }
            };

            int screenWidth = scene.getGame().getWindowSetup().getWidth();
            int screenHeight = scene.getGame().getWindowSetup().getHeight();
            int animWidth = endAnimation.getWidth();
            int animHeight = endAnimation.getHeight();

            scene.addActor(
                endScreen,
                ((screenWidth - animWidth) / 2) - 300,
                (screenHeight - animHeight) / 2
            );
        });
    }

    private void disposeControllers() {
        if (movableControllerDisposable != null) movableControllerDisposable.dispose();
        if (keeperControllerDisposable != null) keeperControllerDisposable.dispose();
        if (shooterControllerDisposable != null) shooterControllerDisposable.dispose();
    }

    private void logLoadedActors() {
        System.out.println("=== Custom Level Ready ===");
        System.out.println("Turrets: " + turrets.size());
        System.out.println("Alien Spawns: " + alienSpawns.size());
        System.out.println("Gems: " + gems.size());
        System.out.println("Pills: " + upgradePills.size());
        System.out.println("==========================");
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        disposeControllers();
    }

    private static class Position {
        final int x;
        final int y;

        Position(int x, int y) {
            this.x = x;
            this.y = y;
        }

        double distanceTo(Position other) {
            int dx = this.x - other.x;
            int dy = this.y - other.y;
            return Math.sqrt(dx * dx + dy * dy);
        }
    }
}
