package controller.listeners;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;

import enums.Mode;
import model.objectdata.Line;
import model.objectdata.Point2D;
import model.objectdata.Polygon;
import model.objectdata.Rectangle;
import model.rasterops.LineRasterizer;
import model.rasterops.PolygonRasterizer;
import model.rasterops.PolygonClipper;
import model.rasterops.filler.ScanLine;
import model.rasterops.filler.SeedFill;
import view.Panel;

// Třída pro události myši - čáry
public class CustomMouseListener implements MouseListener, MouseMotionListener {
    private Panel panel;

    // Rasterizery
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;
    private PolygonClipper polygonClipper;
    private SeedFill seedFill;
    private ScanLine scanLine;

    // Pružné vykreslení
    private static boolean mouseActive = false;
    private static Point2D prevPoint = null;

    // Barva
    private Color color;

    // Mód
    private Mode mode;
    private boolean pointEditMode = false;

    // Vzdálenost pro editaci bodu
    private final int editDistance = 10;

    // Polygon
    private Polygon currentPolygon = null;
    private int currentPolygonSize = 0;
    private Point2D pointToDelete = null;

    // Obdélník se základnou
    private Point2D rectangleBaseStart = null;
    private Point2D rectangleBaseEnd = null;
    private boolean waitingForHeight = false;

    // Úhlování (zarovnaná úsečka)
    private boolean angle = false;

    // Ořezávání polygonů
    private Point2D clippingStart = null;

    public CustomMouseListener(Panel panel, LineRasterizer lineRasterizer, PolygonRasterizer polygonRasterizer,
            PolygonClipper polygonClipper, Color firstColor, Color secondColor, Mode mode) {
        this.panel = panel;
        this.lineRasterizer = lineRasterizer;
        this.polygonRasterizer = polygonRasterizer;
        this.polygonClipper = polygonClipper;
        this.seedFill = new SeedFill(panel.getRaster());
        this.color = firstColor;
        this.mode = mode;
    }

