package model.objectdata;

import java.util.ArrayList;

public class Polygon {

    private ArrayList<Point2D> polygon;

    public Polygon() {
        this.polygon = new ArrayList<>();
    }

    public void addItem(Point2D point) {
        this.polygon.add(point);
    }

    public void addItemToIndex(int index, Point2D point) {
        this.polygon.add(index, point);
    }

    public Point2D getItem(int index) {
        return this.polygon.get(index);
    }

    public void removeItem(int index) {
        this.polygon.remove(index);
    }

    public int size() {
        return this.polygon.size();
    }

    public Point2D getFirst() {
        return this.polygon.get(0);
    }

    public Point2D getLast() {
        return this.polygon.get(this.polygon.size() - 1);
    }

    public void clear() {
        this.polygon.clear();
    }

    public Point2D findNearestPoint(Point2D point) {
        if (this.polygon.isEmpty()) {
            return null;
        }

        Point2D nearest = this.polygon.get(0);
        double minDistance = nearest.distanceTo(point);

        for (Point2D p : this.polygon) {
            double distance = p.distanceTo(point);
            if (distance < minDistance) {
                minDistance = distance;
                nearest = p;
            }
        }

        return nearest;
    }
}