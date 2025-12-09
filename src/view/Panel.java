package view;

import model.objectdata.Line;
import model.objectdata.Polygon;
import model.rasterdata.Raster;
import model.rasterdata.RasterBI;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class Panel extends JPanel {

    private final Raster raster;
    // Vykreslené čáry
    private ArrayList<Line> lines = new ArrayList<Line>();
    // Vykreslené polygony
    private ArrayList<Polygon> polygons = new ArrayList<Polygon>();

    private final JFrame parentFrame;

    public Panel(int width, int height, JFrame parentFrame) {
        setPreferredSize(new Dimension(width, height));
        raster = new RasterBI(width, height);
        this.parentFrame = parentFrame;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        raster.repaint(g);
    }

    public Raster getRaster() {
        return raster;
    }

    public void clear() {
        raster.clear();
    }

    public ArrayList<Line> getLines() {
        return lines;
    }

    public void setLines(ArrayList<Line> lines) {
        this.lines = lines;
    }

    public ArrayList<Polygon> getPolygons() {
        return polygons;
    }

    public void setPolygons(ArrayList<Polygon> polygons) {
        this.polygons = polygons;
    }

    public void setCursor(int cursor) {
        setCursor(new Cursor(cursor));
    }

    public JFrame getParentFrame() {
        return parentFrame;
    }
}
