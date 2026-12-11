package service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import datamodel.GameState;
import datamodel.Inventory;
import datamodel.Item;
import datamodel.Map;
import datamodel.Monster;
import datamodel.Party;
import datamodel.Player;
import datamodel.Quest;
import datamodel.QuestObjective;
import datamodel.Room;
import datamodel.enums.ObjectiveType;

/**
 * Quest management utility: generation, progress updates, and completion.
 */
public final class QuestService {

    private static final Logger LOGGER = LogManager.getLogger(QuestService.class);

    private QuestService() {
    }

    /**
     * Generates and attaches a random map-wide quest to the provided map.
     * The GameState initializer will copy it as mission objective.
     * 
     * @param map the map to attach the quest to
     */
    public static void initializeMapQuest(Map map) {
        if (map == null)
            return;
        try {
            Quest quest = RandomizerService.randomizeQuest();
            map.setQuest(quest);
            LOGGER.info("Generated main quest: {} - {}", quest.getName(), quest.getObjective().getDescription());
        } catch (Exception e) {
            LOGGER.error("Failed to initialize map quest: {}", e.getMessage());
        }
    }

    private static Quest getCurrentQuest() {
        GameState state = GameService.getCurrentGameState();
        if (state != null && state.getMissionObjective() != null) {
            return state.getMissionObjective();
        }
        Map map = GameService.getCurrentMap();
        return map != null ? map.getQuest() : null;
    }

    /**
     * Marks progress for room exploration quests when a room becomes cleared.
     * 
     * @param room the explored room
     */
    public static void onRoomExplored(Room room) {
        Quest quest = getCurrentQuest();
        if (quest == null || quest.isCompleted())
            return;
        QuestObjective obj = quest.getObjective();
        if (obj == null)
            return;
        if (obj.getType() == ObjectiveType.EXPLORE_ROOM) {
            Integer curr = obj.getCurrentAmount() == null ? 0 : obj.getCurrentAmount();
            obj.setCurrentAmount(curr + 1);
            LOGGER.debug("Quest progress (EXPLORE): {}/{}", obj.getCurrentAmount(), obj.getTargetAmount());
            evaluateCompletion(quest);
        }
    }

    /**
     * Marks progress for kill-based quests when a monster is defeated.
     * 
     * @param monster the defeated monster
     */
    public static void onMonsterDefeated(Monster monster) {
        if (monster == null)
            return;
        Quest quest = getCurrentQuest();
        if (quest == null || quest.isCompleted())
            return;
        QuestObjective obj = quest.getObjective();
        if (obj == null)
            return;

        if (obj.getType() == ObjectiveType.KILL_ENEMIES) {
            Integer curr = obj.getCurrentAmount() == null ? 0 : obj.getCurrentAmount();
            obj.setCurrentAmount(curr + 1);
            LOGGER.debug("Quest progress (KILL): {}/{}", obj.getCurrentAmount(), obj.getTargetAmount());
        }

        if (obj.getType() == ObjectiveType.DEFEAT_BOSS) {
            String target = obj.getTarget();
            if (target != null && target.equalsIgnoreCase(monster.getName())) {
                obj.setCurrentAmount(1);
                LOGGER.info("Boss '{}' defeated for quest", target);
            }
        }

        evaluateCompletion(quest);
    }

    /**
     * Marks progress for find-item quests when an item is obtained by a player.
     * 
     * @param item the obtained item
     */
    public static void onItemObtained(Item item) {
        if (item == null)
            return;
        Quest quest = getCurrentQuest();
        if (quest == null || quest.isCompleted())
            return;
        QuestObjective obj = quest.getObjective();
        if (obj == null)
            return;

        if (obj.getType() == ObjectiveType.FIND_ITEM) {
            String target = obj.getTarget();
            if (target != null && target.equalsIgnoreCase(item.getName())) {
                obj.setCurrentAmount(1);
                LOGGER.info("Quest item '{}' obtained", target);
                evaluateCompletion(quest);
            }
        }
    }

    /**
     * After any loot distribution, re-check if a find-item objective is satisfied
     * by any player's inventory.
     * 
     * @param party the party to scan
     */
    public static void checkFindItemProgressAcrossParty(Party party) {
        Quest quest = getCurrentQuest();
        if (quest == null || quest.isCompleted())
            return;
        QuestObjective obj = quest.getObjective();
        if (obj == null || obj.getType() != ObjectiveType.FIND_ITEM)
            return;
        String target = obj.getTarget();
        if (target == null || party == null)
            return;

        for (Player p : party.getPlayers()) {
            Inventory inv = p.getInventory();
            for (Item it : inv.getItems()) {
                if (target.equalsIgnoreCase(it.getName())) {
                    obj.setCurrentAmount(1);
                    evaluateCompletion(quest);
                    return;
                }
            }
        }
    }

    private static void evaluateCompletion(Quest quest) {
        if (quest == null || quest.isCompleted())
            return;
        QuestObjective obj = quest.getObjective();
        if (obj == null)
            return;

        Integer curr = obj.getCurrentAmount() == null ? 0 : obj.getCurrentAmount();
        Integer target = obj.getTargetAmount() == null ? 1 : obj.getTargetAmount();
        if (curr >= target) {
            obj.setCompleted(true);
            quest.setCompleted(true);
            LOGGER.info("Main quest completed: {}", quest.getName());
            // Immediately update game state so the game ends on quest completion
            try {
                if (GameService.getCurrentGameState() != null) {
                    GameService.updateGameState();
                }
            } catch (Exception ignored) {
                // Safe best-effort: the main loop will still end on next tick
            }
        }
    }
}
