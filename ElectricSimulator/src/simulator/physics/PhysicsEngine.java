package simulator.physics;

import simulator.model.Charge;
import simulator.model.Vector2D;
import java.util.List;

/**
 * Contains all physics calculations:
 * - Coulomb's Law
 * - Net force via superposition
 * - Electric field at arbitrary points
 */
public class PhysicsEngine {

    /** Coulomb's constant k = 8.99e9 N·m²/C² */
    public static final double K = 8.99e9;

    // -------------------------------------------------------
    //  FORCE CALCULATIONS
    // -------------------------------------------------------

    /**
     * Calculates the electric force vector exerted by 'source' on 'target'.
     * F = k * |q1*q2| / r²  (direction determined by signs)
     */
    public static Vector2D forceBetween(Charge source, Charge target) {
        double r = source.distanceTo(target);
        if (r == 0) throw new ArithmeticException("Charges are at the same position.");

        double magnitude = K * Math.abs(source.getValue()) * Math.abs(target.getValue()) / (r * r);

        // Unit vector from source → target
        double ux = (target.getX() - source.getX()) / r;
        double uy = (target.getY() - source.getY()) / r;

        // Like charges repel (force on target points away from source)
        // Unlike charges attract (force on target points toward source)
        double sign = (source.getValue() * target.getValue() < 0) ? -1.0 : 1.0;

        return new Vector2D(sign * magnitude * ux, sign * magnitude * uy);
    }

    /**
     * Net force on 'target' from all other charges in the list (superposition).
     */
    public static Vector2D netForce(Charge target, List<Charge> allCharges) {
        Vector2D net = Vector2D.zero();
        for (Charge c : allCharges) {
            if (c == target) continue;
            net.add(forceBetween(c, target));
        }
        return net;
    }

    // -------------------------------------------------------
    //  ELECTRIC FIELD CALCULATIONS
    // -------------------------------------------------------

    /**
     * Electric field vector at point (px, py) due to a single charge.
     * E = k * |q| / r²  direction: away from positive, toward negative
     */
    public static Vector2D fieldAt(Charge source, double px, double py) {
        double r = source.distanceTo(px, py);
        if (r == 0) throw new ArithmeticException(
            "Cannot calculate field exactly at charge position.");

        double magnitude = K * Math.abs(source.getValue()) / (r * r);

        // Unit vector from source → point
        double ux = (px - source.getX()) / r;
        double uy = (py - source.getY()) / r;

        // If source is negative, field points toward it (invert direction)
        double sign = (source.getValue() >= 0) ? 1.0 : -1.0;

        return new Vector2D(sign * magnitude * ux, sign * magnitude * uy);
    }

    /**
     * Total electric field at point (px, py) due to all charges (superposition).
     */
    public static Vector2D totalFieldAt(List<Charge> charges, double px, double py) {
        Vector2D total = Vector2D.zero();
        for (Charge c : charges) {
            double r = c.distanceTo(px, py);
            if (r == 0) throw new ArithmeticException(
                "Point coincides with charge '" + c.getLabel() + "'. Choose another point.");
            total.add(fieldAt(c, px, py));
        }
        return total;
    }

    // -------------------------------------------------------
    //  DISTANCE
    // -------------------------------------------------------

    public static double distance(Charge a, Charge b) {
        return a.distanceTo(b);
    }
}
