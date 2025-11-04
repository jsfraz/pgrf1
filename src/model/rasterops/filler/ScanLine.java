package model.rasterops.filler;

import model.objectdata.Line;
import model.objectdata.Point2D;
import model.objectdata.Polygon;
import model.rasterops.LineRasterizer;
import model.rasterops.PolygonRasterizer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class ScanLine {

    private Polygon poly;
    private LineRasterizer liner;
    private PolygonRasterizer polyLiner;

    public ScanLine(Polygon poly, LineRasterizer liner, PolygonRasterizer polyLiner) {
        this.poly = poly;
        this.liner = liner;
        this.polyLiner = polyLiner;
    }

    public void fill() {
        if (poly == null || poly.size() < 3) {
            return;
        }

        // Vytvoření seznamu hran
        List<Line> edges = new ArrayList<>();

        // Iterace přes všechny body polygonu a vytvoření hran
        for (int i = 0; i < poly.size(); i++) {
            Point2D p1 = poly.getItem(i);
            Point2D p2 = poly.getItem((i + 1) % poly.size()); // Spojení posledního s prvním
            
            Line edge = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY(), null, null);
            
            // Pokud hrana není horizontální, orientovat
            if (!edge.isHorizontal()) {
                edge.orientate();
                edges.add(edge);
            }
        }

        // Minimální a maximální souřadnice
        int yMin = poly.getItem(0).getY();
        int yMax = poly.getItem(0).getY();
        
        for (int i = 1; i < poly.size(); i++) {
            int y = poly.getItem(i).getY();
            if (y < yMin) yMin = y;
            if (y > yMax) yMax = y;
        }

        // Samotný algoritmus
        for (int y = yMin; y <= yMax; y++) {
            // Seznam průsečíků
            List<Integer> intersections = new ArrayList<>();

            for (Line edge : edges) {
                // Nalezení průsečíku
                if (y >= edge.getStart().getY() && y < edge.getEnd().getY()) {
                    // Výpočet souřadnice x průsečíku
                    int x = edge.getIntersection(y);
                    intersections.add(x);
                }
            }

            // Seřazení podle x
            intersections.sort((a, b) -> a - b);

            // Spárování
            for (int i = 0; i < intersections.size() - 1; i += 2) {
                int x1 = intersections.get(i);
                int x2 = intersections.get(i + 1);
                Line line = new Line(x1, y, x2, y, Color.WHITE, Color.WHITE);
                liner.rasterize(line, false);
            }
        }

        // Vykreslení hranice polygonu
        polyLiner.rasterize(poly, Color.WHITE, Color.WHITE, false);
    }
}
