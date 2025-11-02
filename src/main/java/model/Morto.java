package model;

/**
 * Represents the "morto" in a game of 3 people
 */
public class Morto extends Player {


    /**
     * Flag to indicate if this is the morto's turn or the controlling player's turn
     */
    private boolean isMortoTurn = false;

    /**
     * Creates a morto player controlled by the given player
     */
    public Morto() {
        super("Morto");
    }

    /**
     * Plays a card for the morto
     * @param card the card to play
     * @param gesture the gesture to use
     */
    @Override
    public void playCard(Card card, Gesture gesture) {
        if (!isMortoTurn) {
            throw new IllegalStateException("It's not the morto's turn!");
        }
        super.playCard(card, gesture);
        isMortoTurn = false;
    }

    /**
     * Sets flag that its morto's turn
     * @param isMortoTurn boolean flag
     */
    public void setMortoTurn(boolean isMortoTurn) {
        this.isMortoTurn = isMortoTurn;
    }
}
