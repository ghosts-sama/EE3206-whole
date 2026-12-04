package uno.engine;

import uno.config.RuleSet;
import uno.model.card.Card;
import uno.model.card.DrawTwoCard;
import uno.model.card.ReverseCard;
import uno.model.card.SkipCard;
import uno.model.card.WildDrawFourCard;
import uno.model.game.GameState;

/**
 * Resolves the effect of a played (or opening) card.
 *
 * <p>The method mutates only the pending-draw total on the supplied state; the
 * engine owns turn advancement and direction changes. This matches the
 * scaffold contract expected by {@code uno.test.AllTests}.</p>
 */
public final class EffectResolver {

    public record EffectResult(boolean skipNext, boolean reverse, int drawAmount) {

        public boolean hasAnyEffect() {
            return skipNext || reverse || drawAmount > 0;
        }
    }

    public EffectResult resolve(Card card, GameState state, RuleSet ruleSet) {
        if (card == null || state == null) {
            return new EffectResult(false, false, 0);
        }
        if (card instanceof WildDrawFourCard) {
            return draw(state, WildDrawFourCard.DRAW_AMOUNT);
        }
        if (card instanceof DrawTwoCard) {
            return draw(state, DrawTwoCard.DRAW_AMOUNT);
        }
        if (card instanceof SkipCard) {
            return new EffectResult(true, false, 0);
        }
        if (card instanceof ReverseCard) {
            return new EffectResult(false, true, 0);
        }
        return new EffectResult(false, false, 0);
    }

    private EffectResult draw(GameState state, int amount) {
        state.setPendingDrawCount(state.getPendingDrawCount() + amount);
        return new EffectResult(false, false, amount);
    }
}
