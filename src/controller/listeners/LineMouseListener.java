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

    public LineMouseListener(Panel panel, LineRasterizer lineRasterizer) {
        this.panel = panel;
        this.lineRasterizer = lineRasterizer;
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
        Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()));
        panel.getLines().add(line);

        // Vykreslení uložených čar
        for (Line l : panel.getLines()) {
            lineRasterizer.rasterize(l.getStart().getX(), l.getStart().getY(),
                    l.getEnd().getX(), l.getEnd().getY(), Color.RED);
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
                lineRasterizer.rasterize(l.getStart().getX(), l.getStart().getY(),
                        l.getEnd().getX(), l.getEnd().getY(), Color.RED);
            }

            // Aktuální čára
            Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()));
            // Vykreslení
            lineRasterizer.rasterize(line.getStart().getX(), line.getStart().getY(), line.getEnd().getX(),
                    line.getEnd().getY(), Color.YELLOW);

            panel.repaint();
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }
}
