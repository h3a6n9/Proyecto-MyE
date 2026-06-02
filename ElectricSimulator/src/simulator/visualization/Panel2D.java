package simulator.visualization;

import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import simulator.model.Charge;
import simulator.model.Vector2D;
import simulator.physics.PhysicsEngine;

/**
 * Panel that draws the 2D charge system on the Cartesian plane.
 * Displays: charges, individual force vectors, net force, and electric field at points.
 */
public class Panel2D extends JPanel {

    private List<Charge> charges;
    private Charge selectedCharge;
    private Vector2D netForce;
    private Map<String, double[]> fieldPoints;   // label -> {px, py}
    private Map<String, Vector2D> fieldVectors;  // label -> E vector

    // Color palette
    private static final Color BG        = new Color(0, 0, 0);
    private static final Color GRID_COL  = new Color(35, 45, 70);
    private static final Color AXIS_COL  = new Color(80, 110, 160);
    private static final Color POS_COL   = new Color(255, 75, 75);
    private static final Color NEG_COL   = new Color(70, 145, 255);
    private static final Color FORCE_COL = new Color(255, 210, 40);
    private static final Color NET_COL   = new Color(40, 255, 160);
    private static final Color FIELD_COL = new Color(200, 120, 255);
    private static final Color TEXT_COL  = Color.WHITE;

    // World-to-screen transform
    private double worldMinX, worldMaxX, worldMinY, worldMaxY;
    private int margin = 55;

    private Image bgImage;

    public Panel2D() {
        setPreferredSize(new Dimension(680, 520));
        setBackground(BG);
        loadBackground();
    }

    private void loadBackground() {
        try {
            java.io.File f = new java.io.File("out/multimedia/fondo.gif");
            if (f.exists()) {
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                icon.setImageObserver(this);
                bgImage = icon.getImage();
            }
        } catch (Exception e) {
            bgImage = null;
        }
    }

    public void update(List<Charge> charges, Charge selected, Vector2D netForce,
                       Map<String, double[]> fieldPoints, Map<String, Vector2D> fieldVectors) {
        this.charges = charges;
        this.selectedCharge = selected;
        this.netForce = netForce;
        this.fieldPoints = fieldPoints;
        this.fieldVectors = fieldVectors;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int W = getWidth(), H = getHeight();

        // Draw animated GIF background
        if (bgImage != null) {
            g2.drawImage(bgImage, 0, 0, W, H, this);
            // Dark overlay for readability
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(0, 0, W, H);
        }

        // Compute world bounds
        computeBounds();

        // Draw grid
        drawGrid(g2, W, H);
        // Draw axes
        drawAxes(g2, W, H);

        if (charges == null) return;

        // Draw force vectors from each source to selected
        if (selectedCharge != null) {
            for (Charge c : charges) {
                if (c == selectedCharge) continue;
                Vector2D f = PhysicsEngine.forceBetween(c, selectedCharge);
                drawForceArrow(g2, selectedCharge, f, FORCE_COL, W, H,
                        String.format("F_%s→%s\n%.2e N", c.getLabel(), selectedCharge.getLabel(),
                                f.magnitude()));
            }
            // Net force
            if (netForce != null && netForce.magnitude() > 0) {
                drawForceArrow(g2, selectedCharge, netForce, NET_COL, W, H,
                        String.format("F_neta=%.2e N", netForce.magnitude()));
            }
        }

        // Draw field vectors at user-defined points
        if (fieldPoints != null && fieldVectors != null) {
            for (Map.Entry<String, double[]> entry : fieldPoints.entrySet()) {
                String label = entry.getKey();
                double[] pt = entry.getValue();
                Vector2D E = fieldVectors.get(label);
                if (E != null) {
                    drawFieldArrow(g2, pt[0], pt[1], E, FIELD_COL, W, H, label);
                }
            }
        }

        // Draw charges (on top)
        for (Charge c : charges) {
            drawCharge(g2, c, c == selectedCharge, W, H);
        }

        // Legend
        drawLegend(g2);
    }

    // ----------------------------------------------------------------
    //  DRAWING HELPERS
    // ----------------------------------------------------------------

