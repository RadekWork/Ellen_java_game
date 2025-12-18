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

        // Logovanie informacii o strelcovi
        if (shooter != null) {
            System.out.println("  Bullet created with shooter: " + shooter.getClass().getSimpleName());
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
        // Kontrola, ci sme skutocne trafili Gem
        Scene scene = getScene();
        if (scene != null && !hasCollided) {
            List<Actor> actors = scene.getActors();
            for (Actor actor : actors) {
                if (this.intersects(actor) && actor instanceof Gem) {
                    System.out.println(" Bullet HIT GEM (via collidedWithWall)!");
                    ((Gem) actor).useWith(this);
                    destroyBullet();
                    return;
                }
            }
        }

        // Ak sa dostaneme sem, je to skutocna stena
        System.out.println(" Bullet hit wall!");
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

        System.out.println(" Starting bullet at (" + getPosX() + ", " + getPosY() + ") direction: " + direction + " shooter: " + (shooter != null ? shooter.getClass().getSimpleName() : "NULL"));

        // Spustenie pohybu
        moveAction = new Move<>(direction, Float.MAX_VALUE).scheduleFor(this);

        // Spustenie kontroly kolizii
        startCollisionCheckLoop();

        // Automaticke znicenie po maximalnom dosahu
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
                // Castejsie kontroly na zachytenie gemov
                new Wait<>(0.005f)
            )
        ).scheduleFor(this);
    }

    private void checkCollisions() {
        Scene scene = getScene();
        if (scene == null || hasCollided) return;

        collisionChecks++;

        // Debug kazdych 10 kontrol
        if (collisionChecks % 10 == 0) {
            System.out.println("  Bullet at (" + getPosX() + ", " + getPosY() + ") checking...");
        }

        List<Actor> actors = scene.getActors();
        for (Actor actor : actors) {
            // Preskocenie nepretinajucich sa hercov
            if (!this.intersects(actor)) {
                continue;
            }

            // Preskocenie seba a strelca
            if (actor == this || actor == shooter) {
                continue;
            }

            // Debug: co sme trafili?
            System.out.println("  → Bullet intersects with: " + actor.getClass().getSimpleName() + " at (" + actor.getPosX() + ", " + actor.getPosY() + ")");

            // Naboje sa navzajom rusia
            if (actor instanceof Bullet) {
                Bullet otherBullet = (Bullet) actor;
                // Zrusenie iba ak su naboje z roznych timov
                if (!areSameTeam(this.shooter, otherBullet.shooter)) {
                    System.out.println(" BULLETS COLLIDED! Both destroyed.");
                    otherBullet.destroyBullet();
                    destroyBullet();
                    return;
                }
                // Naboje z rovnakeho timu prechadzaju cez seba
                continue;
            }

            // Najprv kontrola Gem
            if (actor instanceof Gem) {
                System.out.println(" Bullet HIT GEM!");
                destroyBullet();
                return;
            }

            // Kontrola, ci je ciel zivy
            if (actor instanceof Alive) {
                boolean shouldDamage = false;

                // Naboje Ripleyovej
                if (shooter instanceof Ripley) {
                    // Zasiahne vsetko, co nie je Ripley
                    if (!(actor instanceof Ripley)) {
                        shouldDamage = true;
                        System.out.println(" Ripley's bullet HIT: " + actor.getClass().getSimpleName());
                    }
                }
                // Naboje veze
                else if (shooter instanceof AlienTurret) {
                    // Zasiahne iba Ripley
                    if (actor instanceof Ripley) {
                        shouldDamage = true;
                        System.out.println(" Turret bullet HIT Ripley!");
                    }
                }
                // Naboje ostatnych nepriatelov
                else if (shooter instanceof Enemy) {
                    // Zasiahne ne-nepriatelov
                    if (!(actor instanceof Enemy)) {
                        shouldDamage = true;
                        System.out.println(" Enemy bullet HIT: " + actor.getClass().getSimpleName());
                    }
                }
                // Pripad s NULL strelcom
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

    // Pomocna metoda na kontrolu, ci su dvaja strelci v rovnakom time
    private boolean areSameTeam(Actor shooter1, Actor shooter2) {
        if (shooter1 == null || shooter2 == null) return false;

        boolean shooter1IsRipley = shooter1 instanceof Ripley;
        boolean shooter2IsRipley = shooter2 instanceof Ripley;

        boolean shooter1IsEnemy = shooter1 instanceof Enemy || shooter1 instanceof AlienTurret;
        boolean shooter2IsEnemy = shooter2 instanceof Enemy || shooter2 instanceof AlienTurret;

        // Rovnaky tim, ak su obaja Ripley alebo obaja nepriatelia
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
