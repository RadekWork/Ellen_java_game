package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Game;
import sk.tuke.kpi.gamelib.GameApplication;
import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.World;
import sk.tuke.kpi.gamelib.WindowSetup;
import sk.tuke.kpi.gamelib.backends.lwjgl.LwjglBackend;
// import sk.tuke.kpi.gamelib.backends.lwjgl.Lwjgl2Backend; // For Mac OS

import sk.tuke.kpi.oop.game.scenarios.MissionImpossible; // Import new scenario

public class Main {

    public static void main(String[] args) {
        WindowSetup windowSetup = new WindowSetup("Project Ellen", 800, 600);
        Game game = new GameApplication(windowSetup, new LwjglBackend()); // Use Lwjgl2Backend for Mac OS

        // Use the MissionImpossible scenario and its factory
        Scene scene = new World("mission-impossible", "maps/mission-impossible.tmx", new MissionImpossible.Factory());
        game.addScene(scene);

        // Add listener for ESCAPE key to stop the game
        game.getInput().onKeyPressed(Input.Key.ESCAPE, game::stop);

        // Add the scenario as a listener, not an actor
        MissionImpossible missionImpossibleScenario = new MissionImpossible();
        scene.addListener(missionImpossibleScenario);

        game.start();
    }
}
