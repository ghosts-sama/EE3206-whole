package uno.model.card;

import java.util.ArrayList;
import java.util.List;

public class DiscardPile extends Pile<Card> {

    public void play(Card card) {
        push(card);
    }

    public Card top() {
        return peek();
    }

    public List<Card> takeAllButTop(int keepTop) {
        List<Card> taken = new ArrayList<>();
        if (keepTop < 0) {
            keepTop = 0;
        }
        int keep = Math.min(keepTop, cards.size());
        int moveCount = cards.size() - keep;
        for (int i = 0; i < moveCount; i++) {
            taken.add(cards.remove(0));
        }
        return taken;
    }

    public void reset() {
        clear();
    }
}
