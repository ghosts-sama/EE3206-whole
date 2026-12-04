package uno.model.card;

import uno.exception.InvalidCardException;

public abstract class ColorCard extends Card {

    protected ColorCard(Color color) {
        super(color);
        if (color == Color.WILD) {
            throw new InvalidCardException("Colour cards cannot use the WILD colour");
        }
    }

    @Override
    public boolean isPlayableOn(Card topDiscard, Color currentColor) {
        if (topDiscard == null) {
            return true;
        }
        if (currentColor == getColor()) {
            return true;
        }
        return topDiscard.getColor() == getColor();
    }

    @Override
    public String getName() {
        return getColor().getLabel() + " " + getSymbol();
    }
}
