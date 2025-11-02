package view.game;

import model.Bot;
import model.Gesture;
import model.Player;
import view.AudioManager;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * Custom button for gesture selection
 */
public class GestureButton extends JComponent implements MouseListener {

    /**
     * Gesture represented
     */
    private final Gesture gesture;
    /**
     * Hover state of the button
     */
    private boolean hovered = false;
    /**
     * Selected state of the button
     */
    private boolean selected = false;
    /**
     * Enable state of the button
     */
    private boolean enabled = true;

    /**
     * Width of the button
     */
    private final int buttonWidth;
    /**
     * Height of the button
     */
    private final int buttonHeight;
    /**
     * Border radius of the button
     */
    private static final int CORNER_RADIUS = 15;
    /**
     * Image of button
     */
    private final Image buttonImage;

    private Consumer<GestureButton> onGestureSelected;
    private Runnable onGestureDeselected;


    private static final Color BUSSO_COLOR = new Color(214, 40, 40);
    private static final Color VOLO_COLOR = new Color(129,178,154);
    private static final Color LISCIO_COLOR = new Color(0, 119, 182);

    private static final Color HOVER_OVERLAY = new Color(255, 255, 255, 50);
    private static final Color SELECTED_OVERLAY = new Color(255, 255, 255, 80);
    private static final Color DISABLED_OVERLAY = new Color(100, 100, 100, 200);

    public GestureButton(Player player, Gesture gesture, int buttonHeight, int buttonWidth) {
        this.gesture = gesture;
        this.buttonHeight = buttonHeight;
        this.buttonWidth = buttonWidth;
        this.buttonImage = loadButtonImage();

        // If it's a bot button player cant click it
        if(player instanceof Bot) {
            setEnabled(false);
        }

        setPreferredSize(new Dimension(buttonWidth, buttonHeight));
        setSize(buttonWidth, buttonHeight);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setToolTipText(gesture.name());
        addMouseListener(this);
    }

    /**
     * Set callback of gesture selection
     * @param callback callback to controller
     */
    public void setOnGestureSelected(Consumer<GestureButton> callback) {
        this.onGestureSelected = callback;
    }
    /**
     * Set callback of gesture deselection
     * @param callback callback to controller
     */
    public void setOnGestureDeselected(Runnable callback) {
        this.onGestureDeselected = callback;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawButton(g2);

        g2.dispose();
    }

    private void drawButton(Graphics2D g2) {
        RoundRectangle2D button = new RoundRectangle2D.Double(
                0, 0, buttonWidth, buttonHeight, CORNER_RADIUS, CORNER_RADIUS
        );



        Color baseColor = getGestureColor();
        g2.setColor(baseColor);
        g2.fill(button);

        // Overlay effects
        if (!enabled) {
            g2.setColor(DISABLED_OVERLAY);
            g2.fill(button);
        }

        if (selected) {
            g2.setColor(SELECTED_OVERLAY);
            g2.fill(button);
        } else if (hovered) {
            g2.setColor(HOVER_OVERLAY);
            g2.fill(button);
        }

        // Border
        if(enabled) {
            g2.setColor(selected ? Color.WHITE : new Color(255, 255, 255, 180));
        } else {
            g2.setColor(selected ? Color.WHITE : new Color(255, 255, 255, 100));
        }
        g2.setStroke(new BasicStroke(selected ? 5 : 3));
        g2.draw(button);

        // Drawing image
        if (buttonImage != null) {
            g2.setClip(button);
            g2.drawImage(buttonImage, 0, 0, buttonWidth, buttonHeight, null);
            g2.setClip(null);
        }
    }

    /**
     * Loads the appropriate image
     */
    private Image loadButtonImage() {
        try {
            String imagePath = getGestureImagePath();
            var imageUrl = getClass().getResource(imagePath);
            if (imageUrl != null) {
                return new ImageIcon(imageUrl).getImage();
            }
        } catch (Exception e) {
            System.err.println("Failed to load gesture image: " + e.getMessage());
        }
        return null;
    }

    private Color getGestureColor() {
        return switch (gesture) {
            case BUSSO -> BUSSO_COLOR;
            case VOLO -> VOLO_COLOR;
            case LISCIO -> LISCIO_COLOR;
        };
    }

    private String getGestureImagePath() {
        return switch (gesture) {
            case BUSSO -> "/icons/busso.png";
            case VOLO -> "/icons/volo.png";
            case LISCIO -> "/icons/liscio.png";
        };
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        setCursor(enabled ? new Cursor(Cursor.HAND_CURSOR) : new Cursor(Cursor.DEFAULT_CURSOR));
        repaint();
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public Gesture getGesture() {
        return gesture;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        if (enabled) {
            hovered = true;
            repaint();
        }
    }

    @Override
    public void mouseExited(MouseEvent e) {
        hovered = false;
        repaint();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (enabled) {
            AudioManager.getInstance().play("button_click");
            boolean prevSelected = selected;
            // Deselecting all buttons
            if (onGestureDeselected != null) {
                onGestureDeselected.run();
            }
            // If button was already deselected i'm enabling it
            if (!prevSelected) {
                selected = true;
                if (onGestureSelected != null) {
                    onGestureSelected.accept(this);
                }
            }
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }
}