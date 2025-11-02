package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Abstract class of a player can be either a BOT or the real player
 */
public abstract class Player {
    /**
     * Player cards
     */
    protected List<Card> cards = new ArrayList<>();
    /**
     * Player name
     */
    protected String name;
    /**
     * When playing a card the player can make a gesture to comunicate with his teammate
     */
    protected Gesture gesture;
    /**
     * The card that the player has played
     */
    protected Card playedCard;

    /**
     * The team of the player
     */
    protected Team team;


    /**
     * Creates a new player with given name
     * @param name name of the player
     */
    protected Player(String name) {
        this.name = name;
    }

    /**
     * This method makes a player play a card using a gesture
     * The played card is removed from the player list of cards
     * @param card the card to play
     * @param gesture the gesture to use (can be null)
     */
    public void playCard(Card card, Gesture gesture) {
        this.playedCard = card;
        this.gesture = gesture;
        boolean removed = cards.remove(card);
        if (!removed)
            throw new CardNotFoundException("The player doesn't have that card");

    }

    /**
     * Resets the previous play of the player
     */
    public void resetPlay() {
        this.playedCard = null;
        this.gesture = null;
    }


    /**
     * Adds given cards to the player cards
     * @param cards the cards to give to the player
     */
    public void addCards(List<Card> cards) {
        this.cards.addAll(cards);
    }

    public List<Card> getCards() {
        return cards;
    }

    public Gesture getGesture() {
        return gesture;
    }

    public Card getPlayedCard() {
        return playedCard;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    /**
     * Exception for when the player has to play a card that it doesn't have
     */
    static class CardNotFoundException extends RuntimeException {
        public CardNotFoundException(String message) {
            super(message);
        }

    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(name, player.name) && Objects.equals(team, player.team);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, team);
    }
}
