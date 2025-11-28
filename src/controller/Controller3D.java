package controller;

import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Mesh;
import model.objectdata.mesh.Triangle;
import model.rasterops.LineRasterizer;
import model.rasterops.LineRasterizerTrivial;
import model.rasterops.renderer.Renderer3D;
import transforms.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Controller3D implements Controller {

    private final Panel panel;
    private Renderer3D renderer3D;
    private LineRasterizer lineRasterizer;

    private Mesh triangle;
    private Mesh arrow;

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

    public Controller3D(Panel panel) {
        this.panel = panel;

        initObjects();
        initListeners(panel);
        renderScene();
    }

    @Override
    public void initObjects() {
        // Inicializace kamery
        camera = new Camera();
        // Nastavení pozice kamery, azimut 225°, zenit -22.5°, režim třetí osoby, vzdálenost 2
        camera = camera.withPosition(new Vec3D(0, 0, -3))
                .withAzimuth(Math.PI * 1.25)
                .withZenith(Math.PI * -0.125)
                .withFirstPerson(false)
                .withRadius(2);

        // Vytvoření projekční matice (perspektivní projekce) s poměrem stran 3:2, near plane 0.1, far plane 20
        proj = new Mat4PerspRH(3, 2, 0.1, 20);

        // Inicializace rasterizeru a rendereru
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        renderer3D = new Renderer3D(lineRasterizer, panel);

        // Nastavení view matice (pohled kamery)
        renderer3D.setView(camera.getViewMatrix());
        // Nastavení projekční matice
        renderer3D.setProj(proj);

        // Vytvoření 3D objektů
        triangle = new Triangle();
        arrow = new Arrow();
    }

    @Override
    public void initListeners(Panel panel) {

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // na klávesu C vymazat plátno
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    // zatim reset vsech transformaci
                    arrow.setModelMat(new Mat4Identity());
                }
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    maticeRotace = new Mat4RotZ(Math.toRadians(uhel));
                    arrow.setModelMat(arrow.getModelMat().mul(maticeRotace));
                }
                if (e.getKeyCode() == KeyEvent.VK_T) {
                    maticePosunu = new Mat4Transl(posun, 0, 0);
                    arrow.setModelMat(arrow.getModelMat().mul(maticePosunu));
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
        panel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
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
        
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                mouseDragging = true;
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
            
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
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

        renderer3D.render(triangle);
        renderer3D.render(arrow);

        panel.repaint();
    }

    private void hardClear() {
        panel.clear();

        // TODO
    }

}
