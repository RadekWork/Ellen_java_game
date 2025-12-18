package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.weapons.Firearm;
import sk.tuke.kpi.oop.game.weapons.Gun;

public class Ripley extends AbstractActor implements Movable, Keeper, Alive, Armed {

    public static final Topic<Ripley> RIPLEY_DIED = Topic.create("ripley died", Ripley.class);

    private int speed = 2;
    private Backpack backpack;
    private Health health;
    private int ammo;
    private Firearm firearm;
    private Direction facingDirection = Direction.NORTH;

    // STACKABLE fire rate system
    private float fireRate = 1.0f; // Base rate, can increase indefinitely!
    private boolean canFire = true;
    private Disposable fireCooldownAction = null;

    public Ripley() {
        super("Ellen");
        Animation playerAnimation = new Animation("sprites/player.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        setAnimation(playerAnimation);
        playerAnimation.stop();

        backpack = new Backpack("Ripley's backpack", 10);
        health = new Health(100);
        ammo = 0;
        firearm = new Gun(100, 500);

        health.onFatigued(() -> {
            getAnimation().stop();
            setAnimation(new Animation("sprites/player_die.png", 32, 32, 0.1f, Animation.PlayMode.ONCE));
            Scene scene = getScene();
            if (scene != null) {
                scene.getMessageBus().publish(RIPLEY_DIED, this);
            }
        });
    }

    @Override
    public int getSpeed() {
        return speed;
    }

    @Override
    public Health getHealth() {
        return health;
    }

    @Override
    public void startedMoving(Direction direction) {
        this.facingDirection = direction;
        getAnimation().setRotation(direction.getAngle());
        getAnimation().play();
    }

    @Override
    public void stoppedMoving() {
        getAnimation().stop();
    }

    @Override
    public Backpack getBackpack() {
        return backpack;
    }

    public int getAmmo() {
        return ammo;
    }

    public void setAmmo(int ammo) {
        this.ammo = ammo;
    }

    public Direction getFacingDirection() {
        return facingDirection;
    }

    /**
     * Gets the current fire rate.
     * 1.0 = normal speed
     * 2.0 = twice as fast
     * 3.0 = three times as fast, etc.
     */
    public float getFireRate() {
        return fireRate;
    }

    /**
     * STACKABLE upgrade - adds to current fire rate.
     * Each pill adds +0.5x fire rate.
     *
     * Examples:
     * - 1 pill: 1.0 → 1.5x
     * - 2 pills: 1.5 → 2.0x
     * - 3 pills: 2.0 → 2.5x
     * - 4 pills: 2.5 → 3.0x
     */
    public void upgradeFireRate(float boost) {
        fireRate += boost;
        System.out.println("✓ Ripley's fire rate now: " + fireRate + "x!");
    }

    /**
     * Checks if Ripley can fire (cooldown check).
     */
    public boolean canFire() {
        return canFire;
    }

    /**
     * Starts the fire cooldown based on current fire rate.
     * Should be called after each shot.
     */
    public void startFireCooldown() {
        if (getScene() == null) return;

        canFire = false;

        if (fireCooldownAction != null) {
            fireCooldownAction.dispose();
        }

        // Base cooldown: 0.5 seconds
        // With higher fire rate, cooldown decreases
        // 1.5x rate: 0.33s
        // 2.0x rate: 0.25s
        // 3.0x rate: 0.166s
        float cooldownTime = 0.5f / fireRate;

        fireCooldownAction = new ActionSequence<>(
            new Wait<>(cooldownTime),
            new Invoke<>(() -> canFire = true)
        ).scheduleFor(this);
    }

    public void showRipleyState() {
        Scene scene = getScene();
        if (scene != null) {
            int windowHeight = scene.getGame().getWindowSetup().getHeight();
            scene.getGame().getOverlay().drawText("Energy: " + health.getValue(), 10, windowHeight - 48);
            scene.getGame().getOverlay().drawText("Ammo: " + ammo, 10, windowHeight - 64);

            // Always show fire rate (even at 1.0x)
            String rateText = String.format("Fire Rate: %.1fx", fireRate);
            scene.getGame().getOverlay().drawText(rateText, 10, windowHeight - 80);
        }
    }

    @Override
    public Firearm getFirearm() {
        return firearm;
    }

    @Override
    public void setFirearm(Firearm weapon) {
        this.firearm = weapon;
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        scene.follow(this);
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        if (fireCooldownAction != null) {
            fireCooldownAction.dispose();
        }
    }
}
