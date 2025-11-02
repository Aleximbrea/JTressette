package view;

import controller.Controller;
import model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import view.game.*;
import view.home.NamePanel;
import view.home.PlayButton;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;
import java.util.function.Consumer;

/**
 * Observes the model and reacts on changes to update the view
 */
@SuppressWarnings("deprecation")
public class ViewManager implements Observer {

    private static final Logger logger = LoggerFactory.getLogger(ViewManager.class);
    /**
     * Main frame of the application
     */
    private final GameFrame gameFrame;
    /**
     * Banner for showing messages during the game
     */
    private final GameBanner gameBanner;
    /**
     * Display for team scores
     */
    private ScoreDisplay scoreDisplay;
    /**
     * Callback to controller method to setup listeners on the game panel (waiting to initialize it first)
     */
    private Runnable onGamePanelInitialized;
    /**
     * Reference to controller
     */
    private final Controller controller;

    public ViewManager(Controller controller) {
        gameFrame = new GameFrame();
        gameBanner = new GameBanner();

        gameBanner.setBounds(0, 0, gameFrame.getWidth(), 100);
        gameFrame.getGamePanel().add(gameBanner);
        this.controller = controller;
    }

    /**
     * Receives notifications from the model and manages the view
     * @param o     the observable object.
     * @param arg   an argument passed to the {@code notifyObservers}
     *                 method.
     */
    @Override
    public void update(Observable o, Object arg) {
        if (arg instanceof ModelManager.EventData eventData) {
            switch (eventData.eventType()) {
                case GAME_STARTED -> {
                    if (eventData.data() instanceof Game game) {
                        controller.handleGameStart();
                        handleGameStarted();
                    }
                }
                case MATCH_STARTED -> {
                    if (eventData.data() instanceof Match.MatchInfo info) {
                        handleMatchStarted();
                        controller.handleMatchStart(info);
                    }
                }
                case ROUND_STARTED -> {
                    if (eventData.data() instanceof RoundManager.RoundInfo info) {
                        handleRoundStarted(info);
                        controller.handleRoundStart();
                    }
                }
                case CARD_PLAYED -> {
                    if (eventData.data() instanceof Bot.PlayedCardInfo info) {
                        handleCardPlayed(info);
                        controller.handleCardPlay(info);
                    }
                }
                case PLAYER_TURN -> handlePlayerTurn();
                case BOT_TURN -> {
                    if (eventData.data() instanceof Bot bot) {
                        handleBotTurn(bot);
                    }
                }
                case ROUND_ENDED -> {
                    if (eventData.data() instanceof RoundManager.RoundResult result) {
                        handleRoundEnded(result);
                    }
                }
                case MATCH_ENDED -> handleMatchEnded();
                case MORTO_TURN -> {
                    if (eventData.data() instanceof Morto morto) {
                        handleMortoTurn(morto);
                    }
                }
                case GAME_ENDED -> {
                    if (eventData.data() instanceof Team winningTeam) {
                        handleGameEnded(winningTeam);
                    }
                }
            }
        }

    }

    /**
     * Show the gesture button of the given player as selected
     * @param player the player who made the gesture
     * @param gesture the gesture to select
     */
    public void setSelectedGestures(Player player, Gesture gesture) {
        gameFrame.getGamePanel().setSelectedGestures(player, gesture);
    }

    /**
     * Get selected gesture of a player from button selected
     * @param player player to get the gesture form
     * @return the gesture selected
     */
    public Gesture getSelectedGesture(Player player) {
        return gameFrame.getGamePanel().getSelectedGesture(player);
    }

    /**
     * Display game panel on the game frame and initializing listeners
     */
    public void showGamePanel() {
        gameFrame.showGamePanel();
        gameFrame.getGamePanel().initialize();

        if (onGamePanelInitialized != null) {
            onGamePanelInitialized.run();
        }
    }

    /**
     * Show home panels
     */
    public void showHomePanel() {
        gameFrame.showMenuPanel();
    }

    /**
     * Get reference to play button
     * @return play button reference
     */
    public PlayButton getPlayButton() {
        return gameFrame.getHomePanel().getPlayButton();
    }