    public void setColor(Color color) {
        this.color = color;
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
            seedFill.seedFill4(e.getX(), e.getY(), color);
            panel.repaint();
        } else if (mode.equals(Mode.SCAN_LINE)) {
            // ScanLine všech uložených polygonů
            panel.clear();
            rasterizeSavedObjectData();
            
            for (Polygon polygon : panel.getPolygons()) {
                this.scanLine = new ScanLine(polygon, lineRasterizer, polygonRasterizer);
                scanLine.fill(color);
            }
            panel.repaint();
        } else if (mode.equals(Mode.CLIP_POLYGON)) {
            // Ořezávací okno
            mouseActive = true;
            clippingStart = new Point2D(e.getX(), e.getY());
        } else if (mode.equals(Mode.RECTANGLE) && waitingForHeight) {
            // Výška obdélníku
            Point2D heightPoint = new Point2D(e.getX(), e.getY());
            Rectangle rectangle = new Rectangle(rectangleBaseStart, rectangleBaseEnd, heightPoint);
            panel.getPolygons().add(rectangle);
            
            // Reset stavu
            rectangleBaseStart = null;
            rectangleBaseEnd = null;
            waitingForHeight = false;
            
            panel.clear();
            rasterizeSavedObjectData();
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
            
            if (!pointEditMode && mode == Mode.RECTANGLE) {
                // Začátek základny obdélníku
                rectangleBaseStart = prevPoint;
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (mode.equals(Mode.SEED_FILL) || mode.equals(Mode.SCAN_LINE)) {
            return;
        }
        
        if (mode.equals(Mode.RECTANGLE) && waitingForHeight) {
            return; // Nevykreslovat uložené
        }

        if (mode.equals(Mode.CLIP_POLYGON) && clippingStart != null) {
            // Dokončení okna a ořezání
            Point2D clippingEnd = new Point2D(e.getX(), e.getY());
            
            // Ořezávací obdélník
            int xMin = Math.min(clippingStart.getX(), clippingEnd.getX());
            int yMin = Math.min(clippingStart.getY(), clippingEnd.getY());
            int xMax = Math.max(clippingStart.getX(), clippingEnd.getX());
            int yMax = Math.max(clippingStart.getY(), clippingEnd.getY());
            
            // Ořezání polygonů
            ArrayList<Polygon> clippedPolygons = new ArrayList<>();
            for (Polygon poly : panel.getPolygons()) {
                Polygon clipped = polygonClipper.clip(poly, xMin, yMin, xMax, yMax);
                if (clipped != null && clipped.size() >= 3) {
                    clippedPolygons.add(clipped);
                }
            }
            
            // Nahrazení původních polygonů ořezanými
            panel.getPolygons().clear();
            panel.getPolygons().addAll(clippedPolygons);
            
            clippingStart = null;
            mouseActive = false;
            panel.clear();
            rasterizeSavedObjectData();
            panel.repaint();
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
                    Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()), color);
                    panel.getLines().add(line);
                    break;

                case POLYGON:
                    // Aktualizace posledního bodu polygonu
                    Point2D lastPoint = currentPolygon.getLast();
                    lastPoint.setX(e.getX());
                    lastPoint.setY(e.getY());
                    break;
                    
                case RECTANGLE:
                    // Koncový bod základny
                    rectangleBaseEnd = new Point2D(e.getX(), e.getY());
                    waitingForHeight = true;
                    // Základna
                    Line baseLine = new Line(rectangleBaseStart, rectangleBaseEnd, color);
                    lineRasterizer.rasterize(baseLine, angle);
                    panel.repaint();
                    return; // Nevykreslovat uložené

                default:
                    break;
            }
        }

        rasterizeSavedObjectData();
        // Vykreslení dočasného polygonu
        if (mode == Mode.POLYGON && currentPolygon != null) {
            polygonRasterizer.rasterize(currentPolygon, color, false);
        }

        panel.repaint();
    }

    /* MouseMotionListener */

    @Override
    public void mouseDragged(MouseEvent e) {
        if (mouseActive) {
            panel.clear();

            // Ořezávání - náhled ořezávacího okna
            if (mode.equals(Mode.CLIP_POLYGON) && clippingStart != null) {
                rasterizeSavedObjectData();
                
                // Vykreslení náhledu ořezávacího okna
                Point2D clippingEnd = new Point2D(e.getX(), e.getY());
                Color negColor = new Color(255 - color.getRed(), 255 - color.getGreen(), 255 - color.getBlue());
                
                Line line1 = new Line(clippingStart, new Point2D(clippingEnd.getX(), clippingStart.getY()), negColor);
                Line line2 = new Line(new Point2D(clippingEnd.getX(), clippingStart.getY()), clippingEnd, negColor);
                Line line3 = new Line(clippingEnd, new Point2D(clippingStart.getX(), clippingEnd.getY()), negColor);
                Line line4 = new Line(new Point2D(clippingStart.getX(), clippingEnd.getY()), clippingStart, negColor);
                
                lineRasterizer.rasterize(line1, false);
                lineRasterizer.rasterize(line2, false);
                lineRasterizer.rasterize(line3, false);
                lineRasterizer.rasterize(line4, false);
                
                panel.repaint();
                return;
            }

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
                Color negColor = new Color(255 - color.getRed(), 255 - color.getGreen(),
                        255 - color.getBlue());
                switch (mode) {
                    case LINE:
                        // Aktuální čára
                        Line line = new Line(prevPoint, new Point2D(e.getX(), e.getY()), negColor);
                        // Vykreslení
                        lineRasterizer.rasterize(line, angle);
                        break;

                    case POLYGON:
                        // Pružný polygon
                        if (currentPolygonSize - currentPolygon.size() == 1) {
                            currentPolygon.addItem(new Point2D(e.getX(), e.getY()));
                        }
                        Point2D lastPoint = currentPolygon.getLast();
                        lastPoint.setX(e.getX());
                        lastPoint.setY(e.getY());
                        polygonRasterizer.rasterize(currentPolygon, negColor, false);
                        break;
                        
                    case RECTANGLE:
                        // Pružná základna
                        Line baseLine = new Line(prevPoint, new Point2D(e.getX(), e.getY()), negColor);
                        lineRasterizer.rasterize(baseLine, angle);
                        break;

                    default:
                        break;
                }
            } else {
                Color negColor = new Color(255 - color.getRed(), 255 - color.getGreen(),
                                255 - color.getBlue());
                switch (mode) {
                    case LINE:
                        if (editedLine != null && editedPoint != null) {
                            // TODO Možná malý kruh kolem vybraného bodu
                            // FIXME detekce který bod je editován (negativní pružná čára není vidět při
                            // tahu
                            // začátečního bodu)
                            Line line = new Line(editedLine.getStart(), currentPoint, negColor);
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
                                polygonRasterizer.rasterize(editedPolygon, negColor, false);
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
        // Náhled obdélníku při určování výšky
        if (mode.equals(Mode.RECTANGLE) && waitingForHeight) {
            panel.clear();
            rasterizeSavedObjectData();
            
            // Vykreslení základny
            Line baseLine = new Line(rectangleBaseStart, rectangleBaseEnd, color);
            lineRasterizer.rasterize(baseLine, angle);
            
            // Náhled obdélníku
            Point2D heightPoint = new Point2D(e.getX(), e.getY());
            Rectangle previewRect = new Rectangle(rectangleBaseStart, rectangleBaseEnd, heightPoint);
            Color negColor = new Color(255 - color.getRed(), 255 - color.getGreen(), 255 - color.getBlue());
            polygonRasterizer.rasterize(previewRect, negColor, false);
            
            panel.repaint();
            return;
        }
        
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
            polygonRasterizer.rasterize(p, color, false);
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
