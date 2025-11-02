package model;

import java.util.Comparator;
import java.util.List;

/**
 * Always choose the most valuable card
 */
class AggressiveStrategy implements GameStrategy {

    @Override
    public Card chooseCard(Bot bot, Card.CardSeed currentSeed) {
        List<Card> cards = bot.getCards();
        if (cards == null || cards.isEmpty()) {
            throw new IllegalArgumentException("No cards to play!");
        }

        // If it has cards of the current seed, prioritizes them
        List<Card> seedCards = cards.stream()
                .filter(card -> card.getSeed().equals(currentSeed))
                .toList();

        if (!seedCards.isEmpty() && currentSeed != null) {
            // Plays the highest value card of the current suit
            return seedCards.stream()
                    .max(Comparator.comparingInt(c -> c.getName().getValue()))
                    .orElse(cards.getFirst());
        }

        // Otherwise plays the highest value card available
        return cards.stream()
                .max(Comparator.comparingInt(c -> c.getName().getValue()))
                .orElse(cards.getFirst());
    }

    @Override
    public Gesture chooseGesture(Bot bot, Card.CardSeed currentSeed) {
        return null;
    }
}