package uno.engine;

import java.util.Objects;

import uno.config.RuleSet;
import uno.exception.InvalidMoveException;
import uno.model.card.Card;
import uno.model.card.Color;
import uno.model.card.DrawTwoCard;
import uno.model.card.WildDrawFourCard;
import uno.model.game.GameState;
import uno.model.game.Move;
import uno.model.player.Hand;

/**
 * Stateless legality checker for the frozen C-side engine API.
 *
 * <p>The public signatures deliberately match the scaffold used by
 * {@code uno.ui.SwingUI} and {@code uno.test.AllTests}. Card-layer matching is
 * delegated to {@link Card#isPlayableOn(Card, Color)}; this class adds the
 * engine rules that need the whole table state: pending +2/+4 responses,
 * stacking switches, forced play and the wild colour requirement.</p>
 */
public final class RuleValidator {

    /**
     * Validates one complete move.
     *
     * @throws InvalidMoveException when the move is illegal for this state/hand
     */
    public void validateMove(Move move, GameState state, Hand hand, RuleSet ruleSet) {
        Objects.requireNonNull(move, "Move must not be null");
        Objects.requireNonNull(state, "Game state must not be null");
        Objects.requireNonNull(hand, "Hand must not be null");
        Objects.requireNonNull(ruleSet, "Rule set must not be null");

        switch (move.getType()) {
            case PLAY_CARD -> validatePlayCard(move, state, hand, ruleSet);
            case DRAW_CARD -> validateDraw(state, hand, ruleSet);
            case CALL_UNO -> {
                // Calling UNO is always allowed; the engine decides whether it
                // matches the player's current hand size.
            }
            case CHOOSE_COLOR -> throw new InvalidMoveException(
                    "A colour must be submitted together with a wild card, not on its own");
        }
    }

    private void validatePlayCard(Move move, GameState state, Hand hand, RuleSet ruleSet) {
        Card card = move.getCard();
        if (card == null) {
            throw new InvalidMoveException("No card was specified");
        }
        if (!hand.contains(card)) {
            throw new InvalidMoveException("That card is not in hand: " + card);
        }
        if (state.getPendingDrawCount() > 0) {
            if (!canStackOn(card, state.getTopDiscard(), ruleSet)) {
                throw new InvalidMoveException("There are " + state.getPendingDrawCount()
                        + " pending draw cards; only a legal stacking card may be played");
            }
            requireColorForWild(move, card);
            return;
        }
        if (!card.isPlayableOn(state.getTopDiscard(), state.getCurrentColor())) {
            throw new InvalidMoveException("That card cannot be played on top card "
                    + state.getTopDiscard()
                    + " (current colour " + colorLabel(state.getCurrentColor()) + ")");
        }
        requireColorForWild(move, card);
    }

    private void requireColorForWild(Move move, Card card) {
        if (!card.isWild()) {
            return;
        }
        Color chosen = move.getChosenColor();
        if (chosen == null || chosen == Color.WILD) {
            throw new InvalidMoveException("A Wild card must be played with a valid colour");
        }
    }

    private void validateDraw(GameState state, Hand hand, RuleSet ruleSet) {
        if (state.getPendingDrawCount() > 0) {
            return;
        }
        if (ruleSet.isForcePlay() && hasPlayableCard(state, hand, ruleSet)) {
            throw new InvalidMoveException("Force-play rule: you must play a card when you have one");
        }
    }

    /**
     * The single authoritative playability check, used by the UI hint, the AI,
     * force-play and the engine. It owns the whole stacking decision, including
     * the top card, so {@code +2} can never answer a pending {@code +4}.
     */
    public boolean canPlay(Card card, GameState state, RuleSet ruleSet) {
        if (card == null || state == null || ruleSet == null) {
            return false;
        }
        if (state.getPendingDrawCount() > 0) {
            return canStackOn(card, state.getTopDiscard(), ruleSet);
        }
        return card.isPlayableOn(state.getTopDiscard(), state.getCurrentColor());
    }

    private boolean canStackOn(Card card, Card top, RuleSet ruleSet) {
        if (card == null || top == null || !ruleSet.isAllowStacking()) {
            return false;
        }
        if (top instanceof DrawTwoCard) {
            if (card instanceof DrawTwoCard) {
                return true;
            }
            return card instanceof WildDrawFourCard && ruleSet.isAllowDrawFourOnDrawTwo();
        }
        if (top instanceof WildDrawFourCard) {
            // A +2 never answers a +4; another +4 can keep the chain going.
            return card instanceof WildDrawFourCard;
        }
        return false;
    }

    private boolean hasPlayableCard(GameState state, Hand hand, RuleSet ruleSet) {
        for (Card card : hand.getCards()) {
            if (canPlay(card, state, ruleSet)) {
                return true;
            }
        }
        return false;
    }

    private String colorLabel(Color color) {
        return color == null ? "none" : color.getLabel();
    }
}
