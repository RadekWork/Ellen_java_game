package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;

import sk.tuke.kpi.oop.game.items.Usable;

/**
 * Akcia, ktorá umožňuje použiť predmet (implementujúci rozhranie Usable)
 * s iným aktérom.
 *
 * @param <T> Typ aktéra, s ktorým sa predmet použije.
 */
public class Use<T extends Actor> extends AbstractAction<T> {

    private final Usable<T> usable;

    public Use(Usable<T> usable) {
        this.usable = usable;
    }

    @Override
    public void execute(float deltaTime) {
        T actor = getActor();
        // Ak nie je priradený žiadny aktér, akcia je hotová.
        if (actor == null) {
            setDone(true);
            return;
        }

        // Použije predmet s aktérom.
        usable.useWith(actor);
        setDone(true); // Akcia je jednorazová, po vykonaní je hotová.
    }

    @Override
    public void reset() {
        // Akcia nemá stav, ktorý by bolo potrebné resetovať.
    }

    /**
     * Naplánuje akciu použitia pre prvého kompatibilného aktéra,
     * ktorý sa pretína s mediátorom (napr. Ripleyovou) v scéne.
     *
     * @param mediatingActor Aktér, ktorý sprostredkuje použitie (napr. Ripley).
     * @return Disposable objekt pre zrušenie naplánovanej akcie, alebo null ak sa nenašiel kompatibilný aktér.
     */
    public Disposable scheduleForIntersectingWith(Actor mediatingActor) {
        Scene scene = mediatingActor.getScene();
        if (scene == null) return null;
        // Získa triedu kompatibilného aktéra, s ktorým sa dá predmet použiť.
        Class<T> usingActorClass = usable.getUsingActorClass();

        // Nájde prvého aktéra v scéne, ktorý sa pretína s mediátorom
        // a je kompatibilného typu.
        return scene.getActors().stream()
            .filter(mediatingActor::intersects)
            .filter(usingActorClass::isInstance)
            .map(usingActorClass::cast)
            .findFirst()
            .map(this::scheduleFor) // Naplánuje akciu pre nájdeného aktéra.
            .orElse(null); // Ak sa nenašiel žiadny kompatibilný aktér, vráti null.
    }
}
