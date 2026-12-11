package service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import datamodel.Inventory;
import datamodel.Party;
import datamodel.Player;
import datamodel.enums.EntityStatusEffect;
import lombok.NonNull;

/**
 * Service class for managing party-related operations such as checking party
 * status,
 * retrieving alive or dead members, and calculating initiatives.
 */
public class PartyService {

    /**
     * Private constructor to prevent instantiation of this utility class.
     * All methods in this class are static and should be accessed directly.
     */
    private PartyService() {
    }

    /**
     * Restores health to all alive party members (rest action).
     *
     * @param party The party to rest.
     */
    public static void restParty(Party party) {
        if (party == null || party.getPlayers() == null)
            return;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() > 0) {
                player.setHealth(player.getHealth() + 25);
            }
        }
    }

    /**
     * Checks if the entire party is defeated (all members are dead).
     *
     * @param party The party to check.
     * @return true if all members are dead or the party is empty/null, false
     *         otherwise.
     */
    public static boolean isDefeated(@NonNull Party party) {
        if (party.getPlayers().isEmpty()) {
            return true;
        }
        for (Player player : party.getPlayers()) {
            if (player.getHealth() > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the set of dead members in the party.
     *
     * @param party The party to check.
     * @return Set of dead players.
     */
    public static Set<Player> getDeadMembers(@NonNull Party party) {
        Set<Player> deadMembers = new HashSet<>();
        if (party.getPlayers() != null) {
            for (Player player : party.getPlayers()) {
                if (player.getHealth() <= 0) {
                    deadMembers.add(player);
                }
            }
        }
        return deadMembers;
    }

    /**
     * Returns the set of alive members in the party.
     *
     * @param party The party to check.
     * @return Set of alive players.
     */
    public static Set<Player> getAliveMembers(Party party) {
        Set<Player> aliveMembers = new HashSet<>();
        if (party != null && party.getPlayers() != null) {
            for (Player player : party.getPlayers()) {
                if (player.getHealth() > 0) {
                    aliveMembers.add(player);
                }
            }
        }
        return aliveMembers;
    }

    /**
     * Convenience helper returning alive members as a List (preserving insertion
     * order of original collection).
     * Frequently used for iteration / round-robin distribution.
     *
     * @param party party reference
     * @return list of alive players (may be empty but never null)
     */
    public static List<Player> getAlivePlayersList(Party party) {
        if (party == null || party.getPlayers() == null) {
            return Collections.emptyList();
        }
        List<Player> alive = new ArrayList<>();
        for (Player p : party.getPlayers()) {
            if (p.getHealth() > 0) {
                alive.add(p);
            }
        }
        return alive;
    }

    /**
     * Returns the most injured (lowest health but still alive) member of the party.
     *
     * @param party The party to check.
     * @return The most injured alive player, or null if none.
     */
    public static Player getMostInjuredMember(Party party) {
        if (party == null || party.getPlayers().isEmpty()) {
            return null;
        }
        Player mostInjured = null;
        int lowestHealth = Integer.MAX_VALUE;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() > 0 && player.getHealth() < lowestHealth) {
                lowestHealth = player.getHealth();
                mostInjured = player;
            }
        }
        return mostInjured;
    }

    /**
     * Returns the healthiest (highest health) member of the party.
     *
     * @param party The party to check.
     * @return The healthiest player, or null if none.
     */
    public static Player getHealthyMember(Party party) {
        if (party == null || party.getPlayers().isEmpty()) {
            return null;
        }
        Player healthiest = null;
        int highestHealth = 0;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() > highestHealth) {
                highestHealth = player.getHealth();
                healthiest = player;
            }
        }
        return healthiest;
    }

    /**
     * Returns the total number of coins held by all party members (sum of all
     * inventories).
     *
     * @param party The party to check.
     * @return The total number of coins.
     */
    public static Integer getAllCoins(Party party) {
        if (party == null || party.getPlayers().isEmpty()) {
            return 0;
        }
        int totalCoins = 0;
        for (Player player : party.getPlayers()) {
            Inventory inv = player.getInventory();
            if (inv != null && inv.getCoins() != null) {
                totalCoins += inv.getCoins();
            }
        }
        return totalCoins;
    }

    /**
     * Returns a list of initiatives of all alive party members, sorted from highest
     * to lowest.
     *
     * @param party The party to check.
     * @return List of initiatives (descending order).
     */
    public static List<Integer> getPartyInitiative(Party party) {
        List<Integer> initiatives = new ArrayList<>();
        if (party != null && party.getPlayers() != null) {
            for (Player player : party.getPlayers()) {
                if (player.getHealth() > 0) {
                    initiatives.add(player.getInitiative());
                }
            }
        }
        initiatives.sort(Collections.reverseOrder());
        return initiatives;
    }

    /**
     * Returns the highest initiative among all alive party members.
     *
     * @param party The party to check.
     * @return The highest initiative value, or 0 if none.
     */
    public static Integer getHighestInitiativeIn(Party party) {
        if (party == null || party.getPlayers().isEmpty()) {
            return 0;
        }
        int highestInitiative = 0;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() > 0 && player.getInitiative() > highestInitiative) {
                highestInitiative = player.getInitiative();
            }
        }
        return highestInitiative;
    }

    /**
     * Returns the size of the party (total number of players).
     *
     * @param party The party to check.
     * @return The total number of players in the party.
     */
    public static int getPartySize(Party party) {
        if (party == null || party.getPlayers() == null) {
            return 0;
        }
        return party.getPlayers().size();
    }

    /**
     * Returns the number of alive members in the party.
     *
     * @param party The party to check.
     * @return The number of alive players.
     */
    public static int getAliveCount(Party party) {
        if (party == null || party.getPlayers() == null) {
            return 0;
        }
        int count = 0;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() > 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns the number of dead members in the party.
     *
     * @param party The party to check.
     * @return The number of dead players.
     */
    public static int getDeadCount(Party party) {
        if (party == null || party.getPlayers() == null) {
            return 0;
        }
        int count = 0;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() <= 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns the total experience points of all party members.
     *
     * @param party The party to check.
     * @return The total experience points.
     */
    public static int getTotalExperience(Party party) {
        if (party == null || party.getPlayers() == null) {
            return 0;
        }
        int totalExp = 0;
        for (Player player : party.getPlayers()) {
            if (player.getExperience() != null) {
                totalExp += player.getExperience();
            }
        }
        return totalExp;
    }

    /**
     * Returns the total mana of all alive party members.
     *
     * @param party The party to check.
     * @return The total mana points.
     */
    public static int getTotalMana(Party party) {
        if (party == null || party.getPlayers() == null) {
            return 0;
        }
        int totalMana = 0;
        for (Player player : party.getPlayers()) {
            if (player.getHealth() > 0 && player.getMana() != null) {
                totalMana += player.getMana();
            }
        }
        return totalMana;
    }

    /**
     * Checks if any party member has a specific status effect.
     *
     * @param party        The party to check.
     * @param statusEffect The status effect to look for.
     * @return true if at least one player has the status effect, false otherwise.
     */
    public static boolean hasPlayerWithStatusEffect(Party party, EntityStatusEffect statusEffect) {
        if (party == null || party.getPlayers() == null || statusEffect == null) {
            return false;
        }
        for (Player player : party.getPlayers()) {
            if (statusEffect.equals(player.getStatusEffect())) {
                return true;
            }
        }
        return false;
    }
}
