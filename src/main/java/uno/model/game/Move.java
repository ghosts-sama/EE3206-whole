package uno.model.game;

import java.util.Objects;

import uno.model.card.Card;
import uno.model.card.Color;

public final class Move {

    private final MoveType type;
    private final Card card;
    private final Color chosenColor;
    private final boolean callUno;

    private Move(MoveType type, Card card, Color chosenColor, boolean callUno) {
        this.type = Objects.requireNonNull(type, "Move type must not be null");
        this.card = card;
        this.chosenColor = chosenColor;
        this.callUno = callUno;
    }

    public static Move playCard(Card card) {
        return playCard(card, null, false);
    }

    public static Move playCard(Card card, boolean callUno) {
        return playCard(card, null, callUno);
    }

    public static Move playCard(Card card, Color chosenColor, boolean callUno) {
        return new Move(MoveType.PLAY_CARD, card, chosenColor, callUno);
    }

    public static Move drawCard() {
        return new Move(MoveType.DRAW_CARD, null, null, false);
    }

    public static Move callUno() {
        return new Move(MoveType.CALL_UNO, null, null, true);
    }

    public static Move chooseColor(Color color) {
        return new Move(MoveType.CHOOSE_COLOR, null, color, false);
    }

    public MoveType getType() {
        return type;
    }

    public Card getCard() {
        return card;
    }

    public Color getChosenColor() {
        return chosenColor;
    }

    public boolean isCallUno() {
        return callUno;
    }

    @Override
    public String toString() {
        return switch (type) {
            case PLAY_CARD -> "Play " + card
                    + (chosenColor == null ? "" : " (colour " + chosenColor.getLabel() + ")");
            case DRAW_CARD -> "Draw";
            case CALL_UNO -> "Call UNO";
            case CHOOSE_COLOR -> "Choose colour " + (chosenColor == null ? "?" : chosenColor.getLabel());
        };
    }
}
