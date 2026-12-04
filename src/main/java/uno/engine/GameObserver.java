package uno.engine;

import uno.model.game.GameState;
import uno.model.game.ScoreBoard;
import uno.model.player.Player;

public interface GameObserver {

    void onGameUpdated(GameState state);

    void onMessage(String message);

    void onGameOver(Player winner, ScoreBoard scoreBoard);
}
