package view.home;


import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.function.BiConsumer;

/**
 * Start button
 */
public class PlayButton extends JButton{
    /**
     * Used to change colors based on mouse hover event
     */
    private boolean hover = false;
    /**
     * Font to use
     */
    private final Font font;

    /**
     * Creates a new button
     * @param font the font to use
     */
    public PlayButton(Font font) {
        this.font = font;

        setOpaque(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setPreferredSize(new Dimension(400, 100));
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();
        // Using antialiasing for better borders
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Border radius
        int arc = 50;

        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(0x76b852),
                0, getHeight(), new Color(0x8DC26F)
        );

        RoundRectangle2D buttonShape = new RoundRectangle2D.Double(
                0, 0, getWidth(), getHeight(), arc, arc
        );

        g2.setPaint(gradient);
        g2.fill(buttonShape);

        // Button border
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        g2.draw(buttonShape);

        // Hover effect
        if (getModel().isRollover()) {
            g2.setColor(new Color(255, 255, 255, 50));
            g2.fill(buttonShape);
        }

        // Centered text
        g2.setFont(font);
        // Changes color on hover
        g2.setColor(hover ? Color.WHITE.darker() : Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        // Text to write
        String text = "Gioca";
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();

        int x = (getWidth() - textWidth) / 2;
        int y = (getHeight() + textHeight) / 2;

        g2.drawString(text, x, y);

        g2.dispose();
    }
}
