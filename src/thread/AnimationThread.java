package thread;

import enums.AxisMode;
import enums.DirectionMode;
import model.objectdata.mesh.Mesh;
import transforms.Mat4;
import transforms.Mat4RotX;
import transforms.Mat4RotY;
import transforms.Mat4RotZ;
import transforms.Mat4Transl;
import transforms.Vec3D;

public class AnimationThread extends Thread {

    private boolean running;
    private Mesh mesh;
    private AxisMode axisMode;
    private DirectionMode directionMode;
    private double uhel;
    private RenderMethod renderMethod;

    public AnimationThread(Mesh mesh, AxisMode axisMode, DirectionMode directionMode, double uhel, RenderMethod renderMethod) {
        this.running = false;
        this.mesh = mesh;
        this.axisMode = axisMode;
        this.directionMode = directionMode;
        this.uhel = uhel;
        this.renderMethod = renderMethod;
    }

    public void run() {
        running = true;
        while (running) {
            // Rotace
            double uhelSmer = uhel;
            if (directionMode == DirectionMode.Minus) {
                uhelSmer = -uhelSmer;
            }
            Mat4 maticeRotace = switch (axisMode) {
                case X -> new Mat4RotX(Math.toRadians(uhelSmer));
                case Y -> new Mat4RotY(Math.toRadians(uhelSmer));
                case Z -> new Mat4RotZ(Math.toRadians(uhelSmer));
            };
            Mat4 currentMat = mesh.getModelMat();

            // Extrakce aktuální pozice z transformační matice
            Vec3D position = new Vec3D(
                    currentMat.get(0, 3),
                    currentMat.get(1, 3),
                    currentMat.get(2, 3));

            // Odstranění translace, aplikace rotace a vrácení translace
            Mat4 translToOrigin = new Mat4Transl(-position.getX(), -position.getY(), -position.getZ());
            Mat4 translBack = new Mat4Transl(position.getX(), position.getY(), position.getZ());

            mesh.setModelMat(translBack.mul(maticeRotace).mul(translToOrigin).mul(currentMat));

            renderMethod.execute();
            try {
                Thread.sleep(5); // Pauza mezi kroky animace
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void stopRunning() {
        running = false;
    }

    public void setMesh(Mesh mesh) {
        this.mesh = mesh;
    }

    public void setAxisMode(AxisMode axisMode) {
        this.axisMode = axisMode;
    }

    public void setDirectionMode(DirectionMode directionMode) {
        this.directionMode = directionMode;
    }
}
