package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.oop.game.Direction;

import java.util.*;

/**
 * Simple A* pathfinding for navigating around walls.
 */
public class Pathfinder {
    private Scene scene;
    private static final int GRID_SIZE = 16; // Size of each pathfinding cell

    public Pathfinder(Scene scene) {
        this.scene = scene;
    }

    /**
     * Finds a path from start to end position avoiding walls.
     * Returns a list of directions to follow.
     */
    public List<Direction> findPath(int startX, int startY, int endX, int endY, Actor actor) {
        // Convert pixel coordinates to grid coordinates
        int startGridX = startX / GRID_SIZE;
        int startGridY = startY / GRID_SIZE;
        int endGridX = endX / GRID_SIZE;
        int endGridY = endY / GRID_SIZE;

        // A* pathfinding
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.fScore));
        Set<String> closedSet = new HashSet<>();
        Map<String, Node> allNodes = new HashMap<>();

        Node startNode = new Node(startGridX, startGridY);
        startNode.gScore = 0;
        startNode.fScore = heuristic(startGridX, startGridY, endGridX, endGridY);

        openSet.add(startNode);
        allNodes.put(startNode.getKey(), startNode);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            // Reached goal
            if (current.x == endGridX && current.y == endGridY) {
                return reconstructPath(current);
            }

            closedSet.add(current.getKey());

            // Check all 8 directions
            Direction[] directions = {
                Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST,
                Direction.NORTHEAST, Direction.NORTHWEST, Direction.SOUTHEAST, Direction.SOUTHWEST
            };

            for (Direction dir : directions) {
                int newX = current.x + dir.getDx();
                int newY = current.y + dir.getDy();
                String key = newX + "," + newY;

                if (closedSet.contains(key)) continue;

                // Check if this position is walkable
                int pixelX = newX * GRID_SIZE;
                int pixelY = newY * GRID_SIZE;

                if (!isWalkable(pixelX, pixelY, actor)) {
                    continue;
                }

                int tentativeGScore = current.gScore + 1;

                Node neighbor = allNodes.get(key);
                if (neighbor == null) {
                    neighbor = new Node(newX, newY);
                    allNodes.put(key, neighbor);
                }

                if (tentativeGScore < neighbor.gScore) {
                    neighbor.parent = current;
                    neighbor.direction = dir;
                    neighbor.gScore = tentativeGScore;
                    neighbor.fScore = tentativeGScore + heuristic(newX, newY, endGridX, endGridY);

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }

        // No path found - return direct direction as fallback
        return Collections.singletonList(calculateDirectDirection(startX, startY, endX, endY));
    }

    private boolean isWalkable(int x, int y, Actor actor) {
        if (scene == null || scene.getMap() == null) return true;

        // Temporarily move actor to check if position is valid
        int oldX = actor.getPosX();
        int oldY = actor.getPosY();

        actor.setPosition(x, y);
        boolean walkable = !scene.getMap().intersectsWithWall(actor);

        actor.setPosition(oldX, oldY);
        return walkable;
    }

    private int heuristic(int x1, int y1, int x2, int y2) {
        // Manhattan distance
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    private List<Direction> reconstructPath(Node endNode) {
        List<Direction> path = new ArrayList<>();
        Node current = endNode;

        while (current.parent != null) {
            if (current.direction != null) {
                path.add(0, current.direction);
            }
            current = current.parent;
        }

        return path.isEmpty() ? Collections.singletonList(Direction.NORTH) : path;
    }

    private Direction calculateDirectDirection(int startX, int startY, int endX, int endY) {
        int dx = endX - startX;
        int dy = endY - startY;

        Direction horizontal = Direction.NONE;
        Direction vertical = Direction.NONE;

        if (Math.abs(dx) > 5) {
            horizontal = dx > 0 ? Direction.EAST : Direction.WEST;
        }
        if (Math.abs(dy) > 5) {
            vertical = dy > 0 ? Direction.NORTH : Direction.SOUTH;
        }

        if (horizontal != Direction.NONE && vertical != Direction.NONE) {
            return horizontal.combine(vertical);
        } else if (horizontal != Direction.NONE) {
            return horizontal;
        } else {
            return vertical;
        }
    }

    private static class Node {
        int x, y;
        int gScore = Integer.MAX_VALUE;
        int fScore = Integer.MAX_VALUE;
        Node parent = null;
        Direction direction = null;

        Node(int x, int y) {
            this.x = x;
            this.y = y;
        }

        String getKey() {
            return x + "," + y;
        }
    }
}
