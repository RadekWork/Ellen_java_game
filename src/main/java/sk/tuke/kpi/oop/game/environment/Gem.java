package sk.tuke.kpi.oop.game.environment;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;

public class Gem extends AbstractActor implements Usable<Actor> {
    private int hits;
    private final int maxHits = 3;
    private GemDropStrategy dropStrategy;
    private boolean destroyed = false;

    public Gem(GemDropStrategy dropStrategy) {
        super("Gem");
        this.hits = 0;
        this.dropStrategy = dropStrategy;
        Animation gemAnimation = new Animation("sprites/gem.png", 32, 32);
        gemAnimation.setPlayMode(Animation.PlayMode.ONCE_REVERSED);
        gemAnimation.stop();
        setAnimation(gemAnimation);
    }

    public Gem() {
        this(new RandomDropStrategy());
    }

    @Override
    public void useWith(Actor actor) {
        if (destroyed) return;

        hits++;
        System.out.println("✓ Gem hit! (" + hits + "/" + maxHits + ")");

        Animation anim = getAnimation();
        if (anim != null) {
            anim.play();
            getScene().scheduleAction(new ActionSequence<>(
                new Wait<>(anim.getFrameDuration()),
                new Invoke<>(() -> anim.pause())
            ), this);
        }

        if (hits >= maxHits) {
            destroyed = true;
            System.out.println("✓ Gem destroyed!");
            Scene scene = getScene();
            if (scene != null) {
                dropStrategy.dropItems(this, scene);
                scene.removeActor(this);
            }
        }
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }

    public void setDropStrategy(GemDropStrategy strategy) {
        this.dropStrategy = strategy;
    }

    public int getHits() {
        return hits;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    // FIXED: Use actual sprite size, not inflated hitbox
    // The 64x64 was causing collision detection to treat it as a wall
    @Override
    public int getWidth() {
        return 32; // Match sprite size
    }

    @Override
    public int getHeight() {
        return 32; // Match sprite size
    }
}
