package uno.model.card;

public abstract class ActionCard extends ColorCard {

    public static final int ACTION_POINT_VALUE = 20;

    protected ActionCard(Color color) {
        super(color);
    }

    @Override
    public int getPointValue() {
        return ACTION_POINT_VALUE;
    }

    protected boolean sameTypeAs(Card topDiscard) {
        return topDiscard != null && topDiscard.getClass() == getClass();
    }
}
