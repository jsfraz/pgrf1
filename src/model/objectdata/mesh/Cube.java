package model.objectdata.mesh;

import transforms.Point3D;

/**
 *
 * @author KŠ
 * 18.11.2025 15:57
 */

public class Cube extends Mesh {

    public Cube() {
        // 8 vrcholů krychle
        // Spodní strana (z = -0.5)
        vertexBuffer.add(new Point3D(-0.5, -0.5, -0.5)); // 0
        vertexBuffer.add(new Point3D( 0.5, -0.5, -0.5)); // 1
        vertexBuffer.add(new Point3D( 0.5,  0.5, -0.5)); // 2
        vertexBuffer.add(new Point3D(-0.5,  0.5, -0.5)); // 3
        
        // Horní strana (z = 0.5)
        vertexBuffer.add(new Point3D(-0.5, -0.5,  0.5)); // 4
        vertexBuffer.add(new Point3D( 0.5, -0.5,  0.5)); // 5
        vertexBuffer.add(new Point3D( 0.5,  0.5,  0.5)); // 6
        vertexBuffer.add(new Point3D(-0.5,  0.5,  0.5)); // 7

        // 12 hran krychle
        // Spodní strana
        addIndices(0, 1,
                   1, 2,
                   2, 3,
                   3, 0);
        
        // Horní strana
        addIndices(4, 5,
                   5, 6,
                   6, 7,
                   7, 4);
        
        // Svislé hrany
        addIndices(0, 4,
                   1, 5,
                   2, 6,
                   3, 7);
    }
}
