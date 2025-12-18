package sk.tuke.kpi.oop.game.scenarios;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.InputStream;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.characters.AlienTurret;
import sk.tuke.kpi.oop.game.environment.AlienSpawnPoint;
import sk.tuke.kpi.oop.game.environment.Gem;

/**
 * Utility class to spawn game objects from Tiled TMX map files.
 * Reads the <objectgroup> layer and creates corresponding actors.
 */
public class MapObjectSpawner {

    /**
     * Spawns all objects from the TMX map file's object layer.
     *
     * @param scene The game scene to add actors to
     * @param mapPath Path to the TMX file (e.g., "maps/custom-level.tmx")
     * @return SpawnedObjects container with references to created objects
     */
    public static SpawnedObjects spawnFromMap(Scene scene, String mapPath) {
        SpawnedObjects spawned = new SpawnedObjects();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputStream is = MapObjectSpawner.class.getClassLoader().getResourceAsStream(mapPath);

            if (is == null) {
                System.err.println("❌ Map file not found: " + mapPath);
                return spawned;
            }

            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            // Find the objectgroup layer
            NodeList objectGroups = doc.getElementsByTagName("objectgroup");

            for (int i = 0; i < objectGroups.getLength(); i++) {
                Element objectGroup = (Element) objectGroups.item(i);
                String layerName = objectGroup.getAttribute("name");

                if ("objects".equals(layerName)) {
                    spawnObjectsFromLayer(scene, objectGroup, spawned);
                    break;
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error parsing TMX file: " + e.getMessage());
            e.printStackTrace();
        }

        return spawned;
    }

    private static void spawnObjectsFromLayer(Scene scene, Element objectGroup, SpawnedObjects spawned) {
        NodeList objects = objectGroup.getElementsByTagName("object");

        for (int i = 0; i < objects.getLength(); i++) {
            Element obj = (Element) objects.item(i);

            String type = obj.getAttribute("type");
            String name = obj.getAttribute("name");

            // Parse position (TMX uses top-left corner)
            float x = Float.parseFloat(obj.getAttribute("x"));
            float y = Float.parseFloat(obj.getAttribute("y"));

            // Optional: parse width/height if needed
            String widthStr = obj.getAttribute("width");
            String heightStr = obj.getAttribute("height");

            // Convert to pixel coordinates (round to int)
            int posX = Math.round(x);
            int posY = Math.round(y);

            // Spawn based on type
            spawnObject(scene, type, name, posX, posY, spawned);
        }
    }

    private static void spawnObject(Scene scene, String type, String name, int x, int y, SpawnedObjects spawned) {
        switch (type) {
            case "turret":
                spawnTurret(scene, x, y, spawned);
                break;

            case "alien_spawn":
                spawnAlienSpawnPoint(scene, x, y, spawned);
                break;

            case "gem":
                spawnGem(scene, x, y, spawned);
                break;

            default:
                System.out.println("⚠ Unknown object type: " + type + " (" + name + ")");
        }
    }

    private static void spawnTurret(Scene scene, int x, int y, SpawnedObjects spawned) {
        AlienTurret turret = new AlienTurret();

        // Center the turret (32x32 sprite, offset by half to center on object position)
        int centerX = x + 16;
        int centerY = y + 16;

        scene.addActor(turret, centerX, centerY);
        spawned.turrets.add(turret);

        System.out.println("✓ Spawned turret at (" + centerX + ", " + centerY + ")");
    }

    private static void spawnAlienSpawnPoint(Scene scene, int x, int y, SpawnedObjects spawned) {
        // Default spawn settings (can be customized)
        int maxAliens = 2;
        float spawnInterval = 15f;

        AlienSpawnPoint spawnPoint = new AlienSpawnPoint(maxAliens, spawnInterval);

        // Center the spawn point
        int centerX = x + 16;
        int centerY = y + 16;

        scene.addActor(spawnPoint, centerX, centerY);
        spawned.alienSpawns.add(spawnPoint);

        System.out.println("✓ Spawned alien spawn at (" + centerX + ", " + centerY + ")");
    }

    private static void spawnGem(Scene scene, int x, int y, SpawnedObjects spawned) {
        Gem gem = new Gem(); // Default: RandomDropStrategy

        // Center the gem
        int centerX = x + 13;
        int centerY = y + 12;

        scene.addActor(gem, centerX, centerY);
        spawned.gems.add(gem);

        System.out.println("✓ Spawned gem at (" + centerX + ", " + centerY + ")");
    }
}
