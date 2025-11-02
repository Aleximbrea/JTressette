package view.game;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;


/**
 * Handles rendering of cards on the game table
 * Manages card positions and played cards display
 */
public class CardRenderer {
    /**
     * Layered pane of game panel
     */
    private final JLayeredPane layeredPane;
    /**
     * Game panel layout manager
     */
    private final TableLayoutManager layoutManager;
    /**
     * Mapping players to a table position
     */
    private final Map<Player, GamePanel.TablePosition> playerPositions = new HashMap<>();
    /**
     * Listener applied to drawn cards
     */
    private Consumer<Card> cardClickListener;

    public CardRenderer(JLayeredPane layeredPane, TableLayoutManager layoutManager) {
        this.layeredPane = layeredPane;
        this.layoutManager = layoutManager;
    }

    /**
     * Sets the listener to apply to all cards
     * @param listener listener to apply
     */
    public void setCardClickListener(Consumer<Card> listener) {
        this.cardClickListener = listener;
    }

    /**
     * Giving to controller the card clicked
     * @param card the card clicked
     */
    protected void notifyCardClicked(Card card) {
        if (cardClickListener != null) {
            cardClickListener.accept(card);
        }
    }

    /**
     * Draws all cards for all players
     */
    public void drawAllCards(List<Player> players) {
        drawHands(players);
        drawPlayedCards(players);
    }

    /**
     * Executes a play animation and shows played card
     * @param player the reference to the player who played the card
     */
    public void drawSinglePlayedCardWithAnimation(Player player) {
        List<Player> players = ModelManager.getInstance().getCurrentGame().getCurrentMatch().getPlayerOrder();
        // Re drawing player hands to remove played card
        clearCardsFromLayer();
        drawHands(players);
        // Drawing played cards except the one that has to be animated
        drawPlayedCardsExcept(players, player.getPlayedCard());

        // Starting animation
        GamePanel.TablePosition pos = playerPositions.get(player);
        if (pos == null) return;

        TableLayoutManager.PositionConfig config = layoutManager.getPositionConfig(pos);
        if (config == null) return;

        CardView cardView = new CardView(
                player.getPlayedCard(),
                config.orientation(),
                true,
                false,
                player instanceof PlayerImpl ? 1.2 : 1.0,
                true
        );

        int startX = (int)(config.baseX());
        int startY = (int)(config.baseY());

        // Posizione finale: centro tavolo
        Point offset = calculatePlayedCardOffset(pos);
        int endX = (int)(config.baseX() + offset.x);
        int endY = (int)(config.baseY() + offset.y);

        cardView.setBounds(startX, startY, cardView.getWidth(), cardView.getHeight());
        layeredPane.add(cardView, GamePanel.PLAYED_CARD_LAYER);

        animateCardMove(cardView, new Point(startX, startY), new Point(endX, endY), 400);
    }

    /**
     * Draws played cards in the center of the table
     */
    public void drawPlayedCards(List<Player> players) {
        players.stream()
                .filter(player -> player.getPlayedCard() != null)
                .forEach(this::drawSinglePlayedCard);
    }

    public Map<Player, GamePanel.TablePosition> getPlayerPositions() {
        return new HashMap<>(playerPositions);
    }

    /**
     * Draws the cards of given players
     * @param players list of players
     */
    private void drawHands(List<Player> players) {
        playerPositions.clear();

        if (players.size() == 2) {
            drawTwoPlayerHands(players);
        } else {
            drawMultiPlayerHands(players);
        }
    }


    /**
     * If game is a 2 player game then drawing player cards at the bottom and bot cards at the top
     * @param players list of 2 players
     */
    private void drawTwoPlayerHands(List<Player> players) {
        players.forEach(player -> {
            if (player instanceof PlayerImpl) {
                assignAndDrawCards(player, GamePanel.TablePosition.PLAYER_BOTTOM);
            } else {
                assignAndDrawCards(player, GamePanel.TablePosition.BOT_TOP);
            }
        });
    }

    /**
     * Drawing 3 or 4 player game cards
     * @param players list of 4 players with Morto or without
     */
    private void drawMultiPlayerHands(List<Player> players) {
        GamePanel.TablePosition[] botPositions = {
                GamePanel.TablePosition.BOT_LEFT,
                GamePanel.TablePosition.BOT_TOP,
                GamePanel.TablePosition.BOT_RIGHT
        };
        int botIndex = 0;

        for (Player player : players) {
            if (player instanceof PlayerImpl) {
                assignAndDrawCards(player, GamePanel.TablePosition.PLAYER_BOTTOM);
            } else if (player instanceof Morto) {
                assignAndDrawCards(player, GamePanel.TablePosition.MORTO_TOP);
                botIndex++;
            } else if (player instanceof Bot && botIndex < botPositions.length) {
                assignAndDrawCards(player, botPositions[botIndex]);
                botIndex++;
            }
        }
    }

