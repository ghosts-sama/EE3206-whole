package uno.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import uno.config.RuleSet;
import uno.exception.EmptyDeckException;
import uno.exception.GameStalledException;
import uno.exception.InvalidConfigurationException;
import uno.exception.InvalidMoveException;
import uno.model.card.Card;
import uno.model.card.CardFactory;
import uno.model.card.Color;
import uno.model.card.Deck;
import uno.model.card.DiscardPile;
import uno.model.game.Direction;
import uno.model.game.GameState;
import uno.model.game.Move;
import uno.model.game.ScoreBoard;
import uno.model.player.Player;

/**
 * Final rules engine for the C-side project.
 *
 * <p>The public surface is deliberately identical to the scaffold that
 * {@code SwingUI} and {@code uno.test.AllTests} were written against:
 * {@code new GameEngine(players, rules, seed)}, {@code addObserver},
 * {@code playMatch}, {@code isMatchOver}, {@code getMatchWinner},
 * {@code actionLimit} and the read-only accessors.</p>
 */
public final class GameEngine {

    private static final int MAX_RETRIES_PER_TURN = 10;
    private static final long MIN_ACTIONS_PER_MATCH = 100_000L;
    private static final int ACTIONS_PER_POINT = 50;

    private final List<Player> players;
    private final RuleSet ruleSet;
    private final Random random;
    private final ScoreBoard scoreBoard = new ScoreBoard();
    private final RuleValidator validator = new RuleValidator();
    private final EffectResolver effectResolver = new EffectResolver();
    private final UnoCallManager unoCallManager = new UnoCallManager();
    private final List<GameObserver> observers = new ArrayList<>();

    private Deck<Card> drawPile;
    private DiscardPile discardPile;
    private TurnManager turnManager;
    private GameState state;

    private boolean matchOver;
    private int roundNumber;
    private Player matchWinner;
    private long actionsTaken;
    private final long actionsLimit;

    public GameEngine(List<Player> players, RuleSet ruleSet, long seed) {
        if (players == null || players.size() < 2) {
            throw new InvalidConfigurationException("At least 2 players are required to start a game");
        }
        List<Player> copy = new ArrayList<>(players);
        for (Player player : copy) {
            if (player == null) {
                throw new InvalidConfigurationException("Player list must not contain null");
            }
        }
        this.players = Collections.unmodifiableList(copy);
        this.ruleSet = (ruleSet == null) ? new RuleSet() : ruleSet;
        this.random = new Random(seed);
        this.actionsLimit = actionLimit(this.ruleSet, this.players.size());
        for (Player player : this.players) {
            scoreBoard.register(player);
        }
    }

    public static long actionLimit(RuleSet ruleSet, int playerCount) {
        int target = (ruleSet == null) ? 500 : ruleSet.getTargetScore();
        long scaled = (long) target * Math.max(1, playerCount) * ACTIONS_PER_POINT;
        return Math.max(MIN_ACTIONS_PER_MATCH, scaled);
    }

