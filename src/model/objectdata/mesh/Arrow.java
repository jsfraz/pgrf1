package model.objectdata.mesh;

import transforms.Point3D;

/**
 *
 * @author KŠ
 * 18.11.2025 15:57
 */

public class Arrow extends Mesh {

    public Arrow() {

            // NDC
        vertexBuffer.add(new Point3D(0,0,0));      // 0
        vertexBuffer.add(new Point3D(0.8,0,0));    // 1
        vertexBuffer.add(new Point3D(0.8,-0.5,0)); // 2
        vertexBuffer.add(new Point3D(0.95,0,0));   // 4
        vertexBuffer.add(new Point3D(0.8,0.5,0));  // 3

        addIndices(
                0, 1,
                1, 2,
                2, 3,
                3, 4,
                1, 4
        );



    }

}