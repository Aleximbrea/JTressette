package model;

import java.util.*;

/**
 * A match of the game
 * A match ends when all players have played their cards and the deck is empty
 */
public class Match {
    /**
     * The deck of the match with shuffled cards
     */
    private Deck deck;
    /**
     * The teams playing the match
     */
    private List<Team> teams;
    /**
     * State of the match
     */
    private MatchState state = MatchState.STARTING;
    /**
     * The winning team of the round
     * Used to add 1 point to the team who wins the last round
     */
    private Team lastRoundWinningTeam;
    /**
     * Tracks point earned by each team during the rounds
     */
    private Map<Team, Double> matchScores;
    /**
     * A list of the players of the game ordered by playing order
     */
    private final List<Player> playerOrder;
    /**
     * Manages match rounds
     */
    private final RoundManager roundManager;
    /**
     * List of played card used from bots to implement their strategy
     */
    private final List<Card> playedCards;


    /**
     * Initializes a new Match and chooses and distributes the players in order
     * @param teams the teams playing the game
     */
    public Match(List<Team> teams) {
        if (teams.size() != 2)
            throw new IllegalStateException("There must be exactly 2 teams to start the game");
        this.teams = teams;
        this.deck = new Deck();
        this.playerOrder = createPlayingOrder(teams);
        this.roundManager = new RoundManager(playerOrder);
        // Initializes score at 0
        this.matchScores = new HashMap<>();
        this.playedCards = new ArrayList<>();
        matchScores.put(teams.getFirst(), 0.0);
        matchScores.put(teams.getLast(), 0.0);
    }

    /**
     * Starts the match, distributes the cards anc chooses the starter player
     */
    public void start() {
        state = MatchState.IN_PROGRESS;
        distributeCards(playerOrder);
        // The player starting the match is the one with the 4 of denari
        // After that they rotate counterclockwise
        Player starterPlayer = findFourOfDenari(playerOrder);
        ModelManager.getInstance().notifyEvent(ModelManager.GameEvent.MATCH_STARTED, new MatchInfo(this, starterPlayer));
    }

    /**
     * Manages a card play
     * @param player the player playing the card
     * @param card the card played
     * @param gesture the gesture used
     */
    public void playCard(Player player, Card card, Gesture gesture) {
        // Not using gestures in a 2 player game
        if (playerOrder.size() == 2)
            gesture = null;
        // Delegates to round manager
        roundManager.playCard(player, card, gesture);
        // Adding card to played cards list
        playedCards.add(card);
        // Updating every bot memory
        updateAdvancedBotMemory(
                playedCards,
                player,
                gesture,
                roundManager.getCurrentSeed()
        );
    }

    /**
     * Makes a bot play after a randomized delay to simulate thinking
     * @param bot the bot to make play
     */
    public void makeBotPlay(Bot bot) {
        // Bot chooses card using strategy
        Card botCard = bot.chooseCard(roundManager.getCurrentSeed());
        Gesture gesture = bot.chooseGesture(roundManager.getCurrentSeed());
        // Play the card
        playCard(bot, botCard, gesture);
    }

    /**
     * When a round ends this method updates scores and checks if the match is over or starts a new round
     * @param result the result of the previous round
     */
    public void onRoundEnd(RoundManager.RoundResult result) {
        if (result != null) {
            updateScores(result);

            // If match is over ends it
            if (isMatchFinished()) {
                endMatch();
            } else {
                // If match is not over starts a new one
                roundManager.startRound(roundManager.getStarterPlayer());
            }
        }
    }

    /**
     * Check is the match is finished
     * A match finishes when all player have played their cards and the deck is empty
     * @return boolean value that signals the end of the match
     */
    private boolean isMatchFinished() {
        return deck.getCardList().isEmpty() &&
                playerOrder.stream().allMatch(p -> p.getCards().isEmpty());
    }

    /**
     * Updates player scores based on round results
     * @param result results of the round
     */
    private void updateScores(RoundManager.RoundResult result) {
        Team winningTeam = result.winner().getTeam();
        lastRoundWinningTeam = winningTeam;
        matchScores.put(winningTeam, matchScores.get(winningTeam) + result.points());
    }

    /**
     * Ends the match
     * Adds points to each team
     */
    private void endMatch() {
        state = MatchState.ENDED;
        for (Team team : teams) {
            team.addPoints(matchScores.get(team).intValue());
        }

        // The team who won the last round gets a bonus point
        if (lastRoundWinningTeam != null) {
            lastRoundWinningTeam.addPoints(1);
        }

        Team matchWinner = teams.stream()
                .max(Comparator.comparingInt(Team::getScore))
                .orElse(teams.getFirst());

        if (ModelManager.getInstance().getCurrentGame() != null) {
            ModelManager.getInstance().getCurrentGame().onMatchEnded();
        }

        ModelManager.getInstance().notifyEvent(
                ModelManager.GameEvent.MATCH_ENDED,
                new MatchResult(matchWinner)
        );
    }

