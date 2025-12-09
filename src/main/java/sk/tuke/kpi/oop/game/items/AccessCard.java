package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.openables.LockedDoor;
import sk.tuke.kpi.oop.game.items.Usable;

/**
 * Trieda reprezentujúca prístupovú kartu, ktorá slúži na odomykanie zamknutých dverí.
 */
public class AccessCard extends AbstractCollectible implements Usable<LockedDoor> {

    public AccessCard() {
        super("Access Card");
        setAnimation(new Animation("sprites/key.png"));
    }

    @Override
    public void useWith(LockedDoor door) {
        // Ak sú dvere zamknuté, odomkne ich a odstráni kartu zo scény.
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
