package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Game;
import sk.tuke.kpi.gamelib.GameApplication;
import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.World;
import sk.tuke.kpi.gamelib.WindowSetup;
import sk.tuke.kpi.gamelib.backends.lwjgl.LwjglBackend;

import sk.tuke.kpi.oop.game.scenarios.CustomLevel;
import sk.tuke.kpi.oop.game.scenarios.CustomLevelFactory;

public class Main {

    public static void main(String[] args) {
        // Nastavenie okna pre vlastny level
        WindowSetup windowSetup = new WindowSetup("Project Ellen - Custom Level", 800, 600);
        Game game = new GameApplication(windowSetup, new LwjglBackend());

        // Vytvorenie sceny s CustomLevelFactory
        Scene scene = new World("custom-level", "maps/ownlvl.tmx", new CustomLevelFactory());
        game.addScene(scene);

        // Listener pre klavesu ESCAPE na ukoncenie hry
        game.getInput().onKeyPressed(Input.Key.ESCAPE, game::stop);

        // Pridanie scenara ako listenera
        CustomLevel customLevelScenario = new CustomLevel();
        scene.addListener(customLevelScenario);

        // Spustenie hry
        game.start();
    }
}
