package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.characters.Armed;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.weapons.Fireable;
import sk.tuke.kpi.oop.game.weapons.Bullet;

// Akcia, ktora vystreli naboj z ozbrojenej postavy
public class Fire<A extends Armed> extends AbstractAction<A> {

    @Override
    public void execute(float deltaTime) {
        A actor = getActor();
        if (actor == null || actor.getFirearm() == null || actor.getScene() == null) {
            setDone(true);
            return;
        }

        // Kontrola cooldownu strelby pre Ripley
        if (actor instanceof Ripley) {
            Ripley ripley = (Ripley) actor;
            if (!ripley.canFire()) {
                // Stale v cooldowne, este nemoze strielat
                setDone(true);
                return;
            }
        }

        // Odovzdanie herca ako strelca do zbrane
        Fireable bullet = actor.getFirearm().fire(actor);

        if (bullet != null) {
            // Vypocet pozicie spawnu naboja (vystredene na herca)
            int bulletX = actor.getPosX() + (actor.getWidth() - bullet.getWidth()) / 2;
            int bulletY = actor.getPosY() + (actor.getHeight() - bullet.getHeight()) / 2;

            // Pridanie naboja do sceny
            actor.getScene().addActor(bullet, bulletX, bulletY);

            // Ziskanie smeru pohladu
            Direction direction = Direction.NORTH;
            if (actor instanceof Ripley) {
                direction = ((Ripley) actor).getFacingDirection();
                // Spustenie cooldownu strelby pre Ripley
                ((Ripley) actor).startFireCooldown();
            }

            // Spustenie naboja
            if (bullet instanceof Bullet) {
                ((Bullet) bullet).start(direction);
                System.out.println(" " + actor.getName() + " fired bullet: " + direction);
            }
        } else {
            System.out.println("✗ No ammo!");
        }

        setDone(true);
    }

    @Override
    public void reset() {
        setDone(false);
    }
}
