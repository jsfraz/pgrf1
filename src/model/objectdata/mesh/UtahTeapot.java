package model.objectdata.mesh;

import transforms.Point3D;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Utah Teapot - klasický 3D model definovaný pomocí kontrolních bodů
 * Načítá data z textového souboru points.txt
 */
public class UtahTeapot extends Mesh {
    
    public UtahTeapot() {
        List<Point3D> controlPoints = loadControlPoints();
        
        if (controlPoints.isEmpty()) {
            // Pokud se nepodařilo načíst body, vytvoř jednoduchý fallback tvar
            createFallbackShape();
            return;
        }
        
        // Přidání všech kontrolních bodů do vertex bufferu
        vertexBuffer.addAll(controlPoints);
        
        // Vytvoření hran mezi kontrolními body (zjednodušená vizualizace)
        // Každé 4 po sobě jdoucí body tvoří patch
        int patchSize = 16; // 4x4 grid kontrolních bodů pro jeden Bézierův plát
        
        for (int patchStart = 0; patchStart + patchSize <= controlPoints.size(); patchStart += patchSize) {
            // Propojení bodů v gridu 4x4
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 3; col++) {
                    int idx = patchStart + row * 4 + col;
                    // Horizontální hrany
                    addIndices(idx, idx + 1);
                }
            }
            
            for (int col = 0; col < 4; col++) {
                for (int row = 0; row < 3; row++) {
                    int idx = patchStart + row * 4 + col;
                    // Vertikální hrany
                    addIndices(idx, idx + 4);
                }
            }
        }
    }
    
    /**
     * Načte kontrolní body ze souboru points.txt
     */
    private List<Point3D> loadControlPoints() {
        List<Point3D> points = new ArrayList<>();
        
        // Pokus o načtení z resources
        try (InputStream is = getClass().getResourceAsStream("/points.txt")) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                    return readPoints(reader);
                }
            }
        } catch (IOException e) {
            System.err.println("Nepodařilo se načíst ze resources: " + e.getMessage());
        }
        
        // Pokus o načtení z pracovního adresáře
        try (BufferedReader reader = new BufferedReader(new FileReader("points.txt"))) {
            return readPoints(reader);
        } catch (IOException e) {
            System.err.println("Nepodařilo se načíst points.txt: " + e.getMessage());
        }
        
        return points;
    }
    
    /**
     * Načte body z BufferedReader
     */
    private List<Point3D> readPoints(BufferedReader reader) throws IOException {
        List<Point3D> points = new ArrayList<>();
        String line;
        
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
                try {
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    double z = Double.parseDouble(parts[2]);
                    points.add(new Point3D(x, y, z));
                } catch (NumberFormatException e) {
                    System.err.println("Chyba při parsování řádku: " + line);
                }
            }
        }
        
        System.out.println("Načteno " + points.size() + " kontrolních bodů pro Utah Teapot");
        return points;
    }
    
    /**
     * Vytvoří jednoduchý náhradní tvar, pokud se nepodaří načíst soubor
     */
    private void createFallbackShape() {
        // Jednoduchá krychle jako fallback
        vertexBuffer.add(new Point3D(-0.5, -0.5, -0.5));
        vertexBuffer.add(new Point3D( 0.5, -0.5, -0.5));
        vertexBuffer.add(new Point3D( 0.5,  0.5, -0.5));
        vertexBuffer.add(new Point3D(-0.5,  0.5, -0.5));
        vertexBuffer.add(new Point3D(-0.5, -0.5,  0.5));
        vertexBuffer.add(new Point3D( 0.5, -0.5,  0.5));
        vertexBuffer.add(new Point3D( 0.5,  0.5,  0.5));
        vertexBuffer.add(new Point3D(-0.5,  0.5,  0.5));
        
        addIndices(0, 1, 1, 2, 2, 3, 3, 0);
        addIndices(4, 5, 5, 6, 6, 7, 7, 4);
        addIndices(0, 4, 1, 5, 2, 6, 3, 7);
    }
}
