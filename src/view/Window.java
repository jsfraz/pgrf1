package view;

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {

    private final Panel panel;
    private final JLabel statusLabel;

    public Window(int width, int height) {
        panel = new Panel(width, height, this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setTitle("PGRF1 2025: Task 3 by Josef Ráž");

        // Control label na spodu okna
        statusLabel = new JLabel("Hello, World!");
        statusLabel.setHorizontalAlignment(SwingConstants.LEFT);

        add(panel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        pack();
        setVisible(true);

        setLocationRelativeTo(null);

        // lepší až na konci, aby to neukradla nějaká komponenta v případně složitějším UI
        panel.setFocusable(true);
        panel.grabFocus(); // důležité pro pozdější ovládání z klávesnice
    }

    public Panel getPanel() {
        return panel;
    }

    public JLabel getStatusLabel() {
        return statusLabel;
    }
}
