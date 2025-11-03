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

        // 1. část - vytvoření seznamu hran
        List<Line> edges = new ArrayList<>();

        // Iteruji přes všechny body polygonu a vytvářím hrany
        for (int i = 0; i < poly.size(); i++) {
            Point2D p1 = poly.getItem(i);
            Point2D p2 = poly.getItem((i + 1) % poly.size()); // Poslední bod se spojí s prvním
            
            Line edge = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY(), null, null);
            
            // Pokud hrana není horizontální, orientuji ji a přidám do seznamu
            if (!edge.isHorizontal()) {
                edge.orientate();
                edges.add(edge);
            }
        }

        // Najdu minimální a maximální Y souřadnici
        int yMin = poly.getItem(0).getY();
        int yMax = poly.getItem(0).getY();
        
        for (int i = 1; i < poly.size(); i++) {
            int y = poly.getItem(i).getY();
            if (y < yMin) yMin = y;
            if (y > yMax) yMax = y;
        }

        // 2. část - scanline algoritmus
        // Pro každou řádku od yMin po yMax
        for (int y = yMin; y <= yMax; y++) {
            // Vytvoření seznamu pro průsečíky
            List<Integer> intersections = new ArrayList<>();

            // Iteruji přes všechny hrany
            for (Line edge : edges) {
                // Zjistím, zda existuje průsečík s touto řádkou
                if (y >= edge.getStart().getY() && y < edge.getEnd().getY()) {
                    // Vypočítám X souřadnici průsečíku
                    int x = edge.getIntersection(y);
                    intersections.add(x);
                }
            }

            // Seřadím průsečíky podle X souřadnice
            intersections.sort(Integer::compareTo);

            // Vykreslím úsečky mezi lichým a sudým průsečíkem (spárování)
            for (int i = 0; i < intersections.size() - 1; i += 2) {
                int x1 = intersections.get(i);
                int x2 = intersections.get(i + 1);
                Line line = new Line(x1, y, x2, y, Color.WHITE, Color.WHITE);
                liner.rasterize(line, false);
            }
        }

        // Obtáhnu hranici polygonu
        polyLiner.rasterize(poly, Color.WHITE, Color.WHITE, false);
    }
}
