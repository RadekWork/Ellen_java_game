package sk.tuke.kpi.oop.game.scenarios;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.ActorFactory;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.actions.When;
import sk.tuke.kpi.gamelib.graphics.Color;

import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.characters.MotherAlien;
import sk.tuke.kpi.oop.game.characters.Health;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.controllers.ShooterController;
import sk.tuke.kpi.oop.game.items.Energy;
import sk.tuke.kpi.oop.game.items.Ammo;
import sk.tuke.kpi.oop.game.items.AccessCard;
import sk.tuke.kpi.oop.game.openables.Door;
import sk.tuke.kpi.oop.game.openables.LockedDoor;
import sk.tuke.kpi.oop.game.Locker;
import sk.tuke.kpi.oop.game.Ventilator;
import sk.tuke.kpi.oop.game.SpawnPoint;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;
import sk.tuke.kpi.oop.game.behaviours.Observing;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;

import java.util.Map;
import java.util.HashMap;

public class MissionImpossible extends AbstractActor implements SceneListener {

    private Ripley ripley;
    private MovableController movableController;
    private KeeperController keeperController;
    private ShooterController shooterController;
    private Disposable energyDrainDisposable;

    // Disposables for unregistering controllers
    private Disposable movableControllerDisposable;
    private Disposable keeperControllerDisposable;
    private Disposable shooterControllerDisposable;

    public static class Factory implements ActorFactory {
        private Map<String, Behaviour<? super Alien>> alienBehaviors = new HashMap<>();

        public Factory() {
            alienBehaviors.put("running", new RandomlyMoving());
            alienBehaviors.put("waiting1", new Observing<>(
                Door.DOOR_OPENED,
                door -> "front door".equals(door.getName()),
                new RandomlyMoving()
            ));
            alienBehaviors.put("waiting2", new Observing<>(
                Door.DOOR_OPENED,
                door -> "back door".equals(door.getName()),
                new RandomlyMoving()
            ));
        }

        @Override
        public Actor create(String type, String name) {
            // Normalize null name to an empty string to avoid NullPointerException
            String nm = name == null ? "" : name;
            String nmLower = nm.toLowerCase();

            // Normalize type to avoid NPE and allow case-insensitive matching
            String t = type == null ? "" : type.toLowerCase().trim();

            switch (t) {
                case "ellen":
                    return new Ripley();
                case "energy":
                    return new Energy();
                case "ammo":
                    return new Ammo();
                case "alien":
                    Behaviour<? super Alien> alienBehavior = alienBehaviors.getOrDefault(nmLower, new RandomlyMoving());
                    return new Alien(alienBehavior);
                case "alien mother":
                    // Create a proper MotherAlien (map uses type "alien mother")
                    Behaviour<? super Alien> motherAlienBehavior = alienBehaviors.getOrDefault(nmLower, new RandomlyMoving());
                    return new MotherAlien(motherAlienBehavior);
                case "door":
                    // Assuming name indicates orientation, e.g., "front door (vertical)"
                    if (nmLower.contains("vertical")) {
                        return new Door(nm, Door.Orientation.VERTICAL);
                    } else if (nmLower.contains("horizontal")) {
                        return new Door(nm, Door.Orientation.HORIZONTAL);
                    }
                    return new Door(nm, Door.Orientation.VERTICAL); // Default
                case "locked door":
                    if (nmLower.contains("vertical")) {
                        return new LockedDoor(nm, Door.Orientation.VERTICAL);
                    } else if (nmLower.contains("horizontal")) {
                        return new LockedDoor(nm, Door.Orientation.HORIZONTAL);
                    }
                    return new LockedDoor(nm, Door.Orientation.VERTICAL); // Default
                case "access card":
                    return new AccessCard();
                case "locker":
                    return new Locker();
                case "ventilator":
                    return new Ventilator();
                case "spawn point": // Added case for SpawnPoint
                    try {
                        int maxAliens = Integer.parseInt(nm.replaceAll("[^0-9]", ""));
                        return new SpawnPoint(maxAliens);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid spawn point name format: " + nm + ". Defaulting to 1 alien.");
                        return new SpawnPoint(1);
                    }
                default:
                    return null;
            }
        }
    }

    @Override
    public void sceneInitialized(Scene scene) {
        // Corrected way to get Ripley from the scene
        ripley = scene.getActors().stream()
            .filter(Ripley.class::isInstance)
            .map(Ripley.class::cast)
            .filter(r -> "ellen".equals(r.getName()))
            .findFirst()
            .orElse(null);

        if (ripley == null) {
            ripley = new Ripley();
            scene.addActor(ripley, 50, 50); // Changed starting position
        }

        movableController = new MovableController(ripley);
        movableControllerDisposable = scene.getInput().registerListener(movableController);

        keeperController = new KeeperController(ripley);
        keeperControllerDisposable = scene.getInput().registerListener(keeperController);

        shooterController = new ShooterController(ripley);
        shooterControllerDisposable = scene.getInput().registerListener(shooterController);

        scene.getGame().pushActorContainer(ripley.getBackpack());

        // Subscribe to Ripley's death
        scene.getMessageBus().subscribe(Ripley.RIPLEY_DIED, r -> {
            if (movableControllerDisposable != null) {
                movableControllerDisposable.dispose();
            }
            if (keeperControllerDisposable != null) {
                keeperControllerDisposable.dispose();
            }
            if (shooterControllerDisposable != null) {
                shooterControllerDisposable.dispose();
            }
        });

        // Subscribe to door opened event for energy drain
        scene.getMessageBus().subscribe(Door.DOOR_OPENED, door -> {
            if (door == null) return;
            String doorName = door.getName();
            if ("contaminated door".equals(doorName)) { // Example name for contaminated door
                if (ripley != null && ripley.getHealth() != null) {
                    energyDrainDisposable = new While<>(() -> true, new Invoke<>(() -> ripley.getHealth().drain(1))).scheduleFor(ripley);
                }
            }
            if ("exit door".equals(doorName)) {
                scene.getGame().getOverlay().drawText("Well done!", scene.getGame().getWindowSetup().getWidth() / 2 - 50, scene.getGame().getWindowSetup().getHeight() / 2).showFor(5);
                scene.getGame().stop();
            }
        });

        // Subscribe to ventilator repaired event to stop energy drain
        scene.getMessageBus().subscribe(Ventilator.VENTILATOR_REPAIRED, v -> {
            if (energyDrainDisposable != null) {
                energyDrainDisposable.dispose();
                energyDrainDisposable = null;
            }
        });
    }

    @Override
    public void sceneUpdating(Scene scene) {
        if (ripley != null) {
            ripley.showRipleyState();
        }
    }

    @Override
    public void sceneCreated(Scene scene) {
        // This is where we would subscribe to World.ACTOR_ADDED_TOPIC for aliens
        // if we were not using the Factory to assign behaviors directly.
        // For now, the Factory handles alien behaviors.
    }
}
