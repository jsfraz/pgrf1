package model.rasterops;

import model.objectdata.Point2D;
import model.objectdata.Polygon;

import java.awt.*;

public class PolygonRasterizer {

    private LineRasterizer liner;

    public PolygonRasterizer(LineRasterizer liner) {
        this.liner = liner;
    }

    public void rasterize(Polygon polygon) {
        // prechadzaj vytvoreny polygon cez for loop

        for(int i = 0; i < polygon.getSize(); i++) {
            Point2D p1 = polygon.getItem(i);

            // vytvorit podmienku pre posledny bod v polygone
            Point2D p2 = polygon.getItem((i+1));
            // alebo cez modulo polygon.getSize()

            liner.rasterize(
                    p1.getX(), p1.getY(),
                    p2.getX(), p2.getY(),
                    Color.WHITE
            );
        }
    }

}
