package model.rasterops.renderer;

import model.objectdata.Line;
import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Mesh;
import model.rasterops.LineRasterizer;
import transforms.Point3D;
import transforms.Vec3D;
import view.Panel;

import java.awt.*;


public class Renderer3D {

    private LineRasterizer liner;
    private Panel panel;

    public Renderer3D(LineRasterizer liner, Panel panel) {
        this.liner = liner;
        this.panel = panel;
    }

    public void render(Mesh mesh) {
        for (int i = 0; i < mesh.getIB().size(); i += 2) {
            int index1 = mesh.getIB().get(i);
            int index2 = mesh.getIB().get(i + 1);

            Point3D a = mesh.getVB().get(index1);
            Point3D b = mesh.getVB().get(index2);

            if (mesh instanceof Arrow) {
                Vec3D aToWindow = transformToWindow(new Vec3D(a));
                Vec3D bToWindow = transformToWindow(new Vec3D(b));

                Line line = new Line(
                        (int) Math.round(aToWindow.getX()),
                        (int) Math.round(aToWindow.getY()),
                        (int) Math.round(bToWindow.getX()),
                        (int) Math.round(bToWindow.getY()), Color.RED
                );
                liner.rasterize(line, false);
            } else {
                Line line = new Line(
                        (int) Math.round(a.getX()),
                        (int) Math.round(a.getY()),
                        (int) Math.round(b.getX()),
                        (int) Math.round(b.getY()), Color.RED
                );
                liner.rasterize(line, false);
            }

        }
    }

    private Vec3D transformToWindow(Vec3D p) {
        // TODO PREZENTACE f - SLIDE 105
        return new Vec3D();
    }
}
