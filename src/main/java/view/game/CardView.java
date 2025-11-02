package view.game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.function.Consumer;

import model.*;
import view.ViewManager;

/**
 * Visual representation of a card
 */
public class CardView extends JComponent implements MouseListener {
    /**
     * The card to represent
     */
    private final Card card;
    /**
     * Hovered status
     */
    private boolean hovered = false;
    /**
     * The orientation of the card
     */
    private final CardOrientation orientation;
    /**
     * If true shows the face otherwise the back
     */
    private final boolean shown;
    /**
     * If true applying a perspective effect to the card
     */
    private final boolean perspectiveEffect;
    /**
     * Keeping track of original z-idenx of the card
     */
    private int originalZIndex;
    /**
     * The scale of the card
     */
    private double scale;
    /**
     * Image of the card
     */
    private final Image cardImage;
    /**
     * Callback to controller method
     */
    private Consumer<Card> onClickListener;

    public static final int DEFAULT_CARD_WIDTH = 90;
    public static final int DEFAULT_CARD_HEIGHT = 135;
    private static final double HOVER_SCALE = 1.3;
    private static final double PERSPECTIVE_FACTOR = 0.03;

    public CardView(Card card, CardOrientation orientation, boolean show, boolean hoverEffect, double scale, boolean perspectiveEffect) {
        this.scale = scale;
        this.card = card;
        this.shown = show;
        this.orientation = orientation;
        this.perspectiveEffect = perspectiveEffect;

        int maxWidth = (int) (DEFAULT_CARD_WIDTH * HOVER_SCALE * scale);
        int maxHeight = (int) (DEFAULT_CARD_HEIGHT * HOVER_SCALE * scale);

        if (orientation == CardOrientation.VERTICAL) {
            setPreferredSize(new Dimension(maxWidth, maxHeight));
            setSize(maxWidth, maxHeight);
        } else {
            setPreferredSize(new Dimension(maxHeight, maxWidth));
            setSize(maxHeight, maxWidth);
        }

        if (hoverEffect)
            addMouseListener(this);

        if(!show)
            cardImage = new ImageIcon(getClass().getResource("/Cards/RETRO.jpg")).getImage();
        else
            cardImage = new ImageIcon(getClass().getResource("/Cards/%s/%s.jpg".formatted(card.getSeed().name(), card.getName().name()))).getImage();
    }

    /**
     * Sets the listener
     * @param listener listener to set
     */
    public void setOnClickListener(Consumer<Card> listener) {
        this.onClickListener = listener;
    }

    public Card getCard() {
        return card;
    }

    /**
     * Set hovered parameter to argument boolean
     * @param hovered boolean
     */
    public void setHovered(boolean hovered) {
        if(shown) {
            boolean oldHovered = this.hovered;
            this.hovered = hovered;

            if (oldHovered != this.hovered) {
                if(hovered) {
                    originalZIndex = getParent().getComponentZOrder(this);
                    getParent().setComponentZOrder(this, 0);
                } else {
                    getParent().setComponentZOrder(this, originalZIndex);
                }
                repaint();
            }
        }
    }

    public static int getCardWidth(double scale) {
        return (int)(DEFAULT_CARD_WIDTH * scale);
    }

    public static int getCardHeight(double scale) {
        return (int)(DEFAULT_CARD_HEIGHT * scale);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (onClickListener != null) {
            onClickListener.accept(this.card);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {
        setHovered(true);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        setHovered(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        // Better borders
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Better resizing of images
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC );

        int arc = (int) (20 * scale);
        int componentWidth = getWidth();
        int componentHeight = getHeight();

        int cardWidth = (int)(DEFAULT_CARD_WIDTH * scale);
        int cardHeight = (int)(DEFAULT_CARD_HEIGHT * scale);

        if(hovered) {
            cardWidth = (int) (cardWidth * HOVER_SCALE);
            cardHeight = (int) (cardHeight * HOVER_SCALE);
            arc = (int) (arc * HOVER_SCALE);
        }

        if (orientation == CardOrientation.HORIZONTAL) {
            g2.rotate(Math.toRadians(90), componentWidth / 2.0, componentHeight / 2.0);
        }

        int x = (componentWidth - cardWidth) / 2;
        int y = componentHeight - cardHeight;

        if (perspectiveEffect) {
            drawPerspectiveCard(g2, x, y, cardWidth, cardHeight);
        } else {
            drawNormalCard(g2, x, y, cardWidth, cardHeight, arc);
        }

        g2.dispose();
    }

    private void drawNormalCard(Graphics2D g2, int x, int y, int cardWidth, int cardHeight, int arc) {
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, cardWidth, cardHeight, arc, arc);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(hovered ? 3 : 2));
        g2.drawRoundRect(x, y, cardWidth - 1, cardHeight - 1, arc, arc);

        if (cardImage != null) {
            int padding = hovered ? 8 : 5;
            g2.drawImage(cardImage, x + padding, y + padding,
                    cardWidth - 2 * padding, cardHeight - 2 * padding, this);
        }
    }

