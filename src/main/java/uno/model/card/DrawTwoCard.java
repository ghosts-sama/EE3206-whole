package uno.model.card;

public class DrawTwoCard extends ActionCard {

    public static final int DRAW_AMOUNT = 2;

    public DrawTwoCard(Color color) {
        super(color);
    }

    @Override
    public String getSymbol() {
        return "+2";
    }

    @Override
    public boolean isPlayableOn(Card topDiscard, Color currentColor) {
        return super.isPlayableOn(topDiscard, currentColor) || sameTypeAs(topDiscard);
    }
}
