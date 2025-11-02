package view.game;

import model.ModelManager;
import model.PlayerImpl;
import model.Team;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Component that displays team scores
 */
public class ScoreDisplay extends JComponent {

    /**
     * Font of the title of the display
     */
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 16);
    /**
     * Font of scores
     */
    private final Font scoreFont = new Font("Segoe UI", Font.BOLD, 24);
    /**
     * Reference to the team of the real player
     */
    private Team playerTeam;
    /**
     * The team playing against the real player
     */
    private Team enemyTeam;
    /**
     * Width calculated based on team names font metrics
     */
    private int calculatedWidth;
    /**
     * Height calculated based on team names font metrics
     */
    private int calculatedHeight;

    private static final int CORNER_RADIUS = 20;
    private static final int PADDING_HORIZONTAL = 20;
    private static final int PADDING_VERTICAL = 15;
    private static final int TITLE_HEIGHT = 30;
    private static final int LINE_HEIGHT = 35;


    /**
     * Initializes the component and calculates height and width based on the length of the strings
     */
    public ScoreDisplay() {
        getTeams();
        calculateDimensions();
        setOpaque(false);
    }

    /**
     * Sets player team variables
     */
    private void getTeams() {
        // Getting teams
        List<Team> teams = ModelManager.getInstance().getCurrentGame().getTeams();
        playerTeam = PlayerImpl.getInstance().getTeam();
        // Getting second team ignoring is preset check because to start a game there must be exactly 2 teams
        enemyTeam = teams.stream().filter(t -> !t.equals(playerTeam)).findFirst().get();
    }

    /**
     * Calculates height and width of component based on the string to write
     */
    private void calculateDimensions() {
        // Using a dummy Image to get Graphics2D to calculate metrics
        BufferedImage tempImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = tempImage.createGraphics();

        g2d.setFont(scoreFont);
        FontMetrics scoreMetrics = g2d.getFontMetrics(scoreFont);

        // Calculates length of strings
        String team1Text = "(YOU) %s: %d".formatted(playerTeam.getName(), playerTeam.getScore());
        String team2Text = "%s: %d".formatted(enemyTeam.getName(), enemyTeam.getScore());

        g2d.setFont(titleFont);
        FontMetrics titleMetrics = g2d.getFontMetrics(titleFont);
        int titleWidth = titleMetrics.stringWidth("TEAM SCORES");

        int maxTextWidth = Math.max(
                scoreMetrics.stringWidth(team1Text),
                scoreMetrics.stringWidth(team2Text)
        );
        calculatedWidth = Math.max(titleWidth, maxTextWidth) + (PADDING_HORIZONTAL * 2);
        calculatedHeight = TITLE_HEIGHT + (LINE_HEIGHT * 2) + PADDING_VERTICAL;

        setPreferredSize(new Dimension(calculatedWidth, calculatedHeight));
        setSize(calculatedWidth, calculatedHeight);

        g2d.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();

        // Antialiasing for better borders
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Font configurations
        FontMetrics titleMetrics = g2d.getFontMetrics(titleFont);
        FontMetrics scoreMetrics = g2d.getFontMetrics(scoreFont);

        // Strings to write
        String team1Text = "(YOU) %s: %d".formatted(playerTeam.getName(), playerTeam.getScore());
        String team2Text = "%s: %d".formatted(enemyTeam.getName(), enemyTeam.getScore());
        String title = "TEAM SCORES";

        // Draws background
        g2d.setColor(new Color(52, 211, 153, 230));
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);

        // Border
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CORNER_RADIUS, CORNER_RADIUS);

        // Font color
        g2d.setColor(Color.WHITE);

        // Titolo
        g2d.setFont(titleFont);
        int titleX = (getWidth() - titleMetrics.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, TITLE_HEIGHT - 5);

        // Punteggi
        g2d.setFont(scoreFont);

        // Player team
        g2d.drawString(team1Text, PADDING_HORIZONTAL, TITLE_HEIGHT + LINE_HEIGHT);

        // Enemy Team
        g2d.drawString(team2Text, PADDING_HORIZONTAL, TITLE_HEIGHT + (LINE_HEIGHT * 2));

        g2d.dispose();
    }

    public int getCalculatedHeight() {
        return calculatedHeight;
    }

    public int getCalculatedWidth() {
        return calculatedWidth;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(calculatedWidth, calculatedHeight);
    }
}