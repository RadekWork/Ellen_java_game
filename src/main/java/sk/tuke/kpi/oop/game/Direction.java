package sk.tuke.kpi.oop.game;

public enum Direction {
    NORTH(0, 1),
    EAST(1, 0),
    SOUTH(0, -1),
    WEST(-1, 0),
    NONE(0,0); // Removed diagonal directions for now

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
            case EAST: return 90f;
            case SOUTH: return 180f;
            case WEST: return 270f;
            case NONE: return 0f; // Default for no movement
            default: return 0f;
        }
    }

    public Direction combine(Direction other) {
        // Simplified combine for cardinal directions only
        int newDx = this.dx + other.dx;
        int newDy = this.dy + other.dy;

        if (newDx == 0 && newDy == 1) return NORTH;
        if (newDx == 1 && newDy == 0) return EAST;
        if (newDx == 0 && newDy == -1) return SOUTH;
        if (newDx == -1 && newDy == 0) return WEST;

        // If combination results in a diagonal, return NONE for now
        return NONE;
    }

    public static Direction fromAngle(float angle) {
        float a = angle % 360f;
        if (a < 0) a += 360f;

        // Map angles back to cardinal directions based on gamelib convention
        if (a >= 315f || a < 45f) return NORTH; // 315 to 45 degrees
        if (a >= 45f && a < 135f) return EAST; // 45 to 135 degrees
        if (a >= 135f && a < 225f) return SOUTH; // 135 to 225 degrees
        if (a >= 225f && a < 315f) return WEST; // 225 to 315 degrees
        return NONE;
    }
}
