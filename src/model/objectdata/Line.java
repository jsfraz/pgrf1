package model.objectdata;

public class Line {
    private final Point2D start;
    private final Point2D end;

    public Line(Point2D start, Point2D end) {
        this.start = start;
        this.end = end;
    }

    public Line(int x1, int y1, int x2, int y2) {
        this.start = new Point2D(x1, y1);
        this.end = new Point2D(x2, y2);
    }

    public Point2D getStart() {
        return start;
    }

    public Point2D getEnd() {
        return end;
    }

    public boolean isHorizontal() {
        return start.getY() == end.getY();
    }

    // Prohození y1 a y2
    public void orientate() {
        if (start.getY() > end.getY()) {
            Point2D temp = new Point2D(start.getX(), start.getY());
            start.setX(end.getX());
            start.setY(end.getY());
            end.setX(temp.getX());
            end.setY(temp.getY());
        }
    }

    // Zjistí zda existuje průsečík scanline s hranou
    public boolean intersectionExists(int scanlineY) {
        return scanlineY >= start.getY() && scanlineY < end.getY();
    }

    // Vypočítá průsečík scanline s hranou
    public int getIntersection(int y) {
        if (isHorizontal()) {
            return start.getX();
        }
        double slope = (double) (end.getY() - start.getY()) / (end.getX() - start.getX());
        return (int) ((y - start.getY()) / slope + start.getX());
    }
}