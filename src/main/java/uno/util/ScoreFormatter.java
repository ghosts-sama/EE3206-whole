package uno.util;

import java.util.ArrayList;
import java.util.List;

import uno.model.game.ScoreBoard;
import uno.model.player.Player;

public final class ScoreFormatter {

    private ScoreFormatter() {
    }

    public static String ranking(ScoreBoard board) {
        List<String> lines = new ArrayList<>();
        int rank = 1;
        for (Player player : board.getRanking()) {
            lines.add(rank++ + ". " + player.getName() + " - " + board.getScore(player) + " pts");
        }
        return String.join("\n", lines);
    }

}