    private void drawPerspectiveCard(Graphics2D g2, int x, int y, int cardWidth, int cardHeight) {
        // Drawing a trapezoid for a prospective affect
        Path2D trapezoid = createTrapezoid(x, y, cardWidth, cardHeight);

        g2.setColor(Color.WHITE);
        g2.fill(trapezoid);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(hovered ? 3 : 2));
        g2.draw(trapezoid);

        if (cardImage != null) {
            drawPerspectiveImage(g2, x, y, cardWidth, cardHeight);
        }
    }

    private Path2D createTrapezoid(int x, int y, int cardWidth, int cardHeight) {
        Path2D trapezoid = new Path2D.Double();
        int reduction = (int) (cardWidth * PERSPECTIVE_FACTOR);

        if (orientation == CardOrientation.VERTICAL) {
            trapezoid.moveTo(x + reduction, y);
            trapezoid.lineTo(x + cardWidth - reduction, y);
            trapezoid.lineTo(x + cardWidth, y + cardHeight);
            trapezoid.lineTo(x, y + cardHeight);
        } else {
            reduction = (int) (cardHeight * PERSPECTIVE_FACTOR);
            trapezoid.moveTo(x, y + reduction);
            trapezoid.lineTo(x + cardWidth, y);
            trapezoid.lineTo(x + cardWidth, y + cardHeight);
            trapezoid.lineTo(x, y + cardHeight - reduction);
        }
        trapezoid.closePath();
        return trapezoid;
    }

    private void drawPerspectiveImage(Graphics2D g2, int x, int y, int cardWidth, int cardHeight) {
        int padding = hovered ? 8 : 5;
        int imgX = x + padding;
        int imgY = y + padding;
        int imgWidth = cardWidth - 2 * padding;
        int imgHeight = cardHeight - 2 * padding;

        // Trapezoid mask for clipping card image
        Path2D imgTrapezoid = new Path2D.Double();
        int reduction = (int) (imgWidth * PERSPECTIVE_FACTOR);

        if (orientation == CardOrientation.VERTICAL) {
            imgTrapezoid.moveTo(imgX + reduction, imgY);
            imgTrapezoid.lineTo(imgX + imgWidth - reduction, imgY);
            imgTrapezoid.lineTo(imgX + imgWidth, imgY + imgHeight);
            imgTrapezoid.lineTo(imgX, imgY + imgHeight);
        } else {
            reduction = (int) (imgHeight * PERSPECTIVE_FACTOR);
            imgTrapezoid.moveTo(imgX, imgY + reduction);
            imgTrapezoid.lineTo(imgX + imgWidth, imgY);
            imgTrapezoid.lineTo(imgX + imgWidth, imgY + imgHeight);
            imgTrapezoid.lineTo(imgX, imgY + imgHeight - reduction);
        }
        imgTrapezoid.closePath();

        Shape oldClip = g2.getClip();
        AffineTransform oldTransform = g2.getTransform();

        g2.setClip(imgTrapezoid);

        AffineTransform perspectiveTransform = new AffineTransform();
        double shear = (double) reduction / (orientation == CardOrientation.VERTICAL ? cardHeight : cardWidth);

        if (orientation == CardOrientation.VERTICAL) {
            perspectiveTransform.translate(imgX, imgY);
            perspectiveTransform.shear(shear, 0);
        } else {
            perspectiveTransform.translate(imgX, imgY);
            perspectiveTransform.shear(0, shear);
        }

        g2.transform(perspectiveTransform);
        g2.drawImage(cardImage, 0, 0, imgWidth, imgHeight, this);

        // Ripristina lo stato grafico
        g2.setTransform(oldTransform);
        g2.setClip(oldClip);
    }

    public enum CardOrientation {HORIZONTAL, VERTICAL}
}