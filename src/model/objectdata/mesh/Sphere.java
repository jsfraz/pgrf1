package model.objectdata.mesh;

import transforms.Point3D;

/**
 * Koule vytvořená pomocí sférických souřadnic
 */
public class Sphere extends Mesh {

    public Sphere() {
        int stacks = 10; // počet vrstev (zeměpisné šířky)
        int slices = 20; // počet segmentů (zeměpisné délky)
        double radius = 0.5;
        
        // Vrchní pól
        vertexBuffer.add(new Point3D(0, 0, radius)); // 0
        
        // Vrstvy mezi póly
        for (int i = 1; i < stacks; i++) {
            double phi = Math.PI * i / stacks; // úhel od severního pólu
            double z = radius * Math.cos(phi);
            double radiusAtZ = radius * Math.sin(phi);
            
            for (int j = 0; j < slices; j++) {
                double theta = 2 * Math.PI * j / slices; // úhel kolem osy Z
                double x = radiusAtZ * Math.cos(theta);
                double y = radiusAtZ * Math.sin(theta);
                vertexBuffer.add(new Point3D(x, y, z));
            }
        }
        
        // Spodní pól
        int southPoleIndex = vertexBuffer.size();
        vertexBuffer.add(new Point3D(0, 0, -radius));
        
        // Hrany od severního pólu k první vrstvě
        for (int j = 0; j < slices; j++) {
            addIndices(0, 1 + j);
        }
        
        // Hrany mezi vrstvami
        for (int i = 0; i < stacks - 2; i++) {
            for (int j = 0; j < slices; j++) {
                int current = 1 + i * slices + j;
                int next = 1 + i * slices + (j + 1) % slices;
                int below = 1 + (i + 1) * slices + j;
                
                addIndices(current, next);  // horizontální hrana
                addIndices(current, below); // vertikální hrana
            }
        }
        
        // Hrany od poslední vrstvy k jižnímu pólu
        int lastLayerStart = 1 + (stacks - 2) * slices;
        for (int j = 0; j < slices; j++) {
            int current = lastLayerStart + j;
            int next = lastLayerStart + (j + 1) % slices;
            addIndices(current, next);        // horizontální hrana
            addIndices(current, southPoleIndex); // k jižnímu pólu
        }
    }
}
