package model.objectdata.mesh;

import transforms.Point3D;
import java.awt.Color;

/**
 *
 * @author KŠ
 * 18.11.2025 15:56
 */

public class Axis extends Mesh {

    public Axis() {
        // Osa X (červená)
        vertexBuffer.add(new Point3D(0, 0, 0));  // 0 - střed
        vertexBuffer.add(new Point3D(10, 0, 0));  // 1 - konec osy X
        
        // Osa Y (zelená)
        vertexBuffer.add(new Point3D(0, 0, 0));  // 2 - střed
        vertexBuffer.add(new Point3D(0, 10, 0));  // 3 - konec osy Y
        
        // Osa Z (modrá)
        vertexBuffer.add(new Point3D(0, 0, 0));  // 4 - střed
        vertexBuffer.add(new Point3D(0, 0, 10));  // 5 - konec osy Z
        
        // Indexy pro hrany
        addIndices(
            0, 1,  // osa X
            2, 3,  // osa Y
            4, 5   // osa Z
        );
        
        // Barvy pro osy
        addEdgeColor(Color.RED);    // osa X
        addEdgeColor(Color.GREEN);  // osa Y
        addEdgeColor(Color.BLUE);   // osa Z
    }
}