    /**
     * Updates the memory of all advance bots
     */
    private void updateAdvancedBotMemory(List<Card> playedCards, Player player, Gesture gesture, Card.CardSeed currentSeed) {

        System.out.println("UPDATING MEMORY WITH %s %s %s".formatted(player.getName(), gesture != null ? gesture.name() : null, currentSeed.name()));
        playerOrder.stream()
                .filter(p -> p instanceof Bot)
                .map(p -> ((Bot) p).getStrategy())
                .filter(s -> s instanceof AdvancedStrategy)
                .map(s -> (AdvancedStrategy) s)
                .forEach(as -> as.updateMemory(playedCards, player, gesture, currentSeed));
    }

    /**
     * Distributes cards to every player
     * Five cards at a time two times
     */
    private void distributeCards(List<Player> players) {
        for (Player player : players) {
            player.addCards(deck.getCards(5));
        }
        for (Player player : players) {
            player.addCards(deck.getCards(5));
        }
    }

    /**
     * Returns the player who has the four of denari
     * On first round this is the player who is starting the game
     * As fallback returns real player instance
     * @param players the list of players
     * @return player who has the four of denari
     */
    public Player findFourOfDenari(List<Player> players) {
        return players.stream()
                .filter(p -> p.getCards().contains(new Card(Card.CardSeed.DENARI, Card.CardName.QUATTRO)))
                .findFirst()
                .orElse(ModelManager.getInstance().getRealPlayer());
    }

    /**
     * List of players in order
     * At index 0 there is the real player
     * @return list of players
     */
    private List<Player> createPlayingOrder(List<Team> teams) {
        List<Player> order = new ArrayList<>();
        Player realPlayer = ModelManager.getInstance().getRealPlayer();

        switch (ModelManager.getInstance().getCurrentGame().getNumOfPlayers()) {
            case 2 -> createTwoPlayerOrder(order, teams);
            case 3 -> createThreePlayerOrder(order, teams);
            case 4 -> createFourPlayerOrder(order, teams);
        }

        return order;
    }

    /**
     * Playing order for games with  2 players
     * @param order reference to order
     * @param teams teams playing the game
     */
    private void createTwoPlayerOrder(List<Player> order, List<Team> teams) {

        order.add(ModelManager.getInstance().getRealPlayer());
        teams.stream()
                .filter(t -> !t.getPlayers().contains(ModelManager.getInstance().getRealPlayer()))
                .findFirst()
                .ifPresent(team -> order.add(team.getPlayers().getFirst()));
    }
    /**
     * Playing order for games with 3 players
     * @param order reference to order
     * @param teams teams playing the game
     */
    private void createThreePlayerOrder(List<Player> order, List<Team> teams) {
        Team realPlayerTeam = ModelManager.getInstance().getRealPlayer().getTeam();

        order.add(ModelManager.getInstance().getRealPlayer());
        // Adding first bot
        teams.stream()
                .filter(t -> !t.equals(realPlayerTeam))
                .findFirst().ifPresent(t -> order.add(t.getPlayers().stream().findAny().get()));
        // Add the "morto"
        realPlayerTeam.getPlayers().stream()
                .filter(p -> p instanceof Morto)
                .findFirst()
                .ifPresent(order::add);
        // Adding last bot
        teams.stream()
                .filter(t -> !t.equals(realPlayerTeam))
                .findFirst().ifPresent(t -> order.add(t.getPlayers().stream()
                        .filter(p -> !order.contains(p)).findFirst().get()));

    }
    /**
     * Playing order for games with 4 players
     * @param order reference to order
     * @param teams teams playing the game
     */
    private void createFourPlayerOrder(List<Player> order, List<Team> teams) {
        Team realPlayerTeam = ModelManager.getInstance().getRealPlayer().getTeam();

        order.add(ModelManager.getInstance().getRealPlayer());
        // Adding first bot
        teams.stream()
                .filter(t -> !t.equals(realPlayerTeam))
                .findFirst().ifPresent(t -> order.add(t.getPlayers().stream().findAny().get()));
        // Add player's teammate
        realPlayerTeam.getPlayers().stream()
                        .filter(p -> !p.equals(ModelManager.getInstance().getRealPlayer())).findFirst()
                        .ifPresent(order::add);
        // Adding last bot
        teams.stream()
                .filter(t -> !t.equals(realPlayerTeam))
                .findFirst().ifPresent(t -> order.add(t.getPlayers().stream()
                        .filter(p -> !order.contains(p)).findFirst().get()));
    }


    public MatchState getState() {
        return state;
    }

    public List<Card> getPlayedCards() {
        return playedCards;
    }

    public RoundManager getRoundManager() {
        return roundManager;
    }

    public Deck getDeck() {
        return deck;
    }

    public record MatchResult(Team winner) {
    }

    public List<Player> getPlayerOrder() {
        return playerOrder;
    }

    public record MatchInfo(
            Match currentMatch,
            Player starterPlayer
    ) {}

    public enum MatchState {
        STARTING,
        IN_PROGRESS,
        ENDED
    }
}
