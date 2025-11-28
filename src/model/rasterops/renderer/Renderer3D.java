package model.rasterops.renderer;

import model.objectdata.Line;
import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Mesh;
import model.objectdata.mesh.Triangle;
import model.rasterops.LineRasterizer;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;
import view.Panel;

import java.awt.*;


public class Renderer3D {

    private LineRasterizer liner;
    private Panel panel;

    private Mat4 proj, view;

    public Renderer3D(LineRasterizer liner, Panel panel) {
        this.liner = liner;
        this.panel = panel;
    }

    public void render(Mesh mesh) {

        // DODRZET MVP PORADI!!!
        Mat4 mvp = new Mat4(mesh.getModelMat()).mul(view).mul(proj);

        for (int i = 0; i < mesh.getIB().size(); i += 2) {
            int index1 = mesh.getIB().get(i);
            int index2 = mesh.getIB().get(i + 1);

            Point3D a = mesh.getVB().get(index1);
            Point3D b = mesh.getVB().get(index2);

            if (mesh instanceof Triangle) { // pro DC objekty

                Line line = new Line(
                        (int) Math.round(a.getX()),
                        (int) Math.round(a.getY()),
                        (int) Math.round(b.getX()),
                        (int) Math.round(b.getY())
                );

                // liner.setColor(Color.RED);
                liner.rasterize(line);
            }
            else { // pro všechny objekty v NDC

                a = a.mul(mvp);
                b = b.mul(mvp);

                // test(a, b);

                // 4. krok pipeline: ořezání
                // Prezentace F -> Slide 88
                if (isInView(a, b)) {

                    // 5. krok pipeline: dehomogenizace
                    // prezentace F -> Slide 94
                    Vec3D aDehomog = a.dehomog().orElse(new Vec3D(0, 0, 0));
                    Vec3D bDehomog = b.dehomog().orElse(new Vec3D(0, 0, 0));

                    // 6. krok pipeline: transformace do souřadnic okna
                    Vec3D aToWindow = transformToWindow(aDehomog);
                    Vec3D bToWindow = transformToWindow(bDehomog);

                    Line line = new Line(
                            (int) Math.round(aToWindow.getX()),
                            (int) Math.round(aToWindow.getY()),
                            (int) Math.round(bToWindow.getX()),
                            (int) Math.round(bToWindow.getY())
                    );
                    // liner.setColor(Color.WHITE);
                    liner.rasterize(line);

                }
            }

        }
    }

    private Vec3D transformToWindow(Vec3D p) {
        // Transformace z NDC do souřadnic okna (prezentace F - slide 105)
        
        // 1. Změna orientace y osy (zrcadlení podle osy x)
        Vec3D result = p.mul(new Vec3D(1, -1, 1));
        
        // 2. Posun z rozsahu [-1,1] do [0,2]
        result = result.add(new Vec3D(1, 1, 0));
        
        // 3. Škálování na rozměry okna
        int w = panel.getWidth();
        int h = panel.getHeight();
        result = result.mul(new Vec3D((w - 1) / 2.0, (h - 1) / 2.0, 1));
        
        return result;
    }

    private boolean isInView(Point3D a, Point3D b) {
        // Kontrola, zda jsou body viditelné v clip space (Prezentace F -> Slide 88)
        // Body musí být uvnitř viewing frustum: -w <= x,y,z <= w
        
        // Zjednodušená kontrola - alespoň jeden bod musí být viditelný
        boolean aVisible = (a.getX() >= -a.getW() && a.getX() <= a.getW() &&
                           a.getY() >= -a.getW() && a.getY() <= a.getW() &&
                           a.getZ() >= 0 && a.getZ() <= a.getW());
        
        boolean bVisible = (b.getX() >= -b.getW() && b.getX() <= b.getW() &&
                           b.getY() >= -b.getW() && b.getY() <= b.getW() &&
                           b.getZ() >= 0 && b.getZ() <= b.getW());
        
        // Pokud je alespoň jeden bod viditelný, vykreslíme linii
        // (ideálně by se měla provést přesnější clipování)
        return aVisible || bVisible;
    }

    private void test(Point3D a, Point3D b) {
        boolean tooLeft = (a.getX() < -a.getW());
        boolean tooRight = (a.getX() > a.getW());
        boolean tooUp = (a.getY() > a.getW());
        boolean tooDown = (a.getY() < -a.getW());
        boolean tooBehind = (a.getZ() < 0);
        boolean tooFar = (a.getZ() > a.getW());

        System.out.println("--- FOR POINT A ---");
        System.out.println("Too left? " + tooLeft + ". A.x is: " + a.getX() + ", should be >= -A.w: " + (-a.getW()));
        System.out.println("Too right? " + tooRight + ". A.x is: " + a.getX() + ", should be <= A.w: " + a.getW());
        System.out.println("Too down? " + tooDown + ". A.y is: " + a.getY() + ", should be >= A.w: " + -a.getW());
        System.out.println("Too up? " + tooUp + ". A.y is: " + a.getY() + ", should be <= A.w: " + a.getW());
        System.out.println("Too behind? " + tooBehind + ". A.z is: " + a.getZ() + ", should be >= 0");
        System.out.println("Too far? " + tooFar + ". A.z is: " + a.getZ() + ", should be <= A.w: " + a.getW());

        tooLeft = (b.getX() < -b.getW());
        tooRight = (b.getX() > b.getW());
        tooUp = (b.getY() > b.getW());
        tooDown = (b.getY() < -b.getW());
        tooBehind = (b.getZ() > b.getW());
        tooFar = (b.getZ() < 0);

        System.out.println("--- FOR POINT B ---");
        System.out.println("Too left? " + tooLeft + ". B.x is: " + b.getX() + ", should be >= -A.w: " + (-b.getW()));
        System.out.println("Too right? " + tooRight + ". B.x is: " + b.getX() + ", should be <= A.w: " + b.getW());
        System.out.println("Too down? " + tooDown + ". B.y is: " + b.getY() + ", should be >= A.w: " + (-b.getW()));
        System.out.println("Too up? " + tooUp + ". B.y is: " + b.getY() + ", should be <= A.w: " + b.getW());
        System.out.println("Too behind? " + tooBehind + ". B.z is: " + b.getZ() + ", should be >= 0");
        System.out.println("Too far? " + tooFar + ". B.z is: " + b.getZ() + ", should be <= A.w: " + b.getW());

        System.out.println("=====================");
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

}
