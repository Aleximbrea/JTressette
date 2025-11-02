package model;

import java.util.Comparator;
import java.util.List;

/**
 * Simple game strategy for bots, always play the less valuable card
 */
public class SimpleStrategy implements GameStrategy {

    @Override
    public Card chooseCard(Bot bot, Card.CardSeed currentSeed) {
        List<Card> cards = bot.getCards();
        if (cards == null || cards.isEmpty()) {
            throw new IllegalArgumentException("No cards to play!");
        }

        List<Card> seedCards = cards.stream()
                .filter(card -> card.getSeed().equals(currentSeed))
                .toList();

        if (!seedCards.isEmpty() && currentSeed != null) {
            return seedCards.stream()
                    .min(Comparator.comparingInt(c -> c.getName().getValue()))
                    .orElse(cards.getFirst());
        }

        return cards.stream()
                .min(Comparator.comparingInt(c -> c.getName().getValue()))
                .orElse(cards.getFirst());
    }

    @Override
    public Gesture chooseGesture(Bot bot, Card.CardSeed currentSeed) {
        return null;
    }
}