package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Game;
import sk.tuke.kpi.gamelib.GameApplication;
import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.World;
import sk.tuke.kpi.gamelib.WindowSetup;
import sk.tuke.kpi.gamelib.backends.lwjgl.LwjglBackend;
// import sk.tuke.kpi.gamelib.backends.lwjgl.Lwjgl2Backend; // For Mac OS

import sk.tuke.kpi.oop.game.scenarios.CustomLevel;
import sk.tuke.kpi.oop.game.scenarios.CustomLevelFactory;

public class Main {

    public static void main(String[] args) {
        // Window setup for custom level
        WindowSetup windowSetup = new WindowSetup("Project Ellen - Custom Level", 800, 600);
        Game game = new GameApplication(windowSetup, new LwjglBackend());

        // Create scene with CustomLevelFactory (like MissionImpossible.Factory)
        Scene scene = new World("custom-level", "maps/ownlvl.tmx", new CustomLevelFactory());
        game.addScene(scene);

        // Add listener for ESCAPE key to stop the game
        game.getInput().onKeyPressed(Input.Key.ESCAPE, game::stop);

        // Add the scenario as a listener (like MissionImpossible)
        CustomLevel customLevelScenario = new CustomLevel();
        scene.addListener(customLevelScenario);

        // Start the game
        game.start();
    }
}
