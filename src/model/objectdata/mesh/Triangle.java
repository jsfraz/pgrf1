package model.objectdata.mesh;

import transforms.Point3D;

/**
 *
 * @author KŠ
 * 18.11.2025 15:57
 */

public class Triangle extends Mesh {

    public Triangle() {

        // NDC souřadnice (normalizované)
        Point3D p1 = new Point3D(0, 0.5, 0);
        Point3D p2 = new Point3D(0.5, -0.5, 0);
        Point3D p3 = new Point3D(-0.5, -0.5, 0);

        vertexBuffer.add(p1); // 0
        vertexBuffer.add(p2); // 1
        vertexBuffer.add(p3); // 2

        // 0 - 1
        // 1 - 2
        // 2 - 0
        addIndices(0, 1,  // 1. hrana
                   1, 2,  // 2. hrana
                   2, 0); // 3. hrana

    }
}
