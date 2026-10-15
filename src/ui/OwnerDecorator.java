package ui;

import javax.swing.*;
import java.awt.*;

public class OwnerDecorator extends SpaceDecorator {
    private int price;
    private Color ownerColor;

    public OwnerDecorator(ISpaceView wrappedSpace, int price, Color ownerColor) {
        super(wrappedSpace);
        this.price = price;
        this.ownerColor = ownerColor;
    }

    @Override
    public void render(JPanel panel) {
        super.render(panel);

        JLabel bottomLabel = new JLabel("$" + price, SwingConstants.CENTER);
        bottomLabel.setFont(new Font("SansSerif", Font.BOLD, 9));
        bottomLabel.setPreferredSize(new Dimension(80, 14));

        if (ownerColor != null) {
            bottomLabel.setOpaque(true);
            bottomLabel.setBackground(ownerColor);
            bottomLabel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.BLACK));
        } else {
            bottomLabel.setOpaque(false);
            bottomLabel.setBorder(null);
        }

        panel.add(bottomLabel, BorderLayout.SOUTH);
    }
}