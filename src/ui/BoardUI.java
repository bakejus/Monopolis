package ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import network.GameStateDTO;
import player.Player;
import enums.GameState;
import enums.MessageType;
import economy.TradeOffer;

public class BoardUI extends JFrame {
    private JPanel boardPanel;
    private JPanel[] spacePanels;
    private JButton startBtn;
    private JButton rollBtn;
    private JTextArea logArea;
    private JTextArea playerStatsArea; // Naujas laukas žaidėjų statistikai (pinigams)
    private network.MessageSender sender;
    private boolean isServer;
    private boolean isBuyDialogShowing = false;
    private boolean isGameOverShown = false;
    private JDialog activeAlertDialog;
    private javax.swing.Timer alertAutoCloseTimer;
    private GameStateDTO latestState;
    private int myIndex = -1;

    public BoardUI(network.MessageSender sender, boolean isServer) {
        this.sender = sender;
        this.isServer = isServer;

        UIManager.put("OptionPane.buttonFont", UIStyleFactory.getFont("Arial", Font.BOLD, 24).getFont());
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
                grid[i][j] = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 2));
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
        sidePanel.setPreferredSize(new Dimension(350, 800));
        UIStyleFlyweight buttonFont = UIStyleFactory.getFont("Arial", Font.BOLD, 20);

        JPanel controlPanel = new JPanel(new GridLayout(4, 1));
        startBtn = new JButton("Start Game");
        buttonFont.applyTo(startBtn);
        startBtn.setEnabled(false); // Disabled by default until 2 players join
        startBtn.addActionListener(e -> sender.sendStart());

        JButton addBotBtn = new JButton("Add Bot");
        buttonFont.applyTo(addBotBtn);
        addBotBtn.addActionListener(e -> sender.sendAddBot());

        rollBtn = new JButton("Roll Dice");
        buttonFont.applyTo(rollBtn);
        rollBtn.setEnabled(false);
        rollBtn.addActionListener(e -> {
            closeActiveAlert();
            sender.sendRoll();
        });

        if (isServer) {
            rollBtn.setVisible(false);
            controlPanel.add(addBotBtn);

            JButton saveBtn = new JButton("Save Game");
            buttonFont.applyTo(saveBtn);
            saveBtn.addActionListener(e -> {
                String[] options = {"Memory", "JSON file"};
                int choice = JOptionPane.showOptionDialog(this, "Where should the game be saved?", "Save Game",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (choice == 0) {
                    server.GameServer.saveGameToMemory();
                    showAlert("Game saved to memory.");
                } else if (choice == 1) {
                    server.GameLogic.getInstance().saveGame();
                    showAlert("Game successfully saved to gamestate.json!");
                }
            });
            controlPanel.add(saveBtn);

            JButton loadBtn = new JButton("Load Game");
            buttonFont.applyTo(loadBtn);
            loadBtn.addActionListener(e -> {
                if (!server.GameServer.loadGame(server.GameLogic.getInstance())) {
                    showAlert("Nothing to load from memory.");
                }
            });
            controlPanel.add(loadBtn);

            JButton undoBtn = new JButton("Undo");
            buttonFont.applyTo(undoBtn);
            undoBtn.addActionListener(e -> {
                if (!server.GameServer.undoLastAction()) {
                    showAlert("No actions left to undo.");
                }
            });
            controlPanel.add(undoBtn);
        } else {
            startBtn.setVisible(false);
        }

        controlPanel.add(startBtn);
        controlPanel.add(rollBtn);

        if (!isServer) {
            JButton propertiesBtn = new JButton("My Properties");
            buttonFont.applyTo(propertiesBtn);
            propertiesBtn.addActionListener(e -> showPropertiesDialog());
            controlPanel.add(propertiesBtn);

            JButton tradeBtn = new JButton("Trade");
            buttonFont.applyTo(tradeBtn);
            tradeBtn.addActionListener(e -> startTrade());
            controlPanel.add(tradeBtn);
        }

        playerStatsArea = new JTextArea();
        playerStatsArea.setEditable(false);
        UIStyleFactory.getFont("Arial", Font.BOLD, 16).applyTo(playerStatsArea);
        UIStyleFactory.getColor(230, 240, 255).applyTo(playerStatsArea);
        playerStatsArea.setBorder(BorderFactory.createTitledBorder("Player Stats (Money)"));

        logArea = new JTextArea();
        logArea.setEditable(false);
        UIStyleFactory.getFont("Arial", Font.PLAIN, 14).applyTo(logArea);
        logArea.setBorder(BorderFactory.createTitledBorder("Game Logs"));

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        if (isServer) {
            JTextField consoleField = new JTextField();
            UIStyleFactory.getFont("Arial", Font.PLAIN, 14).applyTo(consoleField);
            consoleField.setBorder(BorderFactory.createTitledBorder("Console"));
            consoleField.addActionListener(e -> {
                String line = consoleField.getText().trim();
                consoleField.setText("");
                if (!line.isEmpty()) {
                    logArea.append("> " + line + "\n");
                    String output = server.GameServer.runConsole(line);
                    SwingUtilities.invokeLater(() -> logArea.append(output));
                }
            });
            logPanel.add(consoleField, BorderLayout.SOUTH);
        }

        JPanel textPanels = new JPanel(new GridLayout(2, 1));
        textPanels.add(new JScrollPane(playerStatsArea));
        textPanels.add(logPanel);

        sidePanel.add(controlPanel, BorderLayout.NORTH);
        sidePanel.add(textPanels, BorderLayout.CENTER);

        add(sidePanel, BorderLayout.EAST);
    }

    public void updateLobby(List<Player> players) {
        logArea.setText("Lobby:\n");
        for (Player p : players) {
            logArea.append("- " + p.getName() + " (Color: " + UIStyleFactory.getColor(p.getColorRGB()).getColor() + ")\n");
        }
        if (isServer) {
            startBtn.setEnabled(canStartGame(players));
        }
    }

    public void updateGameState(GameStateDTO dto, int myPlayerIndex) {
        latestState = dto;
        myIndex = myPlayerIndex;

        // 1. Atnaujiname žaidėjų statistiką (pinigus ir turimą turtą)
        if (dto.state != GameState.WAITING) {
            StringBuilder stats = new StringBuilder();
            stats.append("Bank: ").append(dto.board.getBank().getHousesCount()).append(" houses, ")
                    .append(dto.board.getBank().getHotelsCount()).append(" hotels left\n\n");
            for (int i = 0; i < dto.players.size(); i++) {
                Player p = dto.players.get(i);

                board.AssetValueVisitor visitor = new board.AssetValueVisitor(dto.board);
                StringBuilder ownedSpaces = new StringBuilder();
                java.util.Iterator<board.Space> iterator = dto.board.iterator();
                while (iterator.hasNext()) {
                    board.Space space = iterator.next();
                    if (space.getStrategy() instanceof board.PropertySpaceStrategy) {
                        board.PropertySpaceStrategy property =
                                (board.PropertySpaceStrategy) space.getStrategy();
                        if (property.getOwner() == p) {
                            property.accept(visitor);
                            ownedSpaces.append(space.getName()).append(status(property)).append(", ");
                        }
                    }
                }

                int assetValue = visitor.getTotalPropertyAndBuildingValue();
                stats.append(p.getName()).append(": Cash $").append(p.getMoney())
                        .append(" | Total wealth $").append(p.getMoney() + assetValue)
                        .append("\nProperty/building value: $").append(assetValue)
                        .append(" | Available mortgage value: $").append(visitor.getAvailableMortgageValue())
                        .append("\nProperties: ").append(visitor.getProperties())
                        .append(" | Stations: ").append(visitor.getStations())
                        .append(" | Utilities: ").append(visitor.getUtilities())
                        .append(" | Houses: ").append(visitor.getHouses())
                        .append(" | Hotels: ").append(visitor.getHotels())
                        .append(" | Get Out of Jail Free cards: ").append(p.getGetOutOfJailFreeCards());
                if (p.isBankrupt()) {
                    stats.append("  BANKRUPT");
                } else if (i == dto.currentPlayerIndex && dto.state != GameState.FINISHED) {
                    stats.append("  <-- TURN");
                }

                if (ownedSpaces.length() > 0) {
                    ownedSpaces.setLength(ownedSpaces.length() - 2);
                    stats.append("\nOwned: ").append(ownedSpaces);
                } else {
                    stats.append("\nOwned: None");
                }

                stats.append("\n\n");
            }
            playerStatsArea.setText(stats.toString());
        }

        for (int i = 0; i < 40; i++) {
            JPanel panel = spacePanels[i];

            ISpaceView spaceView = new BasicSpaceView();

            if (dto.board != null && dto.board.getSpace(i) != null) {
                board.Space space = dto.board.getSpace(i);

                String displayName = space.getName();
                Color headerColor = UIStyleFactory.getColor(220, 220, 220).getColor();
                if (space.getStrategy() instanceof board.Property) {
                    board.Property property = (board.Property) space.getStrategy();
                    headerColor = getGroupColor(property.getColorGroup());

                    int level = property.getLevel();
                    if (level == 5) {
                        displayName += " [HOTEL]";
                    } else if (level > 0) {
                        displayName += " [" + level + "H]";
                    }
                }

                spaceView = new HeaderDecorator(spaceView, displayName, headerColor);

                if (space.getStrategy() instanceof board.PropertySpaceStrategy) {
                    board.PropertySpaceStrategy prop = (board.PropertySpaceStrategy) space.getStrategy();

                    Color ownerColor = null;
                    if (prop.getOwner() != null) {
                        ownerColor = UIStyleFactory.getColor(prop.getOwner().getColorRGB()).getColor();
                    }

                    spaceView = new OwnerDecorator(spaceView, prop.getPrice(), ownerColor);
                }
            }

            // Dekoratorius : Players tinklelis
            java.util.List<Player> playersHere = new java.util.ArrayList<>();
            for (Player p : dto.players) {
                if (p.getPosition() == i) {
                    playersHere.add(p);
                }
            }
            if (!playersHere.isEmpty()) {
                spaceView = new PlayersDecorator(spaceView, playersHere);
            }

            spaceView.render(panel);
            panel.revalidate();
            panel.repaint();
        }

        repaint();

        // Mygtukai ir langas pirkimui
        if (isServer) {
            startBtn.setEnabled(dto.state == GameState.WAITING && canStartGame(dto.players));
        } else {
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
            } else if (dto.state == GameState.FINISHED) {
                rollBtn.setText("Game over");
                rollBtn.setBackground(null);
            }

            // Pirkimo langas
            if (dto.state == GameState.WAITING_FOR_BUY && isMyTurn && !isBuyDialogShowing) {
                closeActiveAlert();
                isBuyDialogShowing = true;

                board.Space currentSpace = dto.board.getSpace(dto.players.get(myPlayerIndex).getPosition());
                board.PropertySpaceStrategy prop = (board.PropertySpaceStrategy) currentSpace.getStrategy();

                int dialogResult = JOptionPane.showConfirmDialog(this,
                        "Landed on " + currentSpace.getName() + ".\nDo you want to buy it for $" + prop.getPrice() + "?",
                        "Buy Property?",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                boolean wantsToBuy = (dialogResult == JOptionPane.YES_OPTION);

                sender.sendBuyDecision(wantsToBuy);

                isBuyDialogShowing = false; // Atrakiname
            }
        }

        if (dto.state == GameState.FINISHED && !isGameOverShown) {
            isGameOverShown = true;
            closeActiveAlert();
            JOptionPane.showMessageDialog(this,
                    "Game over! " + dto.players.get(dto.winnerIndex).getName() + " wins.",
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private boolean canStartGame(List<Player> players) {
        return players.stream().filter(player -> !player.playsAutomatically()).count() >= 2;
    }

    private void startTrade() {
        if (latestState == null || myIndex < 0) return;
        List<Integer> partners = new ArrayList<>();
        JComboBox<String> choice = new JComboBox<>();
        UIStyleFactory.getFont("Arial", Font.PLAIN, 18).applyTo(choice);
        for (int i = 0; i < latestState.players.size(); i++) {
            Player p = latestState.players.get(i);
            if (i != myIndex && !p.isBankrupt() && !p.playsAutomatically()) {
                partners.add(i);
                choice.addItem(p.getName());
            }
        }
        if (partners.isEmpty()) {
            showAlert("There's no one to trade with.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, choice, "Trade with",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer == JOptionPane.OK_OPTION) {
            TradeOffer offer = new TradeOffer(myIndex, partners.get(choice.getSelectedIndex()));
            if (editTrade(null, offer)) {
                sender.sendTradeOffer(offer);
            }
        }
    }

    public void showTradeOffer(TradeOffer offer) {
        closeActiveAlert();
        String[] options = {"Accept", "Reject", "Counter"};
        int choice = JOptionPane.showOptionDialog(this, TradeDialog.describe(latestState, offer), "Trade offer",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            sender.sendTradeResponse(MessageType.TRADE_ACCEPT, offer.getId());
            return;
        }
        if (choice == 2) {
            TradeOffer counter = offer.createCounterOffer();
            if (editTrade(offer, counter)) {
                sender.sendTradeOffer(counter);
                return;
            }
        }
        sender.sendTradeResponse(MessageType.TRADE_REJECT, offer.getId());
    }

    private boolean editTrade(TradeOffer original, TradeOffer draft) {
        TradeDialog dialog = new TradeDialog(this, latestState, original, draft);
        dialog.setVisible(true);
        return dialog.isSent();
    }

    private void showPropertiesDialog() {
        if (latestState == null || myIndex < 0) return;
        Player me = latestState.players.get(myIndex);
        List<Integer> mine = new ArrayList<>();
        JComboBox<String> choice = new JComboBox<>();
        UIStyleFactory.getFont("Arial", Font.PLAIN, 18).applyTo(choice);
        for (board.Space space : latestState.board.getSpaces()) {
            if (space.getStrategy() instanceof board.PropertySpaceStrategy) {
                board.PropertySpaceStrategy prop = (board.PropertySpaceStrategy) space.getStrategy();
                if (prop.getOwner() == me) {
                    mine.add(space.getBoardIndex());
                    choice.addItem(space.getName() + status(prop));
                }
            }
        }
        if (mine.isEmpty()) {
            showAlert("You don't own any properties.");
            return;
        }

        MessageType[] actions = {MessageType.BUILD_HOUSE, MessageType.SELL_HOUSE, MessageType.MORTGAGE, MessageType.UNMORTGAGE};
        String[] labels = {"Build", "Sell", "Mortgage", "Unmortgage", "House/Hotel Price"};
        int picked = JOptionPane.showOptionDialog(this, choice, "My Properties",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, labels, labels[0]);
        if (picked == 4) {
            int spaceIndex = mine.get(choice.getSelectedIndex());
            board.Space space = latestState.board.getSpace(spaceIndex);
            if (space.getStrategy() instanceof board.Property) {
                board.Property prop = (board.Property) space.getStrategy();
                board.IPropertyBuilding proxy = new board.PropertyBuildingProxy(
                        latestState.board, spaceIndex, space.getName(), prop.getHouseCost()
                );
                showAlert(space.getName() + "\nHouse price: $" + proxy.getHouseCost()
                        + "\nHotel price: $" + proxy.getHotelCost());
            } else {
                showAlert(space.getName() + " cannot have houses or hotels.");
            }
        } else if (picked >= 0) {
            sender.sendPropertyAction(actions[picked], mine.get(choice.getSelectedIndex()));
        }
    }

    private static String status(board.PropertySpaceStrategy prop) {
        if (prop.isMortgaged()) {
            return " (mortgaged)";
        }
        if (prop instanceof board.Property) {
            int level = ((board.Property) prop).getLevel();
            if (level == 5) {
                return " (hotel)";
            } else if (level == 1) {
                return " (1 house)";
            } else if (level > 1) {
                return " (" + level + " houses)";
            }
        }
        return "";
    }

    public void showAlert(String msg) {
        logArea.append(msg + "\n");
        closeActiveAlert();

        JLabel label = new JLabel("<html><div style='text-align: center; margin: 30px; font-size: 24px; font-weight: bold;'>" + msg.replace("\n", "<br>") + "</div></html>");
        JOptionPane pane = new JOptionPane(label, JOptionPane.INFORMATION_MESSAGE);
        activeAlertDialog = pane.createDialog(this, "Alert");
        activeAlertDialog.setModal(false);

        // Auto-close after 3.5 seconds if no one rolls or updates beforehand
        alertAutoCloseTimer = new javax.swing.Timer(3500, e -> closeActiveAlert());
        alertAutoCloseTimer.setRepeats(false);
        alertAutoCloseTimer.start();

        activeAlertDialog.setVisible(true);
    }

    public void closeActiveAlert() {
        if (alertAutoCloseTimer != null) {
            alertAutoCloseTimer.stop();
            alertAutoCloseTimer = null;
        }
        if (activeAlertDialog != null && activeAlertDialog.isShowing()) {
            activeAlertDialog.dispose();
            activeAlertDialog = null;
        }
    }
    private Color getGroupColor(String colorGroup) {
        if (colorGroup == null) {
            return UIStyleFactory.getColor(220, 220, 220).getColor();
        }
        switch (colorGroup.toUpperCase()) {
            case "BROWN":      return UIStyleFactory.getColor(149, 84, 54).getColor();
            case "LIGHTBLUE":   return UIStyleFactory.getColor(170, 224, 250).getColor();
            case "PINK":        return UIStyleFactory.getColor(217, 58, 150).getColor();
            case "ORANGE":     return UIStyleFactory.getColor(247, 148, 29).getColor();
            case "RED":        return UIStyleFactory.getColor(237, 27, 36).getColor();
            case "YELLOW":     return UIStyleFactory.getColor(254, 242, 0).getColor();
            case "GREEN":      return UIStyleFactory.getColor(31, 178, 90).getColor();
            case "DARKBLUE":    return UIStyleFactory.getColor(0, 114, 187).getColor();
            default:           return UIStyleFactory.getColor(220, 220, 220).getColor();
        }
    }
}