package model.objectdata;

public class Rectangle extends Polygon {

    public Rectangle(Point2D baseStart, Point2D baseEnd, Point2D heightPoint) {
        super();
        
        // Vektor základny
        double dx = baseEnd.getX() - baseStart.getX();
        double dy = baseEnd.getY() - baseStart.getY();
        double baseLength = Math.sqrt(dx * dx + dy * dy);
        
        // Normalizovaný vektor základny
        double nx = dx / baseLength;
        double ny = dy / baseLength;
        
        // Kolmý vektor
        double perpX = -ny;
        double perpY = nx;
        
        // Vypočítat vzdálenost třetího bodu od základny (projekce)
        double toPointX = heightPoint.getX() - baseStart.getX();
        double toPointY = heightPoint.getY() - baseStart.getY();
        double height = toPointX * perpX + toPointY * perpY;
        
        // Rohy obdélníku
        Point2D p1 = baseStart;
        Point2D p2 = baseEnd;
        Point2D p3 = new Point2D(
            (int)(baseEnd.getX() + perpX * height),
            (int)(baseEnd.getY() + perpY * height)
        );
        Point2D p4 = new Point2D(
            (int)(baseStart.getX() + perpX * height),
            (int)(baseStart.getY() + perpY * height)
        );
        
        this.addItem(p1);
        this.addItem(p2);
        this.addItem(p3);
        this.addItem(p4);
    }
}
