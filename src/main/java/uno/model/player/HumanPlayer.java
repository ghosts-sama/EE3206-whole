package uno.model.player;

import uno.config.RuleSet;
import uno.engine.MoveProvider;
import uno.exception.UnoException;
import uno.model.game.GameState;
import uno.model.game.Move;

public class HumanPlayer extends Player {

    private MoveProvider moveProvider;

    public HumanPlayer(String name) {
        super(name);
    }

    public HumanPlayer(String name, MoveProvider moveProvider) {
        super(name);
        this.moveProvider = moveProvider;
    }

    public void setMoveProvider(MoveProvider moveProvider) {
        this.moveProvider = moveProvider;
    }

    public MoveProvider getMoveProvider() {
        return moveProvider;
    }

    @Override
    public boolean isHuman() {
        return true;
    }

    @Override
    public Move chooseMove(GameState state, RuleSet ruleSet) {
        if (moveProvider == null) {
            throw new UnoException("Human player has no move provider attached");
        }
        return moveProvider.getMove(state, getHand(), ruleSet);
    }
}
