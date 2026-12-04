package uno.ui;

import java.util.List;

import uno.model.card.Card;
import uno.model.card.Color;

public record TableSnapshot(
        String turnName,
        Card topCard,
        Color colour,
        String directionName,
        int pendingDraw,
        List<Opponent> opponents,
        List<Card> hand,
        List<Boolean> playable,
        String rulesText,
        boolean interactive) {

    public TableSnapshot {
        opponents = List.copyOf(opponents);
        hand = List.copyOf(hand);
        playable = List.copyOf(playable);
    }

    public record Opponent(String name, int cards, boolean current) {
    }
}