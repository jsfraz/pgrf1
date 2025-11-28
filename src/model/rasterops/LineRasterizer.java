package model.rasterops;

import java.awt.Color;

import model.objectdata.Line;
import model.rasterdata.Raster;

public abstract class LineRasterizer {

    Raster raster;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void rasterize(Line line, boolean angle) {
        drawLine(line.getStart().x, line.getStart().y, line.getEnd().x, line.getEnd().y, line.getColor(), angle);
    }

    protected void drawLine(int x1, int y1, int x2, int y2, Color color, boolean angle) { }

    public void rasterize(Line line) {
        drawLine(line.getStart().x, line.getStart().y, line.getEnd().x, line.getEnd().y, line.getColor(), false);
    }

    protected void drawLine(int x1, int y1, int x2, int y2, Color color) { }
}
