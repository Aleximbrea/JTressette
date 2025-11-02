package view.home;

import view.util.FontLoader;

import javax.swing.*;
import java.awt.*;
import java.util.function.BiConsumer;

/**
 * Home page of the game with stats and play button
 */
public class HomePanel extends JPanel {
    /**
     * Background image
     */
    Image backgroundImage = new ImageIcon(getClass().getResource("/Homebackground.png")).getImage();
    /**
     * Panel with sliders
     */
    private final StatsPanel statsPanel;
    /**
     * Play button
     */
    private PlayButton playButton;
    /**
     * Panel with players name
     */
    private NamePanel namePanel;

    public HomePanel() {
        // Using border layout
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1920, 1080));
        setBorder(BorderFactory.createEmptyBorder(50, 400, 50, 400));

        // Panel for stats and play button
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centerPanel.setOpaque(false);
        // Layered pane for overlapping panels
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(450, 1000));

        // Title of the game
        JPanel titlePanel = new JPanel(new GridBagLayout());
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("JTressette");
        titleLabel.setFont(FontLoader.loadFont("/fonts/LuckiestGuy-Regular.ttf", 80f));
        titleLabel.setForeground(Color.ORANGE);
        titlePanel.add(titleLabel);

        titlePanel.setBounds(0,0,450, 100);

        // Panel with the name of the player, allows for name changes
        namePanel = new NamePanel(FontLoader.loadFont("/fonts/LuckiestGuy-Regular.ttf", 40f));
        namePanel.setBounds(75, 100, 300, 100);
        // Panel with statistics and sliders
        statsPanel = new StatsPanel(FontLoader.loadFont("/fonts/LuckiestGuy-Regular.ttf", 30f));
        statsPanel.setBounds(0, 160, 450, 500);
        // Play button
        playButton = new PlayButton(FontLoader.loadFont("/fonts/LuckiestGuy-Regular.ttf", 60f));
        playButton.setBounds(75, 700, 300, 100);
        // Adding all components to the layeredPane
        layeredPane.add(statsPanel, Integer.valueOf(0)); // sfondo
        layeredPane.add(namePanel, Integer.valueOf(1));  // sopra
        layeredPane.add(playButton, Integer.valueOf(2));// sopra ancora
        layeredPane.add(titlePanel, Integer.valueOf(3));

        centerPanel.add(layeredPane);

        add(centerPanel, BorderLayout.CENTER);
    }

    /**
     * Returns stats panel to get values from sliders
     * @return stat panel reference
     */
    public StatsPanel getStatsPanel() {
        return statsPanel;
    }

    public PlayButton getPlayButton() {
        return playButton;
    }

    public NamePanel getNamePanel() {
        return namePanel;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

}
