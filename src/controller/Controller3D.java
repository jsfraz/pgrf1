package controller;

import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Axis;
import model.objectdata.mesh.Mesh;
import model.objectdata.mesh.Triangle;
import model.rasterops.LineRasterizer;
import model.rasterops.LineRasterizerTrivial;
import model.rasterops.renderer.Renderer3D;
import transforms.*;
import view.Panel;

import java.awt.Color;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;

public class Controller3D implements Controller {

    private final JLabel statusLabel;

    private final Panel panel;
    private Renderer3D renderer3D;
    private LineRasterizer lineRasterizer;

    // Objekty scény
    private List<Mesh> meshes = new ArrayList<>();
    private int selectedMeshIndex = 0;

    private double uhel = 90.d;
    private double posun = 0.1;

    Mat4 maticePosunu, maticeRotace;

    private Mat4 proj; // projekce
    private Camera camera; // pozorovatel

    // Pohyb kamery
    private boolean wPressed = false;
    private boolean aPressed = false;
    private boolean sPressed = false;
    private boolean dPressed = false;

    // Rozhlížení myší
    private int lastMouseX, lastMouseY;
    private boolean mouseDragging = false;

    private static final double MOVE_SPEED = 0.1;
    private static final double MOUSE_SENSITIVITY = 0.003;

    public Controller3D(Panel panel, JLabel statusLabel) {
        this.panel = panel;
        this.statusLabel = statusLabel;

        initObjects();
        initListeners(panel);
        renderScene();
    }

    @Override
    public void initObjects() {
        // Inicializace kamery
        camera = new Camera(new Vec3D(3, 3, 3), Math.PI * 1.25, -1 * (Math.PI / 4), 3, true);
        // Projekční matice
        proj = new Mat4PerspRH(Math.toRadians(90), (double) panel.getHeight() / panel.getWidth(), 0.1, 100);

        // Inicializace rasterizeru a rendereru
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        renderer3D = new Renderer3D(lineRasterizer, panel);

        // Pohled matice
        renderer3D.setView(camera.getViewMatrix());
        renderer3D.setProj(proj);

        // Vytvoření 3D objektů
        meshes.addAll(List.of(
                new Triangle(),
                new Arrow()));
        updateStatusLabel();
    }

    @Override
    public void initListeners(Panel panel) {

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Vymazat plátno
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    // zatim reset vsech transformaci
                    for (Mesh mesh : meshes) {
                        mesh.setModelMat(new Mat4Identity());
                    }
                }
                // Cyklení objektů
                if (e.getKeyCode() == KeyEvent.VK_X) {
                    selectedMeshIndex = (selectedMeshIndex + 1) % meshes.size();
                    updateStatusLabel();
                }
                // Aktualizace transformací objektů
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    maticeRotace = new Mat4RotZ(Math.toRadians(uhel));
                    Mesh mesh = meshes.get(selectedMeshIndex);
                    mesh.setModelMat(mesh.getModelMat().mul(maticeRotace));
                }
                if (e.getKeyCode() == KeyEvent.VK_T) {
                    maticePosunu = new Mat4Transl(posun, 0, 0);
                    Mesh mesh = meshes.get(selectedMeshIndex);
                    mesh.setModelMat(mesh.getModelMat().mul(maticePosunu));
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
        renderer3D.render(new Axis(), null);
        for (Mesh mesh : meshes) {
            boolean isSelected = (mesh == meshes.get(selectedMeshIndex));
            renderer3D.render(mesh, !isSelected ? Color.RED : new Color(0, 255, 255));
        }

        panel.repaint();
    }

    private void hardClear() {
        panel.clear();

        // TODO
    }

    // Aktualizace status labelu
    private void updateStatusLabel() {
        String selectedObject = meshes.get(selectedMeshIndex).getClass().getSimpleName();
        statusLabel.setText(String.format(
                "<html>Smazat <span style='color: gray;'>(C)</span> | Objekt: <b style='color: #0000ff;'>%s</b> <span style='color: gray;'>(X)</span></html>",
                selectedObject));
    }
}
