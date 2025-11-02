package view.game;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Main game panel that displays the playing table
 */
public class GamePanel extends JPanel {

    /**
     * Background image of a table
     */
    private final Image backgroundImage;
    /**
     * Pane for displaying cards, icons and buttons
     */
    private JLayeredPane layeredPane;

    /**
     * Manager for the layout of the table
     */
    private TableLayoutManager layoutManager;
    /**
     * Manager for drawing cards
     */
    private CardRenderer cardRenderer;
    /**
     * Manager for player icons (activation / deactivation)
     */
    private PlayerIconManager iconManager;
    /**
     * Manager for gesture button placement
     */
    private GestureManager gestureManager;
    /**
     * Game over banner
     */
    private GameOverBanner gameOverBanner;


    public static final int CARD_LAYER = 0;
    public static final int PLAYED_CARD_LAYER = 100;
    public static final int ICON_LAYER = 200;
    public static final int GAME_OVER_LAYER = 300;

    public GamePanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1920, 1080));
        backgroundImage = new ImageIcon(getClass().getResource("/new_table.png")).getImage();
    }

    /**
     * Initializes all components after the panel is displayed
     * Must be called after the panel is visible and has dimensions
     */
    public void initialize() {
        if (layeredPane == null) {
            layeredPane = new JLayeredPane();
            add(layeredPane, BorderLayout.CENTER);
            layoutManager = new TableLayoutManager(getWidth(), getHeight());
            cardRenderer = new CardRenderer(layeredPane, layoutManager);
            iconManager = new PlayerIconManager(layeredPane, layoutManager);
            gestureManager = new GestureManager(layeredPane, layoutManager);

            // Adding game over banner
            gameOverBanner = new GameOverBanner();
            gameOverBanner.setBounds(0, 0, getWidth(), getHeight());
            layeredPane.add(gameOverBanner, GAME_OVER_LAYER);
            gameOverBanner.setVisible(false);
        }
    }

    /**
     * Draws all game elements for the current match
     */
    public void drawGame() {
        ensureInitialized();
        Match currentMatch = ModelManager.getInstance().getCurrentGame().getCurrentMatch();
        if (currentMatch == null) return;

        List<Player> players = currentMatch.getPlayerOrder();

        clearCards();
        cardRenderer.drawAllCards(players);
    }

    /**
     * Use a sliding animation to show a player playing a card
     * @param player the player playing
     */
    public void drawPlayedCardWithAnimation(Player player) {
        cardRenderer.drawSinglePlayedCardWithAnimation(player);
    }

    /**
     * Sets up player icons for the current match
     */
    public void setupPlayerIcons() {
        ensureInitialized();
        Match currentMatch = ModelManager.getInstance().getCurrentGame().getCurrentMatch();
        if (currentMatch == null) return;

        List<Player> players = currentMatch.getPlayerOrder();
        iconManager.setupIcons(players, cardRenderer.getPlayerPositions());
    }

    /**
     * Positioning gesture buttons on the table
     */
    public void setupGestureButtons() {
        ensureInitialized();
        Match currentMatch = ModelManager.getInstance().getCurrentGame().getCurrentMatch();
        if (currentMatch == null) return;

        List<Player> players = currentMatch.getPlayerOrder();

        gestureManager.setupButtons(players, cardRenderer.getPlayerPositions());
    }

    /**
     * Resets the game panel clearing all elements from previous game
     */
    public void reset() {
        ensureInitialized();
        // Clear all cards
        clearCards();
        // Hide game over banner
        if (gameOverBanner != null) {
            gameOverBanner.hide();
        }
        // Clear player icons
        if (iconManager != null) {
            iconManager.clearIcons();
        }
        // Clear gesture buttons and selections
        if (gestureManager != null) {
            gestureManager.clearButtons();
        }
        // Repaint
        layeredPane.revalidate();
        layeredPane.repaint();
    }

    /**
     * Clears all cards from the display
     */
    public void clearCards() {
        ensureInitialized();
        Arrays.stream(layeredPane.getComponents())
                .filter(comp -> !(comp instanceof ScoreDisplay))
                .filter(comp -> !(comp instanceof PlayerIcon))
                .filter(comp -> !(comp instanceof GameOverBanner))
                .filter(comp -> gestureManager == null || !gestureManager.isGesturePanel(comp))
                .forEach(layeredPane::remove);

        layeredPane.revalidate();
        layeredPane.repaint();
    }

    /**
     * Deselects the gesture buttons of every player
     */
    public void deselectAllGestureButtons() {
        gestureManager.deselectAllButtons();
    }

    /**
     * Activates the icon of a player to indicate that it is his turn
     */
    public void activatePlayerIcon(Player player) {
        ensureInitialized();
        iconManager.activateIcon(player);
    }

    /**
     * Deactivates the icon of a player
     */
    public void deactivatePlayerIcon(Player player) {
        ensureInitialized();
        iconManager.deactivateIcon(player);
    }

    /**
     * Returns the layered pane
     * @return layered pane
     */
    public JLayeredPane getLayeredPane() {
        return layeredPane;
    }

    /**
     * Adds a visual effect to the button of the selected gesture
     * @param player player who selected the gesture
     * @param gesture gesture selected
     */
    public void setSelectedGestures(Player player, Gesture gesture) {
        gestureManager.setSelectedGestures(player, gesture);
    }

    /**
     * Returns the selected gesture of a player
     * @param player player
     * @return gesture of player
     */
    public Gesture getSelectedGesture(Player player) {
        return gestureManager.getSelectedGesture(player);
    }

    public GameOverBanner getGameOverBanner() {
        return gameOverBanner;
    }

    public CardRenderer getCardRenderer() {
        return cardRenderer;
    }

    public GestureManager getGestureManager() {
        return gestureManager;
    }

    private void ensureInitialized() {
        if (layoutManager == null) {
            throw new IllegalStateException("GamePanel not initialized. Call initialize() first.");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    /**
     * Enum defining possible positions at the table
     */
    public enum TablePosition {
        PLAYER_BOTTOM,
        BOT_LEFT,
        BOT_TOP,
        BOT_RIGHT,
        MORTO_TOP
    }
}