package view.game;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Banner component for displaying game events and messages
 */
public class GameBanner extends JComponent {
    /**
     * Message to display
     */
    private String message = "";
    /**
     * Banner type default is info
     */
    private BannerType type = BannerType.INFO;
    /**
     * Initializing as not visible
     */
    private boolean visible = false;
    /**
     * Time for hiding
     */
    private Timer autoHideTimer;

    private static final int BANNER_HEIGHT = 60;
    private static final int BANNER_MARGIN = 20;
    private static final int CORNER_RADIUS = 20;

    public GameBanner() {
        setPreferredSize(new Dimension(400, BANNER_HEIGHT + BANNER_MARGIN * 2));
        setOpaque(false);
        // Hiding banner after 4 seconds
        autoHideTimer = new Timer(4000, e -> {
            hide();
            autoHideTimer.stop();
        });
    }

    /**
     * Shows the banner with a message and type
     * @param message the message to display
     * @param type the banner type (affects colors and icon)
     */
    public void show(String message, BannerType type) {
        this.message = message;
        this.type = type;
        this.visible = true;

        repaint();
    }

    /**
     * Shows the banner with auto-hide after duration
     * @param message the message to display
     * @param type the banner type
     * @param durationMs duration in milliseconds before auto-hiding
     */
    public void show(String message, BannerType type, int durationMs) {
        show(message, type);

        if (autoHideTimer.isRunning()) {
            autoHideTimer.stop();
        }
        autoHideTimer.setDelay(durationMs);
        autoHideTimer.restart();
    }

    /**
     * Hides the banner
     */
    public void hide() {
        this.visible = false;
        repaint();
    }

    /**
     * Quick show methods for common game events
     */
    public void showYourTurn() {
        show("È IL TUO TURNO!", BannerType.YOUR_TURN, 2000);
    }


    public void showRoundWinner(String playerName) {
        show(playerName + " vince la mano!", BannerType.INFO, 2000);
    }


    public void showInfo(String info) {
        show(info, BannerType.INFO, 2500);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!visible || message.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int bannerWidth = Math.min(getWidth() - BANNER_MARGIN * 2, 600);
        int x = (getWidth() - bannerWidth) / 2;
        int y = BANNER_MARGIN + 20;


        drawBanner(g2, x, y, bannerWidth);

        g2.dispose();
    }

    /**
     * Draws the banner with shadows, gradients and text
     */
    private void drawBanner(Graphics2D g2, int x, int y, int width) {
        RoundRectangle2D banner = new RoundRectangle2D.Double(x, y, width, GameBanner.BANNER_HEIGHT, CORNER_RADIUS, CORNER_RADIUS);

        // Gradient background based on type
        Color[] colors = type.getColors();
        GradientPaint gradient = new GradientPaint(
                x, y, colors[0],
                x + width, y + GameBanner.BANNER_HEIGHT, colors[1]
        );
        g2.setPaint(gradient);
        g2.fill(banner);

        // Border
        g2.setColor(new Color(255, 255, 255, 100));
        g2.setStroke(new BasicStroke(2));
        g2.draw(banner);

        // Icon
        String icon = type.getIcon();
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        FontMetrics iconFm = g2.getFontMetrics();
        int iconWidth = iconFm.stringWidth(icon);
        int iconX = x + 20;
        int iconY = y + (GameBanner.BANNER_HEIGHT + iconFm.getAscent()) / 2 - 4;

        // Icon
        g2.setColor(Color.WHITE);
        g2.drawString(icon, iconX, iconY);

        // Text
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        int textX = iconX + iconWidth + 15;
        int textY = y + (GameBanner.BANNER_HEIGHT + fm.getAscent()) / 2 - 4;


        // Text
        g2.setColor(Color.WHITE);
        g2.drawString(message, textX, textY);
    }

    /**
     * Enum defining different banner types with colors and icons
     */
    public enum BannerType {
        YOUR_TURN(
                new Color(52, 211, 153),
                new Color(16, 185, 129),
                "👆"
        ),
        INFO(
                new Color(59, 130, 246),
                new Color(37, 99, 235),
                "ℹ️"
        );
        /**
         * Gradient color start
         */
        private final Color colorStart;
        /**
         * Gradient color end
         */
        private final Color colorEnd;
        /**
         * Icon to draw
         */
        private final String icon;

        BannerType(Color colorStart, Color colorEnd, String icon) {
            this.colorStart = colorStart;
            this.colorEnd = colorEnd;
            this.icon = icon;
        }

        public Color[] getColors() {
            return new Color[]{colorStart, colorEnd};
        }

        public String getIcon() {
            return icon;
        }
    }
}