package controller;

import view.Panel;

public class Controller2D implements Controller {

    private final Panel panel;

    public Controller2D(Panel panel) {
        this.panel = panel;

        initObjects();
        initListeners(panel);
    }

    @Override
    public void initObjects() {
        // TODO
    }

    @Override
    public void initListeners(Panel panel) {
        // TODO
    }
}
