package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Actor;

public interface Usable<A extends Actor> {
    boolean useWith(A actor);
}
