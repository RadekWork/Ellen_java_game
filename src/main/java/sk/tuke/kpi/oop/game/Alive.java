package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.oop.game.characters.Health;

public interface Alive extends Actor {
    Health getHealth();
}
