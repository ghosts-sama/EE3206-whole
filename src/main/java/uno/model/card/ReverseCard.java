package uno.model.card;

public class ReverseCard extends ActionCard {

    public ReverseCard(Color color) {
        super(color);
    }

    @Override
    public String getSymbol() {
        return "Reverse";
    }

    @Override
    public boolean isPlayableOn(Card topDiscard, Color currentColor) {
        return super.isPlayableOn(topDiscard, currentColor) || sameTypeAs(topDiscard);
    }
}
