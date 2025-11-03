package model.rasterops.filler;

import java.awt.Color;
import model.rasterdata.Raster;

public class SeedFill {

    private final Raster img;

    public SeedFill(Raster img) {
        this.img = img;
    }

    public void seedFill4(int x, int y, Color newCol) {
        if (x < 0 || x >= img.getWidth() || y < 0 || y >= img.getHeight()) {
            return;
        }

        if (img.getPixel(x, y) == newCol.getRGB()) {
            return;
        }

        if (img.getPixel(x, y) != img.getPixel(x, y)) {
            return;
        }

        img.setPixel(x, y, newCol.getRGB());
        // seedFill4(x + 1, y, newCol);
        seedFill4(x - 1, y, newCol);
        seedFill4(x, y + 1, newCol);
        seedFill4(x, y - 1, newCol);
    }

    public void seedFill8(int x, int y, Color newCol) {
        if (x < 0 || x >= img.getWidth() || y < 0 || y >= img.getHeight()) {
            return;
        }

        if (img.getPixel(x, y) == newCol.getRGB()) {
            return;
        }

        if (img.getPixel(x, y) != img.getPixel(x, y)) {
            return;
        }

        img.setPixel(x, y, newCol.getRGB());
        
        // 4 hlavní směry
        seedFill8(x + 1, y, newCol);
        seedFill8(x - 1, y, newCol);
        seedFill8(x, y + 1, newCol);
        seedFill8(x, y - 1, newCol);
        
        // 4 diagonální směry
        seedFill8(x + 1, y + 1, newCol);
        seedFill8(x + 1, y - 1, newCol);
        seedFill8(x - 1, y + 1, newCol);
        seedFill8(x - 1, y - 1, newCol);
    }
}
