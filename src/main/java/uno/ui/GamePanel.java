package uno.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

import uno.model.card.Card;
import uno.model.card.Color;
import uno.model.game.Move;

public final class GamePanel extends JPanel {

    private static final int CARD_WIDTH = 84;
    private static final int CARD_HEIGHT = 100;

    private final JLabel topCard = new JLabel("-", SwingConstants.CENTER);
    private final JLabel colourLabel = new JLabel("Colour: -");
    private final JLabel directionLabel = new JLabel("Direction: -");
    private final JLabel pendingLabel = new JLabel("Pending draw: 0");
    private final JLabel turnLabel = new JLabel("Turn: -");
    private final JLabel handTitle = new JLabel("Your hand");
    private final JLabel rulesLabel = new JLabel(" ");
    private final JPanel opponents = new JPanel();
    private final JTextArea log = new JTextArea();
    private final JPanel handPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final JButton drawButton = new JButton("Draw");
    private final JButton unoButton = new JButton("Call UNO");
    private final JButton quitButton = new JButton("Quit Match");

    private Consumer<Move> moveSink = move -> {};
    private TableSnapshot snapshot;
    private boolean interactive;

    public GamePanel(Runnable onQuit) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel status = new JPanel(new GridLayout(1, 5, 10, 0));
        status.add(field("Top card", topCard));
        status.add(field("Colour", colourLabel));
        status.add(field("Direction", directionLabel));
        status.add(field("Pending", pendingLabel));
        status.add(field("Turn", turnLabel));

