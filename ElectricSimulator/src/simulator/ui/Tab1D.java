package simulator.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import simulator.model.Charge;
import simulator.model.Vector2D;
import simulator.physics.PhysicsEngine;
import simulator.visualization.Panel1D;

/**
 * Tab for 1D simulation. Lets user define charges on the X axis,
 * select one for force analysis, and view results.
 */
public class Tab1D extends JPanel {

    private final List<Charge> charges = new ArrayList<>();
    private Charge selectedCharge;
    private Vector2D netForce;

    private final Panel1D panel1D = new Panel1D();
    private final ResultsPanel resultsPanel = new ResultsPanel();

    // Input fields
    private JTextField tfLabel, tfQ, tfX;
    private JList<String> chargeList;
    private DefaultListModel<String> listModel;
    private JComboBox<String> comboSelect;

    public Tab1D() {
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(0, 0, 0));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildInputPanel(), BorderLayout.WEST);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(resultsPanel, BorderLayout.EAST);

        resultsPanel.clear();
    }

    // ----------------------------------------------------------------
    //  UI BUILDING
    // ----------------------------------------------------------------

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(22, 28, 48));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 80, 130)),
                new EmptyBorder(10, 12, 10, 12)));
        panel.setPreferredSize(new Dimension(230, 0));

        panel.add(label("Agregar carga (1D)"));
        panel.add(Box.createVerticalStrut(8));

        tfLabel = field("q1");
        tfQ     = field("1e-6");
        tfX     = field("0.0");

        panel.add(label("Etiqueta:")); panel.add(tfLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(label("Carga (C):")); panel.add(tfQ);
        panel.add(Box.createVerticalStrut(5));
        panel.add(label("Posición x (m):")); panel.add(tfX);
        panel.add(Box.createVerticalStrut(10));

        JButton btnAdd = button("Agregar carga");
        btnAdd.addActionListener(e -> addCharge());
        panel.add(btnAdd);

        panel.add(Box.createVerticalStrut(10));
        panel.add(label("Cargas en el sistema:"));
        listModel = new DefaultListModel<>();
        chargeList = new JList<>(listModel);
        chargeList.setBackground(new Color(15, 18, 32));
        chargeList.setForeground(new Color(180, 210, 255));
        chargeList.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scroll = new JScrollPane(chargeList);
        scroll.setPreferredSize(new Dimension(200, 120));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        panel.add(scroll);

        JButton btnRemove = button("Eliminar seleccionada");
        btnRemove.addActionListener(e -> removeCharge());
        panel.add(Box.createVerticalStrut(5));
        panel.add(btnRemove);

        panel.add(Box.createVerticalStrut(14));
        panel.add(label("Analizar fuerza sobre:"));
        comboSelect = new JComboBox<>();
        comboSelect.setBackground(new Color(30, 38, 65));
        comboSelect.setForeground(Color.WHITE);
        comboSelect.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        panel.add(comboSelect);

        panel.add(Box.createVerticalStrut(10));
        JButton btnCalc = button("Calcular");
        btnCalc.setBackground(new Color(40, 100, 200));
        btnCalc.addActionListener(e -> calculate());
        panel.add(btnCalc);

        panel.add(Box.createVerticalStrut(8));
        JButton btnClear = button("Limpiar todo");
        btnClear.addActionListener(e -> clearAll());
        panel.add(btnClear);

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(18, 22, 38));
        p.add(panel1D, BorderLayout.CENTER);
        return p;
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

            // Validate: no two charges at same position
            for (Charge c : charges) {
                if (Math.abs(c.getX() - x) < 1e-12) {
                    JOptionPane.showMessageDialog(this,
                            "Ya existe una carga en x = " + x,
                            "Posición duplicada", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            // Validate: label unique
            String finalLbl = lbl;
            if (charges.stream().anyMatch(c -> c.getLabel().equals(finalLbl))) {
                JOptionPane.showMessageDialog(this,
                        "Ya existe una carga con etiqueta '" + lbl + "'",
                        "Etiqueta duplicada", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Charge c = new Charge(x, q, lbl);
            charges.add(c);
            listModel.addElement(String.format("%s: %+.2e C  x=%.2f", lbl, q, x));
            comboSelect.addItem(lbl);
            refreshViz();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingresa valores numéricos válidos.",
                    "Error de entrada", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeCharge() {
        int idx = chargeList.getSelectedIndex();
        if (idx < 0) return;
        charges.remove(idx);
        listModel.remove(idx);
        comboSelect.removeItemAt(idx);
        refreshViz();
    }

    private void calculate() {
        if (charges.size() < 2) {
            JOptionPane.showMessageDialog(this,
                    "Necesitas al menos 2 cargas para calcular fuerzas.",
                    "Pocas cargas", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String sel = (String) comboSelect.getSelectedItem();
        if (sel == null) return;

        selectedCharge = charges.stream().filter(c -> c.getLabel().equals(sel)).findFirst().orElse(null);
        if (selectedCharge == null) return;

        netForce = PhysicsEngine.netForce(selectedCharge, charges);
        panel1D.update(charges, selectedCharge, netForce);
        resultsPanel.showResults1D(charges, selectedCharge, netForce);
    }

    private void clearAll() {
        charges.clear();
        listModel.clear();
        comboSelect.removeAllItems();
        selectedCharge = null;
        netForce = null;
        panel1D.update(null, null, null);
        resultsPanel.clear();
    }

    private void refreshViz() {
        panel1D.update(charges, selectedCharge, netForce);
    }

    // ----------------------------------------------------------------
    //  HELPERS
    // ----------------------------------------------------------------

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(160, 190, 240));
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField field(String def) {
        JTextField tf = new JTextField(def);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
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
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }
}
