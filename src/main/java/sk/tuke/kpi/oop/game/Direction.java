package sk.tuke.kpi.oop.game;

public enum Direction {
    NONE(0, 0, 0f),
    EAST(1, 0, 270f),
    NORTHEAST(1, 1, 315f),
    NORTH(0, 1, 0f),
    NORTHWEST(-1, 1, 45f),
    WEST(-1, 0, 90f),
    SOUTHWEST(-1, -1, 135f),
    SOUTH(0, -1, 180f),
    SOUTHEAST(1, -1, 225f);

    private final int dx;
    private final int dy;
    private final float angle;

    Direction(int dx, int dy, float angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public float getAngle() {
        return angle;
    }

    public Direction combine(Direction other) {
        if (other == null) return this;
        if (this == NONE) return other;
        if (other == NONE) return this;
        int sumX = this.dx + other.dx;
        int sumY = this.dy + other.dy;
        // clamp to -1..1
        if (sumX > 1) sumX = 1;
        if (sumX < -1) sumX = -1;
        if (sumY > 1) sumY = 1;
        if (sumY < -1) sumY = -1;
        for (Direction d : Direction.values()) {
            if (d.dx == sumX && d.dy == sumY) return d;
        }
        return NONE;
    }

    public static Direction fromAngle(float angle) {
        // normalize to [0,360)
        float a = angle % 360f;
        if (a < 0) a += 360f;

        // rotate by -90 degrees so that firing direction is shifted appropriately
        a = (a + 90f) % 360f;
        if (a < 0) a += 360f;

        // map to 8 sectors (each 45 degrees), centered on angles: 0,45,90,...
        Direction[] compass = {EAST, NORTHEAST, NORTH, NORTHWEST, WEST, SOUTHWEST, SOUTH, SOUTHEAST};

        // compute index by rounding to nearest sector
        int index = Math.round(a / 45f) % 8;
        return compass[index];
    }
}
