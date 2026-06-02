package simulator.visualization;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import simulator.model.Charge;
import simulator.model.Vector2D;

/**
 * Panel that draws the 1D charge system on the X axis.
 * Shows charge positions, signs, and force direction arrows.
 * Renders an animated GIF as background.
 */
public class Panel1D extends JPanel {

    private List<Charge> charges;
    private Charge selectedCharge;
    private Vector2D netForce;

    private static final Color BG       = new Color(0, 0, 0);
    private static final Color AXIS     = new Color(255, 255, 255);
    private static final Color POS_COL  = new Color(255, 80, 80);
    private static final Color NEG_COL  = new Color(80, 140, 255);
    private static final Color FORCE    = new Color(255, 220, 50);
    private static final Color NET_COL  = new Color(50, 255, 180);
    private static final Color TEXT_COL = Color.WHITE;

    private Image bgImage;

    public Panel1D() {
        setPreferredSize(new Dimension(700, 200));
        setBackground(BG);
        loadBackground();
    }

    private void loadBackground() {
        try {
            // Load from out/multimedia/fondo.gif relative to working directory
            java.io.File f = new java.io.File("/Users/cassiel/Desktop/Proyecto Simulador de Cargas MyE/ElectricSimulator/src/simulator/multimedia/fondo.gif");
            if (f.exists()) {
                // ImageIcon handles GIF animation automatically
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                // Set this panel as observer so animated frames trigger repaint
                icon.setImageObserver(this);
                bgImage = icon.getImage();
            }
        } catch (Exception e) {
            bgImage = null; // fallback to solid color
        }
    }

    public void update(List<Charge> charges, Charge selected, Vector2D netForce) {
        this.charges = charges;
        this.selectedCharge = selected;
        this.netForce = netForce;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw animated GIF background stretched to fill panel
        if (bgImage != null) {
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            // Semi-transparent dark overlay so the physics elements stay readable
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        if (charges == null || charges.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int W = getWidth(), H = getHeight();
        int axisY = H / 2;
        int margin = 60;

        // Find range
        double minX = charges.stream().mapToDouble(Charge::getX).min().orElse(-1) - 1;
        double maxX = charges.stream().mapToDouble(Charge::getX).max().orElse(1) + 1;
        double range = Math.max(maxX - minX, 1e-9);

        // Draw axis
        g2.setColor(AXIS);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(margin, axisY, W - margin, axisY);
        // Arrow head
        drawArrow(g2, W - margin - 10, axisY, W - margin, axisY, AXIS, 2f);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("x (m)", W - margin + 5, axisY + 4);

        // Tick marks
        int step = tickStep(range);
        g2.setColor(AXIS.darker());
        int startTick = (int) (Math.floor(minX / step) * step);
        for (int i = startTick; i <= (int) Math.ceil(maxX); i += step) {
            int sx = worldToScreen(i, minX, maxX, margin, W - margin);
            g2.drawLine(sx, axisY - 5, sx, axisY + 5);
            g2.setColor(AXIS);
            g2.drawString(String.valueOf(i), sx - 8, axisY + 18);
            g2.setColor(AXIS.darker());
}
        // Draw charges
        int r = 18;
        for (Charge c : charges) {
            int sx = worldToScreen(c.getX(), minX, maxX, margin, W - margin);
            Color col = c.isPositive() ? POS_COL : NEG_COL;

            // Glow
            for (int glow = 5; glow >= 1; glow--) {
                g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(),
                        30 * glow));
                g2.fillOval(sx - r - glow * 2, axisY - r - glow * 2,
                        (r + glow * 2) * 2, (r + glow * 2) * 2);
            }

            g2.setColor(col);
            g2.fillOval(sx - r, axisY - r, r * 2, r * 2);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            String sign = c.isPositive() ? "+" : "−";
            g2.drawString(sign, sx - 5, axisY + 5);

            // Label and value
            g2.setColor(col.brighter());
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.drawString(c.getLabel(), sx - 10, axisY - r - 8);
            g2.drawString(String.format("%.2e C", c.getValue()), sx - 25, axisY - r - 20);

            // Highlight selected
            if (c == selectedCharge) {
                g2.setColor(Color.YELLOW);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND, 0, new float[]{6, 4}, 0));
                g2.drawOval(sx - r - 4, axisY - r - 4, (r + 4) * 2, (r + 4) * 2);
                g2.setStroke(new BasicStroke(2f));
            }
        }

        // Draw net force arrow on selected charge
        if (selectedCharge != null && netForce != null) {
            int sx = worldToScreen(selectedCharge.getX(), minX, maxX, margin, W - margin);
            double scale = 80.0 / Math.max(netForce.magnitude(), 1e-30);
            scale = Math.min(scale, 120);
            int ex = (int) (sx + netForce.x * scale);

            g2.setColor(NET_COL);
            g2.setStroke(new BasicStroke(2.5f));
            drawArrow(g2, sx, axisY - 40, ex, axisY - 40, NET_COL, 2.5f);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            String dir = netForce.x >= 0 ? "→ derecha" : "← izquierda";
            g2.drawString(String.format("F_neta: %.3e N (%s)", netForce.magnitude(), dir),
                    Math.min(sx, ex) - 10, axisY - 52);
        }

        // Legend
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(POS_COL); g2.drawString("● Carga positiva", 10, 18);
        g2.setColor(NEG_COL); g2.drawString("● Carga negativa", 10, 34);
        g2.setColor(NET_COL); g2.drawString("→ Fuerza neta", 10, 50);
    }

    private int worldToScreen(double wx, double minX, double maxX, int left, int right) {
        double frac = (wx - minX) / (maxX - minX);
        return (int) (left + frac * (right - left));
    }

        private int tickStep(double range) {
        if (range <= 10) return 1;
        return (int) Math.ceil(range / 10.0);
    }

    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2,
                           Color color, float width) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(width));
        g2.drawLine(x1, y1, x2, y2);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int aw = 10;
        int[] arrowX = {x2,
                x2 - (int) (aw * Math.cos(angle - 0.5)),
                x2 - (int) (aw * Math.cos(angle + 0.5))};
        int[] arrowY = {y2,
                y2 - (int) (aw * Math.sin(angle - 0.5)),
                y2 - (int) (aw * Math.sin(angle + 0.5))};
        g2.fillPolygon(arrowX, arrowY, 3);
    }
}
