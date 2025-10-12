package controller;

import model.rasterops.LineRasterizer;
import view.Panel;

import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.JColorChooser;
import javax.swing.JLabel;

import controller.listeners.LineMouseListener;
import enums.Mode;
import model.rasterops.LineRasterizerTrivial;

public class Controller2D implements Controller {

    @SuppressWarnings("unused")
    private final Panel panel;
    private final JLabel statusLabel;

    // Rasterizer
    private LineRasterizer lineRasterizer;
    // Listenery
    private LineMouseListener lineMouseListener;

    // Režimy
    private Mode currentMode = Mode.LINE; // TODO switchování režimů
    // Barvy
    private Color firstColor = Color.RED;
    private Color secondColor = Color.GREEN;

    public Controller2D(Panel panel, JLabel statusLabel) {
        this.panel = panel;
        this.statusLabel = statusLabel;
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());

        // Inicializace pozadí
        panel.clear();
        panel.repaint();

        // initObjects();
        initListeners(panel);
        updateStatusLabel();
    }

    @Override
    public void initObjects() {
        /*
         * panel.clear();
         * 
         * // Ukazka pro rasterizaci polygonu
         * LineRasterizer liner = new LineRasterizerGraphics(panel.getRaster());
         * Point2D prvni = new Point2D(50, 50);
         * Point2D druhy = new Point2D(200, 50);
         * Point2D treti = new Point2D(150, 300);
         * Polygon poly = new Polygon();
         * poly.addItem(prvni);
         * poly.addItem(druhy);
         * poly.addItem(treti);
         * PolygonRasterizer polygonRasterizer = new PolygonRasterizer(liner);
         * polygonRasterizer.rasterize(poly);
         * 
         * panel.repaint();
         */
    }

    @Override
    public void initListeners(Panel panel) {
        addOrRemoveListeners(panel);

        // Ovládání aplikace
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    // Cyklení režimů pomocí X
                    case KeyEvent.VK_X -> {
                        Mode[] modes = Mode.values();
                        int currentIndex = currentMode.ordinal();
                        int nextIndex = (currentIndex + 1) % modes.length;
                        currentMode = modes[nextIndex];

                        

                        updateStatusLabel();
                    }

                    // Vymazání obrazovky pomocí Escape
                    case KeyEvent.VK_ESCAPE -> {
                        panel.clear();
                        panel.repaint();
                    }

                    // Výběr první barvy pomocí C
                    case KeyEvent.VK_C -> {
                        Color color = JColorChooser.showDialog(panel, "Vybrat barvu 1", firstColor, false);
                        if (color != null) {
                            firstColor = color;
                            if (lineMouseListener != null) {
                                lineMouseListener.setFirstColor(firstColor);
                            }
                            updateStatusLabel();
                        }
                    }

                    // Výběr druhé barvy pomocí V
                    case KeyEvent.VK_V -> {
                        Color color = JColorChooser.showDialog(panel, "Vybrat barvu 2", null, false);
                        if (color != null) {
                            secondColor = color;
                            if (lineMouseListener != null) {
                                lineMouseListener.setSecondColor(secondColor);
                            }
                            updateStatusLabel();
                        }
                    }
                }
                addOrRemoveListeners(panel);
            }
        });
    }

    // Přidání nebo odebrání listenerů podle aktuálního režimu
    private void addOrRemoveListeners(Panel panel) {
        // Odebrání všech listenerů
        if (lineMouseListener != null) {
            panel.removeMouseListener(lineMouseListener);
            panel.removeMouseMotionListener(lineMouseListener);
            lineMouseListener = null;
        }

        // Přidání listenerů podle aktuálního režimu
        switch (currentMode) {
            case LINE -> {
                lineMouseListener = new LineMouseListener(panel, lineRasterizer, firstColor, secondColor);
                panel.addMouseListener(lineMouseListener);
                panel.addMouseMotionListener(lineMouseListener);
            }
            case POLYGON -> {
                // TODO
            }
        }
    }

    // Aktualizace status labelu
    private void updateStatusLabel() {
        String firstColorHex = colorToHex(firstColor);
        String secondColorHex = colorToHex(secondColor);
        statusLabel.setText(String.format(
                "<html>Smazat <span style='color: gray;'>(Esc)</span> | Barva 1: <span style='color: %s;'>%s</span> <span style='color: gray;'>(C)</span> | Barva 2: <span style='color: %s;'>%s</span> <span style='color: gray;'>(V)</span> | Režim: <b style='color: red;'>%s</b> <span style='color: gray;'>(X)</span> | ...</html>",
                firstColorHex, firstColorHex, secondColorHex, secondColorHex, currentMode));
    }

    // https://github.com/jsfraz/svg-editor/blob/9063b8fb651fc2706d42df8f8eeaf4cd9daaa328/src/main/java/cz/josefraz/utils/ColorUtils.java#L7C5-L9C6
    private String colorToHex(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }
}
