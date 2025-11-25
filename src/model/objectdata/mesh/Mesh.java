package model.objectdata.mesh;

import transforms.Point3D;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author KŠ
 * 18.11.2025 15:52
 */

public abstract class Mesh {

    // Prezentace F -> Slide 6
    // seznam vertexu
    List<Point3D> vertexBuffer = new ArrayList<>();
    // seznam hran
    List<Integer> indexBuffer = new ArrayList<>();
    // color
    // isSelected

    protected void addIndices(Integer... indices) {
        indexBuffer.addAll(Arrays.asList(indices));
    }

    public List<Point3D> getVB() {
        return vertexBuffer;
    }

    public List<Integer> getIB() {
        return indexBuffer;
    }
}
