package ui;

import player.Player;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PlayersDecorator extends SpaceDecorator {
    private List<Player> playersOnSpace;

    public PlayersDecorator(ISpaceView wrappedSpace, List<Player> playersOnSpace) {
        super(wrappedSpace);
        this.playersOnSpace = playersOnSpace;
    }

    @Override
    public void render(JPanel panel) {
        super.render(panel);

        // 2x2 tinklas
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 2, 2));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        for (Player p : playersOnSpace) {
            JPanel token = new JPanel();
            token.setBackground(new Color(p.getColorRGB()));
            token.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
            gridPanel.add(token);
        }

        for (int i = playersOnSpace.size(); i < 4; i++) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            gridPanel.add(empty);
        }

        panel.add(gridPanel, BorderLayout.CENTER);
    }
}