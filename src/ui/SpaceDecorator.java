package ui;

import javax.swing.JPanel;

public abstract class SpaceDecorator implements ISpaceView {
    protected ISpaceView wrappedSpace;

    public SpaceDecorator(ISpaceView wrappedSpace) {
        this.wrappedSpace = wrappedSpace;
    }

    @Override
    public void render(JPanel panel) {
        wrappedSpace.render(panel); // pirma nupiesia, kas yra viduje
    }
}