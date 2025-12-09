package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.oop.game.Movable; // Import Movable

/**
 * Rozhranie pre objekty, ktoré môžu byť vystrelené (ako náboje).
 * Rozširuje Actor a Movable, pretože vystreliteľné objekty sú aktéri a pohybujú sa.
 */
public interface Fireable extends Actor, Movable { // Extend Movable
}
