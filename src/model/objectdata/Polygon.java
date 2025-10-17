package model.objectdata;

import java.util.ArrayList;

public class Polygon {

    private ArrayList<Point2D> points;

    public Polygon() {
        this.points = new ArrayList<>();
    }

    public ArrayList<Point2D> getPoints() {
        return points;
    }

    public void addItem(Point2D point) {
        this.points.add(point);
    }

    public void addItemToIndex(int index, Point2D point) {
        this.points.add(index, point);
    }

    public Point2D getItem(int index) {
        return this.points.get(index);
    }

    public void removeItem(int index) {
        this.points.remove(index);
    }

    public int size() {
        return this.points.size();
    }

    public Point2D getFirst() {
        return this.points.get(0);
    }

    public Point2D getLast() {
        return this.points.get(this.points.size() - 1);
    }

    public void clear() {
        this.points.clear();
    }

    public Point2D findNearestPoint(Point2D point) {
        if (this.points.isEmpty()) {
            return null;
        }

        Point2D nearest = this.points.get(0);
        double minDistance = nearest.distanceTo(point);

        for (Point2D p : this.points) {
            double distance = p.distanceTo(point);
            if (distance < minDistance) {
                minDistance = distance;
                nearest = p;
            }
        }

        return nearest;
    }

    public void removeItem(Point2D point) {
        this.points.remove(point);
    }
}