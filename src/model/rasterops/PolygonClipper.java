package model.rasterops;

import model.objectdata.Point2D;
import model.objectdata.Polygon;

import java.util.ArrayList;

public class PolygonClipper {

    public Polygon clip(Polygon polygon, int xMin, int yMin, int xMax, int yMax) {
        if (polygon == null || polygon.size() < 3) {
            return null;
        }

        ArrayList<Point2D> points = new ArrayList<>(polygon.getPoints());

        // Sutherland-Hodgman algoritmus
        points = clipByEdge(points, xMin, yMin, xMax, yMin, true);  // Horní
        points = clipByEdge(points, xMax, yMin, xMax, yMax, true);  // Pravá
        points = clipByEdge(points, xMax, yMax, xMin, yMax, true);  // Dolní
        points = clipByEdge(points, xMin, yMax, xMin, yMin, true);  // Levá

        if (points.isEmpty()) {
            return null;
        }

        Polygon clipped = new Polygon();
        for (Point2D p : points) {
            clipped.addItem(p);
        }

        return clipped;
    }

    private ArrayList<Point2D> clipByEdge(ArrayList<Point2D> inputPoints, 
                                          int x1, int y1, int x2, int y2, 
                                          boolean checkLeft) {
        ArrayList<Point2D> outputPoints = new ArrayList<>();

        if (inputPoints.isEmpty()) {
            return outputPoints;
        }

        for (int i = 0; i < inputPoints.size(); i++) {
            Point2D current = inputPoints.get(i);
            Point2D next = inputPoints.get((i + 1) % inputPoints.size());

            boolean currentInside = isInside(current, x1, y1, x2, y2);
            boolean nextInside = isInside(next, x1, y1, x2, y2);

            if (currentInside && nextInside) {
                // Oba body vevnitř - přidání dalšího bodu
                outputPoints.add(next);
            } else if (currentInside && !nextInside) {
                // Právě vevnitř, další je venku - přidání průsečíku
                Point2D intersection = getIntersection(current, next, x1, y1, x2, y2);
                if (intersection != null) {
                    outputPoints.add(intersection);
                }
            } else if (!currentInside && nextInside) {
                // Právě venku, další vevnitř - přidání průsečíku a dalšího bodu
                Point2D intersection = getIntersection(current, next, x1, y1, x2, y2);
                if (intersection != null) {
                    outputPoints.add(intersection);
                }
                outputPoints.add(next);
            }
            // Oba venku - nic
        }

        return outputPoints;
    }

    private boolean isInside(Point2D point, int x1, int y1, int x2, int y2) {
        // Vektorový součin určuje (na které straně přímky se bod nachází)
        return (x2 - x1) * (point.getY() - y1) - (y2 - y1) * (point.getX() - x1) >= 0;
    }

    private Point2D getIntersection(Point2D p1, Point2D p2, int x1, int y1, int x2, int y2) {
        double x3 = p1.getX();
        double y3 = p1.getY();
        double x4 = p2.getX();
        double y4 = p2.getY();

        double denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);

        if (Math.abs(denom) < 1e-10) {
            return null; // Rovnoběžné čáry
        }

        double t = ((x1 - x3) * (y3 - y4) - (y1 - y3) * (x3 - x4)) / denom;

        int ix = (int) Math.round(x1 + t * (x2 - x1));
        int iy = (int) Math.round(y1 + t * (y2 - y1));

        return new Point2D(ix, iy);
    }
}