        JPanel header = new JPanel(new BorderLayout());
        header.add(status, BorderLayout.NORTH);
        header.add(rulesLabel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        opponents.setLayout(new BoxLayout(opponents, BoxLayout.Y_AXIS));
        opponents.setBorder(BorderFactory.createTitledBorder("Opponents"));
        opponents.setPreferredSize(new Dimension(240, 0));

        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel middle = new JPanel(new BorderLayout(10, 10));
        middle.add(opponents, BorderLayout.WEST);
        middle.add(new JScrollPane(log), BorderLayout.CENTER);
        add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.add(handTitle, BorderLayout.NORTH);
        JScrollPane handScroll = new JScrollPane(handPanel);
        handScroll.setPreferredSize(new Dimension(0, CARD_HEIGHT + 40));
        bottom.add(handScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(drawButton);
        actions.add(unoButton);
        actions.add(quitButton);
        bottom.add(actions, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        drawButton.addActionListener(e -> submit(Move.drawCard()));
        unoButton.addActionListener(e -> submit(Move.callUno()));
        quitButton.addActionListener(e -> onQuit.run());

        drawButton.setToolTipText("Draw a card (D)");
        unoButton.setToolTipText("Call UNO (U)");
        quitButton.setToolTipText("Leave this match (Q)");

        bindKey("D", "draw", () -> {
            if (drawButton.isEnabled()) {
                submit(Move.drawCard());
            }
        });
        bindKey("U", "uno", () -> {
            if (unoButton.isEnabled()) {
                submit(Move.callUno());
            }
        });
        bindKey("Q", "quit", onQuit);
        for (int i = 1; i <= 9; i++) {
            final int index = i - 1;
            bindKey(String.valueOf(i), "card" + i, () -> playCardAt(index));
        }

        updateButtons();
    }

    private void bindKey(String key, String actionName, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("pressed " + key), actionName);
        getActionMap().put(actionName, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    private JPanel field(String title, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    public void setMoveSink(Consumer<Move> sink) {
        this.moveSink = (sink == null) ? move -> { } : sink;
    }

    public void render(TableSnapshot snapshot) {
        this.snapshot = snapshot;
        this.interactive = snapshot.interactive();

        Color colour = snapshot.colour();
        topCard.setText(snapshot.topCard() == null ? "-" : snapshot.topCard().getName());
        topCard.setOpaque(true);
        topCard.setBackground(colorOf(colour));
        topCard.setForeground(java.awt.Color.WHITE);

        colourLabel.setText("Colour: " + labelOf(colour));
        directionLabel.setText("Direction: " + snapshot.directionName());
        pendingLabel.setText("Pending draw: " + snapshot.pendingDraw());
        turnLabel.setText("Turn: " + snapshot.turnName());
        rulesLabel.setText("Rules: " + snapshot.rulesText());
        handTitle.setText("Your hand (" + snapshot.hand().size() + " cards)");

        rebuildOpponents(snapshot);
        rebuildHand(snapshot);
        updateButtons();
    }

    public void appendLog(String message) {
        log.append(message);
        log.append("\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    public void clearLog() {
        log.setText("");
    }

    private void rebuildOpponents(TableSnapshot snapshot) {
        opponents.removeAll();
        for (TableSnapshot.Opponent opponent : snapshot.opponents()) {
            JLabel label = new JLabel(opponent.name() + " - " + opponent.cards() + " cards");
            label.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            if (opponent.current()) {
                label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
            }
            opponents.add(label);
        }
        opponents.add(Box.createVerticalGlue());
        opponents.revalidate();
        opponents.repaint();
    }

    private void rebuildHand(TableSnapshot snapshot) {
        handPanel.removeAll();
        List<Card> cards = snapshot.hand();
        List<Boolean> playable = snapshot.playable();
        for (int i = 0; i < cards.size(); i++) {
            handPanel.add(cardButton(cards.get(i), playable.get(i)));
        }
        handPanel.revalidate();
        handPanel.repaint();
    }

    private JButton cardButton(Card card, boolean playable) {
        String text = "<html><center><b>" + card.getSymbol() + "</b><br>"
                + "<font size='2'>" + card.getColor().getLabel() + "</font></center></html>";
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBackground(colorOf(card.getColor()));
        button.setForeground(java.awt.Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(colorOf(card.getColor()).darker(), 2));
        button.setFont(button.getFont().deriveFont(Font.BOLD, 16f));
        if (!playable) {
            button.setToolTipText("Not playable right now");
        }
        button.addActionListener(e -> {
            if (!playable) {
                appendLog("That card cannot be played right now.");
                return;
            }
            chooseCard(card);
        });
        return button;
    }

    private void chooseCard(Card card) {
        if (!interactive || snapshot == null) {
            return;
        }
        Color chosen = null;
        if (card.isWild()) {
            chosen = askColour();
            if (chosen == null) {
                return;
            }
        }
        boolean callUno = false;
        if (snapshot.hand().size() == 2) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "You will be left with one card. Call UNO?",
                    "UNO", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.CLOSED_OPTION) {
                return;
            }
            callUno = answer == JOptionPane.YES_OPTION;
        }
        submit(Move.playCard(card, chosen, callUno));
    }

    private void playCardAt(int index) {
        if (!interactive || snapshot == null) {
            return;
        }
        if (index < 0 || index >= snapshot.hand().size()) {
            return;
        }
        if (!snapshot.playable().get(index)) {
            appendLog("That card cannot be played right now.");
            return;
        }
        chooseCard(snapshot.hand().get(index));
    }

    private Color askColour() {
        Object[] options = {"Red", "Yellow", "Green", "Blue"};
        int choice = JOptionPane.showOptionDialog(this, "Choose the new colour", "Wild card",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        return switch (choice) {
            case 0 -> Color.RED;
            case 1 -> Color.YELLOW;
            case 2 -> Color.GREEN;
            case 3 -> Color.BLUE;
            default -> null;
        };
    }

    private void submit(Move move) {
        interactive = false;
        updateButtons();
        moveSink.accept(move);
    }

    private void updateButtons() {
        drawButton.setEnabled(interactive);
        unoButton.setEnabled(interactive);
    }

    private java.awt.Color colorOf(Color color) {
        if (color == null) {
            return new java.awt.Color(0x455A64);
        }
        return switch (color) {
            case RED -> new java.awt.Color(0xC62828);
            case YELLOW -> new java.awt.Color(0xF9A825);
            case GREEN -> new java.awt.Color(0x2E7D32);
            case BLUE -> new java.awt.Color(0x1565C0);
            case WILD -> new java.awt.Color(0x37474F);
        };
    }

    private String labelOf(Color color) {
        return color == null ? "-" : color.getLabel();
    }
}