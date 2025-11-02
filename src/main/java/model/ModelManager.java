package model;

import java.util.Observable;

import model.utils.PlayerStatsManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class that manages the flow of the game
 */
public class ModelManager extends Observable {

    /**
     * ModelManager is a singleton class
     */
    private static ModelManager instance;
    /**
     * Instance of the real player
     */
    private PlayerImpl realPlayer;
    /**
     * The current game
     */
    private Game currentGame;
    /**
     * Used for Logging
     */
    private static final Logger logger = LoggerFactory.getLogger(ModelManager.class);

    private ModelManager() {
        logger.debug("STARTED");
        realPlayer = PlayerImpl.getInstance();
    }

    public static ModelManager getInstance() {
        if (instance == null)
            instance = new ModelManager();
        return instance;
    }

    /**
     * Creates a new Game and notifies observer that the game has started
     * @param winThreshold points needed to win the game
     * @param nOfPlayers the number of players
     */
    public void startNewGame(int winThreshold, int nOfPlayers) {
        try {
            logger.info("STARTING NEW GAME");
            currentGame = new Game(winThreshold, nOfPlayers);
            notifyEvent(GameEvent.GAME_STARTED, currentGame);
            currentGame.startMatch();
        } catch (Exception e) {
            notifyEvent(GameEvent.ERROR, e.getMessage());
            e.printStackTrace();
            logger.error("AN ERROR OCCURRED WHILE STARTING NEW GAME");
        }
    }

    /**
     * After the game has started this controls the game flow making each player play
     */
    public void makeNextMove() {
        Match currentMatch = currentGame.getCurrentMatch();
        if (currentMatch.getRoundManager() == null && !currentMatch.getState().equals(Match.MatchState.ENDED))
            throw new NullPointerException("Round not started");
        currentMatch.getRoundManager().handlePlayerTurn();

    }

    /**
     * Notifies an event to the observers and sends Object data
     * @param eventType the type of event
     * @param data event data
     */
    public void notifyEvent(GameEvent eventType, Object data) {
        setChanged();
        notifyObservers(new EventData(eventType, data));
    }

    public PlayerImpl getRealPlayer() {
        return realPlayer;
    }

    public Game getCurrentGame() {
        if (currentGame == null)
            throw new NullPointerException("Game is not started yet!");
        return currentGame;
    }


    /**
     * Enum used for game events
     */
    public enum GameEvent {
        GAME_STARTED,
        MATCH_STARTED,
        ROUND_STARTED,
        PLAYER_TURN,
        CARD_PLAYED,
        ROUND_ENDED,
        MATCH_ENDED,
        GAME_ENDED,
        MORTO_TURN,
        BOT_TURN,
        ERROR
    }

    /**
     * Object used to notify observers
     * @param eventType type of event
     * @param data event data
     */
    public record EventData(GameEvent eventType, Object data) {
    }


}
