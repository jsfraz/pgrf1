package controller;

import model.rasterops.LineRasterizer;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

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

    public Controller2D(Panel panel, JLabel statusLabel) {
        this.panel = panel;
        this.statusLabel = statusLabel;
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());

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
                lineMouseListener = new LineMouseListener(panel, lineRasterizer);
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
        statusLabel.setText(String.format(
                "<html>Režim: <b style='color: red;'>%s</b> <span style='color: gray;'>(klávesa X)</span> | ...</html>",
                currentMode));
    }
}
