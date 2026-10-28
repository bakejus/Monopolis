package ui;

import javax.swing.*;
import java.awt.*;

public class BasicSpaceView implements ISpaceView {
    @Override
    public void render(JPanel panel) {
        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
    }
}