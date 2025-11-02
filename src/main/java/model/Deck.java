package model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a collection of cards
 */
public class Deck {
    /**
     * Collection of cards
     * Using a Deque because it works like a real deck of cards
     */
    private Deque<Card> deck;

    /**
     * Creates a new deck composed of all 40 playing cards and shuffles them
     */
    public Deck() {
        // Creating a temporary list so i can use the shuffle method
        List<Card> cards = new ArrayList<>();
        for (Card.CardSeed seme : Card.CardSeed.values()) {
            for (Card.CardName valore : Card.CardName.values()) {
                cards.add(new Card(seme, valore));
            }
        }
        Collections.shuffle(cards);
        // Converting the list into a Deque
        deck = new ArrayDeque<>(cards);
    }

    /**
     * Method used to get n cards from top of the deck
     * @param n the number of cards
     * @return a List of n cards from the deck
     */
    public List<Card> getCards(int n) {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Card card = deck.pollFirst();
            cards.add(card);
        }
        return cards;
    }

    public List<Card> getCardList() {
        return deck.stream().toList();
    }

    /**
     * Visual representation of the deck
     * @return a String with all card in the deck in order
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for(Card card : deck) {
            sb.append(card);
            sb.append("\n");
        }
        return sb.toString();
    }
}