package uno.model.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import uno.exception.InvalidConfigurationException;
import uno.model.card.Card;
import uno.model.card.Color;
import uno.model.player.Player;

public class GameState {

    private Player currentPlayer;
    private Direction direction;
    private Card topDiscard;
    private Color currentColor;
    private int pendingDrawCount;
    private boolean unoCalled;
    private final List<Player> players;

    public GameState(Player currentPlayer,
                     Direction direction,
                     Card topDiscard,
                     Color currentColor,
                     int pendingDrawCount,
                     boolean unoCalled,
                     List<Player> players) {
        if (players == null || players.size() < 2) {
            throw new InvalidConfigurationException("Game state requires at least 2 players");
        }
        this.currentPlayer = currentPlayer;
        this.direction = (direction == null) ? Direction.CLOCKWISE : direction;
        this.topDiscard = topDiscard;
        this.currentColor = currentColor;
        this.pendingDrawCount = pendingDrawCount;
        this.unoCalled = unoCalled;
        this.players = Collections.unmodifiableList(new ArrayList<>(players));
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Direction getDirection() {
        return direction;
    }

    public Card getTopDiscard() {
        return topDiscard;
    }

    public Color getCurrentColor() {
        return currentColor;
    }

    public int getPendingDrawCount() {
        return pendingDrawCount;
    }

    public boolean isUnoCalled() {
        return unoCalled;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public int getCurrentPlayerIndex() {
        return players.indexOf(currentPlayer);
    }

    public Player findPlayer(String name) {
        for (Player player : players) {
            if (player.getName().equals(name)) {
                return player;
            }
        }
        return null;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public void setTopDiscard(Card topDiscard) {
        this.topDiscard = topDiscard;
    }

    public void setCurrentColor(Color currentColor) {
        this.currentColor = currentColor;
    }

    public void setPendingDrawCount(int pendingDrawCount) {
        this.pendingDrawCount = Math.max(0, pendingDrawCount);
    }

    public void setUnoCalled(boolean unoCalled) {
        this.unoCalled = unoCalled;
    }

    @Override
    public String toString() {
        return "Current: " + (currentPlayer == null ? "-" : currentPlayer.getName())
                + ", top: " + topDiscard
                + ", colour: " + (currentColor == null ? "-" : currentColor.getLabel())
                + ", direction: " + direction.getLabel()
                + ", pending: " + pendingDrawCount;
    }
}
