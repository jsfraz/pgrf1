package model.rasterops.filler;

import java.awt.Color;
import model.rasterdata.Raster;

public class SeedFill {

    private final Raster img;

    public SeedFill(Raster img) {
        this.img = img;
    }

    public void seedFill4(int x, int y, Color newCol) {
        int w = img.getWidth();
        int h = img.getHeight();

        if (x < 0 || x >= w || y < 0 || y >= h) {
            return;
        }

        int targetRGB = img.getPixel(x, y);
        int newRGB = newCol.getRGB();

        if (targetRGB == newRGB) {
            return;
        }

        seedFill4Internal(x, y, targetRGB, newRGB);
    }

    // Omezením podle barvy hranice a pozadí
    // Neprovede překreslení přes pixely, které mají barvu hranice nebo barvu pozadí
    public void seedFill4(int x, int y, Color newCol, Color borderCol, Color bgCol) {
        int w = img.getWidth();
        int h = img.getHeight();

        if (x < 0 || x >= w || y < 0 || y >= h) {
            return;
        }

        int targetRGB = img.getPixel(x, y);
        int newRGB = newCol.getRGB();
        int borderRGB = borderCol.getRGB();
        int bgRGB = bgCol.getRGB();

        if (targetRGB == newRGB) {
            return;
        }

        seedFill4Internal(x, y, targetRGB, newRGB, borderRGB, bgRGB);
    }

    // Nahrazení pouze target barvy
    private void seedFill4Internal(int x, int y, int targetRGB, int newRGB) {
        if (x < 0 || x >= img.getWidth() || y < 0 || y >= img.getHeight()) {
            return;
        }

        int cur = img.getPixel(x, y);
        if (cur != targetRGB) {
            return;
        }

        img.setPixel(x, y, newRGB);

        seedFill4Internal(x + 1, y, targetRGB, newRGB);
        // seedFill4Internal(x - 1, y, targetRGB, newRGB);
        seedFill4Internal(x, y + 1, targetRGB, newRGB);
        seedFill4Internal(x, y - 1, targetRGB, newRGB);
    }

    // Omezením podle barvy hranice a pozadí
    private void seedFill4Internal(int x, int y, int targetRGB, int newRGB, int borderRGB, int bgRGB) {
        if (x < 0 || x >= img.getWidth() || y < 0 || y >= img.getHeight()) {
            return;
        }

        int cur = img.getPixel(x, y);

        // Neměnit cílovou barvu
        if (cur != targetRGB) {
            return;
        }

        // Neměnit barvu hranice nebo pozadí
        if (cur == borderRGB || cur == bgRGB) {
            return;
        }

        // Neměnit požadovanou barvu
        if (cur == newRGB) {
            return;
        }

        img.setPixel(x, y, newRGB);

        seedFill4Internal(x + 1, y, targetRGB, newRGB, borderRGB, bgRGB);
        seedFill4Internal(x - 1, y, targetRGB, newRGB, borderRGB, bgRGB);
        seedFill4Internal(x, y + 1, targetRGB, newRGB, borderRGB, bgRGB);
        seedFill4Internal(x, y - 1, targetRGB, newRGB, borderRGB, bgRGB);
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
