package uno.model.card;

import uno.exception.InvalidCardException;

public class NumberCard extends ColorCard {

    public static final int MIN_NUMBER = 0;
    public static final int MAX_NUMBER = 9;

    private final int number;

    public NumberCard(Color color, int number) {
        super(color);
        if (number < MIN_NUMBER || number > MAX_NUMBER) {
            throw new InvalidCardException("Number card value must be between 0 and 9, got: " + number);
        }
        this.number = number;
    }

    public int getNumber() {
        return number;
    }

    @Override
    public String getSymbol() {
        return String.valueOf(number);
    }

    @Override
    public int getPointValue() {
        return number;
    }

    @Override
    public boolean isPlayableOn(Card topDiscard, Color currentColor) {
        if (topDiscard == null) {
            return true;
        }
        if (super.isPlayableOn(topDiscard, currentColor)) {
            return true;
        }
        return topDiscard instanceof NumberCard other && other.number == number;
    }

    @Override
    public boolean equals(Object other) {
        return super.equals(other) && ((NumberCard) other).number == number;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + number;
    }
}