    /**
     * Get the win threshold of the game
     * @return win threshold
     */
    public int getWinThreshold() {
        return gameFrame.getHomePanel().getStatsPanel().getThreshold();
    }

    public NamePanel getNamePanel() {
        return gameFrame.getHomePanel().getNamePanel();
    }

    /**
     * Get the number of players playing
     * @return number of players playing
     */
    public int getNumberOfPlayers() {
        return gameFrame.getHomePanel().getStatsPanel().getNumOfPlayers();
    }

    /**
     * At the start of the game showing game panel and resetting previous state
     */
    private void handleGameStarted() {
        logger.debug("GAME STARTED");
        showGamePanel();
        resetGamePanel();
        setupScoreDisplay();
    }

    /**
     * At the start of the match cleaning the table form played cards and resetting icons and gesture buttons
     */
    private void handleMatchStarted() {
        logger.debug("MATCH STARTED");
        redrawCards();
        setupPlayerIcons();
        setupGestureButtons();
    }

    /**
     * At the start of the round clearing all cards and activating the icon of the starting player
     * @param info information about the new round
     */
    private void handleRoundStarted(RoundManager.RoundInfo info) {
        logger.debug("ROUND STARTED");
        redrawCards();
        activatePlayerIcon(info.startingPlayer());
    }

    /**
     * Manages played card and gesture
     * Activates sound effects and animations
     * @param cardInfo information about the played card
     */
    private void handleCardPlayed(Bot.PlayedCardInfo cardInfo) {
        setSelectedGestures(cardInfo.player(), cardInfo.gesture());
        deactivatePlayerIcon(cardInfo.player());
        drawPlayedCard(cardInfo.player());
        Gesture gesture = cardInfo.gesture();
        if (gesture != null) {
            switch (gesture) {
                case BUSSO -> AudioManager.getInstance().play("knock");
                case VOLO -> AudioManager.getInstance().play("fly");
                case LISCIO -> AudioManager.getInstance().play("slide");
            }
        }
    }

