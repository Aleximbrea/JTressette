package model;

/**
 * Strategy patter interface for Bots
 */
public interface GameStrategy {
    /**
     * Method that chooses a card in a list of cards
     * @param bot reference to bot playing
     * @return the card chosen
     */
    public Card chooseCard(Bot bot, Card.CardSeed currentSeed);

    public Gesture chooseGesture(Bot bot, Card.CardSeed currentSeed);
}
