package controller.listeners;

import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import enums.Mode;
import model.objectdata.Line;
import model.objectdata.Point2D;
import model.rasterops.LineRasterizer;
import model.rasterops.PolygonRasterizer;
import view.Panel;

// Třída pro události myši - čáry
public class CustomMouseListener implements MouseListener, MouseMotionListener {
    private Panel panel;

    // Rasterizery
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;

    // Pružné vykreslení
    private static boolean mouseActive = false;
    private static Point2D prevPoint = null;

    // Barvy
    private Color firstColor;
    private Color secondColor;

    // Mód
    private Mode mode;
    private boolean pointEditMode = false;

    // Vzdálenost pro editaci bodu
    private final int editDistance = 10;

    public CustomMouseListener(Panel panel, LineRasterizer lineRasterizer, PolygonRasterizer polygonRasterizer,
            Color firstColor, Color secondColor, Mode mode) {
        this.panel = panel;
        this.lineRasterizer = lineRasterizer;
        this.polygonRasterizer = polygonRasterizer;
        this.firstColor = firstColor;
        this.secondColor = secondColor;
        this.mode = mode;
    }

    public void setFirstColor(Color color) {
        this.firstColor = color;
    }

    public void setSecondColor(Color color) {
        this.secondColor = color;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public boolean isPointEditMode() {
        return pointEditMode;
    }

    public void setPointEditMode(boolean pointEditMode) {
        this.pointEditMode = pointEditMode;
    }

    /* MouseListener */

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        mouseActive = true;
        // Nastavení počátečního bodu
        prevPoint = new Point2D(e.getX(), e.getY());
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        mouseActive = false;

        panel.clear();

        // Uložení nové čáry
        if (!pointEditMode) {
            switch (mode) {
                case LINE:
                    Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()), firstColor, secondColor);
                    panel.getLines().add(line);
                    break;

                default:
                    break;
            }
        }

        // Vykreslení uložených čar
        for (Line l : panel.getLines()) {
            lineRasterizer.rasterize(l);
        }

        panel.repaint();
    }

    /* MouseMotionListener */

    @Override
    public void mouseDragged(MouseEvent e) {
        if (mouseActive) {
            panel.clear();

            // Editace bodu
            if (pointEditMode) {
                // Kontrola zda se myš nachází blízko bodu
                Point2D currentPoint = new Point2D(e.getX(), e.getY());
                Point2D point = null;
                for (Line l : panel.getLines()) {
                    // TODO malý kruh kolem vybreaného bodu
                    // Nalezení prvního nejbližšího bodu
                    if (l.getStart().distanceTo(currentPoint) <= editDistance) {
                        point = l.getStart();
                        break;
                    } else if (l.getEnd().distanceTo(currentPoint) < editDistance) {
                        point = l.getEnd();
                        break;
                    }
                }
                // Aktualizace souřadnic
                if (point != null) {
                    point.setX(currentPoint.getX());
                    point.setY(currentPoint.getY());
                }
            }

            // Vykreslení uložených čar
            for (Line l : panel.getLines()) {
                lineRasterizer.rasterize(l);
            }

            // Pružná čára
            if (!pointEditMode) {
                switch (mode) {
                    case LINE:
                        // Aktuální čára
                        Color negFirstColor = new Color(255 - firstColor.getRed(), 255 - firstColor.getGreen(),
                                255 - firstColor.getBlue());
                        Color negSecondColor = new Color(255 - secondColor.getRed(), 255 - secondColor.getGreen(),
                                255 - secondColor.getBlue());
                        Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()), negSecondColor, negFirstColor);
                        // Vykreslení
                        lineRasterizer.rasterize(line);
                        break;

                    default:
                        break;
                }
            }

            panel.repaint();
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }
}
