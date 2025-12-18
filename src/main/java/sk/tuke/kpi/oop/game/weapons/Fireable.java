package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.oop.game.Direction; // Pridaj import
import sk.tuke.kpi.oop.game.Movable;

public interface Fireable extends Actor, Movable {
    void start(Direction direction);
}
