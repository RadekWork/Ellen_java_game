package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.framework.AbstractActor;

public abstract class AbstractCollectible extends AbstractActor implements Collectible {

    private String name;

    public AbstractCollectible(String name) {
        super(name);
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
