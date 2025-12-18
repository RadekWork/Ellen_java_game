package sk.tuke.kpi.oop.game.scenarios;

import org.jetbrains.annotations.Nullable;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.ActorFactory;

import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.environment.Gem;
import sk.tuke.kpi.oop.game.environment.Portal;
import sk.tuke.kpi.oop.game.environment.AlienSpawnPoint;
import sk.tuke.kpi.oop.game.items.AccessCard;
import sk.tuke.kpi.oop.game.items.StasysBomb;
import sk.tuke.kpi.oop.game.items.UpgradePill;
import sk.tuke.kpi.oop.game.openables.Door;
import sk.tuke.kpi.oop.game.openables.LockedDoor;

/**
 * Actor factory for custom level.
 * Creates actors based on map object names.
 */
public class CustomLevelFactory implements ActorFactory {

    @Override
    public @Nullable Actor create(@Nullable String type, @Nullable String name) {
        // DEBUG: Print what the map is sending
        System.out.println("Factory called - type: '" + type + "', name: '" + name + "'");

        // The map passes object name as the "name" parameter
        if (name == null) {
            return null;
        }

        // Normalize name for comparison
        String nameLower = name.toLowerCase().trim();

        switch (nameLower) {
            // Player
            case "ellen":
                System.out.println("  -> Creating Ripley");
                return new Ripley();

            // Turrets
            case "alien_turret":
                System.out.println("  -> Creating AlienTurret");
                return new AlienTurret();

            // Gems
            case "gem":
                System.out.println("  -> Creating Gem");
                return new Gem();

            // Door (locked by default)
            case "door":
                System.out.println("  -> Creating LockedDoor");
                return new LockedDoor("Exit Door", Door.Orientation.HORIZONTAL);

            // Portal
            case "portal":
                System.out.println("  -> Creating Portal");
                return new Portal();

            // Spawn points
            case "spawn":
                System.out.println("  -> Creating AlienSpawnPoint");
                return new AlienSpawnPoint(2, 15f);

            // Items
            case "keycard":
                System.out.println("  -> Creating AccessCard");
                return new AccessCard();

            case "stasysboom":
                System.out.println("  -> Creating StasysBomb");
                return new StasysBomb();


            case "turret_upgrade":
                System.out.println("  -> Creating UpgradePill");
                return new UpgradePill();

            default:
                System.out.println("  -> No match, returning null");
                return null;
        }
    }
}
