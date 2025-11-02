package view.game;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Manager for player cards, icons and buttons positions on the table
 */
public class TableLayoutManager {
    /**
     * Map of player positions and configurations
     */
    private final Map<GamePanel.TablePosition, PositionConfig> positionConfigs = new HashMap<>();
    /**
     * Map of player position and icon position
     */
    private final Map<GamePanel.TablePosition, Point> iconPositions = new HashMap<>();
    /**
     * Configuration of gesture buttons used by gesture manager to place buttons
     */
    private Map<GamePanel.TablePosition, GesturePositionConfig> gestureConfig = new HashMap<>();
    /**
     * Width of game panel
     */
    private final int panelWidth;
    /**
     * Height of game panel
     */
    private final int panelHeight;

    public TableLayoutManager(int panelWidth, int panelHeight) {
        this.panelWidth = panelWidth;
        this.panelHeight = panelHeight;
        initializePositionConfigs();
        initializeIconPositions();
        initializeGestureBtnPositions();
    }

    /**
     * Initializing card positions and configurations based on the position of the player at the table
     * Each player position has its own card position configuration
     */
    private void initializePositionConfigs() {
        double playerScale = 1.8;

        positionConfigs.put(GamePanel.TablePosition.PLAYER_BOTTOM,
                new PositionConfig(
                        panelWidth/2 - 60,
                        panelHeight - CardView.getCardHeight(playerScale) - 50,
                        80, 0,
                        CardView.CardOrientation.VERTICAL,
                        true, playerScale, false
                ));

        positionConfigs.put(GamePanel.TablePosition.BOT_LEFT,
                new PositionConfig(
                        (int)(panelWidth * 0.22),
                        panelHeight/2 - 50,
                        0, 3,
                        CardView.CardOrientation.HORIZONTAL,
                        false, 1.0, true
                ));

        positionConfigs.put(GamePanel.TablePosition.BOT_TOP,
                new PositionConfig(
                        panelWidth/2 - 60,
                        (int)(panelHeight * 0.12),
                        3, 0,
                        CardView.CardOrientation.VERTICAL,
                        false, 1.0, true
                ));

        positionConfigs.put(GamePanel.TablePosition.BOT_RIGHT,
                new PositionConfig(
                        (int)(panelWidth * 0.66),
                        panelHeight/2 - 50,
                        0, 3,
                        CardView.CardOrientation.HORIZONTAL,
                        false, 1.0, true
                ));

        positionConfigs.put(GamePanel.TablePosition.MORTO_TOP,
                new PositionConfig(
                        panelWidth/2 - 40,
                        (int)(panelHeight * 0.12),
                        35, 0,
                        CardView.CardOrientation.VERTICAL,
                        true, 1.0, true
                ));
    }

    /**
     * Initializing icon positions based on the position of the player at the table
     */
    private void initializeIconPositions() {
        for (GamePanel.TablePosition pos : GamePanel.TablePosition.values()) {
            PositionConfig config = positionConfigs.get(pos);
            if (config == null) continue;

            Point iconPoint = switch (pos) {
                case PLAYER_BOTTOM -> new Point(config.baseX, config.baseY + 260);
                case BOT_LEFT -> new Point(config.baseX - 200, config.baseY - 50);
                case BOT_RIGHT -> new Point(config.baseX + 220, config.baseY - 50);
                case BOT_TOP, MORTO_TOP -> new Point(config.baseX - 20, config.baseY - 130);
            };
            iconPositions.put(pos, iconPoint);
        }
    }

    /**
     * Initializes configurations of gesture buttons
     */
    private void initializeGestureBtnPositions() {
        PositionConfig config;

        // Player gesture config
        gestureConfig.put(GamePanel.TablePosition.PLAYER_BOTTOM, new
                GesturePositionConfig(
                new Point(50, panelHeight - 400),
                CardView.CardOrientation.VERTICAL,
                1
        ));

        // Bot Left gesture config
        config = positionConfigs.get(GamePanel.TablePosition.BOT_LEFT);
        gestureConfig.put(GamePanel.TablePosition.BOT_LEFT, new
                GesturePositionConfig(
                new Point(config.baseX - 210 , config.baseY + 100),
                CardView.CardOrientation.HORIZONTAL,
                0.4f
        ));

        // Bot Top gesture config
        config = positionConfigs.get(GamePanel.TablePosition.BOT_TOP);
        gestureConfig.put(GamePanel.TablePosition.BOT_TOP, new
                GesturePositionConfig(
                new Point(config.baseX - 25, config.baseY + 15),
                CardView.CardOrientation.HORIZONTAL,
                0.4f
        ));

        // Bot Right gesture config
        config = positionConfigs.get(GamePanel.TablePosition.BOT_RIGHT);
        gestureConfig.put(GamePanel.TablePosition.BOT_RIGHT, new
                GesturePositionConfig(
                new Point(config.baseX + 225, config.baseY + 100),
                CardView.CardOrientation.HORIZONTAL,
                0.4f
        ));
    }

    public PositionConfig getPositionConfig(GamePanel.TablePosition position) {
        return positionConfigs.get(position);
    }

    public Point getIconPosition(GamePanel.TablePosition position) {
        return iconPositions.get(position);
    }

    public GesturePositionConfig getGestureConfig(GamePanel.TablePosition position) {
        return gestureConfig.get(position);
    }

    /**
     * Configuration for a table position
     */
    record PositionConfig(
            int baseX, int baseY,
            int offsetX, int offsetY,
            CardView.CardOrientation orientation,
            boolean showFace,
            double scale,
            boolean prospective
    ) {}

    record GesturePositionConfig(
            Point point,
            CardView.CardOrientation orientation,
            float scale
    ) {}

}
