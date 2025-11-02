package view.game;

import model.PlayerImpl;
import model.Team;
import view.AudioManager;
import view.util.FontLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Banner displayed at the end of a game showing the winner and action buttons
 */
public class GameOverBanner extends JComponent {
    /**
     * The team who won the game
     */
    private Team winningTeam;
    /**
     * Visible flag
     */
    private boolean visible = false;
    /**
     * Reference to play again button
     */
    private final JButton playAgainButton;
    /**
     * Reference to home button
     */
    private final JButton homeButton;
    /**
     * Title font
     */
    private final Font titleFont = FontLoader.loadFont("/fonts/LuckiestGuy-Regular.ttf", 48);
    /**
     * Subtitle font
     */
    private final Font subtitleFont = new Font("Segoe UI", Font.PLAIN, 18);

    private static final int BANNER_WIDTH = 600;
    private static final int BANNER_HEIGHT = 400;
    private static final int CORNER_RADIUS = 50;
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_SPACING = 20;

    public GameOverBanner() {
        setLayout(null);
        setOpaque(false);

        // Create buttons
        playAgainButton = createButton("PLAY AGAIN", new Color(52, 211, 153));
        homeButton = createButton("HOMEPAGE", new Color(59, 130, 246));

        add(playAgainButton);
        add(homeButton);

        setVisible(false);
    }

    /**
     * Shows the banner with the winning team
     */
    public void show(Team winner) {
        this.winningTeam = winner;
        this.visible = true;
        setVisible(true);
        repaint();
    }

    /**
     * Hides the banner
     */
    public void hide() {
        this.visible = false;
        setVisible(false);
        this.winningTeam = null;
    }

    public boolean isVisible() {
        return visible;
    }

    public JButton getHomeButton() {
        return homeButton;
    }

    public JButton getPlayAgainButton() {
        return playAgainButton;
    }

    private JButton createButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background with gradient
                Color darkerColor = baseColor.darker();
                GradientPaint gradient = new GradientPaint(
                        0, 0, baseColor,
                        0, getHeight(), darkerColor
                );

                RoundRectangle2D buttonShape = new RoundRectangle2D.Double(
                        0, 0, getWidth(), getHeight(), 15, 15
                );

                g2.setPaint(gradient);
                g2.fill(buttonShape);

                // Border
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(3));
                g2.draw(buttonShape);

                // Hover effect
                if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 50));
                    g2.fill(buttonShape);
                }

                // Text
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }
        };

        button.setFont(FontLoader.loadFont("/fonts/LuckiestGuy-Regular.ttf", 16));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!visible || winningTeam == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int x = (getWidth() - BANNER_WIDTH) / 2;
        int y = (getHeight() - BANNER_HEIGHT) / 2;


        // Main banner background
        RoundRectangle2D banner = new RoundRectangle2D.Double(
                x, y, BANNER_WIDTH, BANNER_HEIGHT, CORNER_RADIUS, CORNER_RADIUS
        );

        // Gradient background
        GradientPaint gradient = new GradientPaint(
                x, y, new Color(0x4B79A1),
                x, y + BANNER_HEIGHT, new Color(0x283E51)
        );
        g2.setPaint(gradient);
        g2.fill(banner);


        // Trophy icon
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        String trophy = winningTeam.getPlayers().contains(PlayerImpl.getInstance()) ? "🏆" : "❌";
        FontMetrics trophyFm = g2.getFontMetrics();
        int trophyX = x + (BANNER_WIDTH - trophyFm.stringWidth(trophy)) / 2;
        g2.setColor(new Color(255, 215, 0));
        g2.drawString(trophy, trophyX, y + 100);

        // "VITTORIA!" text
        g2.setFont(titleFont);
        g2.setColor(Color.WHITE);
        FontMetrics titleFm = g2.getFontMetrics();
        String title = winningTeam.getPlayers().contains(PlayerImpl.getInstance()) ? "YOU WON" : "YOU LOST";
        int titleX = x + (BANNER_WIDTH - titleFm.stringWidth(title)) / 2;
        g2.drawString(title, titleX, y + 160);

        // Score
        g2.setFont(subtitleFont);
        g2.setColor(new Color(255, 255, 255, 200));
        FontMetrics subtitleFm = g2.getFontMetrics();
        String scoreText = "Final score: " + PlayerImpl.getInstance().getTeam().getScore();
        int scoreX = x + (BANNER_WIDTH - subtitleFm.stringWidth(scoreText)) / 2;
        g2.drawString(scoreText, scoreX, y + 210);

        g2.dispose();

        // Positioning buttons
        positionButtons(x, y);
    }

    private void positionButtons(int bannerX, int bannerY) {
        int buttonY = bannerY + BANNER_HEIGHT - BUTTON_HEIGHT - 40;
        int totalButtonWidth = (BUTTON_WIDTH * 2) + BUTTON_SPACING;
        int startX = bannerX + (BANNER_WIDTH - totalButtonWidth) / 2;

        playAgainButton.setBounds(startX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        homeButton.setBounds(startX + BUTTON_WIDTH + BUTTON_SPACING, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1920, 1080);
    }
}