    /**
     * Assigning a player to a position and drawing his card in that position
     * @param player player to draw cards
     * @param position position of player
     */
    private void assignAndDrawCards(Player player, GamePanel.TablePosition position) {
        playerPositions.put(player, position);
        drawCards(player.getCards(), position);
    }

    /**
     * Draws player cards based on configuration of that player position at the table
     * @param cards cards to draw
     * @param position position at the table
     */
    private void drawCards(List<Card> cards, GamePanel.TablePosition position) {
        TableLayoutManager.PositionConfig config = layoutManager.getPositionConfig(position);
        if (config == null) {
            throw new IllegalArgumentException("Position not configured: " + position);
        }

        boolean hover = position.equals(GamePanel.TablePosition.PLAYER_BOTTOM) ||
                position.equals(GamePanel.TablePosition.MORTO_TOP);

        double totalOffsetX = cards.size() * config.offsetX() / 2.0;
        double totalOffsetY = cards.size() * config.offsetY() / 2.0;

        for (int i = 0; i < cards.size(); i++) {
            CardView cardView = new CardView(
                    cards.get(i),
                    config.orientation(),
                    config.showFace(),
                    hover,
                    config.scale(),
                    config.prospective()
            );

            cardView.setOnClickListener(card -> {
                notifyCardClicked(card);
            });

            int x = (int)(config.baseX() + i * config.offsetX() - totalOffsetX);
            int y = (int)(config.baseY() + i * config.offsetY() - totalOffsetY);

            cardView.setBounds(x, y, cardView.getWidth(), cardView.getHeight());
            layeredPane.add(cardView, GamePanel.CARD_LAYER + i);
        }
    }



    /**
     * Removes all cards from the layered pane
     */
    private void clearCardsFromLayer() {
        Component[] components = layeredPane.getComponents();
        for (Component comp : components) {
            if (comp instanceof CardView) {
                layeredPane.remove(comp);
            }
        }
        layeredPane.revalidate();
        layeredPane.repaint();
    }



    /**
     * Draws all played cards except the one given as an argument
     * @param players list of players
     */
    private void drawPlayedCardsExcept(List<Player> players, Card card) {
        players.stream()
                .filter(player -> player.getPlayedCard() != null)
                .filter(player -> !player.getPlayedCard().equals(card))
                .forEach(this::drawSinglePlayedCard);
    }

    /**
     * Draws a single player played card (used after animation)
     * @param player the player who played the card
     */
    private void drawSinglePlayedCard(Player player) {
        GamePanel.TablePosition pos = playerPositions.get(player);
        if (pos == null) return;
        TableLayoutManager.PositionConfig config = layoutManager.getPositionConfig(pos);
        if (config == null) return;
        CardView cardView = new CardView(
                player.getPlayedCard(),
                config.orientation(),
                true,
                false,
                player instanceof PlayerImpl ? 1.2 : 1.0,
                true
        );
        Point offset = calculatePlayedCardOffset(pos);
        cardView.setBounds(
                config.baseX() + offset.x,
                config.baseY() + offset.y,
                cardView.getWidth(),
                cardView.getHeight()
        );

        layeredPane.add(cardView, GamePanel.PLAYED_CARD_LAYER);
    }

    /**
     * Animation of a card sliding
     * @param card the card to animate
     * @param start the starter point
     * @param end end point
     * @param durationMs duration of animation
     */
    private void animateCardMove(CardView card, Point start, Point end, int durationMs) {
        int fps = 60;
        int steps = durationMs / (1000 / fps);
        double dx = (end.x - start.x) / (double) steps;
        double dy = (end.y - start.y) / (double) steps;

        Timer timer = new Timer(1000 / fps, null);
        final int[] step = {0};
        timer.addActionListener(e -> {
            step[0]++;
            int newX = (int) (start.x + dx * step[0]);
            int newY = (int) (start.y + dy * step[0]);
            card.setLocation(newX, newY);
            card.repaint();
            if (step[0] >= steps) {
                timer.stop();
                card.setLocation(end);
            }
        });
        timer.start();
    }

    /**
     * Offset of played card
     * @param pos position at the table
     * @return the point where to position the played card
     */
    private Point calculatePlayedCardOffset(GamePanel.TablePosition pos) {
        return switch (pos) {
            case PLAYER_BOTTOM -> new Point(0, -200);
            case BOT_LEFT -> new Point(200, 0);
            case BOT_RIGHT -> new Point(-200, 0);
            case BOT_TOP, MORTO_TOP -> new Point(0, 150);
        };
    }


}