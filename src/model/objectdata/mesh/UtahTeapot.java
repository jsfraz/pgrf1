package model.objectdata.mesh;

import transforms.Point3D;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UtahTeapot extends Mesh {
    
    public UtahTeapot() {
        List<Point3D> controlPoints = loadControlPoints();
        
        if (controlPoints.isEmpty()) {
            createFallbackShape();
            return;
        }
        
        // Přidání všech kontrolních bodů do vertex bufferu
        vertexBuffer.addAll(controlPoints);
        
        // Vytvoření hran mezi kontrolními body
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

    private List<Point3D> loadControlPoints() {
        List<Point3D> points = new ArrayList<>();
        
        // Načtení
        try (BufferedReader reader = new BufferedReader(new FileReader("points.txt"))) {
            return readPoints(reader);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        
        return points;
    }
    
    // Načtení bodů z BufferedReaderu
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
        
        return points;
    }
    
    // Náhradní tvar krychle
    private void createFallbackShape() {
        Cube cube = new Cube();
        this.vertexBuffer.addAll(cube.vertexBuffer);
        this.indexBuffer.addAll(cube.indexBuffer);
    }
}
