package controller;

import model.rasterops.LineRasterizer;
import view.Panel;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JColorChooser;
import javax.swing.JLabel;

import controller.listeners.CustomMouseListener;
import enums.Mode;
import model.rasterops.LineRasterizerTrivial;
import model.rasterops.PolygonRasterizer;

public class Controller2D implements Controller {

    private final JLabel statusLabel;

    // Rasterizery
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;
    // Listenery
    private CustomMouseListener mouseListener;

    // Barvy
    private Color firstColor = Color.RED;
    private Color secondColor = Color.RED;

    public Controller2D(Panel panel, JLabel statusLabel) {
        this.statusLabel = statusLabel;
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        polygonRasterizer = new PolygonRasterizer(lineRasterizer);

        // Inicializace pozadí
        panel.clear();
        panel.repaint();

        // initObjects();
        initListeners(panel);
        updateStatusLabel();

        panel.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
    }

    @Override
    public void initObjects() {
        // Obkjekty na začátku programu
    }

    @Override
    public void initListeners(Panel panel) {
        mouseListener = new CustomMouseListener(panel, lineRasterizer, polygonRasterizer, firstColor, secondColor,
                Mode.LINE);
        panel.addMouseListener(mouseListener);
        panel.addMouseMotionListener(mouseListener);

        // Ovládání aplikace
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    // Cyklení režimů pomocí X
                    case KeyEvent.VK_X:
                        Mode[] modes = Mode.values();
                        int currentIndex = mouseListener.getMode()
                                .ordinal();
                        int nextIndex = (currentIndex + 1) % modes.length;
                        mouseListener
                                .setMode(modes[nextIndex]);
                        if (mouseListener.getMode() == Mode.LINE) {
                            mouseListener.savePolygon();
                        }
                        if (mouseListener.getMode() == Mode.POLYGON) {
                            mouseListener.setAngle(false);
                        }
                        updateStatusLabel();
                        break;

                    // Vymazání obrazovky pomocí Escape
                    case KeyEvent.VK_ESCAPE:
                        if (mouseListener.getMode() == Mode.POLYGON) {
                            mouseListener.savePolygon();
                        }
                        panel.getPolygons().clear();
                        panel.getLines().clear();
                        panel.clear();
                        panel.repaint();
                        break;

                    // Výběr první barvy pomocí C
                    case KeyEvent.VK_C: {
                        Color color = JColorChooser.showDialog(panel, "Vybrat barvu 1", firstColor, false);
                        if (color != null) {
                            firstColor = color;
                            if (mouseListener != null) {
                                mouseListener.setFirstColor(firstColor);
                            }
                            updateStatusLabel();
                        }
                        break;
                    }

                    // Výběr druhé barvy pomocí V
                    case KeyEvent.VK_V: {
                        Color color = JColorChooser.showDialog(panel, "Vybrat barvu 2", null, false);
                        if (color != null) {
                            secondColor = color;
                            if (mouseListener != null) {
                                mouseListener.setSecondColor(secondColor);
                            }
                            updateStatusLabel();
                        }
                        break;
                    }

                    // Editační mód
                    case KeyEvent.VK_E:
                        if (mouseListener.getMode() == Mode.POLYGON) {
                            mouseListener.savePolygon();
                        }
                        mouseListener.setPointEditMode(!mouseListener.isPointEditMode());
                        updateStatusLabel();
                        // Kurzor
                        if (mouseListener.isPointEditMode()) {
                            panel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                        } else {
                            panel.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
                        }
                        break;

                    // Uložení polygonu
                    case KeyEvent.VK_ENTER:
                        if (mouseListener.getMode() == Mode.POLYGON && !mouseListener.isPointEditMode()
                                && mouseListener.isCurrentPolygonValid()) {
                            mouseListener.savePolygon();
                            updateStatusLabel();
                        }
                        break;

                    // Smazání bodu
                    case KeyEvent.VK_DELETE:
                        mouseListener.deleteSelectedPoint();
                        break;

                    // Zarovnaná úsečka
                    case KeyEvent.VK_SHIFT:
                        if (mouseListener.getMode() == Mode.LINE) {
                            mouseListener.setAngle(true);
                            updateStatusLabel();
                        }
                        break;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                switch (e.getKeyCode()) {
                    // Zarovnaná úsečka
                    case KeyEvent.VK_SHIFT:
                        if (mouseListener.getMode() == Mode.LINE) {
                            mouseListener.setAngle(false);
                            updateStatusLabel();
                        }
                        break;
                }
            }
        });
        panel.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mouseEntered(MouseEvent e) {
                //
            }

            @Override
            public void mouseExited(MouseEvent e) {
                //
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // Aktualizace labelu kvůli klávese ENTER
                updateStatusLabel();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                //
            }
        });
    }

    // Aktualizace status labelu
    private void updateStatusLabel() {
        String firstColorHex = colorToHex(firstColor);
        String secondColorHex = colorToHex(secondColor);
        statusLabel.setText(String.format(
                "<html>Smazat <span style='color: gray;'>(Esc)</span> | Barva 1: <span style='color: %s;'>%s</span> <span style='color: gray;'>(C)</span> | Barva 2: <span style='color: %s;'>%s</span> <span style='color: gray;'>(V)</span> | Režim: <b style='color: #0000ff;'>%s</b> <span style='color: gray;'>(X)</span> | Edit: <b style='color: %s;'>%b</b> <span style='color: gray;'>(E)</span> | Uložit polygon <span style='color: %s;'>(Enter)</span> | Smazat bod <span style='color: gray;'>(Del)</span> | Zarovnání: <b style='color: %s;'>%b</b> <span style='color: gray;'>(Shift)</span></html>",
                firstColorHex, firstColorHex, secondColorHex, secondColorHex, mouseListener.getMode().name(),
                mouseListener.isPointEditMode() ? "#00ff00" : "#ff0000", mouseListener.isPointEditMode(),
                mouseListener.isCurrentPolygonValid() ? "#00ff00" : "#ff0000",
                mouseListener.isAngle() ? "#00ff00" : "#ff0000", mouseListener.isAngle()));
    }

    // https://github.com/jsfraz/svg-editor/blob/9063b8fb651fc2706d42df8f8eeaf4cd9daaa328/src/main/java/cz/josefraz/utils/ColorUtils.java#L7C5-L9C6
    private String colorToHex(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }
}
