package simulator.model;

/**
 * Simple 2D vector used for force and field calculations.
 */
public class Vector2D {
    public double x;
    public double y;

    public Vector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public static Vector2D zero() {
        return new Vector2D(0, 0);
    }

    public void add(Vector2D other) {
        this.x += other.x;
        this.y += other.y;
    }

    public double magnitude() {
        return Math.sqrt(x * x + y * y);
    }

    /** Angle in degrees from positive X axis */
    public double angleDegrees() {
        return Math.toDegrees(Math.atan2(y, x));
    }

    @Override
    public String toString() {
        return String.format("(%.4e, %.4e)", x, y);
    }
}
