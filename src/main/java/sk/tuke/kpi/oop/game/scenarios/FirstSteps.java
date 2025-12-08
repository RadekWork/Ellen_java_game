package sk.tuke.kpi.oop.game.scenarios;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;

import sk.tuke.kpi.oop.game.Reactor;
import sk.tuke.kpi.oop.game.Cooler;
import sk.tuke.kpi.oop.game.Light;
import sk.tuke.kpi.oop.game.PowerSwitch;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.controllers.ShooterController;
import sk.tuke.kpi.oop.game.items.Energy;
import sk.tuke.kpi.oop.game.items.Ammo;
import sk.tuke.kpi.oop.game.tools.Hammer;
import sk.tuke.kpi.oop.game.tools.FireExtinguisher;
import sk.tuke.kpi.oop.game.tools.Mjolnir;
import sk.tuke.kpi.oop.game.tools.Wrench;
import sk.tuke.kpi.oop.game.DefectiveLight;

public class FirstSteps extends AbstractActor implements SceneListener {

    private Ripley ripley;

    @Override
    public void sceneInitialized(Scene scene) {
        ripley = new Ripley();
        scene.addActor(ripley, 0, 0);

        // MovableController for Ripley's movement
        MovableController movableController = new MovableController(ripley);
        scene.getInput().registerListener(movableController);

        // KeeperController for Ripley's backpack actions
        KeeperController keeperController = new KeeperController(ripley);
        scene.getInput().registerListener(keeperController);

        // ShooterController for Ripley's shooting
        ShooterController shooterController = new ShooterController(ripley);
        scene.getInput().registerListener(shooterController);

        // Example: Add a reactor and cooler
        Reactor reactor = new Reactor();
        scene.addActor(reactor, 100, 100);
        reactor.turnOn();

        Cooler cooler = new Cooler(reactor);
        scene.addActor(cooler, 100, 150);
        new ActionSequence<>(
            new Wait<>(5),
            new Invoke<>(cooler::turnOn)
        ).scheduleFor(cooler);

        // Example: Add a light and a PowerSwitch
        Light light = new Light();
        scene.addActor(light, 200, 100);
        PowerSwitch lightSwitch = new PowerSwitch(light);
        scene.addActor(lightSwitch, 200, 120);

        // Example: Add some items
        Energy energy = new Energy();
        scene.addActor(energy, 50, 50);

        Ammo ammo = new Ammo();
        scene.addActor(ammo, 70, 50);

        Hammer hammer = new Hammer();
        scene.addActor(hammer, 90, 50);

        FireExtinguisher extinguisher = new FireExtinguisher();
        scene.addActor(extinguisher, 110, 50);

        Mjolnir mjolnir = new Mjolnir();
        scene.addActor(mjolnir, 130, 50);

        Wrench wrench = new Wrench();
        scene.addActor(wrench, 150, 50);

        DefectiveLight defectiveLight = new DefectiveLight();
        scene.addActor(defectiveLight, 250, 100);
        PowerSwitch defectiveLightSwitch = new PowerSwitch(defectiveLight);
        scene.addActor(defectiveLightSwitch, 250, 120);

        // Display Ripley's backpack
        scene.getGame().pushActorContainer(ripley.getBackpack());
    }

    @Override
    public void sceneUpdating(Scene scene) {
        ripley.showRipleyState();
    }
}
