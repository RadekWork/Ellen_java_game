package sk.tuke.kpi.oop.game.weapons;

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
import sk.tuke.kpi.oop.game.characters.Alive;
import sk.tuke.kpi.oop.game.environment.Gem;
import sk.tuke.kpi.oop.game.characters.Enemy;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.actions.Move;

import java.util.List;

public class Bullet extends AbstractActor implements Movable, Fireable {
    private static final int SPEED = 4;
    private static final int DAMAGE = 15;
    private static final float MAX_RANGE = 200.0f;
    private boolean hasCollided = false;
    private Disposable moveAction;
    private Disposable collisionCheckAction;
    private Actor shooter;
    private Direction currentDirection = Direction.NONE;
    private int collisionChecks = 0;

    public Bullet() {
        this(null, "sprites/bullet.png");
    }

    public Bullet(Actor shooter) {
        this(shooter, "sprites/bullet.png");
    }

    public Bullet(Actor shooter, String spriteResource) {
        this.shooter = shooter;
        int size = spriteResource.contains("alien") ? 32 : 16;
        setAnimation(new Animation(spriteResource, size, size));

        // DEBUG: Log shooter info
        if (shooter != null) {
            System.out.println("  ✓ Bullet created with shooter: " + shooter.getClass().getSimpleName());
        } else {
            System.out.println("  ✗ WARNING: Bullet created with NULL shooter!");
        }
    }

    @Override
    public int getSpeed() {
        return SPEED;
    }

    @Override
    public void startedMoving(Direction direction) {
        this.currentDirection = direction;
        getAnimation().setRotation(direction.getAngle());
    }

    @Override
    public void stoppedMoving() {
    }

    @Override
    public void collidedWithWall() {
        // IMPORTANT: Check if we actually hit a Gem before treating as wall
        // The Move action might detect Gems as obstacles, so check for that first
        Scene scene = getScene();
        if (scene != null && !hasCollided) {
            List<Actor> actors = scene.getActors();
            for (Actor actor : actors) {
                if (this.intersects(actor) && actor instanceof Gem) {
                    System.out.println("✓ Bullet HIT GEM (via collidedWithWall)!");
                    ((Gem) actor).useWith(this);
                    destroyBullet();
                    return;
                }
            }
        }

        // If we get here, it's a real wall
        System.out.println("✓ Bullet hit wall!");
        destroyBullet();
    }

    private void destroyBullet() {
        if (hasCollided) return;
        hasCollided = true;

        if (moveAction != null) moveAction.dispose();
        if (collisionCheckAction != null) collisionCheckAction.dispose();

        if (getScene() != null) {
            getScene().removeActor(this);
        }
    }

    @Override
    public void start(Direction direction) {
        if (getScene() == null || direction == null || direction == Direction.NONE) {
            System.out.println("✗ Cannot start bullet - invalid state");
            return;
        }

        this.currentDirection = direction;
        startedMoving(direction);

        System.out.println("✓ Starting bullet at (" + getPosX() + ", " + getPosY() + ") direction: " + direction + " shooter: " + (shooter != null ? shooter.getClass().getSimpleName() : "NULL"));

        // Start movement
        moveAction = new Move<>(direction, Float.MAX_VALUE).scheduleFor(this);

        // Start collision checking with VERY FREQUENT checks to catch gems early
        startCollisionCheckLoop();

        // Auto-destroy after max range
        float lifespan = MAX_RANGE / (getSpeed() * 60);
        new ActionSequence<>(
            new Wait<>(lifespan),
            new Invoke<>(() -> {
                System.out.println("✗ Bullet expired (max range)");
                destroyBullet();
            })
        ).scheduleFor(this);
    }

    private void startCollisionCheckLoop() {
        if (hasCollided || getScene() == null) return;

        collisionCheckAction = new While<>(
            () -> !hasCollided,
            new ActionSequence<>(
                new Invoke<>(this::checkCollisions),
                new Wait<>(0.005f)  // Check every 0.005s (more frequent to catch gems)
            )
        ).scheduleFor(this);
    }

