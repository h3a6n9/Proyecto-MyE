package simulator.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Main application window. Contains tabbed panes for 1D and 2D simulations.
 */
public class MainWindow extends JFrame {

    public MainWindow() {
        setTitle("Simulador de Cargas Eléctricas — Mecánica y Electromagnetismo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 620));

        // Dark header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 0, 0));
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("⚡  Simulador de Cargas Eléctricas");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Ley de Coulomb · Superposición · Campo Eléctrico    k = 8.99×10⁹ N·m²/C²");
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("SansSerif", Font.ITALIC, 12));
        header.add(subtitle, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(0, 0, 0));
        tabs.setForeground(new Color(0, 0, 0));
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        Tab1D tab1D = new Tab1D();
        Tab2D tab2D = new Tab2D();

        tabs.addTab("  1D — Eje X  ", tab1D);
        tabs.addTab("  2D — Plano XY  ", tab2D);
        tabs.setForeground(Color.WHITE);

        // Select tab on hover color
        tabs.setOpaque(true);

        getContentPane().setBackground(Color.WHITE);
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);

        // Status bar
        JLabel status = new JLabel(
                "  Tip: ingresa al menos 2 cargas, selecciona una y presiona Calcular.");
        status.setBackground(new Color(10, 13, 24));
        status.setForeground(new Color(90, 120, 170));
        status.setFont(new Font("SansSerif", Font.PLAIN, 11));
        status.setOpaque(true);
        status.setBorder(new EmptyBorder(5, 10, 5, 10));
        getContentPane().add(status, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }
}
