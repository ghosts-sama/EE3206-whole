package uno.model.card;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import uno.exception.EmptyDeckException;

public class Deck<T extends Card> extends Pile<T> {

    private static final int KEEP_TOP = 1;

    private final Random random;

    public Deck() {
        this(new Random());
    }

    public Deck(Random random) {
        this.random = (random == null) ? new Random() : random;
    }

    public T draw() {
        T card = pop();
        if (card == null) {
            throw new EmptyDeckException("Draw pile is empty");
        }
        return card;
    }

    @SuppressWarnings("unchecked")
    public int recycleFrom(DiscardPile discardPile) {
        if (discardPile == null) {
            return 0;
        }
        List<Card> rest = discardPile.takeAllButTop(KEEP_TOP);
        for (Card card : rest) {
            cards.add((T) card);
        }
        if (!cards.isEmpty()) {
            shuffle(random);
        }
        return rest.size();
    }

    public int remaining() {
        return size();
    }

    public List<T> snapshot() {
        return new ArrayList<>(cards);
    }
}
