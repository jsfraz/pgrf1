package controller.listeners;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import enums.Mode;
import model.objectdata.Line;
import model.objectdata.Point2D;
import model.objectdata.Polygon;
import model.rasterops.LineRasterizer;
import model.rasterops.PolygonRasterizer;
import model.rasterops.filler.ScanLine;
import model.rasterops.filler.SeedFill;
import view.Panel;

// Třída pro události myši - čáry
public class CustomMouseListener implements MouseListener, MouseMotionListener {
    private Panel panel;

    // Rasterizery
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;
    private SeedFill seedFill;
    private ScanLine scanLine;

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

    // Polygon
    private Polygon currentPolygon = null;
    private int currentPolygonSize = 0;
    private Point2D pointToDelete = null;

    // Úhlování (zarovnaná úsečka)
    private boolean angle = false;

    public CustomMouseListener(Panel panel, LineRasterizer lineRasterizer, PolygonRasterizer polygonRasterizer,
            Color firstColor, Color secondColor, Mode mode) {
        this.panel = panel;
        this.lineRasterizer = lineRasterizer;
        this.polygonRasterizer = polygonRasterizer;
        this.seedFill = new SeedFill(panel.getRaster());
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

    public boolean isAngle() {
        return angle;
    }

    public void setAngle(boolean angle) {
        this.angle = angle;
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
        if (mode.equals(Mode.SEED_FILL)) {
            // Seed fill
            seedFill.seedFill4(e.getX(), e.getY(), Color.red);
            panel.repaint();
        } else if (mode.equals(Mode.SCAN_LINE)) {
            // ScanLine
            this.scanLine = new ScanLine(currentPolygon, lineRasterizer, polygonRasterizer);
            scanLine.fill();
            panel.repaint();
        } else {
            mouseActive = true;
            // Nastavení počátečního bodu
            prevPoint = new Point2D(e.getX(), e.getY());

            if (!pointEditMode && mode == Mode.POLYGON) {
                // Přidání bodu do polygonu
                if (currentPolygon == null) {
                    currentPolygon = new Polygon();
                }
                currentPolygon.addItem(prevPoint);
                currentPolygonSize++;
                if (currentPolygonSize == 1) {
                    currentPolygonSize++;
                }
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (mode.equals(Mode.SEED_FILL) || mode.equals(Mode.SCAN_LINE)) {
            return;
        }

        mouseActive = false;
        if (!pointEditMode) {
            panel.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
        } else {
            panel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
        panel.clear();

        if (!pointEditMode) {
            switch (mode) {
                case LINE:
                    // Uložení nové čáry
                    Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()), firstColor, secondColor);
                    panel.getLines().add(line);
                    break;

                case POLYGON:
                    // Aktualizace posledního bodu polygonu
                    Point2D lastPoint = currentPolygon.getLast();
                    lastPoint.setX(e.getX());
                    lastPoint.setY(e.getY());
                    break;

                default:
                    break;
            }
        }

        rasterizeSavedObjectData();
        // Vykreslení dočasného polygonu
        if (mode == Mode.POLYGON && currentPolygon != null) {
            polygonRasterizer.rasterize(currentPolygon, firstColor, null, false);
        }

        panel.repaint();
    }

    /* MouseMotionListener */

    @Override
    public void mouseDragged(MouseEvent e) {
        if (mouseActive) {
            panel.clear();

            // Editace bodu
            Point2D currentPoint = new Point2D(e.getX(), e.getY());
            Line editedLine = null;
            Point2D editedPoint = null;
            if (pointEditMode) {
                // Kontrola zda se myš nachází blízko bodu
                switch (mode) {
                    case LINE:
                        for (Line l : panel.getLines()) {
                            // Nalezení prvního nejbližšího bodu (prvního podle pořadní v seznamu)
                            if (l.getStart().distanceTo(currentPoint) <= editDistance) {
                                editedPoint = l.getStart();
                                editedLine = l;
                                break;
                            } else if (l.getEnd().distanceTo(currentPoint) < editDistance) {
                                editedPoint = l.getEnd();
                                editedLine = l;
                                break;
                            }
                        }
                        // Aktualizace souřadnic
                        if (editedPoint != null && editedLine != null) {
                            panel.setCursor(new Cursor(Cursor.MOVE_CURSOR));
                            editedPoint.setX(currentPoint.getX());
                            editedPoint.setY(currentPoint.getY());
                        } else {
                            panel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                        }
                        break;

                    case POLYGON:
                        for (Polygon p : panel.getPolygons()) {
                            // Nalezení prvního nejbližšího bodu (prvního podle pořadní v seznamu)
                            for (Point2D pt : p.getPoints()) {
                                if (pt.distanceTo(currentPoint) <= editDistance) {
                                    editedPoint = pt;
                                    break;
                                }
                            }
                            if (editedPoint != null)
                                break;
                        }
                        // Aktualizace souřadnic
                        if (editedPoint != null) {
                            panel.setCursor(new Cursor(Cursor.MOVE_CURSOR));
                            editedPoint.setX(currentPoint.getX());
                            editedPoint.setY(currentPoint.getY());
                        } else {
                            panel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                        }
                        break;
                    
                default:
                    break;
                }
            }

            rasterizeSavedObjectData();

            // Pružná čára při vytváření úsečky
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
                        lineRasterizer.rasterize(line, angle);
                        break;

                    case POLYGON:
                        // Pružný polygon
                        Color negColor = new Color(255 - firstColor.getRed(), 255 - firstColor.getGreen(),
                                255 - firstColor.getBlue());
                        if (currentPolygonSize - currentPolygon.size() == 1) {
                            currentPolygon.addItem(new Point2D(e.getX(), e.getY()));
                        }
                        Point2D lastPoint = currentPolygon.getLast();
                        lastPoint.setX(e.getX());
                        lastPoint.setY(e.getY());
                        polygonRasterizer.rasterize(currentPolygon, negColor, null, false);
                        break;
                    
                default:
                    break;
                }
            } else {
                switch (mode) {
                    case LINE:
                        if (editedLine != null && editedPoint != null) {
                            // TODO Možná malý kruh kolem vybraného bodu
                            // Vykreslení pružné čáry (invertovaná barva) přes původní editovanou, aby
                            // nebylo nutné u
                            // úsečky evidovat
                            // atributem informaci o tom že je právě editována
                            Color negFirstColor = new Color(255 - editedLine.getColor1().getRed(),
                                    255 - editedLine.getColor1().getGreen(),
                                    255 - editedLine.getColor1().getBlue());
                            Color negSecondColor = new Color(255 - editedLine.getColor2().getRed(),
                                    255 - editedLine.getColor2().getGreen(),
                                    255 - editedLine.getColor2().getBlue());
                            // FIXME detekce který bod je editován (negativní pružná čára není vidět při
                            // tahu
                            // začátečního bodu)
                            Line line = new Line(editedLine.getStart(), currentPoint, negSecondColor, negFirstColor);
                            // Vykreslení
                            lineRasterizer.rasterize(line, angle);
                        }
                        break;

                    case POLYGON:
                        // Nalezení polygonu podle instance body
                        Polygon editedPolygon = null;
                        if (editedPoint != null) {
                            for (Polygon p : panel.getPolygons()) {
                                for (Point2D pt : p.getPoints()) {
                                    if (pt == editedPoint) {
                                        editedPolygon = p;
                                        break;
                                    }
                                }
                                if (editedPolygon != null)
                                    break;
                            }
                            if (editedPolygon != null) {
                                // TODO Možná malý kruh kolem vybraného bodu
                                Color negColor = new Color(255 - firstColor.getRed(), 255 - firstColor.getGreen(),
                                        255 - firstColor.getBlue());
                                polygonRasterizer.rasterize(editedPolygon, negColor, null, false);
                            }
                        }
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
        if (pointEditMode) {
            // Kurzor editace bodu
            Point2D currentPoint = new Point2D(e.getX(), e.getY());
            boolean pointNear = false;
            Point2D foundPointToDelete = null;
            // Kontrola zda se myš nachází blízko bodu
            switch (mode) {
                case LINE:
                    for (Line l : panel.getLines()) {
                        // Nalezení prvního nejbližšího bodu (prvního podle pořadní v seznamu)
                        if (l.getStart().distanceTo(currentPoint) <= editDistance) {
                            pointNear = true;
                            foundPointToDelete = l.getStart();
                            break;
                        } else if (l.getEnd().distanceTo(currentPoint) < editDistance) {
                            pointNear = true;
                            foundPointToDelete = l.getEnd();
                            break;
                        }
                    }
                    break;

                case POLYGON:
                    for (Polygon p : panel.getPolygons()) {
                        // Nalezení prvního nejbližšího bodu (prvního podle pořadní v seznamu)
                        for (Point2D pt : p.getPoints()) {
                            if (pt.distanceTo(currentPoint) <= editDistance) {
                                pointNear = true;
                                foundPointToDelete = pt;
                                break;
                            }
                        }
                        if (pointNear)
                            break;
                    }
                    break;

                default:
                    break;
            }
            pointToDelete = foundPointToDelete;
            // Aktualizace souřadnic
            if (pointNear) {
                panel.setCursor(new Cursor(Cursor.MOVE_CURSOR));
            } else {
                panel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }

    // Rasterizace uložených objektů
    private void rasterizeSavedObjectData() {
        // Čáry
        for (Line l : panel.getLines()) {
            lineRasterizer.rasterize(l, angle);
        }

        // Polygony
        for (Polygon p : panel.getPolygons()) {
            polygonRasterizer.rasterize(p, firstColor, null, false);
        }
    }

    // Uložení dočasného polygonu do panelu
    public void savePolygon() {
        // Uloží polygon pokud je platný
        if (isCurrentPolygonValid()) {
            panel.getPolygons().add(currentPolygon);
        }
        currentPolygon = null;
        currentPolygonSize = 0;
        panel.clear();
        rasterizeSavedObjectData();
        panel.repaint();
    }

    // Kontrola polygonu
    public boolean isCurrentPolygonValid() {
        if (currentPolygon == null) {
            return false;
        }
        return currentPolygon.size() >= 3;
    }

    // Smazání vybraného bodu
    public void deleteSelectedPoint() {
        if (pointToDelete != null) {
            // Smazání bodu
            switch (mode) {
                case LINE:
                    // Smazání čáry podle bodu
                    Line lineToRemove = null;
                    for (Line l : panel.getLines()) {
                        if (l.getStart() == pointToDelete || l.getEnd() == pointToDelete) {
                            lineToRemove = l;
                            break;
                        }
                    }
                    if (lineToRemove != null) {
                        panel.getLines().remove(lineToRemove);
                    }
                    break;

                case POLYGON:
                    Polygon polygonToRemove = null;
                    for (Polygon p : panel.getPolygons()) {
                        if (p.getPoints().contains(pointToDelete)) {
                            p.removeItem(pointToDelete);
                            // Smazat celý polygon
                            if (p.size() < 3) {
                                polygonToRemove = p;
                            }
                            break;
                        }
                    }
                    if (polygonToRemove != null) {
                        panel.getPolygons().remove(polygonToRemove);
                    }
                    break;

                default:
                    break;
            }
            pointToDelete = null;
            panel.clear();
            rasterizeSavedObjectData();
            panel.repaint();
        }
    }
}
