package view.game;

import model.Gesture;
import model.Morto;
import model.Player;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Class used to display, select and de-select gesture buttons
 */
public class GestureManager {
    /**
     * Reference to game panel layered pane
     */
    private final JLayeredPane layeredPane;
    /**
     * Reference to game panel layout manager
     */
    private final TableLayoutManager layoutManager;
    /**
     * Map of players and button labels
     */
    private final Map<Player, JPanel> gestureButtonPanels = new HashMap<>();
    /**
     * Map of gesture selected by each player
     */
    private final Map<Player, Gesture> selectedGestures = new HashMap<>();
    /**
     * Map of gesture buttons of every player and associated gesture
     */
    private final Map<Player, Map<Gesture, GestureButton>> gestureButtons = new HashMap<>();
    /**
     * Callback to selection event of controller
     */
    private Consumer<GestureSelectionEvent> onGestureSelected;

    public GestureManager(JLayeredPane layeredPane, TableLayoutManager layoutManager) {
        this.layeredPane = layeredPane;
        this.layoutManager = layoutManager;
    }

    /**
     * Setting selection callback
     * @param callback controller callback
     */
    public void setOnGestureSelectedListener(Consumer<GestureSelectionEvent> callback) {
        this.onGestureSelected = callback;
    }

    /**
     * Draws button panels and the buttons inside
     * @param players list of players
     * @param playerPositions map of player and their corresponding position at the table
     */
    public void setupButtons(List<Player> players, Map<Player, GamePanel.TablePosition> playerPositions) {
        // Clear existing buttons
        clearButtons();

        // Getting number of player but removing morto because it is not a player
        int nPlayers = players.stream().filter(p -> !(p instanceof Morto)).toList().size();

        // In 2 player games not using gestures
        if(nPlayers == 2)
            return;

        for (Player player : players) {

            GamePanel.TablePosition pos = playerPositions.get(player);
            if (pos == null) continue;
            // In 3 player games ignoring gestures for morto and player
            if (nPlayers == 3 && (pos.equals(GamePanel.TablePosition.PLAYER_BOTTOM) || pos.equals(GamePanel.TablePosition.MORTO_TOP))) continue;

            TableLayoutManager.GesturePositionConfig config = layoutManager.getGestureConfig(pos);
            if (config == null) continue;

            createAndAddButtons(player, config);
        }
    }

    /**
     * Resets all gesture buttons to selected = false
     */
    public void deselectAllButtons() {
        gestureButtons.keySet().forEach(this::deselectPlayerButtons);
        selectedGestures.replaceAll((p, g) -> null);
    }

    /**
     * Resets gesture buttons of only one player to selected = false
     */
    public void deselectPlayerButtons(Player player) {
        Map<Gesture, GestureButton> buttons = gestureButtons.get(player);
        if (buttons == null) return;

        for (GestureButton button : buttons.values()) {
            button.setSelected(false);
        }
        selectedGestures.put(player, null);
    }

    /**
     * Get gesture button based on selected gesture of a player and set the button as active
     * @param player player reference
     * @param gesture gesture selected
     */
    public void setSelectedGestures(Player player, Gesture gesture) {
        selectedGestures.put(player, gesture);

        Map<Gesture, GestureButton> buttons = gestureButtons.get(player);
        if (buttons != null && gesture != null) {
            // Deselecting all
            for (GestureButton button : buttons.values()) {
                button.setSelected(false);
            }
            // Selecting chosen one
            GestureButton selectedButton = buttons.get(gesture);
            if (selectedButton != null) {
                selectedButton.setSelected(true);
                selectedButton.repaint();
            }
        }
    }

    public Gesture getSelectedGesture(Player player) {
        return selectedGestures.get(player);
    }

    /**
     * Removing button panels and clearing maps
     */
    public void clearButtons() {
        for (JPanel panel : gestureButtonPanels.values()) {
            layeredPane.remove(panel);
        }
        gestureButtonPanels.clear();
        gestureButtons.clear();
        selectedGestures.clear();
    }


    public boolean isGesturePanel(Component component) {
        return gestureButtonPanels.containsValue(component);
    }



