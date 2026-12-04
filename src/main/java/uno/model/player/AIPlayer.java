package uno.model.player;

import uno.ai.AIStrategy;
import uno.config.RuleSet;
import uno.exception.InvalidConfigurationException;
import uno.model.game.GameState;
import uno.model.game.Move;

public class AIPlayer extends Player {

    private AIStrategy strategy;

    public AIPlayer(String name, AIStrategy strategy) {
        super(name);
        setStrategy(strategy);
    }

    public final void setStrategy(AIStrategy strategy) {
        if (strategy == null) {
            throw new InvalidConfigurationException("AI strategy must not be null");
        }
        this.strategy = strategy;
    }

    public AIStrategy getStrategy() {
        return strategy;
    }

    @Override
    public boolean isHuman() {
        return false;
    }

    @Override
    public Move chooseMove(GameState state, RuleSet ruleSet) {
        return strategy.decideMove(state, getHand(), ruleSet);
    }
}
