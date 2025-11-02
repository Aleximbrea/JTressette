package view.game;

import model.Player;
import model.PlayerImpl;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages player icon display and state
 * Handles icon creation, positioning, and activation/deactivation
 */
class PlayerIconManager {

    /**
     * Reference to game panel layered pane
     */
    private final JLayeredPane layeredPane;
    /**
     * Reference to layout manager where icon position are mapped
     */
    private final TableLayoutManager layoutManager;
    /**
     * Mapping each player to his player icon
     */
    private final Map<Player, PlayerIcon> playerIcons = new HashMap<>();

    public PlayerIconManager(JLayeredPane layeredPane, TableLayoutManager layoutManager) {
        this.layeredPane = layeredPane;
        this.layoutManager = layoutManager;
    }

    /**
     * Sets up icons for all players (except the real player)
     */
    public void setupIcons(List<Player> players, Map<Player, GamePanel.TablePosition> playerPositions) {
        clearIcons();

        for (Player player : players) {
            // Real player doesn't have an icon
            if (player instanceof PlayerImpl) continue;

            GamePanel.TablePosition pos = playerPositions.get(player);
            if (pos == null) continue;

            Point iconPos = layoutManager.getIconPosition(pos);
            if (iconPos == null) continue;

            createAndAddIcon(player, iconPos);
        }
    }

    /**
     * Highlights the icon
     * @param player player whose icon is to highlight
     */
    public void activateIcon(Player player) {
        PlayerIcon icon = playerIcons.get(player);
        if (icon != null) {
            icon.activate();
        }
    }

    /**
     * De-highlights an icon
     * @param player player whose icon is to de-highlight
     */
    public void deactivateIcon(Player player) {
        PlayerIcon icon = playerIcons.get(player);
        if (icon != null) {
            icon.deactivate();
        }
    }
    /**
     * Removing icons from the table and resetting map
     */
    public void clearIcons() {
        playerIcons.values().forEach(layeredPane::remove);
        playerIcons.clear();
    }

    public Map<Player, PlayerIcon> getPlayerIcons() {
        return new HashMap<>(playerIcons);
    }


    private void createAndAddIcon(Player player, Point position) {
        PlayerIcon icon = new PlayerIcon(player, 150);
        playerIcons.put(player, icon);

        icon.setBounds(
                position.x,
                position.y,
                icon.getPreferredSize().width,
                icon.getPreferredSize().height
        );

        layeredPane.add(icon, GamePanel.ICON_LAYER);
    }
}
