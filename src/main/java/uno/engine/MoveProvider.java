package uno.engine;

import uno.config.RuleSet;
import uno.model.game.GameState;
import uno.model.game.Move;
import uno.model.player.Hand;

public interface MoveProvider {

    Move getMove(GameState state, Hand hand, RuleSet ruleSet);
}
