package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import network.GameStateDTO;
import player.Player;
import enums.GameState;

public class BoardUI extends JFrame {
    private JPanel boardPanel;
    private JPanel[] spacePanels;
    private JButton startBtn;
    private JButton rollBtn;
    private JTextArea logArea;
    private network.MessageSender sender;
    private boolean isServer;

    public BoardUI(network.MessageSender sender, boolean isServer) {
        this.sender = sender;
        this.isServer = isServer;

        UIManager.put("OptionPane.buttonFont", new Font("Arial", Font.BOLD, 24));
        UIManager.put("OptionPane.minimumSize", new Dimension(400, 200));

        setTitle(isServer ? "Monopoly - SERVER" : "Monopoly - CLIENT");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initBoard();
        initSidePanel();
    }

    private void initBoard() {
        boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(11, 11));
        spacePanels = new JPanel[40];

        // Fill grid
        JPanel[][] grid = new JPanel[11][11];
        for (int i = 0; i < 11; i++) {
            for (int j = 0; j < 11; j++) {
                grid[i][j] = new JPanel(new FlowLayout());
                grid[i][j].setBorder(BorderFactory.createLineBorder(Color.BLACK));
                grid[i][j].setBackground(Color.WHITE);
                
                // Hide inner spaces to make it a hollow square
                if (i > 0 && i < 10 && j > 0 && j < 10) {
                    grid[i][j].setVisible(false);
                }
                boardPanel.add(grid[i][j]);
            }
        }

        // Map the 40 space panels clockwise starting from bottom-right (standard layout)
        int index = 0;
        for (int i = 10; i >= 0; i--) spacePanels[index++] = grid[10][i]; // Bottom row
        for (int i = 9; i >= 1; i--) spacePanels[index++] = grid[i][0];   // Left column
        for (int i = 0; i <= 10; i++) spacePanels[index++] = grid[0][i];  // Top row
        for (int i = 1; i <= 9; i++) spacePanels[index++] = grid[i][10];  // Right column

        add(boardPanel, BorderLayout.CENTER);
    }

    private void initSidePanel() {
        JPanel sidePanel = new JPanel(new BorderLayout());
        sidePanel.setPreferredSize(new Dimension(350, 800)); // Made right side much wider

        JPanel controlPanel = new JPanel(new GridLayout(2, 1));
        startBtn = new JButton("Start Game");
        startBtn.setFont(new Font("Arial", Font.BOLD, 20));
        startBtn.setEnabled(false); // Disabled by default until 2 players join
        startBtn.addActionListener(e -> sender.sendStart());
        
        rollBtn = new JButton("Roll Dice");
        rollBtn.setFont(new Font("Arial", Font.BOLD, 20));
        rollBtn.setEnabled(false);
        rollBtn.addActionListener(e -> sender.sendRoll());

        if (isServer) {
            rollBtn.setVisible(false);
        } else {
            startBtn.setVisible(false);
        }

        controlPanel.add(startBtn);
        controlPanel.add(rollBtn);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Arial", Font.PLAIN, 16));
        sidePanel.add(controlPanel, BorderLayout.NORTH);
        sidePanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        add(sidePanel, BorderLayout.EAST);
    }

    public void updateLobby(List<Player> players) {
        logArea.setText("Lobby:\n");
        for (Player p : players) {
            logArea.append("- " + p.getName() + " (Color: " + new Color(p.getColorRGB()) + ")\n");
        }
        if (isServer) {
            startBtn.setEnabled(players.size() >= 2);
        }
    }

    public void updateGameState(GameStateDTO dto, int myPlayerIndex) {
        if (isServer) {
            startBtn.setEnabled(dto.state == GameState.WAITING && dto.players.size() >= 2);
        } else {
            // only enable roll button if it's the player's turn and the game is ongoing
            boolean isMyTurn = (dto.currentPlayerIndex == myPlayerIndex);
            rollBtn.setEnabled(dto.state == GameState.ONGOING && isMyTurn);
            
            if (dto.state == GameState.ONGOING) {
                if (isMyTurn) {
                    rollBtn.setText("Roll Dice (YOUR TURN)");
                    rollBtn.setBackground(Color.GREEN);
                } else {
                    rollBtn.setText("Waiting for turn...");
                    rollBtn.setBackground(null);
                }
            }
        }
        
        // Reset colors
        for (JPanel panel : spacePanels) {
            panel.setBackground(Color.WHITE);
            panel.removeAll();
        }

        // add each players color to the space they are on
        for (Player p : dto.players) {
            if (p.getPosition() >= 0 && p.getPosition() < 40) {
                JPanel token = new JPanel();
                token.setBackground(new Color(p.getColorRGB()));
                token.setPreferredSize(new Dimension(30, 30));
                token.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
                spacePanels[p.getPosition()].add(token);
            }
        }
        
        for (JPanel panel : spacePanels) {
            panel.revalidate();
            panel.repaint();
        }
        
        repaint();
    }
    
    public void showAlert(String msg) {
        logArea.append(msg + "\n");
        
        JLabel label = new JLabel("<html><div style='text-align: center; margin: 30px; font-size: 24px; font-weight: bold;'>" + msg.replace("\n", "<br>") + "</div></html>");
        JOptionPane.showMessageDialog(this, label, "Alert", JOptionPane.INFORMATION_MESSAGE);
    }
}
