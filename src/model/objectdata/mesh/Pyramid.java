package model.objectdata.mesh;

import transforms.Point3D;

/**
 * Čtyřboká pyramida se čtvercovou základnou
 */
public class Pyramid extends Mesh {

    public Pyramid() {
        // Špička pyramidy
        vertexBuffer.add(new Point3D(0, 0, 0.5)); // 0
        
        // Čtvercová základna (z = -0.5)
        vertexBuffer.add(new Point3D(-0.5, -0.5, -0.5)); // 1
        vertexBuffer.add(new Point3D( 0.5, -0.5, -0.5)); // 2
        vertexBuffer.add(new Point3D( 0.5,  0.5, -0.5)); // 3
        vertexBuffer.add(new Point3D(-0.5,  0.5, -0.5)); // 4
        
        // Hrany od špičky ke rohům základny
        addIndices(0, 1,
                   0, 2,
                   0, 3,
                   0, 4);
        
        // Hrany základny (čtverec)
        addIndices(1, 2,
                   2, 3,
                   3, 4,
                   4, 1);
    }
}
