package view.home;

import model.ModelManager;
import model.PlayerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Panel for displaying player name
 */
public class NamePanel extends JPanel implements KeyListener {
    /**
     * Max length of player name
     */
    private static final int MAX_NAM_LENGTH = 12;
    /**
     * Name background image
     */
    private Image backgroundImage = new ImageIcon(getClass().getResource("/Banner_Orange.png")).getImage();
    /**
     * Text field of players name
     */
    private JTextField nameField;
    /**
     * Player reference used to change and retrive his name
     */
    private final PlayerImpl player = ModelManager.getInstance().getRealPlayer();
    /**
     * Used for logging
     */
    private static final Logger logger = LoggerFactory.getLogger(NamePanel.class);
    /**
     * Initializes a new Name Panel
     */
    public NamePanel(Font font) {
        setOpaque(false);
        // Using GridBagLayout to center text
        setLayout(new GridBagLayout());
        // Text field with player name
        nameField = new JTextField(player.getName());
        nameField.setFont(font);
        nameField.setForeground(Color.WHITE);
        nameField.setOpaque(false);
        nameField.setBorder(null);
        nameField.setHorizontalAlignment(JTextField.CENTER);
        // Getting full parent length
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        // Listening for key presses on textField
        nameField.addKeyListener(this);

        add(nameField, gbc);
        setPreferredSize(new Dimension(400, 100));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    /**
     * Checks if field has reached maximum length and cancels the pressed key
     * @param e the event to be processed
     */
    @Override
    public void keyTyped(KeyEvent e) {
        if (nameField.getText().length() >= MAX_NAM_LENGTH) {
            e.consume();
        }
    }

    /**
     * After releasing a key gets the name in the field and changes the player name
     * @param e the event to be processed
     */
    @Override
    public void keyReleased(KeyEvent e) {
        player.setName(nameField.getText());
        logger.debug("PLAYER NAME CHANGED: %s".formatted(player.getName()));
    }

    /**
     * Doing nothing
     * @param e the event to be processed
     */
    @Override
    public void keyPressed(KeyEvent e) {

    }
}
