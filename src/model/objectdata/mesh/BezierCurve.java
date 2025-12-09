package model.objectdata.mesh;

import transforms.Cubic;
import transforms.Point3D;

public class BezierCurve extends Mesh {
    
    private static final int SEGMENTS = 50; // Počet segmentů
    
    public BezierCurve() {
        // Kontrolní body
        Point3D p1 = new Point3D(-1, -0.5, 0);
        Point3D p2 = new Point3D(-0.5, 1, 0);
        Point3D p3 = new Point3D(0.5, -1, 0);
        Point3D p4 = new Point3D(1, 0.5, 0);
        
        // Kubika
        Cubic bezier = new Cubic(Cubic.BEZIER, p1, p2, p3, p4);
        
        // Generování bodů na křivce
        for (int i = 0; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;
            Point3D point = bezier.compute(t);
            vertexBuffer.add(point);
        }
        
        // Vytvoření indexů pro spojení bodů do úseček
        for (int i = 0; i < SEGMENTS; i++) {
            addIndices(i, i + 1);
        }
    }
}
