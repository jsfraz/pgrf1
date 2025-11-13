package model.objectdata;

public class Rectangle extends Polygon {

    public Rectangle(Point2D topLeft, Point2D bottomRight) {
        super();
        this.addItem(topLeft);
        this.addItem(new Point2D(bottomRight.getX(), topLeft.getY()));
        this.addItem(bottomRight);
        this.addItem(new Point2D(topLeft.getX(), bottomRight.getY()));
    }
}
