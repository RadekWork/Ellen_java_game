package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.messages.Topic;

import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.weapons.Firearm;
import sk.tuke.kpi.oop.game.weapons.Gun;
import sk.tuke.kpi.oop.game.characters.Alive; // Corrected import
import sk.tuke.kpi.oop.game.characters.Armed; // Corrected import

/**
 * Hlavná postava hry, Ellen Ripley.
 */
public class Ripley extends AbstractActor implements Movable, Keeper, Alive, Armed {

    public static final Topic<Ripley> RIPLEY_DIED = Topic.create("ripley died", Ripley.class);

    private int speed = 2;
    private Backpack backpack;
    private Health health;
    private int ammo;
    private Firearm firearm;
    // Removed Disposable healthListener; as onFatigued no longer returns Disposable

    public Ripley() {
        super("Ellen");
        // Nastaví počiatočnú animáciu Ripleyovej.
        Animation playerAnimation = new Animation("sprites/player.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        setAnimation(playerAnimation);
        playerAnimation.stop(); // Počiatočne zastaví animáciu.

        backpack = new Backpack("Ripley's backpack", 10);
        health = new Health(100);
        ammo = 0;
        firearm = new Gun(100, 500); // Predvolená zbraň.

        // Zaregistruje callback, ktorý sa vykoná, keď zdravie klesne na 0.
        health.onFatigued(() -> {
            getAnimation().stop();
            setAnimation(new Animation("sprites/player_die.png", 32, 32, 0.1f, Animation.PlayMode.ONCE));
            Scene scene = getScene();
            if (scene != null) {
                scene.getMessageBus().publish(RIPLEY_DIED, this); // Publikuje správu o smrti.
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
        // Otočí animáciu v smere pohybu a spustí ju.
        getAnimation().setRotation(direction.getAngle());
        getAnimation().play();
    }

    @Override
    public void stoppedMoving() {
        // Zastaví animáciu.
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

    public void showRipleyState() {
        Scene scene = getScene();
        if (scene != null) {
            // Zobrazí stav energie a nábojov na obrazovke.
            scene.getGame().getOverlay().drawText("Energy: " + health.getValue(), 10, scene.getGame().getWindowSetup().getHeight() - 48);
            scene.getGame().getOverlay().drawText("Ammo: " + ammo, 10, scene.getGame().getWindowSetup().getHeight() - 64);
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
        scene.follow(this); // Kamera sleduje Ripleyovú.
    }

    @Override
    public void removedFromScene(Scene scene) {
        super.removedFromScene(scene);
        // healthListenerDisposable už nie je Disposable, takže ho nemôžeme dispose().
        // Ak by bolo potrebné zrušiť listener, museli by sme ho zaregistrovať inak.
        // if (healthListenerDisposable != null) {
        //     healthListenerDisposable.dispose();
        // }
    }
}
