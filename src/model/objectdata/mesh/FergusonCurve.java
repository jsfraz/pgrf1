package model.objectdata.mesh;

import transforms.Cubic;
import transforms.Point3D;

public class FergusonCurve extends Mesh {
    
    private static final int SEGMENTS = 50; // Počet segmentů
    
    public FergusonCurve() {
        // Kontrolní body
        // p1, p2 jsou body na křivce
        // p3, p4 jsou tečné vektory v bodech p1 a p2
        Point3D p1 = new Point3D(-1, -1, 0);  // Počáteční bod
        Point3D p4 = new Point3D(1, 1, 0);    // Koncový bod
        Point3D p2 = new Point3D(1, 0, 0);    // Tečný vektor v p1
        Point3D p3 = new Point3D(1, 0, 0);    // Tečný vektor v p4
        
        // Kubika
        Cubic ferguson = new Cubic(Cubic.FERGUSON, p1, p2, p3, p4);
        
        // Generování bodů na křivce
        for (int i = 0; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;
            Point3D point = ferguson.compute(t);
            vertexBuffer.add(point);
        }
        
        // Vytvoření indexů pro spojení bodů do úseček
        for (int i = 0; i < SEGMENTS; i++) {
            addIndices(i, i + 1);
        }
    }
}
