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
import sk.tuke.kpi.oop.game.actions.Move;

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
        // Spustenie sekvencie akcii
        startDeliverySequence();
    }

    private void startDeliverySequence() {
        if (getScene() == null || targetTurret == null || targetTurret.getScene() == null || pill == null) {
            cleanUp();
            return;
        }

        // Faza 1: Presun na miesto spawnu pilulky
        float distanceToPill = getDistanceTo(pillTargetX, pillTargetY);
        Direction directionToPill = calculateDirection(pillTargetX, pillTargetY);

        // Faza 2: Zobratie pilulky a presun k vezi
        float distanceToTurret = getDistanceTo(targetTurret.getPosX(), targetTurret.getPosY());
        Direction directionToTurret = calculateDirection(targetTurret.getPosX(), targetTurret.getPosY());

        new ActionSequence<>(
            // Presun k pilulke
            new Move<>(directionToPill, distanceToPill),
            new Invoke<>(this::pickUpPill),
            // Presun spat k vezi
            new Move<>(directionToTurret, distanceToTurret),
            new Invoke<>(this::deliverPill)
        ).scheduleFor(this);
    }

    private void pickUpPill() {
        if (pill != null && getScene() != null) {
            carryingPill = true;
            // Odstranenie pilulky zo sceny
            getScene().removeActor(pill);
            System.out.println("PillCarrier picked up the pill.");
        }
    }

    private void deliverPill() {
        if (carryingPill && pill != null && targetTurret != null) {
            System.out.println("PillCarrier delivering pill to turret.");
            // Pilulka nie je v scene, takze nemozeme pouzit jej poziciu
            // Metoda useWith by mala riesit logiku vylepsenia
            pill.useWith(targetTurret);
        }
        cleanUp();
    }

    private void cleanUp() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
            // Pilulka by uz mala byt odstranena
            if (pill != null && pill.getScene() != null) {
                scene.removeActor(pill);
            }
        }
        System.out.println("PillCarrier and pill removed from scene.");
    }

    private Direction calculateDirection(int targetX, int targetY) {
        int dx = targetX - getPosX();
        int dy = targetY - getPosY();

        // Uprava pre stred herca pre presnejsi vypocet smeru
        int actorCenterX = getPosX() + getWidth() / 2;
        int actorCenterY = getPosY() + getHeight() / 2;
        int targetCenterX = targetX + pill.getWidth() / 2;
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
