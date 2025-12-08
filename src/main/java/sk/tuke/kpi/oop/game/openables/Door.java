package sk.tuke.kpi.oop.game.openables;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.map.MapTile;
import sk.tuke.kpi.gamelib.messages.Topic;

import sk.tuke.kpi.oop.game.tools.Usable;
import sk.tuke.kpi.gamelib.Actor;

public class Door extends AbstractActor implements Openable, Usable<Actor> {

    public static final Topic<Door> DOOR_OPENED = Topic.create("door opened", Door.class);
    public static final Topic<Door> DOOR_CLOSED = Topic.create("door closed", Door.class);

    public enum Orientation {
        HORIZONTAL,
        VERTICAL
    }

    private boolean open;
    private Orientation orientation;
    private Animation openAnimation;
    private Animation closeAnimation;

    public Door(String name, Orientation orientation) {
        super(name);
        this.open = false;
        this.orientation = orientation;

        // Using "switch.png" as a placeholder for missing door sprites
        if (orientation == Orientation.VERTICAL) {
            openAnimation = new Animation("sprites/switch.png", 16, 32, 0.1f, Animation.PlayMode.ONCE);
            closeAnimation = new Animation("sprites/switch.png", 16, 32, 0.1f, Animation.PlayMode.ONCE_REVERSED);
        } else {
            openAnimation = new Animation("sprites/switch.png", 32, 16, 0.1f, Animation.PlayMode.ONCE);
            closeAnimation = new Animation("sprites/switch.png", 32, 16, 0.1f, Animation.PlayMode.ONCE_REVERSED);
        }
        setAnimation(closeAnimation);
        closeAnimation.stop(); // Start with closed animation stopped at the end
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
        updateTiles(MapTile.Type.WALL); // Initially closed
    }
}
