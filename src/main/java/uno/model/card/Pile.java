package uno.model.card;

import uno.exception.InvalidCardException;

public class Pile<T extends Card> {

    protected final java.util.List<T> cards = new java.util.ArrayList<>();

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public void push(T card) {
        if (card == null) {
            throw new InvalidCardException("Cannot put null into a pile");
        }
        cards.add(card);
    }

    public void addAll(java.util.Collection<? extends T> more) {
        if (more == null) {
            return;
        }
        for (T card : more) {
            push(card);
        }
    }

    public T peek() {
        return cards.isEmpty() ? null : cards.get(cards.size() - 1);
    }

    public T pop() {
        return cards.isEmpty() ? null : cards.remove(cards.size() - 1);
    }

    public java.util.List<T> getCards() {
        return java.util.Collections.unmodifiableList(cards);
    }

    public void shuffle(java.util.Random random) {
        java.util.Collections.shuffle(cards, random);
    }

    public void clear() {
        cards.clear();
    }
}
