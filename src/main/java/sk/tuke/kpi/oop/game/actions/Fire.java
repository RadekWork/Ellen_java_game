package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;

import sk.tuke.kpi.oop.game.Armed;
import sk.tuke.kpi.oop.game.weapons.Fireable;
import sk.tuke.kpi.oop.game.weapons.Firearm;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable; // Import Movable

public class Fire extends AbstractAction<Armed> {

    public Fire() {
        // No specific parameters needed, as it uses the Armed actor's firearm
    }

    @Override
    public void execute(float deltaTime) {
        Armed actor = getActor();
        if (actor == null) {
            setDone(true);
            return;
        }

        Firearm firearm = actor.getFirearm();
        if (firearm == null) {
            setDone(true);
            return;
        }

        Fireable bullet = firearm.fire();
        if (bullet != null) {
            Scene scene = actor.getScene();
            if (scene != null) {
                // Calculate bullet's initial position based on shooter's position and direction
                int shooterX = actor.getPosX();
                int shooterY = actor.getPosY();
                int shooterWidth = actor.getWidth();
                int shooterHeight = actor.getHeight();
                int bulletWidth = bullet.getWidth();
                int bulletHeight = bullet.getHeight();

                Direction direction = Direction.fromAngle(actor.getAnimation().getRotation());

                int bulletX = shooterX;
                int bulletY = shooterY;

                switch (direction) {
                    case NORTH:
                        bulletY = shooterY + shooterHeight;
                        break;
                    case SOUTH:
                        bulletY = shooterY - bulletHeight;
                        break;
                    case EAST:
                        bulletX = shooterX + shooterWidth;
                        break;
                    case WEST:
                        bulletX = shooterX - bulletWidth;
                        bulletY = shooterY + bulletHeight; // Adjusted for consistency
                        break;
                    case NORTH_EAST:
                        bulletX = shooterX + shooterWidth;
                        bulletY = shooterY + shooterHeight;
                        break;
                    case NORTH_WEST:
                        bulletX = shooterX - bulletWidth;
                        bulletY = shooterY + shooterHeight;
                        break;
                    case SOUTH_EAST:
                        bulletX = shooterX + shooterWidth;
                        bulletY = shooterY - bulletHeight;
                        break;
                    case SOUTH_WEST:
                        bulletX = shooterX - bulletWidth;
                        bulletY = shooterY - bulletHeight;
                        break;
                    default:
                        // If no specific direction, place bullet at shooter's center
                        bulletX = shooterX + (shooterWidth / 2) - (bulletWidth / 2);
                        bulletY = shooterY + (shooterHeight / 2) - (bulletHeight / 2);
                        break;
                }

                bullet.setPosition(bulletX, bulletY);
                scene.addActor(bullet);
                // Explicitly provide the generic type argument Movable
                new Move<Movable>(direction, 1000).scheduleFor((Movable) bullet); // Move for a long duration
            }
        }
        setDone(true);
    }

    @Override
    public void reset() {
        // No state to reset for this one-shot action
    }
}
