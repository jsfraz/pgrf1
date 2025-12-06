package model.objectdata.mesh;

import model.objectdata.Line;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point3D;

import java.awt.Color;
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
    // barvy pro jednotlivé hrany
    List<Color> edgeColors = new ArrayList<>();
    Mat4 modelMat = new Mat4Identity();

    protected void addIndices(Integer... indices) {
        indexBuffer.addAll(Arrays.asList(indices));
    }
    
    protected void addEdgeColor(Color color) {
        edgeColors.add(color);
    }

    public List<Point3D> getVB() {
        return vertexBuffer;
    }

    public List<Integer> getIB() {
        return indexBuffer;
    }
    
    public List<Color> getEdgeColors() {
        return edgeColors;
    }

    public Mat4 getModelMat() {
        return modelMat;
    }

    public void setModelMat(Mat4 modelMat) {
        this.modelMat = modelMat;
    }
}