    private void computeBounds() {
        if (charges == null || charges.isEmpty()) {
            worldMinX = -5; worldMaxX = 5;
            worldMinY = -5; worldMaxY = 5;
            return;
        }
        double minX = charges.stream().mapToDouble(Charge::getX).min().orElse(-1);
        double maxX = charges.stream().mapToDouble(Charge::getX).max().orElse(1);
        double minY = charges.stream().mapToDouble(Charge::getY).min().orElse(-1);
        double maxY = charges.stream().mapToDouble(Charge::getY).max().orElse(1);

        // Also include field points
        if (fieldPoints != null) {
            for (double[] pt : fieldPoints.values()) {
                minX = Math.min(minX, pt[0]); maxX = Math.max(maxX, pt[0]);
                minY = Math.min(minY, pt[1]); maxY = Math.max(maxY, pt[1]);
            }
        }

        double padX = Math.max((maxX - minX) * 0.3, 1.5);
        double padY = Math.max((maxY - minY) * 0.3, 1.5);
        worldMinX = minX - padX; worldMaxX = maxX + padX;
        worldMinY = minY - padY; worldMaxY = maxY + padY;
    }

    private int wx(double wx, int W) {
        return margin + (int) ((wx - worldMinX) / (worldMaxX - worldMinX) * (W - 2 * margin));
    }

    private int wy(double wy, int H) {
        // Invert Y: world up = screen up
        return H - margin - (int) ((wy - worldMinY) / (worldMaxY - worldMinY) * (H - 2 * margin));
    }

    private void drawGrid(Graphics2D g2, int W, int H) {
        g2.setStroke(new BasicStroke(0.5f));
        g2.setColor(GRID_COL);
        double stepX = niceStep(worldMaxX - worldMinX, 8);
        double stepY = niceStep(worldMaxY - worldMinY, 6);
        for (double x = Math.ceil(worldMinX / stepX) * stepX; x <= worldMaxX; x += stepX) {
            g2.drawLine(wx(x, W), margin, wx(x, W), H - margin);
        }
        for (double y = Math.ceil(worldMinY / stepY) * stepY; y <= worldMaxY; y += stepY) {
            g2.drawLine(margin, wy(y, H), W - margin, wy(y, H));
        }
    }

    private void drawAxes(Graphics2D g2, int W, int H) {
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(AXIS_COL);
        // X axis
        if (worldMinY <= 0 && worldMaxY >= 0) {
            int ay = wy(0, H);
            g2.drawLine(margin, ay, W - margin, ay);
            g2.drawString("x (m)", W - margin + 5, ay + 4);
        }
        // Y axis
        if (worldMinX <= 0 && worldMaxX >= 0) {
            int ax = wx(0, W);
            g2.drawLine(ax, margin, ax, H - margin);
            g2.drawString("y (m)", ax - 15, margin - 5);
        }
        // Tick labels
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.setColor(AXIS_COL.brighter());
        double stepX = niceStep(worldMaxX - worldMinX, 8);
        for (double x = Math.ceil(worldMinX / stepX) * stepX; x <= worldMaxX; x += stepX) {
            int sx = wx(x, W);
            int sy = (worldMinY <= 0 && worldMaxY >= 0) ? wy(0, H) : H - margin;
            g2.drawString(String.format("%.1f", x), sx - 10, sy + 14);
        }
        double stepY = niceStep(worldMaxY - worldMinY, 6);
        for (double y = Math.ceil(worldMinY / stepY) * stepY; y <= worldMaxY; y += stepY) {
            if (Math.abs(y) < stepY * 0.01) continue;
            int sx = (worldMinX <= 0 && worldMaxX >= 0) ? wx(0, W) : margin;
            int sy = wy(y, H);
            g2.drawString(String.format("%.1f", y), sx - 32, sy + 4);
        }
    }