    private void createAndAddButtons(Player player, TableLayoutManager.GesturePositionConfig config) {
        JPanel buttonPanel = new JPanel(null);
        buttonPanel.setOpaque(false);

        int buttonDimension = (int) (120 * config.scale());
        int buttonMargin = (int)(10 * config.scale());

        // Create buttons
        GestureButton voloButton = new GestureButton(player, Gesture.VOLO, buttonDimension, buttonDimension);
        GestureButton liscioButton = new GestureButton(player, Gesture.LISCIO, buttonDimension, buttonDimension);
        GestureButton bussoButton = new GestureButton(player, Gesture.BUSSO, buttonDimension, buttonDimension);

        // Setting up callbacks
        setupButtonCallbacks(voloButton, player);
        setupButtonCallbacks(liscioButton, player);
        setupButtonCallbacks(bussoButton, player);


        Map<Gesture, GestureButton> playerButtons = new HashMap<>();
        playerButtons.put(Gesture.VOLO, voloButton);
        playerButtons.put(Gesture.LISCIO, liscioButton);
        playerButtons.put(Gesture.BUSSO, bussoButton);
        gestureButtons.put(player, playerButtons);

        if (config.orientation().equals(CardView.CardOrientation.VERTICAL)) {
            // Position buttons manually
            voloButton.setBounds(0, 0, buttonDimension, buttonDimension);
            liscioButton.setBounds(0, buttonDimension + buttonMargin, buttonDimension, buttonDimension);
            bussoButton.setBounds(0, (buttonDimension + buttonMargin) * 2, buttonDimension, buttonDimension);

            // Add buttons to panel
            buttonPanel.add(voloButton);
            buttonPanel.add(liscioButton);
            buttonPanel.add(bussoButton);

            // Set panel bounds
            int panelWidth = buttonDimension;
            int panelHeight = (buttonDimension * 3) + (buttonMargin * 2);
            buttonPanel.setBounds(
                    (int) config.point().getX(),
                    (int) config.point().getY(),
                    panelWidth,
                    panelHeight
            );
        } else {
            // Horizontal alignment
            // Position buttons manually
            voloButton.setBounds(0, 0, buttonDimension, buttonDimension);
            liscioButton.setBounds(buttonDimension + buttonMargin, 0, buttonDimension, buttonDimension);
            bussoButton.setBounds((buttonDimension + buttonMargin) * 2, 0, buttonDimension, buttonDimension);

            // Add buttons to panel
            buttonPanel.add(voloButton);
            buttonPanel.add(liscioButton);
            buttonPanel.add(bussoButton);

            // Set panel bounds
            int panelWidth = (buttonDimension * 3) + (buttonMargin * 2);
            int panelHeight = buttonDimension;
            buttonPanel.setBounds(
                    (int) config.point().getX(),
                    (int) config.point().getY(),
                    panelWidth,
                    panelHeight
            );
        }



        // Store reference before adding to layeredPane
        gestureButtonPanels.put(player, buttonPanel);
        selectedGestures.put(player, null);

        // Ensuring layeredPane is ready
        SwingUtilities.invokeLater(() -> {
            layeredPane.add(buttonPanel, Integer.valueOf(GamePanel.ICON_LAYER + 100));

            // Immediate rendering
            buttonPanel.setVisible(true);
            layeredPane.setLayer(buttonPanel, GamePanel.ICON_LAYER + 100);
            layeredPane.moveToFront(buttonPanel);
            layeredPane.revalidate();
            layeredPane.repaint();
        });
    }

    private void setupButtonCallbacks(GestureButton button, Player player) {
        // When button is selected
        button.setOnGestureSelected(selectedButton -> {
            // Update internal state
            selectedGestures.put(player, selectedButton.getGesture());

            // Notify controller via callback
            if (onGestureSelected != null) {
                onGestureSelected.accept(new GestureSelectionEvent(player, selectedButton.getGesture()));
            }
        });

        // When all buttons need to be deselected
        button.setOnGestureDeselected(() -> {
            deselectPlayerButtons(player);
        });
    }




    public record GestureSelectionEvent(Player player, Gesture gesture) {
    }
}