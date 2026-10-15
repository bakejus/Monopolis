package ui;

import javax.swing.*;
import java.awt.*;

public class HeaderDecorator extends SpaceDecorator {
    private String name;
    private Color bgColor;

    public HeaderDecorator(ISpaceView wrappedSpace, String name, Color bgColor) {
        super(wrappedSpace);
        this.name = name;
        this.bgColor = bgColor;
    }

    @Override
    public void render(JPanel panel) {
        super.render(panel);

        JLabel nameLabel = new JLabel("<html><div style='text-align: center; font-size: 8px;'>" + name + "</div></html>", SwingConstants.CENTER);
        nameLabel.setOpaque(true);
        nameLabel.setBackground(bgColor);
        nameLabel.setPreferredSize(new Dimension(80, 25));
        nameLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.BLACK));

        panel.add(nameLabel, BorderLayout.NORTH);
    }
}