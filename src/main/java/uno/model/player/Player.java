package uno.model.player;

import uno.config.RuleSet;
import uno.exception.InvalidConfigurationException;
import uno.model.game.GameState;
import uno.model.game.Move;

public abstract class Player {

    private final String name;
    private final Hand hand = new Hand();

    protected Player(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidConfigurationException("Player name must not be blank");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public int handSize() {
        return hand.size();
    }

    public abstract boolean isHuman();

    public abstract Move chooseMove(GameState state, RuleSet ruleSet);

    @Override
    public String toString() {
        return name + " (" + handSize() + " cards)";
    }
}
