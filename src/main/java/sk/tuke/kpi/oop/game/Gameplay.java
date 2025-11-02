package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.Scenario;
import sk.tuke.kpi.gamelib.map.MapMarker;
import sk.tuke.kpi.oop.game.actions.ActionSequence;
import sk.tuke.kpi.oop.game.actions.InvokeAction;
import sk.tuke.kpi.oop.game.actions.WaitAction;
import sk.tuke.kpi.oop.game.actions.WhenAction;
import sk.tuke.kpi.oop.game.tools.Hammer;

import java.util.Map;

public class Gameplay extends Scenario {

    @Override
    public void setupPlay(Scene scene) {
        // Load markers from the map once
        Map<String, MapMarker> markers = scene.getMap().getMarkers();

        // ---------- Zone 2 (bottom): reactor-area-1 + cooler-area-1 + computer-area ----------
        Reactor reactor1 = new Reactor();
        MapMarker reactorArea1 = markers.get("reactor-area-1");
        if (reactorArea1 != null) {
            scene.addActor(reactor1, reactorArea1.getPosX(), reactorArea1.getPosY());
        } else {
            scene.addActor(reactor1, 64, 64);
        }
        reactor1.turnOn();

        Cooler cooler1 = new Cooler(reactor1);
        MapMarker coolerArea1 = markers.get("cooler-area-1");
        if (coolerArea1 != null) {
            scene.addActor(cooler1, coolerArea1.getPosX(), coolerArea1.getPosY());
        } else {
            scene.addActor(cooler1, reactor1.getPosX() + 80, reactor1.getPosY());
        }

        // Start the first cooler after 5 seconds
        new ActionSequence<Cooler>(
            new WaitAction<>(5f),
            new InvokeAction<>(c -> c.setRunning(true))
        ).scheduleFor(cooler1);

        // Computer powered by reactor1
        Computer computer = new Computer();
        MapMarker computerArea = markers.get("computer-area");
        if (computerArea != null) {
            scene.addActor(computer, computerArea.getPosX(), computerArea.getPosY());
        } else {
            scene.addActor(computer, reactor1.getPosX() + 160, reactor1.getPosY());
        }
        reactor1.addDevice(computer);

        // Auto-repair reactor1 at 3000°C using a Hammer tool
        Hammer hammer = new Hammer();
        if (reactorArea1 != null) {
            scene.addActor(hammer, reactorArea1.getPosX() + 32, reactorArea1.getPosY());
        } else {
            scene.addActor(hammer, reactor1.getPosX() + 32, reactor1.getPosY());
        }
        new WhenAction<Reactor>(
            () -> reactor1.getTemperature() >= 3000,
            new InvokeAction<>(r -> hammer.useWith(r))
        ).scheduleFor(reactor1);

        // ---------- Zone 1 (top): reactor-area-2 + cooler-area-2 + cooler-area-3 ----------
        Reactor reactor2 = new Reactor();
        MapMarker reactorArea2 = markers.get("reactor-area-2");
        if (reactorArea2 != null) {
            scene.addActor(reactor2, reactorArea2.getPosX(), reactorArea2.getPosY());
        } else {
            scene.addActor(reactor2, 320, 256);
        }
        reactor2.turnOn();

        Cooler cooler2 = new Cooler(reactor2);
        MapMarker coolerArea2 = markers.get("cooler-area-2");
        if (coolerArea2 != null) {
            scene.addActor(cooler2, coolerArea2.getPosX(), coolerArea2.getPosY());
        } else {
            scene.addActor(cooler2, reactor2.getPosX() + 80, reactor2.getPosY());
        }
        new InvokeAction<Cooler>(c -> c.setRunning(true)).scheduleFor(cooler2);

        Cooler cooler3 = new Cooler(reactor2);
        MapMarker coolerArea3 = markers.get("cooler-area-3");
        if (coolerArea3 != null) {
            scene.addActor(cooler3, coolerArea3.getPosX(), coolerArea3.getPosY());
        } else {
            scene.addActor(cooler3, reactor2.getPosX() + 112, reactor2.getPosY() - 48);
        }
        new InvokeAction<Cooler>(c -> c.setRunning(true)).scheduleFor(cooler3);
    }
}
