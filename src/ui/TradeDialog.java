package ui;

import board.PropertySpaceStrategy;
import board.Space;
import network.GameStateDTO;
import player.Player;
import economy.TradeOffer;
import economy.TradePackage;

import javax.swing.*;
import java.awt.*;

public class TradeDialog extends JDialog {
    private final GameStateDTO state;
    private final TradeOffer original;
    private final JTextArea originalView = new JTextArea();
    private boolean sent = false;

    public TradeDialog(JFrame owner, GameStateDTO state, TradeOffer original, TradeOffer draft) {
        super(owner, "Trade with " + state.players.get(draft.getToPlayer()).getName() + " (round " + draft.getRevision() + ")", true);
        this.state = state;
        this.original = original;

        JPanel columns = new JPanel(new GridLayout(1, 0, 10, 0));
        if (original != null) {
            originalView.setEditable(false);
            originalView.setBorder(BorderFactory.createTitledBorder("Original offer"));
            columns.add(originalView);
            refresh();
        }
        columns.add(createSidePanel("You give", draft.getGive(), draft.getFromPlayer()));
        columns.add(createSidePanel("You get", draft.getTake(), draft.getToPlayer()));

        JButton sendBtn = new JButton("Send");
        sendBtn.addActionListener(e -> {
            sent = true;
            dispose();
        });
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(sendBtn);
        buttons.add(cancelBtn);

        add(columns, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isSent() {
        return sent;
    }

    public static String describe(GameStateDTO state, TradeOffer offer) {
        String name = state.players.get(offer.getFromPlayer()).getName();
        return name + " gives: " + describeSide(state, offer.getGive())
                + "\n" + name + " wants: " + describeSide(state, offer.getTake());
    }

    private JPanel createSidePanel(String title, TradePackage side, int playerIndex) {
        Player player = state.players.get(playerIndex);
        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.setBorder(BorderFactory.createTitledBorder(title));

        for (Space space : state.board.getSpaces()) {
            if (space.getStrategy() instanceof PropertySpaceStrategy && ((PropertySpaceStrategy) space.getStrategy()).getOwner() == player) {
                int index = space.getBoardIndex();
                JCheckBox box = new JCheckBox(space.getName(), side.getSpaceIndices().contains(index));
                box.addActionListener(e -> {
                    if (box.isSelected()) {
                        side.getSpaceIndices().add(index);
                    } else {
                        side.getSpaceIndices().remove(Integer.valueOf(index));
                    }
                    refresh();
                });
                panel.add(box);
            }
        }

        JSpinner cash = new JSpinner(new SpinnerNumberModel(side.getCash(), 0, Math.max(side.getCash(), player.getMoney()), 10));
        cash.addChangeListener(e -> {
            side.setCash((Integer) cash.getValue());
            refresh();
        });
        panel.add(new JLabel("Cash ($):"));
        panel.add(cash);
        return panel;
    }

    private void refresh() {
        if (original == null) {
            return;
        }
        originalView.setText(describe(state, original));
        pack();
    }

    private static String describeSide(GameStateDTO state, TradePackage side) {
        StringBuilder text = new StringBuilder("$" + side.getCash());
        for (int index : side.getSpaceIndices()) {
            text.append(", ").append(state.board.getSpace(index).getName());
        }
        return text.toString();
    }
}
