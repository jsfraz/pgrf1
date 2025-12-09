package view;

// https://github.com/jsfraz/svg-editor/blob/main/src/main/java/cz/josefraz/frames/NumberInputDialog.java

import java.awt.*;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;

public class NumberInputDialog extends JDialog {

    private JSlider slider;
    private JButton okButton;
    private int selectedValue;
    private boolean confirmed;

    public NumberInputDialog(int min, int max, int selected, String title, Frame parent) {
        super(parent, title, true);
        this.confirmed = false;
        this.selectedValue = selected;

        JPanel panel = new JPanel(new BorderLayout());
        JPanel controlsPanel = new JPanel(new FlowLayout());

        slider = new JSlider(JSlider.HORIZONTAL, min, max, selected);
        slider.addChangeListener(e -> updateSelected(slider.getValue()));
        JLabel minLabel = new JLabel(String.valueOf(min));
        JLabel maxLabel = new JLabel(String.valueOf(max));

        okButton = new JButton();
        updateSelected(slider.getValue());
        okButton.addActionListener(e -> {
            confirmed = true;
            selectedValue = slider.getValue();
            dispose();
        });

        JButton cancelButton = new JButton("Zrušit");
        cancelButton.addActionListener(e -> {
            dispose();
        });

        controlsPanel.add(minLabel);
        controlsPanel.add(slider);
        controlsPanel.add(maxLabel);
        controlsPanel.add(okButton);
        controlsPanel.add(cancelButton);

        panel.add(controlsPanel, BorderLayout.CENTER);
        add(panel);

        setSize(280, 100);
        setResizable(false);
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void updateSelected(int value) {
        okButton.setText(String.format("OK (%s)", slider.getValue()));
    }

    public int getSelectedValue() {
        return selectedValue;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}