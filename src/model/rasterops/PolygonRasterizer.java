package model.rasterops;

import model.objectdata.Line;
import model.objectdata.Point2D;
import model.objectdata.Polygon;

import java.awt.Color;
import java.util.List;

public class PolygonRasterizer {

    private LineRasterizer lineRasterizer;

    public PolygonRasterizer(LineRasterizer liner) {
        this.lineRasterizer = liner;
    }

    /*
    public void rasterize(List<Line> listOfLines) {
        for (Line line : listOfLines) {
            lineRasterizer.rasterize(line);
        }
    }
    */

    public void rasterize(Polygon polygon, Color color1, Color color2) {
        // TODO podminka pro velikost polygonu
        for (int i = 0; i < polygon.size(); i++) {
            Point2D p1 = polygon.getItem(i);
            // TODO pridat podmienku
            Point2D p2 = polygon.getItem((i + 1) % polygon.size());

            lineRasterizer.drawLine(
                    p1.getX(),
                    p1.getY(),
                    p2.getX(),
                    p2.getY(),
                    color1,
                    color2
            );
        }
    }
}
