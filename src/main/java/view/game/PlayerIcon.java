package view.game;

import model.Bot;
import model.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

/**
 * Visual representation of a player with circular avatar and name
 */
public class PlayerIcon extends JComponent {
    /**
     * Reference to the player
     */
    private final Player player;
    /**
     * Type of icon, used for icon images
     */
    private final PlayerIconType iconType;
    /**
     * Flag for highlighting the icon of the player playing
     */
    private boolean active = false;
    /**
     * Image of icon
     */
    private final Image avatarImage;
    /**
     * Size of the icon
     */
    private final int size;

    private static final int BORDER_WIDTH = 5;
    private static final Color ACTIVE_BORDER = new Color(255, 170, 50);
    private static final Color INACTIVE_COLOR = new Color(160, 170, 160);
    private static final Color BG_GRADIENT_START = new Color(230, 120, 50);
    private static final Color BG_GRADIENT_END = new Color(200, 80, 40);
    private static final Color INACTIVE_BG_START = new Color(140, 150, 140);
    private static final Color INACTIVE_BG_END = new Color(100, 110, 100);

    /**
     * Creates a new PlayerIcon
     * @param player the player to represent
     * @param size the diameter of the circular icon
     */
    public PlayerIcon(Player player, int size) {
        this.player = player;
        this.size = size;
        this.iconType = determineIconType(player);
        this.avatarImage = loadAvatarImage();

        setPreferredSize(new Dimension(size, size + 5));
        setSize(size, size + 5);
        setOpaque(false);
    }

    /**
     * Activates the icon and starts the timer
     */
    public void activate() {
        this.active = true;
        repaint();
    }

    /**
     * Deactivates the icon and stops the timer
     */
    public void deactivate() {
        this.active = false;
        repaint();
    }

    public void setActive(boolean active) {
        if (active) {
            activate();
        } else {
            deactivate();
        }
    }

    public boolean isActive() {
        return active;
    }

    public Player getPlayer() {
        return player;
    }

    /**
     * Determines the icon type based on player class
     */
    private PlayerIconType determineIconType(Player player) {
        if (player instanceof Bot) {
            return PlayerIconType.BOT;
        } else {
            return PlayerIconType.MORTO;
        }
    }

    /**
     * Loads the appropriate avatar image
     */
    private Image loadAvatarImage() {
        try {
            String imagePath = iconType.getImagePath();
            var imageUrl = getClass().getResource(imagePath);
            if (imageUrl != null) {
                return new ImageIcon(imageUrl).getImage();
            }
        } catch (Exception e) {
            System.err.println("Failed to load avatar image: " + e.getMessage());
        }
        return null;
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        drawAvatar(g2);
        drawName(g2);

        g2.dispose();
    }

    /**
     * Draws the avatar image
     */
    private void drawAvatar(Graphics2D g2) {
        int centerX = getWidth() / 2;
        int avatarSize = (int) (size * 0.85);
        int avatarX = centerX - avatarSize / 2;
        int avatarY = 0;

        Ellipse2D circle = new Ellipse2D.Double(avatarX, avatarY, avatarSize, avatarSize);

        // Gradient background
        GradientPaint gradient;
        if (active) {
            gradient = new GradientPaint(
                    avatarX, avatarY, BG_GRADIENT_START,
                    avatarX + avatarSize, avatarY + avatarSize, BG_GRADIENT_END
            );
        } else {
            gradient = new GradientPaint(
                    avatarX, avatarY, INACTIVE_BG_START,
                    avatarX + avatarSize, avatarY + avatarSize, INACTIVE_BG_END
            );
        }
        g2.setPaint(gradient);
        g2.fill(circle);

        // Drawing images clipped based on circle avatar
        Shape oldClip = g2.getClip();
        g2.setClip(circle);

        if (avatarImage != null) {
            int imgSize = (int) (avatarSize * 0.65);
            int imgX = avatarX + (avatarSize - imgSize) / 2;
            int imgY = avatarY + (avatarSize - imgSize) / 2;

            g2.drawImage(avatarImage, imgX, imgY, imgSize, imgSize, this);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        g2.setClip(oldClip);

        if (active) {

            // Border when icon is active
            g2.setColor(ACTIVE_BORDER);
            g2.setStroke(new BasicStroke(BORDER_WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(circle);
        } else {
            // Border
            g2.setColor(INACTIVE_COLOR);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(circle);
        }
    }

    /**
     * Draws the player's name
     */
    private void drawName(Graphics2D g2) {
        String name = player.getName();
        if (name != null && !name.isBlank()) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, size / 5));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(name);

            int x = (getWidth() - textWidth) / 2;
            int y = (int) (size * 0.85);


            // Name
            if (active) {
                g2.setColor(new Color(255, 230, 180));
            } else {
                g2.setColor(new Color(230, 230, 230));
            }
            g2.drawString(name, x, y);
        }
    }

    /**
     * Enum defining different player icon types with their visual properties
     */
    public enum PlayerIconType {
        BOT("/icons/bot_icon.png"),
        MORTO("/icons/morto_icon.png");

        private final String imagePath;

        PlayerIconType(String imagePath) {
            this.imagePath = imagePath;
        }

        public String getImagePath() {
            return imagePath;
        }
    }
}