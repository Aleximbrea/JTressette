package model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Manages the rounds of a match
 */
public class RoundManager {
    /**
     * A List of players with their playing order
     */
    private final List<Player> playerOrder;
    /**
     * The current player playing
     */
    private Player currentPlayer;
    /**
     * The player who started the round
     */
    private Player starterPlayer;
    /**
     * The current seed played by the starter of the round
     */
    private Card.CardSeed currentSeed;
    /**
     * The number of the round
     */
    private int roundNumber;
    /**
     * Logging
     */
    private static final Logger logger = LoggerFactory.getLogger(RoundManager.class);

    /**
     * Initializes a new RoundManager with the players in playing order
     * @param playerOrder player list
     */
    public RoundManager(List<Player> playerOrder) {
        this.playerOrder = new ArrayList<>(playerOrder);
        this.roundNumber = 1;
    }

    /**
     * Starts a new round
     * @param starter the player starting the round
     */
    public void startRound(Player starter) {
        this.starterPlayer = starter;
        this.currentPlayer = starter;
        this.currentSeed = null;

        ModelManager.getInstance().notifyEvent(
                ModelManager.GameEvent.ROUND_STARTED,
                new RoundInfo(roundNumber, currentPlayer)
        );
    }

    /**
     * Manages the turn of a player and moves to the next
     * If the player is a bot it automatically plays
     * If the player is the real player notifies observers
     */
    public void handlePlayerTurn() {
        if (allPlayersHavePlayed()) {
            endRound();
            return;
        }
        if (currentPlayer instanceof Bot bot) {
            // If its bot turn delegating bot play to view
            ModelManager.getInstance().notifyEvent(
                    ModelManager.GameEvent.BOT_TURN,
                    bot
            );
        } else if (currentPlayer instanceof PlayerImpl) {
            ModelManager.getInstance().notifyEvent(
                    ModelManager.GameEvent.PLAYER_TURN,
                    currentPlayer
            );
        } else if (currentPlayer instanceof Morto morto) {
            morto.setMortoTurn(true);
            ModelManager.getInstance().notifyEvent(
                    ModelManager.GameEvent.MORTO_TURN,
                    morto
            );
        }
    }

    /**
     * Manages the play of a player
     * @param player the player who made the play
     * @param card the card played
     * @param gesture the gesture used
     */
    public void playCard(Player player, Card card, Gesture gesture) {
        if (!player.equals(currentPlayer)) {
            throw new IllegalStateException("It's not this player's turn!");
        }
        if (currentSeed == null) {
            currentSeed = card.getSeed();
        }
        // If the player has a card of the same seed of the first played it must play that
        if (currentSeed != null && !card.getSeed().equals(currentSeed)) {
            boolean hasCurrentSeed = player.getCards().stream()
                    .anyMatch(c -> c.getSeed().equals(currentSeed));
            if (hasCurrentSeed) {
                throw new IllegalArgumentException("Must follow seed when possible!");
            }
        }
        player.playCard(card, gesture);
        // After playing card moving to next player
        moveToNextPlayer();


        ModelManager.getInstance().notifyEvent(
                ModelManager.GameEvent.CARD_PLAYED,
                new Bot.PlayedCardInfo(player, card, gesture)
        );


    }

    /**
     * Checks if all players of the round have played a card
     * @return true if all players have played a card
     */
    public boolean allPlayersHavePlayed() {
        return playerOrder.stream().allMatch(p -> p.getPlayedCard() != null);
    }

    /**
     * Finds next player in player's order and makes him play
     */
    private void moveToNextPlayer() {
        int nextPlayerIndex = (playerOrder.indexOf(currentPlayer) + 1) % playerOrder.size();
        currentPlayer = playerOrder.get(nextPlayerIndex);
    }

    /**
     * Finds the player who won the round and calculates the points of the cards
     * @return the result of the round
     */
    private RoundResult endRound() {
        Player roundWinner = determineRoundWinner();

        List<Card> playedCards = playerOrder.stream()
                .map(Player::getPlayedCard)
                .toList();

        double roundPoints = Card.calculateRoundPoints(playedCards);
        playerOrder.forEach(Player::resetPlay);
        // The winner of the round starts the next one
        starterPlayer = roundWinner;

        RoundResult result = new RoundResult(roundNumber, roundWinner, roundPoints);

        roundNumber++;

        // If it is a 2 player game giving another card to the players until the deck is empty
        if(playerOrder.size() == 2) {
            Deck deck = ModelManager.getInstance().getCurrentGame().getCurrentMatch().getDeck();
            if(deck.getCardList().size() >= 2) {
                for (Player p : playerOrder)
                    p.addCards(deck.getCards(1));
            }
        }


        ModelManager.getInstance().notifyEvent(
                ModelManager.GameEvent.ROUND_ENDED,
                result
        );
        return result;
    }

    /**
     * Based on played cards and the seed of the round returns the player who has played the best card
     * @return the player who won the round
     */
    private Player determineRoundWinner() {
        Player winner = starterPlayer;
        Card highestCard = starterPlayer.getPlayedCard();

        for (Player player : playerOrder) {
            Card playedCard = player.getPlayedCard();

            if (playedCard.getSeed().equals(currentSeed)) {
                if (highestCard == null ||
                        playedCard.getName().getValue() > highestCard.getName().getValue()) {
                    winner = player;
                    highestCard = playedCard;
                }
            }
        }

        return winner;
    }

    public Card.CardSeed getCurrentSeed() { return currentSeed; }
    public Player getCurrentPlayer() { return currentPlayer; }
    public Player getStarterPlayer() { return starterPlayer; }

    public record RoundInfo(int roundNumber, Player startingPlayer) {}
    public record RoundResult(int roundNumber, Player winner, double points) {}
}
