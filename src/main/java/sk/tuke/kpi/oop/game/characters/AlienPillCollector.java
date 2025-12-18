package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.While;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.actions.Move;
import sk.tuke.kpi.oop.game.items.UpgradePill;

import java.util.List;

/**
 * Dangerous alien that collects upgrade pills for turrets.
 * Can be killed and damages Ripley on contact.
 */
public class AlienPillCollector extends AbstractActor implements Movable, Alive, Enemy {
    private static final int SPEED = 2;
    private static final float DETECTION_RADIUS = 20f;
    private static final float PATH_UPDATE_INTERVAL = 0.5f;
    private static final int CONTACT_DAMAGE = 1;

    private AlienTurret targetTurret;
    private UpgradePill pill;
    private int pillTargetX;
    private int pillTargetY;
    private boolean hasTransformed = false;
    private boolean hasCollectedPill = false;
    private Disposable moveAction;
    private Disposable collisionCheckAction;
    private Disposable pathUpdateAction;
    private Disposable damageAction;
    private CollectorState currentState;
    private Pathfinder pathfinder;
    private List<Direction> currentPath;
    private int currentPathStep = 0;
    private Health health;

    private enum CollectorState {
        MOVING_TO_PILL,
        MOVING_TO_TURRET,
        COMPLETED
    }

