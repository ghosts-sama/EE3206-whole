package uno.model.player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import uno.exception.InvalidCardException;
import uno.model.card.Card;

public class Hand {

    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        if (card == null) {
            throw new InvalidCardException("Cannot add null to a hand");
        }
        cards.add(card);
    }

    public Card remove(Card card) {
        if (card == null || !cards.remove(card)) {
            throw new InvalidCardException("Card not in hand: " + card);
        }
        return card;
    }

    public boolean contains(Card card) {
        return card != null && cards.contains(card);
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public void clear() {
        cards.clear();
    }

    public int totalPoints() {
        int total = 0;
        for (Card card : cards) {
            total += card.getPointValue();
        }
        return total;
    }

    @Override
    public String toString() {
        return cards.toString();
    }
}
