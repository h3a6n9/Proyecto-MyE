package simulator.ui;

import simulator.model.Charge;
import simulator.model.Vector2D;
import simulator.physics.PhysicsEngine;
import simulator.visualization.Panel2D;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Tab for 2D simulation. Handles charge placement, force analysis,
 * and electric field calculation at user-defined points.
 */
public class Tab2D extends JPanel {

    private final List<Charge> charges = new ArrayList<>();
    private final Map<String, double[]> fieldPoints = new LinkedHashMap<>();
    private final Map<String, Vector2D> fieldVectors = new LinkedHashMap<>();
    private Charge selectedCharge;
    private Vector2D netForce;

    private final Panel2D panel2D = new Panel2D();
    private final ResultsPanel resultsPanel = new ResultsPanel();

    // Charge inputs
    private JTextField tfLabel, tfQ, tfX, tfY;
    private JList<String> chargeList;
    private DefaultListModel<String> chargeListModel;
    private JComboBox<String> comboSelect;

    // Field point inputs
    private JTextField tfPtLabel, tfPtX, tfPtY;
    private JList<String> ptList;
    private DefaultListModel<String> ptListModel;

    public Tab2D() {
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(18, 22, 38));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildLeftPanel(), BorderLayout.WEST);
        add(panel2D, BorderLayout.CENTER);
        add(resultsPanel, BorderLayout.EAST);

        resultsPanel.clear();
    }

    // ----------------------------------------------------------------
    //  UI BUILDING
    // ----------------------------------------------------------------

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(22, 28, 48));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 80, 130)),
                new EmptyBorder(10, 12, 10, 12)));
        panel.setPreferredSize(new Dimension(240, 0));

        // ─── Charges ───
        panel.add(label("── Agregar carga (2D) ──"));
        panel.add(Box.createVerticalStrut(6));

        tfLabel = field("q1");
        tfQ     = field("1e-6");
        tfX     = field("0.0");
        tfY     = field("0.0");

        panel.add(label("Etiqueta:")); panel.add(tfLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(label("Carga (C):")); panel.add(tfQ);
        panel.add(Box.createVerticalStrut(4));
        panel.add(label("Posición x (m):")); panel.add(tfX);
        panel.add(Box.createVerticalStrut(4));
        panel.add(label("Posición y (m):")); panel.add(tfY);
        panel.add(Box.createVerticalStrut(8));

        JButton btnAdd = button("Agregar carga");
        btnAdd.addActionListener(e -> addCharge());
        panel.add(btnAdd);

        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Cargas en el sistema:"));
        chargeListModel = new DefaultListModel<>();
        chargeList = new JList<>(chargeListModel);
        styleList(chargeList);
        JScrollPane scCharges = new JScrollPane(chargeList);
        scCharges.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        panel.add(scCharges);

        JButton btnRemC = button("Eliminar carga");
        btnRemC.addActionListener(e -> removeCharge());
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnRemC);

        // ─── Force analysis ───
        panel.add(Box.createVerticalStrut(12));
        panel.add(label("── Analizar fuerza sobre ──"));
        comboSelect = new JComboBox<>();
        comboSelect.setBackground(new Color(30, 38, 65));
        comboSelect.setForeground(Color.WHITE);
        comboSelect.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        panel.add(comboSelect);

        // ─── Field points ───
        panel.add(Box.createVerticalStrut(12));
        panel.add(label("── Puntos de campo E ──"));
        panel.add(Box.createVerticalStrut(4));

        tfPtLabel = field("P1");
        tfPtX     = field("3.0");
        tfPtY     = field("0.0");

        panel.add(label("Etiqueta:")); panel.add(tfPtLabel);
        panel.add(Box.createVerticalStrut(3));
        panel.add(label("x (m):")); panel.add(tfPtX);
        panel.add(Box.createVerticalStrut(3));
        panel.add(label("y (m):")); panel.add(tfPtY);
        panel.add(Box.createVerticalStrut(6));

        JButton btnAddPt = button("Agregar punto");
        btnAddPt.addActionListener(e -> addFieldPoint());
        panel.add(btnAddPt);

        panel.add(Box.createVerticalStrut(5));
        panel.add(label("Puntos definidos:"));
        ptListModel = new DefaultListModel<>();
        ptList = new JList<>(ptListModel);
        styleList(ptList);
        JScrollPane scPts = new JScrollPane(ptList);
        scPts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        panel.add(scPts);

        JButton btnRemPt = button("Eliminar punto");
        btnRemPt.addActionListener(e -> removeFieldPoint());
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnRemPt);

        // ─── Calculate & Clear ───
        panel.add(Box.createVerticalStrut(12));
        JButton btnCalc = button("Calcular");
        btnCalc.setBackground(new Color(40, 100, 200));
        btnCalc.addActionListener(e -> calculate());
        panel.add(btnCalc);

        panel.add(Box.createVerticalStrut(6));
        JButton btnClear = button("Limpiar todo");
        btnClear.addActionListener(e -> clearAll());
        panel.add(btnClear);

        return panel;
    }

    // ----------------------------------------------------------------
    //  ACTIONS
    // ----------------------------------------------------------------

    private void addCharge() {
        try {
            String lbl = tfLabel.getText().trim();
            if (lbl.isEmpty()) lbl = "q" + (charges.size() + 1);
            double q = Double.parseDouble(tfQ.getText().trim());
            double x = Double.parseDouble(tfX.getText().trim());
            double y = Double.parseDouble(tfY.getText().trim());

            for (Charge c : charges) {
                if (Math.abs(c.getX() - x) < 1e-12 && Math.abs(c.getY() - y) < 1e-12) {
                    warn("Ya existe una carga en (" + x + ", " + y + ").");
                    return;
                }
            }
            String finalLbl = lbl;
            if (charges.stream().anyMatch(c -> c.getLabel().equals(finalLbl))) {
                warn("Etiqueta '" + lbl + "' ya existe."); return;
            }

            Charge c = new Charge(x, y, q, lbl);
            charges.add(c);
            chargeListModel.addElement(String.format("%s: %+.2e C  (%.2f, %.2f)", lbl, q, x, y));
            comboSelect.addItem(lbl);
            refreshViz();
        } catch (NumberFormatException ex) {
            error("Ingresa valores numéricos válidos.");
        }
    }

    private void removeCharge() {
        int idx = chargeList.getSelectedIndex();
        if (idx < 0) return;
        String lbl = charges.get(idx).getLabel();
        charges.remove(idx);
        chargeListModel.remove(idx);
        comboSelect.removeItem(lbl);
        refreshViz();
    }

    private void addFieldPoint() {
        try {
            String lbl = tfPtLabel.getText().trim();
            if (lbl.isEmpty()) lbl = "P" + (fieldPoints.size() + 1);
            double px = Double.parseDouble(tfPtX.getText().trim());
            double py = Double.parseDouble(tfPtY.getText().trim());
            if (fieldPoints.containsKey(lbl)) {
                warn("Punto '" + lbl + "' ya existe."); return;
            }
            fieldPoints.put(lbl, new double[]{px, py});
            ptListModel.addElement(String.format("%s: (%.2f, %.2f) m", lbl, px, py));
        } catch (NumberFormatException ex) {
            error("Ingresa coordenadas numéricas.");
        }
    }

    private void removeFieldPoint() {
        int idx = ptList.getSelectedIndex();
        if (idx < 0) return;
        String key = (String) fieldPoints.keySet().toArray()[idx];
        fieldPoints.remove(key);
        fieldVectors.remove(key);
        ptListModel.remove(idx);
    }

    private void calculate() {
        if (charges.size() < 2) {
            warn("Necesitas al menos 2 cargas."); return;
        }
        // Force on selected charge
        String sel = (String) comboSelect.getSelectedItem();
        selectedCharge = sel == null ? null :
                charges.stream().filter(c -> c.getLabel().equals(sel)).findFirst().orElse(null);

        if (selectedCharge != null) {
            netForce = PhysicsEngine.netForce(selectedCharge, charges);
        }

        // Electric field at each defined point
        fieldVectors.clear();
        for (Map.Entry<String, double[]> entry : fieldPoints.entrySet()) {
            String label = entry.getKey();
            double[] pt = entry.getValue();
            try {
                Vector2D E = PhysicsEngine.totalFieldAt(charges, pt[0], pt[1]);
                fieldVectors.put(label, E);
            } catch (ArithmeticException ex) {
                warn(ex.getMessage());
            }
        }

        refreshViz();
        resultsPanel.showResults2D(charges, selectedCharge, netForce, fieldPoints, fieldVectors);
    }

    private void clearAll() {
        charges.clear(); chargeListModel.clear(); comboSelect.removeAllItems();
        fieldPoints.clear(); fieldVectors.clear(); ptListModel.clear();
        selectedCharge = null; netForce = null;
        panel2D.update(null, null, null, null, null);
        resultsPanel.clear();
    }

    private void refreshViz() {
        panel2D.update(charges, selectedCharge, netForce, fieldPoints, fieldVectors);
    }

    // ----------------------------------------------------------------
    //  HELPERS
    // ----------------------------------------------------------------

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(160, 190, 240));
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField field(String def) {
        JTextField tf = new JTextField(def);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 27));
        tf.setBackground(new Color(25, 32, 56));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Monospaced", Font.PLAIN, 12));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private JButton button(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(40, 55, 95));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void styleList(JList<String> list) {
        list.setBackground(new Color(15, 18, 32));
        list.setForeground(new Color(180, 210, 255));
        list.setFont(new Font("Monospaced", Font.PLAIN, 11));
    }
}
