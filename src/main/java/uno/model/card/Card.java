package uno.model.card;

import java.util.Objects;

public abstract class Card {

    private final Color color;

    protected Card(Color color) {
        this.color = Objects.requireNonNull(color, "Card colour must not be null");
    }

    public Color getColor() {
        return color;
    }

    public boolean isWild() {
        return color == Color.WILD;
    }

    public abstract String getSymbol();

    public abstract String getName();

    public abstract int getPointValue();

    public abstract boolean isPlayableOn(Card topDiscard, Color currentColor);

    @Override
    public String toString() {
        return getName();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Card card = (Card) other;
        return color == card.color && getSymbol().equals(card.getSymbol());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), color, getSymbol());
    }
}
