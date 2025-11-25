package model.objectdata.mesh;

import model.objectdata.Line;
import transforms.Mat4;
import transforms.Mat4Identity;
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
    Mat4 modelMat = new Mat4Identity();

    protected void addIndices(Integer... indices) {
        indexBuffer.addAll(Arrays.asList(indices));
    }

    public List<Point3D> getVB() {
        return vertexBuffer;
    }

    public List<Integer> getIB() {
        return indexBuffer;
    }

    public Mat4 getModelMat() {
        return modelMat;
    }

    public void setModelMat(Mat4 modelMat) {
        this.modelMat = modelMat;
    }
}
