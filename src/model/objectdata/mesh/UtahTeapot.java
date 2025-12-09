package model.objectdata.mesh;

import transforms.Bicubic;
import transforms.Cubic;
import transforms.Point3D;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UtahTeapot extends Mesh {
    
    private static final int DEFAULT_RESOLUTION = 10; // Výchozí rozlišení
    
    private final int patchResolution;
    
    public UtahTeapot() {
        this(DEFAULT_RESOLUTION);
    }
    
    public UtahTeapot(int resolution) {
        this.patchResolution = Math.max(1, resolution); // Minimálně 1
        List<Point3D> controlPoints = loadControlPoints();
        
        if (controlPoints.isEmpty()) {
            createFallbackShape();
            return;
        }
        
        // Vytvoření Bézierových plátů z kontrolních bodů
        int patchSize = 16; // 4x4 grid kontrolních bodů pro jeden Bézierův plát
        int numPatches = controlPoints.size() / patchSize;
        
        for (int patchIndex = 0; patchIndex < numPatches; patchIndex++) {
            int patchStart = patchIndex * patchSize;
            
            // Získání 16 kontrolních bodů pro tento patch
            Point3D[] patchPoints = new Point3D[16];
            for (int i = 0; i < 16; i++) {
                patchPoints[i] = controlPoints.get(patchStart + i);
            }
            
            // Vytvoření Bicubic Bézierova plátu
            Bicubic bezierPatch = new Bicubic(Cubic.BEZIER, patchPoints);
            
            // Generování bodů na ploše pomocí parametrů u,v
            int startVertex = vertexBuffer.size();
            
            for (int u = 0; u <= patchResolution; u++) {
                for (int v = 0; v <= patchResolution; v++) {
                    double paramU = (double) u / patchResolution;
                    double paramV = (double) v / patchResolution;
                    Point3D point = bezierPatch.compute(paramU, paramV);
                    vertexBuffer.add(point);
                }
            }
            
            // Vytvoření hran mezi generovanými body (síť)
            for (int u = 0; u < patchResolution; u++) {
                for (int v = 0; v < patchResolution; v++) {
                    int idx = startVertex + u * (patchResolution + 1) + v;
                    
                    // Horizontální hrana
                    addIndices(idx, idx + 1);
                    
                    // Vertikální hrana
                    addIndices(idx, idx + (patchResolution + 1));
                }
            }
            
            // Poslední řádek a sloupec
            for (int v = 0; v < patchResolution; v++) {
                int idx = startVertex + patchResolution * (patchResolution + 1) + v;
                addIndices(idx, idx + 1); // Horizontální hrana na posledním řádku
            }
            
            for (int u = 0; u < patchResolution; u++) {
                int idx = startVertex + u * (patchResolution + 1) + patchResolution;
                addIndices(idx, idx + (patchResolution + 1)); // Vertikální hrana na posledním sloupci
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
