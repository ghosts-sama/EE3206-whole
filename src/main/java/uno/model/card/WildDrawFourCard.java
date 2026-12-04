package uno.model.card;

public class WildDrawFourCard extends WildCard {

    public static final int DRAW_AMOUNT = 4;

    @Override
    public String getSymbol() {
        return "W+4";
    }

    @Override
    public String getName() {
        return "Wild +4";
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof WildDrawFourCard;
    }

    @Override
    public int hashCode() {
        return WildDrawFourCard.class.hashCode();
    }
}
