package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Armed;
import sk.tuke.kpi.oop.game.tools.Usable;

public class Ammo extends AbstractCollectible implements Usable<Armed> {

    public Ammo() {
        super("Ammo");
        setAnimation(new Animation("sprites/ammo.png"));
    }

    @Override
    public void useWith(Armed actor) {
        if (actor != null && actor.getFirearm() != null) {
            if (actor.getFirearm().getAmmo() < 500) { // Max ammo for Ripley
                actor.getFirearm().reload(50);
                getScene().removeActor(this);
            }
        }
    }

    @Override
    public Class<Armed> getUsingActorClass() {
        return Armed.class;
    }
}
