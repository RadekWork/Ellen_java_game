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
        // Gamelib convention: 0 degrees is UP, positive values rotate CLOCKWISE.
        // Based on your feedback, these are the angles that make Ripley turn correctly.
        // This implies the player.png sprite is drawn facing UP at 0 rotation,
        // and gamelib's setRotation(0) means UP, and positive values rotate COUNTER-CLOCKWISE.
        // Or, the sprite is drawn facing RIGHT at 0 rotation, and gamelib is 0=UP, clockwise.
        // Let's assume the angles you provided are the correct ones for the visual output.
        switch (this) {
            case NORTH: return 0f;   // Movement UP
            case EAST: return 270f;  // Movement RIGHT
            case SOUTH: return 180f; // Movement DOWN
            case WEST: return 90f;   // Movement LEFT
            case NONE: return 0f;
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

        // Map angles back to cardinal directions based on the new getAngle() convention.
        // This needs to be consistent with the getAngle() method.
        // NORTH: 0 (range 315 to 45)
        // EAST: 270 (range 225 to 315)
        // SOUTH: 180 (range 135 to 225)
        // WEST: 90 (range 45 to 135)
        if (a >= 315f || a < 45f) return NORTH; // Angle 0 (NORTH)
        if (a >= 45f && a < 135f) return WEST;  // Angle 90 (WEST)
        if (a >= 135f && a < 225f) return SOUTH; // Angle 180 (SOUTH)
        if (a >= 225f && a < 315f) return EAST; // Angle 270 (EAST)
        return NONE;
    }
}
