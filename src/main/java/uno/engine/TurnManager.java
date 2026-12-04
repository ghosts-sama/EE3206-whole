package uno.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import uno.exception.InvalidConfigurationException;
import uno.model.game.Direction;
import uno.model.player.Player;

/**
 * Owns the circular turn order and its direction.
 *
 * <p>{@link #advance(int)} is always expressed in forward "turn steps"; the
 * current direction decides whether that means clockwise or anticlockwise.</p>
 */
public final class TurnManager {

    private final List<Player> players;
    private int index;
    private Direction direction;

    public TurnManager(List<Player> players) {
        if (players == null || players.size() < 2) {
            throw new InvalidConfigurationException("Turn manager requires at least 2 players");
        }
        this.players = Collections.unmodifiableList(new ArrayList<>(players));
        this.index = 0;
        this.direction = Direction.CLOCKWISE;
    }

    public Player currentPlayer() {
        return players.get(index);
    }

    public int getIndex() {
        return index;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = (direction == null) ? Direction.CLOCKWISE : direction;
    }

    public void reverse() {
        direction = direction.opposite();
    }

    public void advance(int steps) {
        int step = steps * direction.getSign();
        index = Math.floorMod(index + step, players.size());
    }

    public void skipNext() {
        advance(2);
    }

    public List<Player> getPlayers() {
        return players;
    }

    public int playerCount() {
        return players.size();
    }
}
