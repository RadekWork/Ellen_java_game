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
        switch (this) {
            case NORTH: return 90f;
            case NORTHEAST: return 45f;
            case EAST: return 0f;
            case SOUTHEAST: return 315f;
            case SOUTH: return 270f;
            case SOUTHWEST: return 225f;
            case WEST: return 180f;
            case NORTHWEST: return 135f;
            case NONE: return 0f;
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

        if (a >= 337.5f || a < 22.5f) return EAST;
        if (a >= 22.5f && a < 67.5f) return NORTHEAST;
        if (a >= 67.5f && a < 112.5f) return NORTH;
        if (a >= 112.5f && a < 157.5f) return NORTHWEST;
        if (a >= 157.5f && a < 202.5f) return WEST;
        if (a >= 202.5f && a < 247.5f) return SOUTHWEST;
        if (a >= 247.5f && a < 292.5f) return SOUTH;
        if (a >= 292.5f && a < 337.5f) return SOUTHEAST;
        return NONE;
    }
}
