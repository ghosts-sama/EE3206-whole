package uno.model.card;

public class WildCard extends Card {

    public static final int WILD_POINT_VALUE = 50;

    public WildCard() {
        super(Color.WILD);
    }

    @Override
    public String getSymbol() {
        return "Wild";
    }

    @Override
    public String getName() {
        return "Wild";
    }

    @Override
    public int getPointValue() {
        return WILD_POINT_VALUE;
    }

    @Override
    public boolean isPlayableOn(Card topDiscard, Color currentColor) {
        return true;
    }
}