    private void drawCharge(Graphics2D g2, Charge c, boolean selected, int W, int H) {
        int sx = wx(c.getX(), W);
        int sy = wy(c.getY(), H);
        int r = 16;
        Color col = c.isPositive() ? POS_COL : NEG_COL;

        // Glow
        for (int glow = 6; glow >= 1; glow--) {
            g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 25 * glow));
            g2.fillOval(sx - r - glow * 2, sy - r - glow * 2,
                    (r + glow * 2) * 2, (r + glow * 2) * 2);
        }
        g2.setColor(col);
        g2.fillOval(sx - r, sy - r, r * 2, r * 2);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString(c.isPositive() ? "+" : "−", sx - 5, sy + 5);

        // Label
        g2.setColor(col.brighter());
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(c.getLabel(), sx + r + 3, sy - 4);
        g2.setColor(col.brighter().brighter());
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.drawString(String.format("%.2e C", c.getValue()), sx + r + 3, sy + 9);

        if (selected) {
            g2.setColor(Color.YELLOW);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[]{5, 4}, 0));
            g2.drawOval(sx - r - 5, sy - r - 5, (r + 5) * 2, (r + 5) * 2);
            g2.setStroke(new BasicStroke(1.5f));
        }
    }

    private void drawForceArrow(Graphics2D g2, Charge target, Vector2D force,
                                Color color, int W, int H, String label) {
        int sx = wx(target.getX(), W);
        int sy = wy(target.getY(), H);

        double maxPixels = 100;
        double scaledMag = Math.min(force.magnitude(), 1e10);
        double scale = maxPixels / Math.max(scaledMag, 1e-30);
        scale = Math.min(scale, maxPixels);

        // Normalize to fixed screen length
        double screenLen = 70;
        double mag = force.magnitude();
        if (mag < 1e-30) return;
        double ux = force.x / mag;
        double uy = force.y / mag;

        int ex = sx + (int) (ux * screenLen);
        int ey = sy - (int) (uy * screenLen); // invert Y

        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.2f));
        drawArrowLine(g2, sx, sy, ex, ey);

        // Label
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.drawString(label, (sx + ex) / 2 + 4, (sy + ey) / 2 - 4);
    }

    private void drawFieldArrow(Graphics2D g2, double px, double py, Vector2D E,
                                Color color, int W, int H, String label) {
        int sx = wx(px, W);
        int sy = wy(py, H);
        int dotR = 5;

        // Draw point marker
        g2.setColor(color);
        g2.fillOval(sx - dotR, sy - dotR, dotR * 2, dotR * 2);

        // Arrow
        double mag = E.magnitude();
        if (mag < 1e-30) return;
        double ux = E.x / mag;
        double uy = E.y / mag;
        double screenLen = 60;

        int ex = sx + (int) (ux * screenLen);
        int ey = sy - (int) (uy * screenLen);

        g2.setStroke(new BasicStroke(2f));
        drawArrowLine(g2, sx, sy, ex, ey);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.drawString(label + ": " + String.format("%.2e N/C", mag), ex + 4, ey - 4);
    }

    private void drawArrowLine(Graphics2D g2, int x1, int y1, int x2, int y2) {
        g2.drawLine(x1, y1, x2, y2);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int aw = 10;
        int[] ax = {x2,
                x2 - (int) (aw * Math.cos(angle - 0.45)),
                x2 - (int) (aw * Math.cos(angle + 0.45))};
        int[] ay = {y2,
                y2 - (int) (aw * Math.sin(angle - 0.45)),
                y2 - (int) (aw * Math.sin(angle + 0.45))};
        g2.fillPolygon(ax, ay, 3);
    }

    private void drawLegend(Graphics2D g2) {
        int x = 10, y = 15;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(POS_COL);   g2.drawString("● Carga +", x, y);      y += 15;
        g2.setColor(NEG_COL);   g2.drawString("● Carga −", x, y);      y += 15;
        g2.setColor(FORCE_COL); g2.drawString("→ Fuerza individual", x, y); y += 15;
        g2.setColor(NET_COL);   g2.drawString("→ Fuerza neta", x, y);  y += 15;
        g2.setColor(FIELD_COL); g2.drawString("→ Campo eléctrico", x, y);
    }

    private double niceStep(double range, int targetTicks) {
        double rough = range / targetTicks;
        double[] nice = {0.1, 0.2, 0.25, 0.5, 1, 2, 2.5, 5, 10, 20, 25, 50, 100};
        for (double n : nice) if (n >= rough) return n;
        return rough;
    }
}
