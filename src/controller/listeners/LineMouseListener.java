package controller.listeners;

import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import model.objectdata.Line;
import model.objectdata.Point2D;
import model.rasterops.LineRasterizer;
import view.Panel;

// Třída pro události myši - čáry
public class LineMouseListener implements MouseListener, MouseMotionListener {
    private Panel panel;
    private LineRasterizer lineRasterizer;

    // Pružné vykreslení
    private static boolean mouseActive = false;
    private static Point2D prevPoint = null;

    // Barvy
    private Color firstColor;
    private Color secondColor;

    public LineMouseListener(Panel panel, LineRasterizer lineRasterizer, Color firstColor, Color secondColor) {
        this.panel = panel;
        this.lineRasterizer = lineRasterizer;
        this.firstColor = firstColor;
        this.secondColor = secondColor;
    }

    public void setFirstColor(Color color) {
        this.firstColor = color;
    }

    public void setSecondColor(Color color) {
        this.secondColor = color;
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

        // Uložení čáry
        Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()), firstColor, secondColor);
        panel.getLines().add(line);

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

            // Vykreslení uložených čar
            for (Line l : panel.getLines()) {
                lineRasterizer.rasterize(l);
            }

            // Aktuální čára
            Color negFirstColor = new Color(255 - firstColor.getRed(), 255 - firstColor.getGreen(), 255 - firstColor.getBlue());
            Color negSecondColor = new Color(255 - secondColor.getRed(), 255 - secondColor.getGreen(), 255 - secondColor.getBlue());
            Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()), negFirstColor, negSecondColor);
            // Vykreslení
            lineRasterizer.rasterize(line);
            
            panel.repaint();
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }
}
