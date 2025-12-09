package controller;

import model.objectdata.mesh.Axis;
import model.objectdata.mesh.BezierCurve;
import model.objectdata.mesh.Cone;
import model.objectdata.mesh.CoonsCurve;
import model.objectdata.mesh.Cube;
import model.objectdata.mesh.FergusonCurve;
import model.objectdata.mesh.Mesh;
import model.objectdata.mesh.Pyramid;
import model.objectdata.mesh.Sphere;
import model.objectdata.mesh.UtahTeapot;
import model.rasterops.LineRasterizer;
import model.rasterops.LineRasterizerTrivial;
import model.rasterops.renderer.Renderer3D;
import thread.AnimationThread;
import thread.RenderMethod;
import transforms.*;
import view.NumberInputDialog;
import view.Panel;

import java.awt.Color;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;

import enums.AxisMode;
import enums.DirectionMode;

public class Controller3D implements Controller {

    private final JLabel statusLabel;

    private final Panel panel;
    private Renderer3D renderer3D;
    private LineRasterizer lineRasterizer;

    // Objekty scény
    private List<Mesh> meshes = new ArrayList<>();
    private int selectedMeshIndex = 0;
    // Aktuální osa
    private AxisMode axisMode = AxisMode.X;
    // Směr transformace
    private DirectionMode directionMode = DirectionMode.Plus;

    private double uhel = 1;
    private double posun = 0.1;
    private double meritko = 1.1;

    Mat4 maticePosunu, maticeRotace, maticeScale;

    private Mat4 proj; // projekce
    private Mat4 projPerspective; // Perspektivní projekce
    private Mat4 projOrthogonal; // Ortogonální projekce
    private boolean isPerspective = true; // Typ projekce
    private Camera camera; // pozorovatel

    // Pohyb kamery
    private boolean wPressed = false;
    private boolean aPressed = false;
    private boolean sPressed = false;
    private boolean dPressed = false;

    // Rozhlížení myší
    private int lastMouseX, lastMouseY;
    private boolean mouseDragging = false;

    // Animace
    private boolean animationEnabled = false;

    private static final double MOVE_SPEED = 0.1;
    private static final double MOUSE_SENSITIVITY = 0.003;

    private AnimationThread animationThread;

    public Controller3D(Panel panel, JLabel statusLabel) {
        this.panel = panel;
        this.statusLabel = statusLabel;

        initObjects();
        initListeners(panel);
        renderScene();

        this.animationThread = new AnimationThread(
                meshes.get(selectedMeshIndex),
                axisMode,
                directionMode,
                uhel,
                new RenderMethod() {
                    @Override
                    public void execute() {
                        renderScene();
                    }
                });
    }

    @Override
    public void initObjects() {
        int curveAccuracy = 10;
        NumberInputDialog dialog = new NumberInputDialog(1, 50, curveAccuracy, "Vyberte přesnost křivek",
                panel.getParentFrame());
        if (dialog.isConfirmed()) {
            curveAccuracy = dialog.getSelectedValue();
        }

        // Inicializace kamery
        camera = new Camera(new Vec3D(6, 6, 6), Math.PI * 1.25, -1 * (Math.PI / 4), 3, true);
        // Projekční matice
        projPerspective = new Mat4PerspRH(Math.toRadians(90), (double) panel.getHeight() / panel.getWidth(), 0.1, 100);
        projOrthogonal = new Mat4OrthoRH(5, 5, 0.1, 100);
        proj = projPerspective;

        // Inicializace rasterizeru a rendereru
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        renderer3D = new Renderer3D(lineRasterizer, panel);

        // Pohled matice
        renderer3D.setView(camera.getViewMatrix());
        renderer3D.setProj(proj);

        // Vytvoření 3D objektů
        meshes.clear();
        meshes.addAll(List.of(
                new Cube(),
                new Pyramid(),
                new Cone(),
                new Sphere(),
                new FergusonCurve(),
                new CoonsCurve(),
                new BezierCurve(),
                new UtahTeapot(curveAccuracy)));

        // Rozmístění objektů do kříže (+X, -X, +Y, -Y)
        // Maximálně 2 objekty na jednu stranu, vzdálenost mezi objekty
        double spacing = 4; // Odstup mezi objekty
        int objectsPerArm = 2; // Maximálně 2 objekty na jednu stranu

        for (int i = 0; i < meshes.size(); i++) {
            Mesh mesh = meshes.get(i);
            double x = 0, y = 0;

            if (i < objectsPerArm) {
                // +X osa (první 2 objekty)
                x = (i + 1) * spacing;
            } else if (i < objectsPerArm * 2) {
                // -X osa (objekty 2-3)
                x = -(i - objectsPerArm + 1) * spacing;
            } else if (i < objectsPerArm * 3) {
                // +Y osa (objekty 4-5)
                y = (i - objectsPerArm * 2 + 1) * spacing;
            } else {
                // -Y osa (zbylé objekty)
                y = -(i - objectsPerArm * 3 + 1) * spacing;
            }

            mesh.setModelMat(new Mat4Transl(x, y, 0));
        }

        updateStatusLabel();
    }

