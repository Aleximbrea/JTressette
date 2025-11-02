package model.utils;

import java.util.*;

/**
 * Singleton class that manages unique names for bots and teams
 */
public class UniqueNameManager {

    private static UniqueNameManager instance;

    private final Set<String> usedBotNames = new HashSet<>();
    private final Set<String> usedTeamNames = new HashSet<>();

    private static final String[] BOT_NAMES = {
            "Gabriele", "Luca", "Gennaro", "Alessandro", "Raffaella",
            "Aurora", "Silvia", "Anna", "Marco", "Sofia", "Lorenzo",
            "Giulia", "Matteo", "Francesca", "Andrea", "Valentina",
            "Davide", "Chiara", "Simone", "Martina", "Federico",
            "Alessia", "Riccardo", "Elena", "Nicola", "Camilla"
    };

    private static final String[] TEAM_NAMES = {
            "Gli Assi Pigliatutto", "Briscola & Sorelle", "I Re di Denari",
            "Cappuccio e Cornetto", "Gli Imbattibili Fanti", "Trionfi e Lamenti",
            "Le Regine di Cuori", "Quattro di Picche Club", "I Cavalieri della Tavola",
            "Le Teste Coronate", "Gli Strateghi del Mazzo", "I Dominatori di Carte",
            "Le Aquile Vincenti", "I Leoni Coraggiosi", "Gli Esploratori Audaci",
            "Le Stelle Brillanti", "I Guerrieri Invincibili", "Le Farfalle Dorate"
    };

    private UniqueNameManager() {
    }

    public static UniqueNameManager getInstance() {
        if (instance == null) {
            instance = new UniqueNameManager();
        }
        return instance;
    }

    /**
     * Gets a unique bot name that hasn't been used yet
     * @return unique bot name
     */
    public String getUniqueBotName() {
        List<String> availableNames = new ArrayList<>();
        for (String name : BOT_NAMES) {
            if (!usedBotNames.contains(name)) {
                availableNames.add(name);
            }
        }

        String chosenName = availableNames.get((int) (Math.random() * availableNames.size()));
        usedBotNames.add(chosenName);
        return chosenName;
    }

    /**
     * Gets a unique team name that hasn't been used yet
     * @return unique team name
     */
    public String getUniqueTeamName() {
        List<String> availableNames = new ArrayList<>();
        for (String name : TEAM_NAMES) {
            if (!usedTeamNames.contains(name)) {
                availableNames.add(name);
            }
        }

        String chosenName = availableNames.get((int) (Math.random() * availableNames.size()));
        usedTeamNames.add(chosenName);
        return chosenName;
    }

    /**
     * Resets all used names
     */
    public void resetAllNames() {
        usedBotNames.clear();
        usedTeamNames.clear();
    }
}