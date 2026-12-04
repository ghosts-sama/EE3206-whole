package uno.ui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import uno.ai.AggressiveStrategy;
import uno.ai.DefensiveStrategy;
import uno.ai.RandomStrategy;
import uno.config.RuleSet;
import uno.engine.GameEngine;
import uno.engine.GameObserver;
import uno.engine.MoveProvider;
import uno.engine.RuleValidator;
import uno.model.card.Card;
import uno.model.game.GameState;
import uno.model.game.Move;
import uno.model.game.ScoreBoard;
import uno.model.player.AIPlayer;
import uno.model.player.Hand;
import uno.model.player.HumanPlayer;
import uno.model.player.Player;
import uno.util.ScoreFormatter;

public final class SwingUI extends JFrame implements GameObserver, MoveProvider {

    private static final Move QUIT_MARKER = Move.callUno();

    private final CardLayout layout = new CardLayout();
    private final JPanel root = new JPanel(layout);
    private final MenuPanel menuPanel;
    private final RulesPanel rulesPanel;
    private final GamePanel gamePanel;
    private final BlockingQueue<Move> pendingMoves = new LinkedBlockingQueue<>();
    private final RuleValidator validator = new RuleValidator();
    private final RuleSet ruleSet = new RuleSet();

    private GameEngine engine;
    private HumanPlayer human;
    private volatile boolean matchRunning;
    private volatile boolean awaitingHuman;

    public SwingUI() {
        super("UNO - Configurable Rules Variant");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 780);
        setMinimumSize(new Dimension(920, 660));
        setLocationRelativeTo(null);

        menuPanel = new MenuPanel(this::startMatch,
                () -> layout.show(root, "rules"),
                this::dispose);
        rulesPanel = new RulesPanel(ruleSet, () -> layout.show(root, "menu"));
        gamePanel = new GamePanel(this::abandonMatch);
        gamePanel.setMoveSink(this::submitMove);

        root.add(menuPanel, "menu");
        root.add(rulesPanel, "rules");
        root.add(gamePanel, "game");
        setContentPane(root);
        layout.show(root, "menu");
    }

    private void startMatch() {
        pendingMoves.clear();
        List<Player> players = new ArrayList<>();

        human = new HumanPlayer("Player");
        human.setMoveProvider(this);
        players.add(human);
        players.add(new AIPlayer("AI Random", new RandomStrategy(new Random())));
        players.add(new AIPlayer("AI Aggressive", new AggressiveStrategy()));
        players.add(new AIPlayer("AI Defensive", new DefensiveStrategy()));

        engine = new GameEngine(players, ruleSet, System.nanoTime());
        engine.addObserver(this);

        matchRunning = true;
        awaitingHuman = false;
        gamePanel.clearLog();
        gamePanel.appendLog("Match started with rules: " + ruleSet.describe());
        layout.show(root, "game");

        Thread worker = new Thread(this::runMatch, "uno-engine");
        worker.setDaemon(true);
        worker.start();
    }

    private void runMatch() {
        try {
            engine.playMatch();
        } catch (QuitSignal e) {
            SwingUtilities.invokeLater(() -> {
                matchRunning = false;
                layout.show(root, "menu");
            });
        } catch (RuntimeException e) {
            SwingUtilities.invokeLater(() -> {
                matchRunning = false;
                gamePanel.appendLog("Game stopped: " + e.getMessage());
                layout.show(root, "menu");
            });
        }
    }

    private void abandonMatch() {
        if (!matchRunning) {
            layout.show(root, "menu");
            return;
        }
        pendingMoves.offer(QUIT_MARKER);
    }

    private void submitMove(Move move) {
        pendingMoves.offer(move);
    }

    @Override
    public Move getMove(GameState state, Hand hand, RuleSet ruleSet) {
        awaitingHuman = true;
        try {
            TableSnapshot snapshot = snapshot(state, hand, true);
            SwingUtilities.invokeLater(() -> gamePanel.render(snapshot));
            Move move = pendingMoves.take();
            if (move == QUIT_MARKER) {
                throw new QuitSignal();
            }
            return move;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new QuitSignal();
        } finally {
            awaitingHuman = false;
        }
    }

    @Override
    public void onGameUpdated(GameState state) {
        if (human == null) {
            return;
        }
        TableSnapshot snapshot = snapshot(state, human.getHand(), awaitingHuman);
        SwingUtilities.invokeLater(() -> gamePanel.render(snapshot));
    }

    private TableSnapshot snapshot(GameState state, Hand hand, boolean interactive) {
        List<TableSnapshot.Opponent> opponents = new ArrayList<>();
        for (Player player : state.getPlayers()) {
            if (player == human) {
                continue;
            }
            opponents.add(new TableSnapshot.Opponent(player.getName(), player.handSize(),
                    player == state.getCurrentPlayer()));
        }
        List<Card> cards = new ArrayList<>(hand.getCards());
        List<Boolean> playable = new ArrayList<>();
        for (Card card : cards) {
            playable.add(validator.canPlay(card, state, ruleSet));
        }
        return new TableSnapshot(
                state.getCurrentPlayer() == null ? "-" : state.getCurrentPlayer().getName(),
                state.getTopDiscard(),
                state.getCurrentColor(),
                state.getDirection().getLabel(),
                state.getPendingDrawCount(),
                opponents,
                cards,
                playable,
                ruleSet.describe(),
                interactive);
    }

    @Override
    public void onMessage(String message) {
        SwingUtilities.invokeLater(() -> gamePanel.appendLog(message));
    }

    @Override
    public void onGameOver(Player winner, ScoreBoard scoreBoard) {
        SwingUtilities.invokeLater(() -> {
            StringBuilder text = new StringBuilder();
            text.append("Winner: ").append(winner.getName()).append("\n\nFinal standings:\n");
            text.append(ScoreFormatter.ranking(scoreBoard));
            gamePanel.appendLog("Match over. Winner: " + winner.getName());
            JOptionPane.showMessageDialog(gamePanel, text.toString(),
                    "Game over", JOptionPane.INFORMATION_MESSAGE);
            matchRunning = false;
            layout.show(root, "menu");
        });
    }

    private static final class QuitSignal extends RuntimeException {

        private static final long serialVersionUID = 1L;

        QuitSignal() {
            super("Player left the match");
        }
    }
}