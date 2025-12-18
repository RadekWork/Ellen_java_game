package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;

import sk.tuke.kpi.oop.game.items.Usable;

// Akcia na pouzitie predmetu s inym hercom
public class Use<T extends Actor> extends AbstractAction<T> {

    private final Usable<T> usable;

    public Use(Usable<T> usable) {
        this.usable = usable;
    }

    @Override
    public void execute(float deltaTime) {
        T actor = getActor();
        // Ak nie je priradeny ziadny herec, akcia je hotova
        if (actor == null) {
            setDone(true);
            return;
        }

        // Pouzije predmet s hercom
        usable.useWith(actor);
        // Akcia je jednorazova
        setDone(true);
    }

    @Override
    public void reset() {
        // Akcia nema stav na resetovanie
    }

    // Naplanuje akciu pre prveho kompatibilneho herca
    public Disposable scheduleForIntersectingWith(Actor mediatingActor) {
        Scene scene = mediatingActor.getScene();
        if (scene == null) return null;
        // Ziska triedu kompatibilneho herca
        Class<T> usingActorClass = usable.getUsingActorClass();

        // Najde prveho herca v scene, ktory sa pretina s mediatorom
        return scene.getActors().stream()
            .filter(mediatingActor::intersects)
            .filter(usingActorClass::isInstance)
            .map(usingActorClass::cast)
            .findFirst()
            // Naplanuje akciu pre najdeneho herca
            .map(this::scheduleFor)
            // Ak sa nenasiel, vrati null
            .orElse(null);
    }
}
