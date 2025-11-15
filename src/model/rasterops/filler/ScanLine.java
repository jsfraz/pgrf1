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

    public void fill(Color color) {
        if (poly == null || poly.size() < 3) {
            return;
        }

        // Vytvoření seznamu hran
        List<Line> edges = new ArrayList<>();

        // Iterace přes všechny body polygonu a vytvoření hran
        for (int i = 0; i < poly.size(); i++) {
            Point2D p1 = poly.getItem(i);
            Point2D p2 = poly.getItem((i + 1) % poly.size()); // Spojení posledního s prvním
            
            Line edge = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY(), null);
            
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
                if (edge.intersectionExists(y)) {
                    // Výpočet souřadnice x průsečíku
                    int x = edge.getIntersection(y);
                    intersections.add(x);
                }
            }

            // Seřazení podle x pomocí bubble sort
            bubbleSort(intersections);

            // Spárování
            for (int i = 0; i < intersections.size() - 1; i += 2) {
                int x1 = intersections.get(i);
                int x2 = intersections.get(i + 1);
                Line line = new Line(x1, y, x2, y, color);
                liner.rasterize(line, false);
            }
        }

        // Vykreslení hranice polygonu
        polyLiner.rasterize(poly, color, false);
    }

    // Bubble sort algoritmus pro řazení průsečíků podle x-ové souřadnice
    // Výhody: Jednoduchá implementace, stabilní řazení, funguje in-place (nealokuje další paměť)
    // Nevýhody: Časová složitost O(n²) - pomalý pro velké seznamy, méně efektivní než pokročilejší algoritmy
    private void bubbleSort(List<Integer> list) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (list.get(j) > list.get(j + 1)) {
                    // Prohození prvků
                    int temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }
}
