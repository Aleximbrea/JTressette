package view;

import view.game.GamePanel;
import view.home.HomePanel;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/**
 * Main Frame of the game
 */
public class GameFrame extends JFrame {

    /**
     * Panel of the game using Card Layout
     */
    private JPanel panel;
    /**
     * Main menu panel
     */
    private HomePanel homePanel = new HomePanel();
    /**
     * Game panel with cards and playing table
     */
    private final GamePanel gamePanel = new GamePanel();

    /**
     * Inizializes the frame
     */
    public GameFrame() {
        // Title of the game
        setTitle("JTressette");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Adding icons
        List<Image> icons = Arrays.asList(
                new ImageIcon(getClass().getResource("/icons/128icon.png")).getImage(),
                new ImageIcon(getClass().getResource("/icons/64icon.png")).getImage(),
                new ImageIcon(getClass().getResource("/icons/32icon.png")).getImage()
        );
        setIconImages(icons);

        // Adding panels with card layout
        panel = new JPanel(new CardLayout());
        panel.setPreferredSize(new Dimension(1920, 1080));

        panel.add(homePanel, Panels.MENU.name());
        panel.add(gamePanel, Panels.GAME.name());

        add(panel);

        // At the beginning showing Home Panel
        ((CardLayout) panel.getLayout()).show(panel, Panels.MENU.name());
        setVisible(true);

        pack();
        setResizable(false);

    }

    /**
     * Shows menu panel
     */
    public void showMenuPanel() {
        resetHomePanel();
        // Playing home music
        MusicPlayer.playHomeMusic();
        ((CardLayout) panel.getLayout()).show(panel, Panels.MENU.name());
    }

    /**
     * Shows games panel
     */
    public void showGamePanel() {
        // Playing game music
        MusicPlayer.playGameMusic();
        ((CardLayout) panel.getLayout()).show(panel, Panels.GAME.name());
    }

    public HomePanel getHomePanel() {
        return homePanel;
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    private void resetHomePanel() {
        if (homePanel != null) {
            getContentPane().remove(homePanel);
        }
        homePanel = new HomePanel();
        panel.add(homePanel, Panels.MENU.name());
    }

    public enum Panels {
        MENU,
        GAME
    }
}