    public AlienPillCollector(AlienTurret targetTurret, UpgradePill pill, int pillTargetX, int pillTargetY) {
        super("AlienCollector");
        this.targetTurret = targetTurret;
        this.pill = pill;
        this.pillTargetX = pillTargetX;
        this.pillTargetY = pillTargetY;
        this.currentState = CollectorState.MOVING_TO_PILL;
        this.health = new Health(50);

        setAnimation(new Animation("sprites/alien.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));

        health.onFatigued(() -> {
            System.out.println("✗ AlienPillCollector killed!");
            disposeAllActions();
            if (getScene() != null) {
                getScene().removeActor(this);
            }
        });

        System.out.println("✓ AlienPillCollector spawned (dangerous enemy)");
    }

    @Override
    public Health getHealth() {
        return health;
    }

    @Override
    public int getSpeed() {
        return SPEED;
    }

    @Override
    public void startedMoving(Direction direction) {
        if (getAnimation() != null) {
            getAnimation().setRotation(direction.getAngle());
            getAnimation().play();
        }
    }

    @Override
    public void stoppedMoving() {
        if (getAnimation() != null) {
            getAnimation().stop();
        }
    }

    @Override
    public void collidedWithWall() {
        if (moveAction != null) {
            moveAction.dispose();
            moveAction = null;
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        pathfinder = new Pathfinder(scene);
        startMission();
        startDamageDealing();
    }

    private void startMission() {
        if (getScene() == null || targetTurret == null) {
            cleanUp();
            return;
        }
        startCollisionCheck();
        startPathfinding();
    }

    private void startDamageDealing() {
        damageAction = new While<>(
            () -> health.getValue() > 0,
            new ActionSequence<>(
                new Invoke<>(() -> {
                    if (getScene() != null) {
                        for (Actor actor : getScene().getActors()) {
                            if (actor instanceof Ripley && this.intersects(actor)) {
                                ((Ripley) actor).getHealth().drain(CONTACT_DAMAGE);
                            }
                        }
                    }
                }),
                new Wait<>(0.1f)
            )
        ).scheduleFor(this);
    }

    private void startPathfinding() {
        pathUpdateAction = new While<>(
            () -> currentState != CollectorState.COMPLETED && health.getValue() > 0,
            new ActionSequence<>(
                new Invoke<>(this::updatePath),
                new Wait<>(PATH_UPDATE_INTERVAL)
            )
        ).scheduleFor(this);
    }

    private void updatePath() {
        if (getScene() == null || currentState == CollectorState.COMPLETED || health.getValue() <= 0) return;

        int targetX, targetY;
        if (currentState == CollectorState.MOVING_TO_PILL) {
            if (pill == null || pill.getScene() == null) {
                System.out.println("  ! Pill taken by Ripley - aborting mission");
                cleanUp();
                return;
            }
            targetX = pill.getPosX();
            targetY = pill.getPosY();
        } else {
            if (targetTurret == null || targetTurret.getScene() == null) {
                cleanUp();
                return;
            }
            targetX = targetTurret.getPosX();
            targetY = targetTurret.getPosY();
        }

        float distance = getDistanceTo(targetX, targetY);
        if (distance < DETECTION_RADIUS) {
            if (currentState == CollectorState.MOVING_TO_PILL && !hasCollectedPill) {
                collectPillAndTransform();
            } else if (currentState == CollectorState.MOVING_TO_TURRET && hasCollectedPill) {
                deliverUpgrade();
            }
            return;
        }

        currentPath = pathfinder.findPath(getPosX(), getPosY(), targetX, targetY, this);
        currentPathStep = 0;

        if (!currentPath.isEmpty()) {
            followPath();
        }
    }

    private void followPath() {
        if (currentPath == null || currentPath.isEmpty() || health.getValue() <= 0) return;
        if (currentPathStep >= currentPath.size()) return;

        if (moveAction != null) {
            moveAction.dispose();
        }

        Direction direction = currentPath.get(currentPathStep);
        currentPathStep++;

        moveAction = new ActionSequence<>(
            new Move<>(direction, 0.4f),
            new Invoke<>(this::followPath)
        ).scheduleFor(this);
    }

    private void startCollisionCheck() {
        collisionCheckAction = new While<>(
            () -> currentState != CollectorState.COMPLETED && health.getValue() > 0,
            new ActionSequence<>(
                new Invoke<>(this::checkCollisions),
                new Wait<>(0.05f)
            )
        ).scheduleFor(this);
    }

    private void checkCollisions() {
        if (getScene() == null || currentState == CollectorState.COMPLETED || health.getValue() <= 0) return;

        if (currentState == CollectorState.MOVING_TO_PILL && !hasCollectedPill) {
            if (pill != null && pill.getScene() != null) {
                float distanceToPill = getDistanceTo(pill.getPosX(), pill.getPosY());
                if (distanceToPill < DETECTION_RADIUS || this.intersects(pill)) {
                    collectPillAndTransform();
                }
            }
        }

        if (currentState == CollectorState.MOVING_TO_TURRET && hasCollectedPill) {
            if (targetTurret != null && targetTurret.getScene() != null) {
                float distanceToTurret = getDistanceTo(targetTurret.getPosX(), targetTurret.getPosY());
                if (distanceToTurret < DETECTION_RADIUS || this.intersects(targetTurret)) {
                    deliverUpgrade();
                }
            }
        }
    }

    private void collectPillAndTransform() {
        if (hasCollectedPill || currentState != CollectorState.MOVING_TO_PILL) return;

        System.out.println("✓ Alien collected pill - transforming!");

        hasCollectedPill = true;
        if (getScene() != null && pill != null && pill.getScene() != null) {
            getScene().removeActor(pill);
        }

        hasTransformed = true;
        setAnimation(new Animation("sprites/carrier.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));

        currentState = CollectorState.MOVING_TO_TURRET;
        currentPath = null;
        currentPathStep = 0;
    }

    private void deliverUpgrade() {
        if (!hasCollectedPill || targetTurret == null) return;

        System.out.println("✓ Carrier delivered upgrade!");

        if (!targetTurret.isUpgraded()) {
            targetTurret.upgrade();
        }

        currentState = CollectorState.COMPLETED;
        cleanUp();
    }

    private void cleanUp() {
        disposeAllActions();
        if (getScene() != null) {
            getScene().removeActor(this);
        }
    }

    private void disposeAllActions() {
        if (moveAction != null) moveAction.dispose();
        if (collisionCheckAction != null) collisionCheckAction.dispose();
        if (pathUpdateAction != null) pathUpdateAction.dispose();
        if (damageAction != null) damageAction.dispose();
    }

    private float getDistanceTo(int targetX, int targetY) {
        int dx = targetX - getPosX();
        int dy = targetY - getPosY();
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        disposeAllActions();
    }
}