    public void addObserver(GameObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public GameState getState() {
        return state;
    }

    public ScoreBoard getScoreBoard() {
        return scoreBoard;
    }

    public boolean isMatchOver() {
        return matchOver;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public Player getMatchWinner() {
        return matchWinner;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public RuleSet getRuleSet() {
        return ruleSet;
    }

    public void playMatch() {
        if (matchOver) {
            return;
        }
        actionsTaken = 0;
        while (!matchOver) {
            playRound();
        }
        notifyGameOver(matchWinner, scoreBoard);
    }

    public int getDrawPileSize() {
        return drawPile == null ? 0 : drawPile.size();
    }

    public int getDiscardPileSize() {
        return discardPile == null ? 0 : discardPile.size();
    }

    private void playRound() {
        setupRound();
        notifyMessage("===== Round " + roundNumber + " starts =====");
        notifyMessage("Opening card: " + state.getTopDiscard()
                + ", colour: " + colorLabel(state.getCurrentColor()));
        syncState(turnManager.currentPlayer());
        notifyUpdated();

        Player roundWinner = null;
        while (roundWinner == null) {
            Player current = turnManager.currentPlayer();
            syncState(current);
            notifyUpdated();

            Move move = requestMove(current);
            execute(current, move);
            actionsTaken++;
            if (actionsTaken > actionsLimit) {
                throw new GameStalledException("Match stopped after " + actionsLimit
                        + " actions without reaching the target score");
            }

            if (current.handSize() == 0) {
                roundWinner = current;
            }
            syncState(turnManager.currentPlayer());
            notifyUpdated();
        }
        finishRound(roundWinner);
    }

    private void setupRound() {
        roundNumber++;
        drawPile = new Deck<>(new Random(random.nextLong()));
        drawPile.addAll(CardFactory.createStandardDeck().snapshot());
        drawPile.shuffle(new Random(random.nextLong()));
        discardPile = new DiscardPile();

        for (Player player : players) {
            player.getHand().clear();
        }
        for (int i = 0; i < ruleSet.getInitialHandSize(); i++) {
            for (Player player : players) {
                player.getHand().add(drawCard());
            }
        }

        Card first = drawOpeningCard();
        discardPile.play(first);
        state = new GameState(players.get(0), Direction.CLOCKWISE, first,
                first.getColor(), 0, false, players);
        turnManager = new TurnManager(players);
        unoCallManager.reset();

        applyOpeningCard(first);
    }

    private Card drawOpeningCard() {
        List<Card> parked = new ArrayList<>();
        Card first = null;
        while (!drawPile.isEmpty()) {
            Card candidate = drawPile.draw();
            if (!candidate.isWild()) {
                first = candidate;
                break;
            }
            parked.add(candidate);
        }
        for (Card card : parked) {
            drawPile.push(card);
        }
        if (first == null) {
            throw new EmptyDeckException("No non-Wild card is available as the opening card");
        }
        drawPile.shuffle(new Random(random.nextLong()));
        return first;
    }

    private void applyOpeningCard(Card first) {
        EffectResolver.EffectResult effect = effectResolver.resolve(first, state, ruleSet);
        Player starter = turnManager.currentPlayer();

        if (effect.drawAmount() > 0) {
            int drawn = drawCards(starter, effect.drawAmount());
            state.setPendingDrawCount(0);
            notifyMessage("Opening card " + first + ": " + starter.getName()
                    + " draws " + drawn + " and is skipped");
            turnManager.advance(1);
        } else if (effect.skipNext()) {
            notifyMessage("Opening card " + first + ": " + starter.getName() + " is skipped");
            turnManager.advance(1);
        } else if (effect.reverse()) {
            turnManager.reverse();
            notifyMessage("Opening card " + first + ", direction changes to "
                    + turnManager.getDirection().getLabel());
            turnManager.advance(1);
        }
    }

    private Move requestMove(Player player) {
        int attempts = 0;
        while (true) {
            Move move = player.chooseMove(state, ruleSet);
            if (move == null) {
                throw new InvalidMoveException(player.getName() + " returned no move");
            }
            try {
                validator.validateMove(move, state, player.getHand(), ruleSet);
                return move;
            } catch (InvalidMoveException e) {
                notifyMessage("Illegal move (" + player.getName() + "): " + e.getMessage());
                attempts++;
                if (attempts >= MAX_RETRIES_PER_TURN) {
                    throw e;
                }
            }
        }
    }

    private void execute(Player player, Move move) {
        switch (move.getType()) {
            case PLAY_CARD -> resolvePlay(player, move);
            case DRAW_CARD -> resolveDraw(player);
            case CALL_UNO -> {
                unoCallManager.declareUno(player);
                state.setUnoCalled(true);
                notifyMessage(player.getName() + " calls UNO!");
            }
            case CHOOSE_COLOR -> notifyMessage("A stand-alone colour move has no effect");
        }
    }

    private void resolveDraw(Player player) {
        int pending = state.getPendingDrawCount();
        if (pending > 0) {
            int drawn = drawCards(player, pending);
            state.setPendingDrawCount(0);
            notifyMessage(player.getName() + " takes the penalty and draws " + drawn + " cards");
        } else {
            int drawn = drawCards(player, 1);
            if (drawn == 1) {
                notifyMessage(player.getName() + " draws 1 card");
            }
        }
        backToNormal(player);
        turnManager.advance(1);
    }

    private void resolvePlay(Player player, Move move) {
        Card card = move.getCard();
        player.getHand().remove(card);
        discardPile.play(card);
        state.setTopDiscard(card);

        Color effectiveColor = card.isWild() ? move.getChosenColor() : card.getColor();
        state.setCurrentColor(effectiveColor);
        notifyMessage(player.getName() + " plays " + card
                + (card.isWild() ? ", colour changes to " + colorLabel(effectiveColor) : ""));

        EffectResolver.EffectResult effect = effectResolver.resolve(card, state, ruleSet);
        if (effect.reverse()) {
            turnManager.reverse();
            notifyMessage("Direction reversed to " + turnManager.getDirection().getLabel());
        }

        handleUnoAfterPlay(player, move);

        if (player.handSize() == 0) {
            return;
        }
        int steps = effect.skipNext() ? 2 : 1;
        turnManager.advance(steps);
    }

    private void handleUnoAfterPlay(Player player, Move move) {
        if (player.handSize() == 1) {
            boolean called = move.isCallUno() || unoCallManager.hasDeclared(player);
            if (called) {
                unoCallManager.declareUno(player);
                state.setUnoCalled(true);
                notifyMessage(player.getName() + " is down to one card, UNO!");
            } else if (!unoCallManager.hasBeenPenalized(player)) {
                int drawn = drawCards(player, UnoCallManager.PENALTY_CARDS);
                unoCallManager.markPenalized(player);
                unoCallManager.clearDeclared(player);
                state.setUnoCalled(false);
                notifyMessage("! " + player.getName()
                        + " forgot to call UNO and draws " + drawn + " cards");
            } else {
                state.setUnoCalled(false);
            }
        } else if (player.handSize() > 1) {
            unoCallManager.clearDeclared(player);
            state.setUnoCalled(false);
        }
    }

    private void backToNormal(Player player) {
        if (player.handSize() > 1) {
            unoCallManager.clearDeclared(player);
            state.setUnoCalled(false);
        }
    }

    private void finishRound(Player winner) {
        int points = ScoreCalculator.roundPoints(winner, players);
        scoreBoard.addScore(winner, points);
        notifyMessage("Round over: " + winner.getName()
                + " emptied their hand and scores " + points);
        notifyMessage("Scores: " + scoreBoard);

        if (scoreBoard.getScore(winner) >= ruleSet.getTargetScore()) {
            matchOver = true;
            matchWinner = scoreBoard.getLeader();
            notifyMessage("Target score " + ruleSet.getTargetScore() + " reached, match over!");
        }
    }

    private Card drawCard() {
        if (drawPile.isEmpty()) {
            int recycled = drawPile.recycleFrom(discardPile);
            if (recycled > 0) {
                notifyMessage("Draw pile empty, recycled " + recycled
                        + " cards from the discard pile");
            }
        }
        return drawPile.draw();
    }

    private int drawCards(Player player, int count) {
        int drawn = 0;
        for (int i = 0; i < count; i++) {
            try {
                player.getHand().add(drawCard());
                drawn++;
            } catch (EmptyDeckException e) {
                notifyMessage("Both piles are empty, drawing was interrupted");
                break;
            }
        }
        return drawn;
    }

    private void syncState(Player current) {
        state.setCurrentPlayer(current);
        state.setDirection(turnManager.getDirection());
    }

    private void notifyUpdated() {
        for (GameObserver observer : observers) {
            observer.onGameUpdated(state);
        }
    }

    private void notifyMessage(String message) {
        for (GameObserver observer : observers) {
            observer.onMessage(message);
        }
    }

    private void notifyGameOver(Player winner, ScoreBoard board) {
        for (GameObserver observer : observers) {
            observer.onGameOver(winner, board);
        }
    }

    private String colorLabel(Color color) {
        return color == null ? "none" : color.getLabel();
    }
}
