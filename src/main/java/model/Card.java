package model;

import java.util.List;
import java.util.Objects;

/**
 * This class represents a game card with a name and a seed
 */
public class Card {

    /**
     * The name of the card of type enum with its associated value
     */
    private final CardName name;
    /**
     * The seed of the card of type enum
     */
    private final CardSeed seed;

    /**
     * Creates a new card with given name and seed
     * @param seed new card's seed
     * @param name new card's name
     */
    public Card(CardSeed seed, CardName name) {
        this.seed = seed;
        this.name = name;
    }

    /**
     * Returns the name of the card
     * @return the name of the card
     */
    public CardName getName() {
        return name;
    }

    /**
     * Returns the seed of the card
     * @return the seed of the card
     */
    public CardSeed getSeed() {
        return seed;
    }

    /**
     * Returns the value of a given card
     * @param card the card whose value we want to know
     * @return the value of the given card
     */
    public static double calculateCardPoints(Card card) {
        return switch (card.getName()) {
            case ASSO -> 1.0;
            case TRE, DUE, RE, CAVALLO, FANTE -> 1.0 / 3.0;
            default -> 0.0;
        };
    }

    /**
     * Returns the value of a list of cards
     * @param cards the cards whose value we want to know
     * @return the value of the cards
     */
    public static double calculateRoundPoints(List<Card> cards) {
        return cards.stream()
                .mapToDouble(Card::calculateCardPoints)
                .sum();
    }

    @Override
    public String toString() {
        return name + " DI " + seed;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return name == card.name && seed == card.seed;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, seed);
    }


    /**
     * Enum for the name of the card
     * Each name is associated with the value of the card where 10 is the best and 1 the worse
     */
    public enum CardName {
        ASSO(8),
        DUE(9),
        TRE(10),
        QUATTRO(1),
        CINQUE(2),
        SEI(3),
        SETTE(4),
        FANTE(5),
        CAVALLO(6),
        RE(7);

        private final int value;

        CardName(int value) {
            this.value = value;
        }

        /**
         * Returns the value of the card
         * The most valuable is 10
         * The worse is 1
         * @return the value of the card
         */
        public int getValue() {
            return value;
        }
    }

    /**
     * Italian card seeds
     */
    public enum CardSeed {
        DENARI,
        COPPE,
        SPADE,
        BASTONI
    }
}
