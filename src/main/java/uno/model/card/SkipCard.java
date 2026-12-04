package uno.model.card;

public class SkipCard extends ActionCard {

    public SkipCard(Color color) {
        super(color);
    }

    @Override
    public String getSymbol() {
        return "Skip";
    }

    @Override
    public boolean isPlayableOn(Card topDiscard, Color currentColor) {
        return super.isPlayableOn(topDiscard, currentColor) || sameTypeAs(topDiscard);
    }
}
