package sk.tuke.kpi.oop.game.openables;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.map.MapTile;
import sk.tuke.kpi.gamelib.messages.Topic;

import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.gamelib.Actor;

/**
 * Trieda reprezentujúca dvere v hre.
 */
public class Door extends AbstractActor implements Openable, Usable<Actor> {

    public static final Topic<Door> DOOR_OPENED = Topic.create("door opened", Door.class);
    public static final Topic<Door> DOOR_CLOSED = Topic.create("door closed", Door.class);

    // Extracted repeated sprite path to a single constant to avoid duplicated string literal (PMD rule)
    private static final String SWITCH_SPRITE = "sprites/switch.png";

    public enum Orientation {
        VERTICAL,
        HORIZONTAL
    }

    private boolean open;
    private final Orientation orientation;
    private final Animation openAnimation;
    private final Animation closeAnimation;

    public Door(String name, Orientation orientation) {
        super(name);
        this.open = false;
        this.orientation = orientation;

        // Používa "switch.png" ako zástupný sprite pre chýbajúce sprity dverí.
        // Rozmery sú prispôsobené 16x16, aby sa predišlo IllegalArgumentException.
        if (orientation == Orientation.VERTICAL) {
            openAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE);
            closeAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE_REVERSED);
        } else { // HORIZONTAL
            openAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE);
            closeAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE_REVERSED);
        }
        setAnimation(closeAnimation);
        closeAnimation.stop(); // Dvere začínajú zatvorené a animácia je zastavená na konci.
    }

    @Override
    public void open() {
        if (!open) {
            open = true;
            setAnimation(openAnimation);
            openAnimation.play();
            openAnimation.setPlayMode(Animation.PlayMode.ONCE); // Animácia sa prehrá raz.
            updateTiles(MapTile.Type.CLEAR); // Zmení dlaždice na priechodné.
            Scene scene = getScene();
            if (scene != null) {
                scene.getMessageBus().publish(DOOR_OPENED, this); // Publikuje správu o otvorení dverí.
            }
        }
    }

    @Override
    public void close() {
        if (open) {
            open = false;
            setAnimation(closeAnimation);
            closeAnimation.play();
            closeAnimation.setPlayMode(Animation.PlayMode.ONCE_REVERSED); // Animácia sa prehrá raz reverzne.
            updateTiles(MapTile.Type.WALL); // Zmení dlaždice na steny.
            Scene scene = getScene();
            if (scene != null) {
                scene.getMessageBus().publish(DOOR_CLOSED, this); // Publikuje správu o zatvorení dverí.
            }
        }
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public void useWith(Actor actor) {
        // Prepína stav dverí (otvorené/zatvorené).
        if (open) {
            close();
        } else {
            open();
        }
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }

    /**
     * Aktualizuje typ dlaždíc, ktoré dvere pokrývajú (stena/priechodné).
     *
     * @param type Nový typ dlaždice.
     */
    private void updateTiles(MapTile.Type type) {
        Scene scene = getScene();
        if (scene != null) {
            int tileX = getPosX() / scene.getMap().getTileWidth();
            int tileY = getPosY() / scene.getMap().getTileHeight();

            scene.getMap().getTile(tileX, tileY).setType(type);
            if (orientation == Orientation.VERTICAL) {
                scene.getMap().getTile(tileX, tileY + 1).setType(type);
            } else {
                scene.getMap().getTile(tileX + 1, tileY).setType(type);
            }
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        updateTiles(MapTile.Type.WALL); // Dvere sú po pridaní do scény zatvorené (stena).
    }
}
