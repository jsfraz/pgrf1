package model.objectdata.mesh;

import transforms.Point3D;

/**
 * Kužel - základna v rovině z = -0.5, špička v bodě (0, 0, 0.5)
 */
public class Cone extends Mesh {

    public Cone() {
        int segments = 20; // počet segmentů pro kruhovou základnu
        double radius = 0.5;
        double height = 1.0;
        
        // Špička kužele
        vertexBuffer.add(new Point3D(0, 0, height / 2)); // 0
        
        // Střed základny
        vertexBuffer.add(new Point3D(0, 0, -height / 2)); // 1
        
        // Body na obvodu základny
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            vertexBuffer.add(new Point3D(x, y, -height / 2)); // 2 až segments+1
        }
        
        // Hrany od špičky k obvodu základny
        for (int i = 0; i < segments; i++) {
            addIndices(0, i + 2); // od špičky k bodu na obvodu
        }
        
        // Hrany základny (kruh)
        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            addIndices(i + 2, next + 2); // spojení bodů na obvodu
        }
        
        // Paprsky od středu základny k obvodu
        for (int i = 0; i < segments; i++) {
            addIndices(1, i + 2); // od středu k obvodu
        }
    }
}
