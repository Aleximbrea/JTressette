package controller;

import model.*;
import model.utils.PlayerStatsManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import view.AudioManager;
import view.ViewManager;
import view.game.GestureManager;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Initializes the game
 */
public class Controller {
    /**
     * Used for logging
     */
    private static final Logger logger = LoggerFactory.getLogger(Controller.class);
    /**
     * Manages the view
     */
    private final ViewManager view;
    /**
     * Manages the model
     */
    private final ModelManager modelManager;
    /**
     * Used to update played time
     */
    private LocalDateTime startTime;

    public Controller() {
        // Initializes the model
        modelManager= ModelManager.getInstance();
        // Initializes the view
        view =  new ViewManager(this);
        // Making view observe the model
        modelManager.addObserver(view);
        setupHomeListeners();
        view.setOnGamePanelInitializedListener(this::setupGameListeners);
    }

    private void setupHomeListeners() {
        view.getPlayButton().addActionListener(e -> onPlayButtonClicked());
    }

    /**
     * Initializes game panel listeners after it has been shown
     */
    private void setupGameListeners() {
        view.setOnCardClickListener(this::onCardClicked);
        view.setGestureListener(this::onGestureButtonClick);
        view.setPlayAgainButtonListener(e -> onPlayAgainClicked());
        view.setReturnHomeButtonListener(e -> onHomepageClicked());
    }

    /**
     * Method called when play button is clicked
     * Initializes a new game with given threshold and number of players
     */
    private void onPlayButtonClicked() {
        int threshold = view.getWinThreshold();
        int numPlayers = view.getNumberOfPlayers();

        modelManager.startNewGame(threshold, numPlayers);
        AudioManager.getInstance().play("button_click");
        logger.debug("Play button clicked: threshold={}, players={}", threshold, numPlayers);
    }

    /**
     * Makes the gesture manager select players gesture
     * @param event record containing gesture type and player
     */
    private void onGestureButtonClick(GestureManager.GestureSelectionEvent event) {
        logger.debug("Gesture selected: {} for {}", event.gesture(), event.player().getName());
        view.setSelectedGestures(event.player(), event.gesture());
    }

    /**
     * Called when play again button is pressed
     * Starts a new game with the same settings as previous
     */
    private void onPlayAgainClicked() {
        logger.debug("Play again clicked");
        Game currentGame = modelManager.getCurrentGame();
        modelManager.startNewGame(currentGame.getWinThreshold(), currentGame.getNumOfPlayers());
    }

    /**
     * Click on button "Back to Homepage"
     * Returns to homepage
     */
    private void onHomepageClicked() {
        logger.debug("Homepage clicked");
        view.showHomePanel();
        // Re initializing listeners
        setupHomeListeners();
    }

    /**
     * When the player click on a card
     * @param card the card clicked
     */
    private void onCardClicked(Card card) {
        logger.debug("Card clicked: {}", card.getName());

        Game currentGame = modelManager.getCurrentGame();
        if (currentGame == null || currentGame.isGameEnded()) {
            logger.warn("Game is not active");
            return;
        }

        Match currentMatch = currentGame.getCurrentMatch();
        if (currentMatch == null || currentMatch.getState().equals(Match.MatchState.ENDED)) {
            logger.warn("Match is not active");
            return;
        }

        // Finding the player that has the clicked card
        Player cardPlayer;
        if (PlayerImpl.getInstance().getCards().contains(card)) {
            cardPlayer = PlayerImpl.getInstance();
        } else {
            cardPlayer = currentMatch.getPlayerOrder().stream()
                    .filter(p -> p instanceof Morto)
                    .findFirst()
                    .orElse(null);
        }

        if (cardPlayer == null) {
            logger.warn("Card player not found");
            return;
        }

        // Finding if its this players turn
        if (!currentMatch.getRoundManager().getCurrentPlayer().equals(cardPlayer)) {
            logger.warn("Not this player's turn");
            return;
        }

        // Getting gesture selected by the player
        Gesture gesture = view.getSelectedGesture(cardPlayer);

        // Playing the clicked card
        currentMatch.playCard(cardPlayer, card, gesture);
    }

    /**
     * When a game starts making model start the match
     */
    public void handleGameStart() {
        logger.debug("GAME STARTED");
        PlayerStatsManager.getInstance().incrementGamesPlayed();
        startTime = LocalDateTime.now();
    }

    /**
     * When a game starts making model start the match
     */
    public void handleMatchStart(Match.MatchInfo matchInfo) {
        logger.debug("MATCH STARTED");
        matchInfo.currentMatch().getRoundManager().startRound(matchInfo.starterPlayer());
    }

    /**
     * When round starts making the starter player do the first move
     */
    public void handleRoundStart() {
        logger.debug("ROUND STARTED");
        modelManager.makeNextMove();
    }

    /**
     * After a card is played continuing with the next if game is not over
     * @param cardInfo info about played card
     */
    public void handleCardPlay(Bot.PlayedCardInfo cardInfo) {
        logger.debug("CARD PLAYED: {}", cardInfo.player().getName());
        AudioManager.getInstance().play("card");

        // Next move
        if (!modelManager.getCurrentGame().getCurrentMatch().getState().equals(Match.MatchState.ENDED))
            modelManager.makeNextMove();
    }

    /**
     * Every round end updates playtime and checks if match is over
     * @param result results of round
     */
    public void handleRoundEnd(RoundManager.RoundResult result) {
        logger.debug("ROUND ENDED");

        // Updating time played
        PlayerStatsManager.getInstance().addPlayTime(
                (int) Duration.between(startTime, LocalDateTime.now()).getSeconds()
        );
        modelManager.getCurrentGame().getCurrentMatch().onRoundEnd(result);
    }

    /**
     * When match ends if game isn't ended starting a new match
     */
    public void handleMatchEnd() {
        logger.debug("MATCH ENDED");
        if (!modelManager.getCurrentGame().isGameEnded())
            modelManager.getCurrentGame().startMatch();
    }

    /**
     * When its bot's turn waiting a few seconds before playing the card
     * @param bot the bot playing
     */
    public void handleBotTurn(Bot bot) {
        logger.debug("BOT TURN: {}", bot.getName());

        int waitTime = (int) ((Math.random() * 5000) + 1000);

        // If the bot has to play the last card decreasing thinking timer to max 2 seconds
        if (bot.getCards().size() == 1)
            waitTime = (int) ((Math.random() * 1000) + 1000);

        Timer timer = new Timer(waitTime, e -> {
            modelManager.getCurrentGame()
                    .getCurrentMatch().makeBotPlay(bot);
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * Showing game over banner
     * @param winningTeam the team who won the game
     */
    public void handleGameEnd(Team winningTeam) {
        // Updating score
        PlayerStatsManager.getInstance().updateAverageScore(
                PlayerImpl.getInstance().getTeam().getScore()
        );

        // If winning team contain the player then updating player won games and playing win sound
        if (winningTeam.getPlayers().contains(PlayerImpl.getInstance())) {
            PlayerStatsManager.getInstance().incrementGamesWon();
        }
    }

    public boolean isGameEnded() {
        return modelManager.getCurrentGame().isGameEnded();
    }


}
