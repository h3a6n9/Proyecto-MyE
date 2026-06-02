package simulator.model;

/**
 * Represents a point electric charge with position and magnitude.
 */
public class Charge {
    private double x;      // position X (meters)
    private double y;      // position Y (meters), 0.0 for 1D
    private double value;  // charge value in Coulombs (can be negative)
    private String label;

    public Charge(double x, double y, double value, String label) {
        this.x = x;
        this.y = y;
        this.value = value;
        this.label = label;
    }

    public Charge(double x, double value, String label) {
        this(x, 0.0, value, label);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getValue() { return value; }
    public String getLabel() { return label; }

    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public void setValue(double value) { this.value = value; }
    public void setLabel(String label) { this.label = label; }

    public boolean isPositive() { return value >= 0; }

    /**
     * Euclidean distance to another charge.
     */
    public double distanceTo(Charge other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Euclidean distance to a point (px, py).
     */
    public double distanceTo(double px, double py) {
        double dx = this.x - px;
        double dy = this.y - py;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return String.format("%s: q=%.3e C  pos=(%.3f, %.3f) m", label, value, x, y);
    }
}
