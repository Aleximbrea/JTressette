package model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Strategy that uses memory of played cards and teammate gestures.
 */
public class AdvancedStrategy implements GameStrategy {

    /**
     * List of played cards
     */
    private List<Card> playedCards = new ArrayList<>();
    /**
     * Map for player and played gestures with associated seed
     * Used for advanced strategies
     */
    private final Map<Player, Map<Card.CardSeed, Gesture>> gestureMemory = new HashMap<>();
    /**
     * Set of strong cards
     */
    private static final Set<Card.CardName> HIGH_VALUES =
            EnumSet.of(Card.CardName.ASSO, Card.CardName.TRE, Card.CardName.DUE, Card.CardName.RE);

    /**
     * Update bot memory
     * @param playedCards array of played cards
     * @param player the player who made the gesture
     * @param gesture the gesture made
     * @param currentSeed seed associated with the gesture
     */
    public void updateMemory(List<Card> playedCards, Player player, Gesture gesture, Card.CardSeed currentSeed) {
        this.playedCards = new ArrayList<>(playedCards);
        if (player != null && gesture != null && currentSeed != null) {
            gestureMemory
                    .computeIfAbsent(player, k -> new EnumMap<>(Card.CardSeed.class))
                    .put(currentSeed, gesture);
        }
    }

    @Override
    public Card chooseCard(Bot bot, Card.CardSeed currentSeed) {
        List<Card> cards = bot.getCards();

        if (cards == null || cards.isEmpty())
            throw new IllegalArgumentException("Empty card list");

        // Gestures of teammate
        Map<Card.CardSeed, Gesture> teammateSignals = getTeammateGestures(bot);

        // If it starts the round
        if (currentSeed == null) {
            // Searches if teammate has knocked on a seed and plays the lowest card from that seed so that the teammate can play it's strong one
            Optional<Card.CardSeed> bussoSeed = teammateSignals.entrySet().stream().filter(e -> e.getValue().equals(Gesture.BUSSO))
                    .map(Map.Entry::getKey)
                    .findFirst();
            // Finding a low value card of that seed to play
            if (bussoSeed.isPresent()) {
                Optional<Card> sameSeedCard = cards.stream()
                        .filter(c -> c.getSeed().equals(bussoSeed.get()))
                        .min(Comparator.comparingInt(c -> c.getName().getValue()));
                if(sameSeedCard.isPresent())
                    return sameSeedCard.get();
            }

            // If teammate has "flied" avoiding that seed
            Set<Card.CardSeed> seedsToAvoid = teammateSignals.entrySet().stream()
                    .filter(e -> e.getValue().equals(Gesture.VOLO))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());

            // Choosing best card to played based on seed to avoid
            return chooseBestOpeningCard(cards, seedsToAvoid);
        }

        // If it is not the first of the round it has to play cards of the same seed of the starting player
        List<Card> sameSeed = cards.stream()
                .filter(c -> c.getSeed().equals(currentSeed))
                .toList();
        // List of names of the same seed already played in the match
        Set<Card.CardName> playedNames = playedCards.stream()
                .filter(c -> c.getSeed() == currentSeed)
                .map(Card::getName)
                .collect(Collectors.toSet());

        // If bot has cards of the same seed it has to play one of them
        if (!sameSeed.isEmpty()) {
            // Finding if bot has a strong card of that seed
            Optional<Card> strongCard = sameSeed.stream()
                    .filter(c -> isStillPowerful(c, playedNames))
                    .min(Comparator.comparingInt(c -> c.getName().getValue()));
            // If it doesn't have a strong card just plays a low value one
            return strongCard.orElseGet(() ->
                    sameSeed.stream()
                            .min(Comparator.comparingInt(c -> c.getName().getValue()))
                            .orElse(cards.get(0))
            );
        }

