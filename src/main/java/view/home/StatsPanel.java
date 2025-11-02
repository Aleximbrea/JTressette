package view.home;

import model.utils.PlayerStatsManager;
import view.AudioManager;

import javax.swing.*;
import java.awt.*;
import java.util.Hashtable;

/**
 * Panel that displays player stats and has sliders for game settings
 */
public class StatsPanel extends JPanel {
    /**
     * Slider for selecting number of players
     */
    private PlayerSliderPanel playerSliderPanel;
    /**
     * Slider for win threshold
     */
    private ThresholdSliderPanel thresholdSliderPanel;

    /**
     * Background image
     */
    private Image backgroundImage = new ImageIcon(getClass().getResource("/Box_Orange_Rounded.png")).getImage();
    /**
     * Instance of stats manager
     */
    private final PlayerStatsManager statsManager = PlayerStatsManager.getInstance();

    public StatsPanel(Font font) {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(70, 25, 0, 0); // bit of padding
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Games Played Label
        JLabel gamesPlayedLabel = new JLabel("%d games played".formatted(statsManager.getGamesPlayed()));
        gamesPlayedLabel.setFont(font);
        gamesPlayedLabel.setOpaque(false);
        gamesPlayedLabel.setForeground(Color.WHITE);
        add(gamesPlayedLabel, gbc);

        // Games Won Label
        gbc.gridy++;
        gbc.insets = new Insets(25, 25, 0, 20);
        JLabel gamesWonLabel = new JLabel("%d games won".formatted(statsManager.getGamesWon()));
        gamesWonLabel.setFont(font);
        gamesWonLabel.setOpaque(false);
        gamesWonLabel.setForeground(Color.WHITE);
        add(gamesWonLabel, gbc);

        // Average Score Label
        gbc.gridy++;
        JLabel averageScoreLabel = new JLabel("Average score of %d".formatted((int) statsManager.getAverageScore()));
        averageScoreLabel.setFont(font);
        averageScoreLabel.setOpaque(false);
        averageScoreLabel.setForeground(Color.WHITE);
        add(averageScoreLabel, gbc);

        // Time Played Label
        gbc.gridy++;
        JLabel timePlayerLabel = new JLabel("Played for %d minutes".formatted((int) (statsManager.getTotalSecondsPlayed() / 60)));
        timePlayerLabel.setFont(font);
        timePlayerLabel.setOpaque(false);
        timePlayerLabel.setForeground(Color.WHITE);
        add(timePlayerLabel, gbc);

        // Player Slider Panel
        gbc.gridy++;
        playerSliderPanel = new PlayerSliderPanel(font);
        add(playerSliderPanel, gbc);

        // Threshold Slider Panel
        gbc.gridy++;
        thresholdSliderPanel = new ThresholdSliderPanel(font);
        add(thresholdSliderPanel, gbc);

        // After last component using glue to fill empty space
        gbc.gridy++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        add(Box.createVerticalGlue(), gbc);

        setPreferredSize(new Dimension(300, 500));
    }

    /**
     * Returns the value of the player number slider
     * @return number of players playing the game
     */
    public int getNumOfPlayers() {
        return playerSliderPanel.getPlayerSlider().getValue();
    }

    /**
     * Return the value of the threshold slider
      * @return winning threshold
     */
    public int getThreshold() {
        return thresholdSliderPanel.getThresholdSlider().getValue();
    }

    /**
     * Panel for label and slider
     * Used to select number of players in the game
     */
    private static class PlayerSliderPanel extends JPanel {

        /**
         * Slider reference
         */
        private final JSlider playerSlider;

        public PlayerSliderPanel(Font font) {
            setLayout(new GridBagLayout());
            setOpaque(false);
            // A bit of margin right
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(0, 0, 0, 10);
            // Label
            JLabel sliderValueLabel = new JLabel("Giocatori");
            sliderValueLabel.setFont(font);
            sliderValueLabel.setForeground(Color.WHITE);
            add(sliderValueLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            playerSlider = new JSlider(2, 4, 2);
            playerSlider.setMajorTickSpacing(1);
            playerSlider.setPaintTicks(true);
            playerSlider.setPaintLabels(true);
            playerSlider.setSnapToTicks(true);
            playerSlider.setOpaque(false);
            // Adding sound on change
            playerSlider.addChangeListener(e -> {
                AudioManager.getInstance().play("button_click");
            });
            add(playerSlider, gbc);
        }

        /**
         * Returns the slider, used to get value
         * @return slider reference
         */
        public JSlider getPlayerSlider() {
            return playerSlider;
        }
    }

    /**
     * Panel for selecting win threshold
     */
    private static class ThresholdSliderPanel extends JPanel {

        /**
         * Threshold slider
         */
        private final JSlider thresholdlSider;

        /**
         * Creating threshold label and slider
         * @param font font of label
         */
        public ThresholdSliderPanel(Font font) {
            setLayout(new GridBagLayout());
            setOpaque(false);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(0, 0, 0, 10);

            JLabel sliderValueLabel = new JLabel("Soglia: ");
            sliderValueLabel.setFont(font);
            sliderValueLabel.setForeground(Color.WHITE);
            add(sliderValueLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            thresholdlSider = new JSlider(11, 31, 11);

            Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
            labelTable.put(11, new JLabel("11"));
            labelTable.put(21, new JLabel("21"));
            labelTable.put(31, new JLabel("31"));

            thresholdlSider.setLabelTable(labelTable);
            thresholdlSider.setMajorTickSpacing(1);
            thresholdlSider.setPaintTicks(true);
            thresholdlSider.setPaintLabels(true);
            thresholdlSider.setSnapToTicks(true);
            thresholdlSider.setOpaque(false);
            // Adding sound on change
            thresholdlSider.addChangeListener(e -> {
                AudioManager.getInstance().play("button_click");
            });
            add(thresholdlSider, gbc);
        }

        /**
         * Returning slider to get value
         * @return slider reference
         */
        public JSlider getThresholdSlider() {
            return thresholdlSider;
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            // Custom image
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}