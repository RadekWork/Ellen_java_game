package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.messages.Topic;

public class Ventilator extends AbstractActor implements Repairable {

    public static final Topic<Ventilator> VENTILATOR_REPAIRED = Topic.create("ventilator repaired", Ventilator.class);

    private Animation ventilatorAnimation;
    private boolean repaired = false;

    public Ventilator() {
        // Pouziva "fan.png" ako zastupny sprite
        ventilatorAnimation = new Animation("sprites/fan.png", 32, 32, 0.1f);
        setAnimation(ventilatorAnimation);
        // Zacina ako pokazeny
        ventilatorAnimation.stop();
    }

    @Override
    public boolean repair() {
        if (!repaired) {
            repaired = true;
            ventilatorAnimation.play();
            if (getScene() != null) {
                getScene().getMessageBus().publish(VENTILATOR_REPAIRED, this);
            }
            return true;
        }
        return false;
    }
}
