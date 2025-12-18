package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.weapons.Bullet;

public class AlienTurret extends AbstractActor implements Alive, Enemy {
    private TurretState currentState;
    private Health health;
    private Actor target;
    private float detectionRange = 150f;
    private float fireRate = 1.0f; // STACKABLE fire rate!
    private Disposable stateAction;
    private boolean upgraded = false;
    private int upgradeLevel = 0; // Track upgrade count

    public AlienTurret() {
        super("AlienTurret");
        this.health = new Health(100);
        setAnimation(new Animation("sprites/alien_turret.png", 32, 32, 0.1f, Animation.PlayMode.LOOP));
        this.currentState = new IdleState(this);

        health.onFatigued(() -> {
            Scene scene = getScene();
            if (scene != null) {
                scene.removeActor(this);
                System.out.println("✓ AlienTurret destroyed!");
            }
            if (stateAction != null) {
                stateAction.dispose();
            }
        });
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        startBehavior();
    }

    private void startBehavior() {
        if (stateAction != null) {
            stateAction.dispose();
        }

        stateAction = new ActionSequence<>(
            new Invoke<>(() -> {
                if (currentState != null) {
                    currentState.update();
                }
            }),
            new Wait<>(0.1f),
            new Invoke<>(this::startBehavior)
        ).scheduleFor(this);
    }

    public void setState(TurretState newState) {
        this.currentState = newState;
    }

    public Actor findTarget() {
        Scene scene = getScene();
        if (scene == null) return null;

        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley != null) {
            float distance = getDistanceTo(ripley);
            if (distance < detectionRange) {
                return ripley;
            }
        }
        return null;
    }

    private float getDistanceTo(Actor actor) {
        int dx = actor.getPosX() - getPosX();
        int dy = actor.getPosY() - getPosY();
        return (float)Math.sqrt(dx * dx + dy * dy);
    }

    public void shootAt(Actor target) {
        Scene scene = getScene();
        if (scene == null || target == null) return;

        Direction direction = calculateDirection(target);
        if (direction == Direction.NONE) return;

        // Bullet sprite depends on upgrade level
        String bulletSprite = upgradeLevel > 0 ? "sprites/alien_bullet2.png" : "sprites/alien_bullet.png";
        Bullet bullet = new Bullet(this, bulletSprite);

        getAnimation().setRotation(direction.getAngle() + 180);

        int bulletX = getPosX() + (getWidth() - bullet.getWidth()) / 2;
        int bulletY = getPosY() + (getHeight() - bullet.getHeight()) / 2;

        scene.addActor(bullet, bulletX, bulletY);
        bullet.start(direction);
    }

    private Direction calculateDirection(Actor target) {
        int turretCenterX = getPosX() + getWidth() / 2;
        int turretCenterY = getPosY() + getHeight() / 2;
        int targetCenterX = target.getPosX() + target.getWidth() / 2;
        int targetCenterY = target.getPosY() + target.getHeight() / 2;

        int dx = targetCenterX - turretCenterX;
        int dy = targetCenterY - turretCenterY;
        int tolerance = 16;

        Direction horizontal = Direction.NONE;
        if (dx > tolerance) horizontal = Direction.EAST;
        else if (dx < -tolerance) horizontal = Direction.WEST;

        Direction vertical = Direction.NONE;
        if (dy > tolerance) vertical = Direction.NORTH;
        else if (dy < -tolerance) vertical = Direction.SOUTH;

        return horizontal.combine(vertical);
    }

    /**
     * STACKABLE upgrade system!
     * Each upgrade adds to fire rate and can change sprite.
     *
     * @param fireRateBoost Amount to add to fire rate (e.g., 0.5)
     */
    public void upgrade(float fireRateBoost) {
        upgradeLevel++;
        fireRate += fireRateBoost;

        // First upgrade changes sprite
        if (upgradeLevel == 1) {
            upgraded = true;
            setAnimation(new Animation("sprites/upgraded_turret.png", 32, 32, 0.1f, Animation.PlayMode.LOOP));
        }

        System.out.println("✓ Turret upgraded to level " + upgradeLevel + " - Fire rate: " + fireRate + "x");
    }

    /**
     * Legacy method for backward compatibility.
     * Adds +1.0 to fire rate.
     */
    public void upgrade() {
        upgrade(1.0f);
    }

    public boolean isUpgraded() {
        return upgraded;
    }

    public int getUpgradeLevel() {
        return upgradeLevel;
    }

    public float getFireRate() {
        return fireRate;
    }

    public void setTarget(Actor target) {
        this.target = target;
    }

    public Actor getTarget() {
        return target;
    }

    @Override
    public Health getHealth() {
        return health;
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (stateAction != null) {
            stateAction.dispose();
        }
    }
}
