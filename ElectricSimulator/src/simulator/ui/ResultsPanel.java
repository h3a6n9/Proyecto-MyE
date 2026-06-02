package simulator.ui;

import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import simulator.model.Charge;
import simulator.model.Vector2D;
import simulator.physics.PhysicsEngine;

/**
 * Displays numeric results: distances, forces, components, net force, and field.
 */
public class ResultsPanel extends JPanel {

    private final JTextArea textArea;

    public ResultsPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(80, 110, 160)),
                "Resultados numéricos",
                0, 0,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(140, 180, 255)));

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setBackground(new Color(18, 22, 38));
        textArea.setForeground(new Color(200, 225, 255));
        textArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(420, 300));
        add(scroll, BorderLayout.CENTER);
    }

    public void showResults1D(List<Charge> charges, Charge selected, Vector2D netForce) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══ SIMULACIÓN 1D ═══\n\n");

        sb.append("── Cargas ingresadas ──\n");
        for (Charge c : charges) {
            sb.append(String.format("  %s: q = %+.4e C   x = %.4f m\n",
                    c.getLabel(), c.getValue(), c.getX()));
        }

        sb.append("\n── Distancias entre cargas ──\n");
        for (int i = 0; i < charges.size(); i++) {
            for (int j = i + 1; j < charges.size(); j++) {
                double d = PhysicsEngine.distance(charges.get(i), charges.get(j));
                sb.append(String.format("  d(%s,%s) = %.6f m\n",
                        charges.get(i).getLabel(), charges.get(j).getLabel(), d));
            }
        }

        if (selected != null) {
            sb.append("\n── Fuerza sobre ").append(selected.getLabel()).append(" ──\n");
            for (Charge c : charges) {
                if (c == selected) continue;
                Vector2D f = PhysicsEngine.forceBetween(c, selected);
                String dir = f.x >= 0 ? "→ derecha" : "← izquierda";
                sb.append(String.format("  F(%s→%s): %.6e N  [%s]\n",
                        c.getLabel(), selected.getLabel(), f.magnitude(), dir));
            }
            sb.append(String.format("\n  F_neta:  %.6e N", netForce.magnitude()));
            sb.append(netForce.x >= 0 ? "  [→ derecha]\n" : "  [← izquierda]\n");
        }

        textArea.setText(sb.toString());
        textArea.setCaretPosition(0);
    }

    public void showResults2D(List<Charge> charges, Charge selected, Vector2D netForce,
                              Map<String, double[]> fieldPoints, Map<String, Vector2D> fieldVectors) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══ SIMULACIÓN 2D ═══\n\n");

        sb.append("── Cargas ingresadas ──\n");
        for (Charge c : charges) {
            sb.append(String.format("  %s: q=%+.4e C   (%.3f, %.3f) m\n",
                    c.getLabel(), c.getValue(), c.getX(), c.getY()));
        }

        sb.append("\n── Distancias entre cargas ──\n");
        for (int i = 0; i < charges.size(); i++) {
            for (int j = i + 1; j < charges.size(); j++) {
                double d = PhysicsEngine.distance(charges.get(i), charges.get(j));
                sb.append(String.format("  d(%s,%s) = %.6f m\n",
                        charges.get(i).getLabel(), charges.get(j).getLabel(), d));
            }
        }

        if (selected != null) {
            sb.append("\n── Fuerzas sobre ").append(selected.getLabel()).append(" ──\n");
            for (Charge c : charges) {
                if (c == selected) continue;
                Vector2D f = PhysicsEngine.forceBetween(c, selected);
                double angle = Math.toDegrees(Math.atan2(f.y, f.x));
                sb.append(String.format("  F(%s→%s):\n", c.getLabel(), selected.getLabel()));
                sb.append(String.format("    |F|  = %.6e N\n", f.magnitude()));
                sb.append(String.format("    Fx   = %.6e N\n", f.x));
                sb.append(String.format("    Fy   = %.6e N\n", f.y));
                sb.append(String.format("    θ    = %.2f°\n", angle));
            }
            sb.append(String.format("\n  ── Fuerza neta ──\n"));
            sb.append(String.format("  |F_neta| = %.6e N\n", netForce.magnitude()));
            sb.append(String.format("  Fx_neta  = %.6e N\n", netForce.x));
            sb.append(String.format("  Fy_neta  = %.6e N\n", netForce.y));
            sb.append(String.format("  θ_neta   = %.2f°\n", netForce.angleDegrees()));
        }

        if (fieldVectors != null && !fieldVectors.isEmpty()) {
            sb.append("\n── Campo eléctrico ──\n");
            for (Map.Entry<String, Vector2D> entry : fieldVectors.entrySet()) {
                String label = entry.getKey();
                Vector2D E = entry.getValue();
                double[] pt = fieldPoints.get(label);
                sb.append(String.format("\n  Punto %s = (%.3f, %.3f) m\n", label, pt[0], pt[1]));
                sb.append(String.format("    |E|  = %.6e N/C\n", E.magnitude()));
                sb.append(String.format("    Ex   = %.6e N/C\n", E.x));
                sb.append(String.format("    Ey   = %.6e N/C\n", E.y));
                sb.append(String.format("    θ    = %.2f°\n", E.angleDegrees()));
            }
        }

        textArea.setText(sb.toString());
        textArea.setCaretPosition(0);
    }

    public void clear() {
        textArea.setText("Ingresa cargas y presiona Calcular para ver resultados.");
    }
}