        // If it doesn't have a card of the current seed it plays the lowest card of a seed not knocked by its teammate
        Set<Card.CardSeed> avoided = teammateSignals.entrySet().stream()
                .filter(e -> e.getValue() == Gesture.BUSSO)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        return cards.stream()
                .filter(c -> !isHighValue(c) && !avoided.contains(c.getSeed()))
                .min(Comparator.comparingInt(c -> c.getName().getValue()))
                .orElse(cards.get(0));


    }

    /**
     * Chooses a gesture to use
     * @param currentSeed the current seed of the game
     * @return a gesture
     */
    @Override
    public Gesture chooseGesture(Bot bot, Card.CardSeed currentSeed) {
        List<Card> cards = bot.getCards();
        // Base cases
        if (cards == null || cards.size() <= 1)
            return null;
        if (currentSeed == null)
            return null;
        // List of cards of the same seed
        List<Card> sameSeed = cards.stream()
                .filter(c -> c.getSeed() == currentSeed)
                .toList();

        // IF the bot doesn't have the seed flies
        if (sameSeed.isEmpty()) {
            return Gesture.VOLO;
        }

        // Count of high value card of hte played seed
        long strongCount = sameSeed.stream()
                .filter(this::isHighValue)
                .count();

        // Checks if teammate has already knocked on this seed
        boolean teammateAlreadyBussed = getTeammateGestures(bot).getOrDefault(currentSeed, null) == Gesture.BUSSO;

        // If strong cards count is >= 2 knocking
        if (strongCount >= 2 && !teammateAlreadyBussed) {
            return Gesture.BUSSO;
        }
        // Else returning either liscio or null
        // Number between 0 and 100
        int randomNumber = (int) (Math.random() * 100);
        if (randomNumber <= 70)
            return null;
        // Liscio has a 30% chance
        return Gesture.LISCIO;
    }

    /**
     * Checks if a card name is in the list of high value cards
     * @param card the card to analyze
     * @return true if it is
     */
    private boolean isHighValue(Card card) {
        return HIGH_VALUES.contains(card.getName());
    }

    /**
     * Based on already played cards finds if a card is still powerful
     * @param card the card to examine
     * @param playedNames card of that seed already played
     * @return true if it is a strong card
     */
    private boolean isStillPowerful(Card card, Set<Card.CardName> playedNames) {
        return switch (card.getName()) {
            case ASSO -> playedNames.contains(Card.CardName.TRE) && playedNames.contains(Card.CardName.DUE);
            case TRE -> true;
            case DUE -> playedNames.contains(Card.CardName.TRE);
            case RE -> playedNames.contains(Card.CardName.ASSO) && playedNames.contains(Card.CardName.TRE);
            default -> false;
        };
    }

    /**
     * Chooses the best card to play at the beginning of the round based on gesture played by the teammate
     * @param cards cards of the bot
     * @param toAvoid set of seed to avoid because teammate went flying
     * @return the card to play at the opening of a round
     */
    private Card chooseBestOpeningCard(List<Card> cards, Set<Card.CardSeed> toAvoid) {
        // Mapping each seed to the number of strong cards
        Map<Card.CardSeed, Long> strength = cards.stream()
                .filter(this::isHighValue)
                .filter(c -> !toAvoid.contains(c.getSeed()))
                .collect(Collectors.groupingBy(Card::getSeed, Collectors.counting()));
        // Choosing the seed with the higher number of strong cards
        if (!strength.isEmpty()) {
            Card.CardSeed bestSeed = strength.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .get().getKey();
            // Getting the lowest card from the strongest seed
            return cards.stream()
                    .filter(c -> c.getSeed() == bestSeed)
                    .min(Comparator.comparingInt(c -> c.getName().getValue()))
                    .orElse(cards.get(0));
        }

        // If the bot doesn't have a strong seed just plays a weak card
        return cards.stream()
                .min(Comparator.comparingInt(c -> c.getName().getValue()))
                .orElse(cards.get(0));
    }

    /**
     * Finds the bot teammate if ot exists and return his gestures
     * @param bot reference of bot who played
     * @return map of gestures and seeds
     */
    private Map<Card.CardSeed, Gesture> getTeammateGestures(Bot bot) {
        Optional<Player> teammate = bot.getTeam().getPlayers().stream().filter(p -> !p.equals(bot)).findFirst();
        if (teammate.isEmpty())
            return Map.of();
        return gestureMemory.getOrDefault(teammate.get(), Map.of());
    }
}
