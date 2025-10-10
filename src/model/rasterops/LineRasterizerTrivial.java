package model.rasterops;

import model.rasterdata.Raster;

public class LineRasterizerTrivial extends LineRasterizer {

    public LineRasterizerTrivial(Raster raster) {
        super(raster);
    }

    @Override
    public void drawLine(int x1, int y1, int x2, int y2) {
        // TODO Dokoncit
        double k = (double) (y2 - y1) / (x2 - x1);
        double q = y1 - k * x1;
        for (int x = x1; x <= x2; x++) {
            int y = (int) (k * x + q);
            raster.setPixel(x, y, color.getRGB());
        }

        // 1. vypocitaj dx = (x2 - x1), dy = (y2 - y1)
        int dx = x2 - x1;
        int dy = y2 - y1;

        // 2. if abs(dx) > abs(dy) (iterate by x)
        if (Math.abs(dx) > Math.abs(dy)) {
            // 3. if x1 > x2:
            // prohod (x1, y1) s (x2, y2) - draw(x2, y2, x1, y1)
            // else
            // double k = (double) (y2 - y1) / (x2 - x1);
            // double q = y1 - (k * x1);
            // for (int x = x1; x <= x2; x++) {
            // int y = (int) (k * x + q);
            // raster.setColor(x, y, color);
            // }
            // else
            if (x1 > x2) {
                drawLine(x2, y2, x1, y1);
            } else {
                double k2 = (double) (y2 - y1) / (x2 - x1);
                double q2 = y1 - (k2 * x1);
                for (int x = x1; x <= x2; x++) {
                    int y = (int) (k2 * x + q2);
                    raster.setPixel(x, y, color.getRGB());
                }
            }
        } else {
            // 4. if y1 > y2:
            // prohod (x1, y1) s (x2, y2)
            // stejnej algoritmus s prohozenim y and x
            if (y1 > y2) {
                drawLine(x2, y2, x1, y1);
            } else {
                double k3 = (double) (x2 - x1) / (y2 - y1);
                double q3 = x1 - (k3 * y1);
                for (int y = y1; y <= y2; y++) {
                    int x = (int) (k3 * y + q3);
                    raster.setPixel(x, y, color.getRGB());
                }
            }
        }
    }
}
