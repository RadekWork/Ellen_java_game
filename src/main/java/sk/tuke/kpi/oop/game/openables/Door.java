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

        if (orientation == Orientation.VERTICAL) {
            openAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE);
            closeAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE_REVERSED);
        } else {
            openAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE);
            closeAnimation = new Animation(SWITCH_SPRITE, 16, 16, 0.1f, Animation.PlayMode.ONCE_REVERSED);
        }
        setAnimation(closeAnimation);
        closeAnimation.stop();
    }

    @Override
    public void open() {
        if (!open) {
            open = true;
            setAnimation(openAnimation);
            openAnimation.play();
            openAnimation.setPlayMode(Animation.PlayMode.ONCE);
            updateTiles(MapTile.Type.CLEAR);
            Scene scene = getScene();
            if (scene != null) {
                scene.getMessageBus().publish(DOOR_OPENED, this);
            }
        }
    }

    @Override
    public void close() {
        if (open) {
            open = false;
            setAnimation(closeAnimation);
            closeAnimation.play();
            closeAnimation.setPlayMode(Animation.PlayMode.ONCE_REVERSED);
            updateTiles(MapTile.Type.WALL);
            Scene scene = getScene();
            if (scene != null) {
                scene.getMessageBus().publish(DOOR_CLOSED, this);
            }
        }
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public void useWith(Actor actor) {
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
     */
    private void updateTiles(MapTile.Type type) {
        Scene scene = getScene();
        // FIX: Check if scene and map exist before accessing
        if (scene == null || scene.getMap() == null) {
            return;
        }

        int tileX = getPosX() / scene.getMap().getTileWidth();
        int tileY = getPosY() / scene.getMap().getTileHeight();

        MapTile tile = scene.getMap().getTile(tileX, tileY);
        if (tile != null) {
            tile.setType(type);
        }

        if (orientation == Orientation.VERTICAL) {
            MapTile tile2 = scene.getMap().getTile(tileX, tileY + 1);
            if (tile2 != null) {
                tile2.setType(type);
            }
        } else {
            MapTile tile2 = scene.getMap().getTile(tileX + 1, tileY);
            if (tile2 != null) {
                tile2.setType(type);
            }
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        // FIX: Only update tiles if map is available
        if (scene != null && scene.getMap() != null) {
            updateTiles(MapTile.Type.WALL);
        }
    }
}
