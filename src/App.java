import controller.Controller2D;
import view.Window;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Window window = new Window(900, 600);
            new Controller2D(window.getPanel(), window.getStatusLabel());
            // new Controller3D(window.getPanel());
            window.setVisible(true); // zobrazit okno
        });
    }
}
