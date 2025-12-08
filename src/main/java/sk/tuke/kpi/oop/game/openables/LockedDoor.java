package sk.tuke.kpi.oop.game.openables;

import sk.tuke.kpi.gamelib.Actor;

public class LockedDoor extends Door {

    private boolean locked;

    public LockedDoor(String name, Orientation orientation) {
        super(name, orientation);
        this.locked = true;
        close(); // Ensure it's closed and locked initially
    }

    public void lock() {
        locked = true;
        close();
    }

    public void unlock() {
        locked = false;
        open();
    }

    public boolean isLocked() {
        return locked;
    }

    @Override
    public void open() {
        if (!locked) {
            super.open();
        }
    }

    @Override
    public void close() {
        super.close();
    }

    @Override
    public void useWith(Actor actor) {
        // Locked doors can only be unlocked by AccessCard, not toggled by general actors
        // This method will be overridden by AccessCard's useWith logic
    }
}
