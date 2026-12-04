package uno.engine;

import java.util.List;

import uno.model.player.Player;

/**
 * Round scoring: the winner collects the point value of every card left in the
 * other players' hands.
 */
public final class ScoreCalculator {

    private ScoreCalculator() {
    }

    public static int roundPoints(Player winner, List<Player> players) {
        if (winner == null || players == null) {
            return 0;
        }
        int points = 0;
        for (Player player : players) {
            if (player != null && player != winner) {
                points += player.getHand().totalPoints();
            }
        }
        return points;
    }
}
