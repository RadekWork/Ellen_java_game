package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.gamelib.Scene;
// import sk.tuke.kpi.gamelib.messages.Topic; // Removed unused import
// import sk.tuke.kpi.gamelib.Actor; // Removed unused import

import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Collectible;

/**
 * Akcia, ktorá umožňuje Keeper aktérovi zdvihnúť predmet (Collectible)
 * zo scény a vložiť ho do batohu.
 *
 * @param <K> Typ aktéra, ktorý je Keeper.
 */
public class Take<K extends Keeper> extends AbstractAction<K> {

    public Take() {
        // Konštruktor akcie Take.
    }

    @Override
    public void execute(float deltaTime) {
        K keeper = getActor();
        if (keeper == null) {
            setDone(true);
            return;
        }

        Scene scene = keeper.getScene();
        if (scene == null) {
            setDone(true);
            return;
        }

        // Nájde prvý Collectible predmet v scéne, ktorý sa pretína s Keeper aktérom.
        Collectible itemToTake = scene.getActors().stream()
            .filter(keeper::intersects)
            .filter(actor -> actor instanceof Collectible)
            .map(actor -> (Collectible) actor)
            .findFirst()
            .orElse(null);

        if (itemToTake != null) {
            try {
                keeper.getBackpack().add(itemToTake); // Pridá predmet do batohu.
                scene.removeActor(itemToTake); // Odstráni predmet zo scény.
            } catch (IllegalStateException e) {
                // Ak je batoh plný, zobrazí správu na obrazovke.
                scene.getGame().getOverlay().drawText(e.getMessage(), 10, scene.getGame().getWindowSetup().getHeight() - 100).showFor(2);
            }
        }
        setDone(true); // Akcia je jednorazová, po vykonaní je hotová.
    }
}
