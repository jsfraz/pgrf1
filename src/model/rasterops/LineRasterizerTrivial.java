package model.rasterops;

import java.awt.Color;

import model.rasterdata.Raster;

public class LineRasterizerTrivial extends LineRasterizer {

    public LineRasterizerTrivial(Raster raster) {
        super(raster);
    }

    // Triviální algoritmus
    // - Pracuje s plovucí desetinnou čárkou
    // - Tím pádem zaokrouhluje výsledek na nejbližší celočíselnou hodnotu
    // Výhody:
    // - Jednoduchá implementace
    // Nevýhody:
    // - Pro úsečky do určitých kvadrantů je třeba ho modifikovat
    @Override
    public void drawLine(int x1, int y1, int x2, int y2, Color color1, Color color2, boolean angle) {
        // Kontrola pro speciální případy
        if (x1 == x2 && y1 == y2) {
            // Stejný bod, vykresli pouze jeden pixel
            raster.setPixel(x1, y1, color1.getRGB());
            return;
        }

        // 1. vypocitaj dx = (x2 - x1), dy = (y2 - y1)
        int dx = x2 - x1;
        int dy = y2 - y1;

        // Zarovnání na pravé a diagonální úhly
        if (angle) {
            // Absolutní hodnoty
            int absDx = Math.abs(dx);
            int absDy = Math.abs(dy);
            
            // Určení úhlu podle poměru dx a dy
            double ratio = (absDy == 0) ? Double.MAX_VALUE : (double) absDx / absDy;
            
            if (ratio > 2.41) { // Blíž k horizontální čáře (0° nebo 180°)
                y2 = y1; // Vodorovná čára
            } else if (ratio < 0.41) { // Blíž k vertikální čáře (90° nebo 270°)
                x2 = x1; // Svislá čára
            } else { // Diagonální čára (45°, 135°, 225° nebo 315°)
                // Úprava aby byl zachován směr ale délka v obou osách byla stejná
                int min = Math.min(absDx, absDy);
                
                // Nové souřadnice se zachováním správného směru
                if (dx >= 0) {
                    x2 = x1 + min;
                } else {
                    x2 = x1 - min;
                }
                
                if (dy >= 0) {
                    y2 = y1 + min;
                } else {
                    y2 = y1 - min;
                }
            }
            
            // Přepočítání dx a dy po změně bodu (x2, y2)
            dx = x2 - x1;
            dy = y2 - y1;
        }

        // 2. if abs(dx) > abs(dy) (iterate by x)
        if (Math.abs(dx) > Math.abs(dy)) {
            // 3. if x1 > x2:
            // prohod (x1, y1) s (x2, y2) - draw(x2, y2, x1, y1)
            if (x1 > x2) {
                drawLine(x2, y2, x1, y1, color1, color2, angle);
            } else {
                // Kontrola dělení nulou pro směrnici
                if (x2 - x1 != 0) {
                    double k2 = (double) (y2 - y1) / (x2 - x1);
                    double q2 = y1 - (k2 * x1);
                    for (int x = x1; x <= x2; x++) {
                        int y = (int) (k2 * x + q2);

                        if (color2 == null) {
                            raster.setPixel(x, y, color1.getRGB());
                        } else {
                            // Interpolace barev
                            int r = (int) (color1.getRed()
                                    + (color2.getRed() - color1.getRed()) * (x - x1) / (x2 - x1));
                            int g = (int) (color1.getGreen()
                                    + (color2.getGreen() - color1.getGreen()) * (x - x1) / (x2 - x1));
                            int b = (int) (color1.getBlue()
                                    + (color2.getBlue() - color1.getBlue()) * (x - x1) / (x2 - x1));

                            raster.setPixel(x, y, new Color(r, g, b).getRGB());
                        }
                    }
                } else {
                    // Vertikální čára - x1 == x2
                    int startY = Math.min(y1, y2);
                    int endY = Math.max(y1, y2);
                    for (int y = startY; y <= endY; y++) {
                        if (color2 == null) {
                            raster.setPixel(x1, y, color1.getRGB());
                        } else {
                            // Interpolace barev podle y
                            int r, g, b;
                            if (y2 - y1 != 0) {
                                r = (int) (color1.getRed()
                                        + (color2.getRed() - color1.getRed()) * (y - y1) / (y2 - y1));
                                g = (int) (color1.getGreen()
                                        + (color2.getGreen() - color1.getGreen()) * (y - y1) / (y2 - y1));
                                b = (int) (color1.getBlue()
                                        + (color2.getBlue() - color1.getBlue()) * (y - y1) / (y2 - y1));
                            } else {
                                r = color1.getRed();
                                g = color1.getGreen();
                                b = color1.getBlue();
                            }
                            raster.setPixel(x1, y, new Color(r, g, b).getRGB());
                        }
                    }
                }
            }
        } else {
            // 4. if y1 > y2:
            // prohod (x1, y1) s (x2, y2)
            if (y1 > y2) {
                drawLine(x2, y2, x1, y1, color1, color2, angle);
            } else {
                // Kontrola dělení nulou pro směrnici
                if (y2 - y1 != 0) {
                    double k3 = (double) (x2 - x1) / (y2 - y1);
                    double q3 = x1 - (k3 * y1);
                    for (int y = y1; y <= y2; y++) {
                        int x = (int) (k3 * y + q3);

                        if (color2 == null) {
                            raster.setPixel(x, y, color1.getRGB());
                        } else {
                            // Interpolace barev
                            int r = (int) (color1.getRed()
                                    + (color2.getRed() - color1.getRed()) * (y - y1) / (y2 - y1));
                            int g = (int) (color1.getGreen()
                                    + (color2.getGreen() - color1.getGreen()) * (y - y1) / (y2 - y1));
                            int b = (int) (color1.getBlue()
                                    + (color2.getBlue() - color1.getBlue()) * (y - y1) / (y2 - y1));

                            raster.setPixel(x, y, new Color(r, g, b).getRGB());
                        }
                    }
                } else {
                    // Horizontální čára - y1 == y2
                    int startX = Math.min(x1, x2);
                    int endX = Math.max(x1, x2);
                    for (int x = startX; x <= endX; x++) {
                        if (color2 == null) {
                            raster.setPixel(x, y1, color1.getRGB());
                        } else {
                            // Interpolace podle x
                            int r, g, b;
                            if (x2 - x1 != 0) {
                                r = (int) (color1.getRed()
                                        + (color2.getRed() - color1.getRed()) * (x - x1) / (x2 - x1));
                                g = (int) (color1.getGreen()
                                        + (color2.getGreen() - color1.getGreen()) * (x - x1) / (x2 - x1));
                                b = (int) (color1.getBlue()
                                        + (color2.getBlue() - color1.getBlue()) * (x - x1) / (x2 - x1));
                            } else {
                                r = color1.getRed();
                                g = color1.getGreen();
                                b = color1.getBlue();
                            }
                            raster.setPixel(x, y1, new Color(r, g, b).getRGB());
                        }
                    }
                }
            }
        }
    }
}
