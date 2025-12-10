package sk.tuke.kpi.oop.game;

public enum Direction {
    NORTH(0, 1),
    EAST(1, 0),
    SOUTH(0, -1),
    WEST(-1, 0),
    NORTHEAST(1, 1),
    NORTHWEST(-1, 1),
    SOUTHEAST(1, -1),
    SOUTHWEST(-1, -1),
    NONE(0,0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public float getAngle() {
        // Gamelib convention: 0 degrees is up, positive values rotate clockwise.
        // NORTH (0,1) -> 0 degrees
        // EAST (1,0) -> 90 degrees
        // SOUTH (0,-1) -> 180 degrees
        // WEST (-1,0) -> 270 degrees
        switch (this) {
            case NORTH: return 0f;
            case NORTHEAST: return 45f;
            case EAST: return 90f;
            case SOUTHEAST: return 135f;
            case SOUTH: return 180f;
            case SOUTHWEST: return 225f;
            case WEST: return 270f;
            case NORTHWEST: return 315f;
            case NONE: return 0f; // Default for no movement
            default: return 0f;
        }
    }

    public Direction combine(Direction other) {
        int newDx = this.dx + other.dx;
        int newDy = this.dy + other.dy;

        for (Direction dir : values()) {
            if (dir.dx == newDx && dir.dy == newDy) {
                return dir;
            }
        }
        return NONE;
    }

    public static Direction fromAngle(float angle) {
        float a = angle % 360f;
        if (a < 0) a += 360f;

        // Map angles back to directions based on gamelib convention
        if (a >= 337.5f || a < 22.5f) return NORTH;
        if (a >= 22.5f && a < 67.5f) return NORTHEAST;
        if (a >= 67.5f && a < 112.5f) return EAST;
        if (a >= 112.5f && a < 157.5f) return SOUTHEAST;
        if (a >= 157.5f && a < 202.5f) return SOUTH;
        if (a >= 202.5f && a < 247.5f) return SOUTHWEST;
        if (a >= 247.5f && a < 292.5f) return WEST;
        if (a >= 292.5f && a < 337.5f) return NORTHWEST;
        return NONE;
    }
}
