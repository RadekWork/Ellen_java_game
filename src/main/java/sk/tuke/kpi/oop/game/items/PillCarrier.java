package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.actions.Move; // Corrected import

public class PillCarrier extends AbstractActor implements Movable {
    private AlienTurret targetTurret;
    private UpgradePill pill;
    private int pillTargetX;
    private int pillTargetY;
    private boolean carryingPill = false;
    private static final int SPEED = 1;

    public PillCarrier(AlienTurret targetTurret, UpgradePill pill, int pillTargetX, int pillTargetY) {
        super("Carrier");
        this.targetTurret = targetTurret;
        this.pill = pill;
        this.pillTargetX = pillTargetX;
        this.pillTargetY = pillTargetY;
        setAnimation(new Animation("sprites/carrier.png", 16, 16, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
    }

    @Override
    public int getSpeed() {
        return SPEED;
    }

    @Override
    public void startedMoving(Direction direction) {
        getAnimation().setRotation(direction.getAngle());
        getAnimation().play();
    }

    @Override
    public void stoppedMoving() {
        getAnimation().stop();
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // Start the sequence of actions: move to pill, pick up, move to turret, deliver
        startDeliverySequence();
    }

    private void startDeliverySequence() {
        if (getScene() == null || targetTurret == null || targetTurret.getScene() == null || pill == null) {
            cleanUp();
            return;
        }

        // Phase 1: Move to the pill's spawn location
        float distanceToPill = getDistanceTo(pillTargetX, pillTargetY);
        Direction directionToPill = calculateDirection(pillTargetX, pillTargetY);

        // Phase 2: Pick up the pill and move back to the turret
        float distanceToTurret = getDistanceTo(targetTurret.getPosX(), targetTurret.getPosY());
        Direction directionToTurret = calculateDirection(targetTurret.getPosX(), targetTurret.getPosY());

        new ActionSequence<>(
            // Move to pill
            new Move<>(directionToPill, distanceToPill),
            new Invoke<>(this::pickUpPill),
            // Move back to turret
            new Move<>(directionToTurret, distanceToTurret),
            new Invoke<>(this::deliverPill)
        ).scheduleFor(this);
    }

    private void pickUpPill() {
        if (pill != null && getScene() != null) {
            carryingPill = true;
            // Remove the pill from the scene to make it "invisible" while carried
            getScene().removeActor(pill);
            System.out.println("PillCarrier picked up the pill.");
        }
    }

    private void deliverPill() {
        if (carryingPill && pill != null && targetTurret != null) {
            System.out.println("PillCarrier delivering pill to turret.");
            // The pill is not in the scene, so we can't use its position.
            // The useWith method should handle the upgrade logic.
            pill.useWith(targetTurret); // This should trigger the upgrade
        }
        cleanUp();
    }

    private void cleanUp() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
            // The pill should already be removed if picked up, but this ensures it's gone.
            // If the carrier was interrupted before picking up, the pill might still be there.
            if (pill != null && pill.getScene() != null) {
                scene.removeActor(pill);
            }
        }
        System.out.println("PillCarrier and pill removed from scene.");
    }

    private Direction calculateDirection(int targetX, int targetY) {
        int dx = targetX - getPosX();
        int dy = targetY - getPosY();

        // Adjust for actor's center for more accurate direction calculation
        int actorCenterX = getPosX() + getWidth() / 2;
        int actorCenterY = getPosY() + getHeight() / 2;
        int targetCenterX = targetX + pill.getWidth() / 2; // Assuming pill is the target for now
        int targetCenterY = targetY + pill.getHeight() / 2;

        dx = targetCenterX - actorCenterX;
        dy = targetCenterY - actorCenterY;


        if (Math.abs(dx) > Math.abs(dy)) {
            return dx > 0 ? Direction.EAST : Direction.WEST;
        } else {
            return dy > 0 ? Direction.SOUTH : Direction.NORTH;
        }
    }

    private float getDistanceTo(int targetX, int targetY) {
        int dx = targetX - getPosX();
        int dy = targetY - getPosY();
        return (float)Math.sqrt(dx * dx + dy * dy);
    }
}
