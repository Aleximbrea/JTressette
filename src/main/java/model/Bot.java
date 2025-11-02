package model;

import model.utils.UniqueNameManager;

import java.util.Arrays;

public class Bot extends Player{

    /**
     * Strategy that the bot uses to choose a card
     */
    private final GameStrategy strategy;

    /**
     * Creates a new Bot player with a random name
     */
    public Bot(GameStrategies strategy) {
        // Finding a random name in the array
        super(UniqueNameManager.getInstance().getUniqueBotName());
        this.strategy = strategy.getGameStrategy();
    }

    /**
     * Constructor with random game strategy
     */
    public Bot() {
        super(UniqueNameManager.getInstance().getUniqueBotName());
        this.strategy = GameStrategies.ADVANCED.getGameStrategy();
    }



    /**
     * Using bot strategy to choose a card to play
     * @return the card chosen
     */
    public Card chooseCard(Card.CardSeed currentSeed) {
        if (cards.isEmpty()) {
            throw new IllegalStateException("No cards to play!");
        }
        return strategy.chooseCard(this, currentSeed);
    }

    public Gesture chooseGesture(Card.CardSeed currentSeed) {
        return strategy.chooseGesture(this, currentSeed);
    }

    private GameStrategy randomGameStrategy() {
        return Arrays.stream(GameStrategies.values()).findAny().get().getGameStrategy();
    }

    public GameStrategy getStrategy() {
        return strategy;
    }

    /**
     * Info about the card played by the bot
     * @param player the bot who played
     * @param card the card played
     * @param gesture gesture used
     */
    public record PlayedCardInfo(Player player, Card card, Gesture gesture) {
    }


    /**
     * Enum of game strategies
     */
    public enum GameStrategies {
        SIMPLE(new SimpleStrategy()),
        AGGRESSIVE(new AggressiveStrategy()),
        ADVANCED(new AdvancedStrategy());

        final GameStrategy gameStrategy;

         GameStrategies(GameStrategy gameStrategy) {
             this.gameStrategy = gameStrategy;
         }

        public GameStrategy getGameStrategy() {
            return gameStrategy;
        }
    }
}
