package uno.model.card;

public final class CardFactory {

    private static final int ZEROS_PER_COLOR = 1;

    private static final int COPIES_PER_NUMBER = 2;

    private static final int COPIES_PER_ACTION = 2;

    private static final int WILD_COPIES = 4;

    public static final int STANDARD_DECK_SIZE = 108;

    private CardFactory() {
    }

    public static NumberCard createNumberCard(Color color, int number) {
        return new NumberCard(color, number);
    }

    public static SkipCard createSkipCard(Color color) {
        return new SkipCard(color);
    }

    public static ReverseCard createReverseCard(Color color) {
        return new ReverseCard(color);
    }

    public static DrawTwoCard createDrawTwoCard(Color color) {
        return new DrawTwoCard(color);
    }

    public static WildCard createWildCard() {
        return new WildCard();
    }

    public static WildDrawFourCard createWildDrawFourCard() {
        return new WildDrawFourCard();
    }

    public static Deck<Card> createStandardDeck() {
        Deck<Card> deck = new Deck<>();
        for (Color color : Color.values()) {
            if (color == Color.WILD) {
                continue;
            }
            for (int i = 0; i < ZEROS_PER_COLOR; i++) {
                deck.push(createNumberCard(color, 0));
            }
            for (int number = 1; number <= 9; number++) {
                for (int copy = 0; copy < COPIES_PER_NUMBER; copy++) {
                    deck.push(createNumberCard(color, number));
                }
            }
            for (int copy = 0; copy < COPIES_PER_ACTION; copy++) {
                deck.push(createSkipCard(color));
                deck.push(createReverseCard(color));
                deck.push(createDrawTwoCard(color));
            }
        }
        for (int i = 0; i < WILD_COPIES; i++) {
            deck.push(createWildCard());
            deck.push(createWildDrawFourCard());
        }
        return deck;
    }
}
