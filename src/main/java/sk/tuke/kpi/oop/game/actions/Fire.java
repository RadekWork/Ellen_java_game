package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.characters.Armed;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.weapons.Fireable;
import sk.tuke.kpi.oop.game.weapons.Bullet;

/**
 * Action that fires a bullet from an Armed character.
 */
public class Fire<A extends Armed> extends AbstractAction<A> {

    @Override
    public void execute(float deltaTime) {
        A actor = getActor();
        if (actor == null || actor.getFirearm() == null || actor.getScene() == null) {
            setDone(true);
            return;
        }

        // Check fire rate cooldown for Ripley
        if (actor instanceof Ripley) {
            Ripley ripley = (Ripley) actor;
            if (!ripley.canFire()) {
                // Still in cooldown, can't fire yet
                setDone(true);
                return;
            }
        }

        // FIXED: Pass the actor as shooter to the firearm
        Fireable bullet = actor.getFirearm().fire(actor);

        if (bullet != null) {
            // Calculate bullet spawn position (centered on actor)
            int bulletX = actor.getPosX() + (actor.getWidth() - bullet.getWidth()) / 2;
            int bulletY = actor.getPosY() + (actor.getHeight() - bullet.getHeight()) / 2;

            // Add bullet to scene
            actor.getScene().addActor(bullet, bulletX, bulletY);

            // Get facing direction
            Direction direction = Direction.NORTH; // Default
            if (actor instanceof Ripley) {
                direction = ((Ripley) actor).getFacingDirection();
                // Start fire cooldown for Ripley
                ((Ripley) actor).startFireCooldown();
            }

            // START the bullet
            if (bullet instanceof Bullet) {
                ((Bullet) bullet).start(direction);
                System.out.println("✓ " + actor.getName() + " fired bullet: " + direction);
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