    /**
     * Showing a banner with the winner of the round
     * @param result the result of the round
     */
    private void handleRoundEnded(RoundManager.RoundResult result) {
        logger.debug("ROUND ENDED");
        showRoundWinner(result.winner().getName());
        // Timer for showing round result and player cards
        Timer delayTimer = new Timer(2500, e -> {
            controller.handleRoundEnd(result);
            gameFrame.getGamePanel().deselectAllGestureButtons();
            redrawCards();
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }

    /**
     * When a match ends if the game isn't ended displaying a countdown of 3 seconds before starting new match
     */
    private void handleMatchEnded() {
        logger.debug("MATCH ENDED");
        if (!controller.isGameEnded()) {
            Timer delayTimer = new Timer(2500, e -> startMatchCountdown());
            delayTimer.setRepeats(false);
            delayTimer.start();
        }
    }

    /**
     * Countdown from 3 to 1
     */
    private void startMatchCountdown() {
        int[] countdown = {3};
        Timer countdownTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (countdown[0] > 0) {
                    AudioManager.getInstance().play("beep");
                    showMessage("New match in %d...".formatted(countdown[0]));
                    countdown[0]--;
                } else {
                    ((Timer) e.getSource()).stop();
                    controller.handleMatchEnd();
                    gameFrame.getGamePanel().getLayeredPane().revalidate();
                    gameFrame.getGamePanel().getLayeredPane().repaint();
                }
            }
        });
        countdownTimer.setInitialDelay(0);
        countdownTimer.start();
    }

    /**
     * Showing a banner signaling player turn
     */
    private void handlePlayerTurn() {
        logger.debug("PLAYER TURN");
        showYourTurn();
    }

    /**
     * Activates the icon of the bot whose playing
     * @param bot bot playing
     */
    private void handleBotTurn(Bot bot) {
        logger.debug("BOT TURN: {}", bot.getName());
        activatePlayerIcon(bot);
        controller.handleBotTurn(bot);
    }

    /**
     * Activating morto icon
     * @param morto reference to morto
     */
    private void handleMortoTurn(Morto morto) {
        logger.debug("MORTO TURN: {}", morto.getName());
        SwingUtilities.invokeLater(() -> activatePlayerIcon(morto));
    }

    /**
     * Shows a banner and plays a sound at the end of the game
     * @param winningTeam the winner of the game
     */
    private void handleGameEnded(Team winningTeam) {
        logger.debug("GAME ENDED");
        showGameOverBanner(winningTeam);
        controller.handleGameEnd(winningTeam);
        if (winningTeam.getPlayers().contains(PlayerImpl.getInstance())) {
            AudioManager.getInstance().play("win");
        } else {
            AudioManager.getInstance().play("lose");
        }
    }

    /**
     * Create and position the display for team scores when a game starts
     */
    private void setupScoreDisplay() {
        scoreDisplay = new ScoreDisplay();
        scoreDisplay.setBounds(
                gameFrame.getWidth() - scoreDisplay.getCalculatedWidth() - 20,
                20,
                scoreDisplay.getCalculatedWidth(),
                scoreDisplay.getCalculatedHeight()
        );
        gameFrame.getGamePanel().getLayeredPane().add(scoreDisplay, 200);
    }

    /**
     * Show a banner with the winner of the round
     * @param winnerName name of the winner of the round
     */
    private void showRoundWinner(String winnerName) {
        gameBanner.showRoundWinner(winnerName);
    }

    /**
     * Show a message on the banner
     * @param message the message to show
     */
    private void showMessage(String message) {
        gameBanner.showInfo(message);
    }

    /**
     * Show a banner to tell player that it is his turn
     */
    private void showYourTurn() {
        gameBanner.showYourTurn();
    }

    /**
     * Displaying game over banner when game ends
     * @param winningTeam the team who won the game
     */
    private void showGameOverBanner(Team winningTeam) {
        gameFrame.getGamePanel().getGameOverBanner().show(winningTeam);
    }

    /**
     * Draw all cards on the table
     */
    private void redrawCards() {
        gameFrame.getGamePanel().drawGame();
    }

    /**
     * Position a card on the table with a sliding animation
     * @param player the player who has played the card
     */
    private void drawPlayedCard(Player player) {
        gameFrame.getGamePanel().drawPlayedCardWithAnimation(player);
    }

    private void setupPlayerIcons() {
        gameFrame.getGamePanel().setupPlayerIcons();
    }

    private void setupGestureButtons() {
        gameFrame.getGamePanel().setupGestureButtons();
    }

    private void activatePlayerIcon(Player player) {
        gameFrame.getGamePanel().activatePlayerIcon(player);
    }

    private void deactivatePlayerIcon(Player player) {
        gameFrame.getGamePanel().deactivatePlayerIcon(player);
    }

    private void resetGamePanel() {
        gameFrame.getGamePanel().reset();
        removeScoreDisplay();
    }

    private void removeScoreDisplay() {
        if (scoreDisplay != null) {
            gameFrame.getGamePanel().getLayeredPane().remove(scoreDisplay);
            scoreDisplay = null;
            gameFrame.getGamePanel().getLayeredPane().revalidate();
            gameFrame.getGamePanel().getLayeredPane().repaint();
        }
    }

    public void setOnCardClickListener(Consumer<Card> listener) {
        gameFrame.getGamePanel().getCardRenderer().setCardClickListener(listener);
    }

    public void setGestureListener(Consumer<GestureManager.GestureSelectionEvent> listener) {
        gameFrame.getGamePanel().getGestureManager().setOnGestureSelectedListener(listener);
    }

    public void setPlayAgainButtonListener(ActionListener listener) {
        gameFrame.getGamePanel().getGameOverBanner().getPlayAgainButton().addActionListener(listener);
    }

    public void setReturnHomeButtonListener(ActionListener listener) {
        gameFrame.getGamePanel().getGameOverBanner().getHomeButton().addActionListener(listener);
    }

    /**
     * Sets the callback to add listeners on game panel components
     * @param listener callback
     */
    public void setOnGamePanelInitializedListener(Runnable listener) {
        this.onGamePanelInitialized = listener;
    }
}