    private void checkCollisions() {
        Scene scene = getScene();
        if (scene == null || hasCollided) return;

        collisionChecks++;

        // Debug every 10 checks
        if (collisionChecks % 10 == 0) {
            System.out.println("  Bullet at (" + getPosX() + ", " + getPosY() + ") checking...");
        }

        List<Actor> actors = scene.getActors();
        for (Actor actor : actors) {
            // Skip non-intersecting actors
            if (!this.intersects(actor)) {
                continue;
            }

            // Skip self and shooter
            if (actor == this || actor == shooter) {
                continue;
            }

            // Debug: what did we hit?
            System.out.println("  → Bullet intersects with: " + actor.getClass().getSimpleName() + " at (" + actor.getPosX() + ", " + actor.getPosY() + ")");

            // FEATURE: Bullets cancel each other out
            if (actor instanceof Bullet) {
                Bullet otherBullet = (Bullet) actor;
                // Only cancel if bullets are from different teams
                if (!areSameTeam(this.shooter, otherBullet.shooter)) {
                    System.out.println("✓ BULLETS COLLIDED! Both destroyed.");
                    otherBullet.destroyBullet();
                    destroyBullet();
                    return;
                }
                // Same team bullets pass through each other
                continue;
            }

            // Check Gem first
            if (actor instanceof Gem) {
                System.out.println("✓ Bullet HIT GEM!");
                ((Gem) actor).useWith(this);
                destroyBullet();
                return;
            }

            // Check if target is Alive
            if (actor instanceof Alive) {
                boolean shouldDamage = false;

                // Ripley's bullets
                if (shooter instanceof Ripley) {
                    // Hit anything that's not Ripley
                    if (!(actor instanceof Ripley)) {
                        shouldDamage = true;
                        System.out.println("✓ Ripley's bullet HIT: " + actor.getClass().getSimpleName());
                    }
                }
                // Turret's bullets
                else if (shooter instanceof AlienTurret) {
                    // Hit Ripley only
                    if (actor instanceof Ripley) {
                        shouldDamage = true;
                        System.out.println("✓ Turret bullet HIT Ripley!");
                    }
                }
                // Other enemy bullets
                else if (shooter instanceof Enemy) {
                    // Hit non-enemies
                    if (!(actor instanceof Enemy)) {
                        shouldDamage = true;
                        System.out.println("✓ Enemy bullet HIT: " + actor.getClass().getSimpleName());
                    }
                }
                // NULL shooter case - shouldn't happen but log it
                else if (shooter == null) {
                    System.out.println("✗ WARNING: Bullet has NULL shooter, cannot determine team!");
                }

                if (shouldDamage) {
                    ((Alive) actor).getHealth().drain(DAMAGE);
                    destroyBullet();
                    return;
                }
            }
        }
    }

    // Helper method to check if two shooters are on the same team
    private boolean areSameTeam(Actor shooter1, Actor shooter2) {
        if (shooter1 == null || shooter2 == null) return false;

        boolean shooter1IsRipley = shooter1 instanceof Ripley;
        boolean shooter2IsRipley = shooter2 instanceof Ripley;

        boolean shooter1IsEnemy = shooter1 instanceof Enemy || shooter1 instanceof AlienTurret;
        boolean shooter2IsEnemy = shooter2 instanceof Enemy || shooter2 instanceof AlienTurret;

        // Same team if both are Ripley or both are enemies
        return (shooter1IsRipley && shooter2IsRipley) || (shooter1IsEnemy && shooter2IsEnemy);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (moveAction != null) moveAction.dispose();
        if (collisionCheckAction != null) collisionCheckAction.dispose();
    }

    @Override
    public int getWidth() {
        return getAnimation().getWidth();
    }

    @Override
    public int getHeight() {
        return getAnimation().getHeight();
    }
}