    @Override
    public void initListeners(Panel panel) {

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Reset transformací
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    initObjects();
                }
                // Cyklení objektů
                if (e.getKeyCode() == KeyEvent.VK_X) {
                    selectedMeshIndex = (selectedMeshIndex + 1) % meshes.size();
                    updateStatusLabel();
                    animationThread.setMesh(meshes.get(selectedMeshIndex));
                }
                // Cyklení os
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    axisMode = switch (axisMode) {
                        case X -> AxisMode.Y;
                        case Y -> AxisMode.Z;
                        case Z -> AxisMode.X;
                    };
                    updateStatusLabel();
                    animationThread.setAxisMode(axisMode);
                }
                // Cyklení směru
                if (e.getKeyCode() == KeyEvent.VK_V) {
                    directionMode = switch (directionMode) {
                        case Plus -> DirectionMode.Minus;
                        case Minus -> DirectionMode.Plus;
                    };
                    updateStatusLabel();
                    animationThread.setDirectionMode(directionMode);
                }
                // Přepínání projekce
                if (e.getKeyCode() == KeyEvent.VK_P) {
                    isPerspective = !isPerspective;
                    proj = isPerspective ? projPerspective : projOrthogonal;
                    renderer3D.setProj(proj);
                    updateStatusLabel();
                }
                // Rotace
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    double uhelSmer = uhel;
                    if (directionMode == DirectionMode.Minus) {
                        uhelSmer = -uhelSmer;
                    }
                    maticeRotace = switch (axisMode) {
                        case X -> new Mat4RotX(Math.toRadians(uhelSmer));
                        case Y -> new Mat4RotY(Math.toRadians(uhelSmer));
                        case Z -> new Mat4RotZ(Math.toRadians(uhelSmer));
                    };
                    Mesh mesh = meshes.get(selectedMeshIndex);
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
                }
                // Translace
                if (e.getKeyCode() == KeyEvent.VK_T) {
                    double posunSmer = posun;
                    if (directionMode == DirectionMode.Minus) {
                        posunSmer = -posunSmer;
                    }
                    maticePosunu = switch (axisMode) {
                        case X -> new Mat4Transl(posunSmer, 0, 0);
                        case Y -> new Mat4Transl(0, posunSmer, 0);
                        case Z -> new Mat4Transl(0, 0, posunSmer);
                    };
                    Mesh mesh = meshes.get(selectedMeshIndex);
                    mesh.setModelMat(mesh.getModelMat().mul(maticePosunu));
                }
                // Změna měřítka
                if (e.getKeyCode() == KeyEvent.VK_G) {
                    double meritkoSmer = meritko;
                    if (directionMode == DirectionMode.Minus) {
                        meritkoSmer = 1.0 / meritkoSmer;
                    }
                    Mesh mesh = meshes.get(selectedMeshIndex);
                    Mat4 currentMat = mesh.getModelMat();

                    // Extrakce aktuální pozice z transformační matice
                    Vec3D position = new Vec3D(
                            currentMat.get(0, 3),
                            currentMat.get(1, 3),
                            currentMat.get(2, 3));

                    // Odstranění translace, aplikace škálování a vrácení translace
                    Mat4 translToOrigin = new Mat4Transl(-position.getX(), -position.getY(), -position.getZ());
                    Mat4 translBack = new Mat4Transl(position.getX(), position.getY(), position.getZ());
                    maticeScale = new Mat4Scale(meritkoSmer, meritkoSmer, meritkoSmer);

                    mesh.setModelMat(translBack.mul(maticeScale).mul(translToOrigin).mul(currentMat));
                }
                // Přepínání animace
                if (e.getKeyCode() == KeyEvent.VK_B) {
                    animationEnabled = !animationEnabled;
                    updateStatusLabel();
                    if (animationEnabled) {
                        // Vytvoření nového threadu při každém zapnutí
                        animationThread = new AnimationThread(
                                meshes.get(selectedMeshIndex),
                                axisMode,
                                directionMode,
                                uhel,
                                new RenderMethod() {
                                    @Override
                                    public void execute() {
                                        renderScene();
                                    }
                                });
                        animationThread.start();
                    } else {
                        animationThread.stopRunning();
                    }
                }

                // WASD pohyb kamery
                if (e.getKeyCode() == KeyEvent.VK_W) {
                    wPressed = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_A) {
                    aPressed = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_S) {
                    sPressed = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_D) {
                    dPressed = true;
                }

                updateCamera();
                renderScene();
            }

            @Override
            public void keyReleased(KeyEvent e) {
                // Zastavení pohybu při puštění klávesy
                if (e.getKeyCode() == KeyEvent.VK_W) {
                    wPressed = false;
                }
                if (e.getKeyCode() == KeyEvent.VK_A) {
                    aPressed = false;
                }
                if (e.getKeyCode() == KeyEvent.VK_S) {
                    sPressed = false;
                }
                if (e.getKeyCode() == KeyEvent.VK_D) {
                    dPressed = false;
                }
            }

        });

        // Listener pro rozhlížení myší
        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (mouseDragging) {
                    int dx = e.getX() - lastMouseX;
                    int dy = e.getY() - lastMouseY;

                    // Změna azimuth a zenith podle pohybu myši
                    camera = camera.addAzimuth(dx * MOUSE_SENSITIVITY);
                    camera = camera.addZenith(-dy * MOUSE_SENSITIVITY);

                    // Aktualizace view matice
                    renderer3D.setView(camera.getViewMatrix());

                    renderScene();
                }

                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseDragging = true;
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mouseDragging = false;
            }
        });
    }

    private void updateCamera() {
        if (wPressed) {
            camera = camera.forward(MOVE_SPEED);
        }
        if (sPressed) {
            camera = camera.backward(MOVE_SPEED);
        }
        if (aPressed) {
            camera = camera.left(MOVE_SPEED);
        }
        if (dPressed) {
            camera = camera.right(MOVE_SPEED);
        }

        // Aktualizace view matice
        renderer3D.setView(camera.getViewMatrix());
    }

    private void renderScene() {
        panel.clear();

        // Vykreslení všech meshů
        renderer3D.render(new Axis(), null, true);
        for (Mesh mesh : meshes) {
            boolean isSelected = (mesh == meshes.get(selectedMeshIndex));
            renderer3D.render(mesh, !isSelected ? new Color(0, 255, 255) : new Color(255, 255, 0), false);
        }

        panel.repaint();
    }

    // Aktualizace status labelu
    private void updateStatusLabel() {
        String selectedObject = meshes.get(selectedMeshIndex).getClass().getSimpleName();
        String axisColor = switch (axisMode) {
            case X -> "#ff0000";
            case Y -> "#00ff00";
            case Z -> "#0000ff";
        };
        String projectionType = isPerspective ? "Perspektivní" : "Ortogonální";
        statusLabel.setText(String.format(
                "<html>Reset <span style='color: gray;'>(Esc)</span> | Objekt: <span style='color: #ffff00; background-color: #0000ff; font-weight: bold;'>%s</span> <span style='color: gray;'>(X)</span> | Osa: <b style='color: %s;'>%s</b> <span style='color: gray;'>(C)</span> | Směr: <b style='color: %s;'>%s</b> <span style='color: gray;'>(V)</span> | Rotace <span style='color: gray;'>(R)</span> | Transformace <span style='color: gray;'>(T)</span> | Měřítko <span style='color: gray;'>(G)</span> | Animace: <b><span style='color: %s'>%b</span></b> <span style='color: gray;'>(B)</span> | Projekce: <b>%s</b> <span style='color: gray;'>(P)</span></html>",
                selectedObject, axisColor, axisMode.name(), directionMode == DirectionMode.Plus ? "#00ff00" : "#ff0000",
                directionMode.name(), animationEnabled ? "#00ff00" : "#ff0000", animationEnabled, projectionType));
    }
}
