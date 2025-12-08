package sk.tuke.kpi.oop.game;

public enum Direction {
    NORTH(0, 1),
    EAST(1, 0),
    SOUTH(0, -1),
    WEST(-1, 0),
    NORTH_EAST(1, 1),
    NORTH_WEST(-1, 1),
    SOUTH_EAST(1, -1),
    SOUTH_WEST(-1, -1),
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
        switch (this) {
            case NORTH: return 0;
            case NORTH_EAST: return 45;
            case EAST: return 270; // Swapped with WEST
            case SOUTH_EAST: return 225; // Swapped with SOUTH_WEST
            case SOUTH: return 180;
            case SOUTH_WEST: return 135; // Swapped with SOUTH_EAST
            case WEST: return 90; // Swapped with EAST
            case NORTH_WEST: return 315;
            case NONE: return 0;
            default: return 0;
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
        // Normalize angle to be within [0, 360)
        angle = angle % 360;
        if (angle < 0) {
            angle += 360;
        }

        if (angle >= 337.5 || angle < 22.5) return NORTH;
        if (angle >= 22.5 && angle < 67.5) return NORTH_EAST;
        if (angle >= 67.5 && angle < 112.5) return WEST; // Swapped with EAST
        if (angle >= 112.5 && angle < 157.5) return SOUTH_WEST; // Swapped with SOUTH_EAST
        if (angle >= 157.5 && angle < 202.5) return SOUTH;
        if (angle >= 202.5 && angle < 247.5) return SOUTH_EAST; // Swapped with SOUTH_WEST
        if (angle >= 247.5 && angle < 292.5) return EAST; // Swapped with WEST
        if (angle >= 292.5 && angle < 337.5) return NORTH_WEST;
        return NONE;
    }
}
