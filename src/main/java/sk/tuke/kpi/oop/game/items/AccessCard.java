package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.openables.LockedDoor;
import sk.tuke.kpi.oop.game.items.Usable;

// Karta na odomykanie zamknutych dveri
public class AccessCard extends AbstractCollectible implements Usable<LockedDoor> {

    public AccessCard() {
        super("Access Card");
        setAnimation(new Animation("sprites/key.png"));
    }

    @Override
    public void useWith(LockedDoor door) {
        // Odomkne dvere a odstrani kartu
        if (door != null && door.isLocked()) {
            door.unlock();
            getScene().removeActor(this);
        }
    }

    @Override
    public Class<LockedDoor> getUsingActorClass() {
        return LockedDoor.class;
    }
}
