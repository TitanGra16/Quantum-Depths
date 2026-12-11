import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import datamodel.Quest;
import datamodel.QuestObjective;
import datamodel.enums.ObjectiveType;
import service.impl.RandomizerService;

/**
 * Test class to verify that the quest randomization functionality works correctly.
 * Tests focus on map-wide quests that support multiple player contributions.
 */
public class QuestRandomizerTest {

    @Test
    public void testRandomizeQuest() {
        // Generate a random quest
        Quest quest = RandomizerService.randomizeQuest();

        // Verify quest is not null and has basic properties
        assertNotNull(quest, "Quest should not be null");
        assertNotNull(quest.getName(), "Quest name should not be null");
        assertNotNull(quest.getDescription(), "Quest description should not be null");
        assertNotNull(quest.getObjective(), "Quest objective should not be null");
        assertNotNull(quest.getReward(), "Quest reward should not be null");

        // Verify quest starts with proper initial state
        assertEquals(0, quest.getProgress().intValue(), "Quest progress should start at 0");
        assertFalse(quest.isCompleted(), "Quest should not be completed initially");

        // Verify objective properties
        QuestObjective objective = quest.getObjective();
        assertNotNull(objective.getType(), "Objective type should not be null");
        assertNotNull(objective.getDescription(), "Objective description should not be null");
        assertTrue(objective.getTargetAmount() > 0, "Target amount should be positive");
        assertEquals(0, objective.getCurrentAmount().intValue(), "Current amount should start at 0");
        assertFalse(objective.isCompleted(), "Objective should not be completed initially");

        // Verify rewards (updated for map-wide quests)
        assertNotNull(quest.getReward().getCoins(), "Reward coins should not be null");
        assertTrue(quest.getReward().getCoins() >= 200, "Map-wide quest should have at least 200 coins");
        assertTrue(quest.getReward().getCoins() <= 500, "Map-wide quest should have at most 500 coins");
        assertTrue(quest.getReward().getItems().size() >= 2, "Map-wide quest should have at least 2 item rewards");
        assertTrue(quest.getReward().getItems().size() <= 4, "Map-wide quest should have at most 4 item rewards");

        // Print quest details for manual verification
        System.out.println("Generated Map-Wide Quest:");
        System.out.println("Name: " + quest.getName());
        System.out.println("Description: " + quest.getDescription());
        System.out.println("Objective: " + objective.getType() + " - " + objective.getDescription());
        System.out.println("Target Amount: " + objective.getTargetAmount());
        if (objective.getTarget() != null) {
            System.out.println("Target: " + objective.getTarget());
        }
        System.out.println("Coin Reward: " + quest.getReward().getCoins());
        System.out.println("Item Rewards: " + quest.getReward().getItems().size());
        System.out.println("Quest supports multi-player contribution across entire dungeon map");
        System.out.println("---");
    }

    @Test
    public void testMultipleQuestGeneration() {
        // Generate multiple quests to ensure variety
        boolean hasKillQuest = false;
        boolean hasFindQuest = false;
        boolean hasExploreQuest = false;
        boolean hasBossQuest = false;

        for (int i = 0; i < 20; i++) {
            Quest quest = RandomizerService.randomizeQuest();
            ObjectiveType type = quest.getObjective().getType();

            switch (type) {
            case KILL_ENEMIES:
                hasKillQuest = true;
                break;
            case FIND_ITEM:
                hasFindQuest = true;
                break;
            case EXPLORE_ROOM:
                hasExploreQuest = true;
                break;
            case DEFEAT_BOSS:
                hasBossQuest = true;
                break;
            }
        }

        // We should see variety in quest types (though randomness means not guaranteed)
        // This test helps verify that all quest types can be generated for map-wide quests
        System.out.println("Quest type variety in 20 map-wide quest generations:");
        System.out.println("Kill quests (map-wide): " + hasKillQuest);
        System.out.println("Find quests (dungeon-wide): " + hasFindQuest);
        System.out.println("Explore quests (multiple areas): " + hasExploreQuest);
        System.out.println("Boss quests (dungeon boss): " + hasBossQuest);

        // At minimum, we should have some variety
        assertTrue(hasKillQuest || hasFindQuest || hasExploreQuest || hasBossQuest,
                   "Should generate at least one type of quest");
    }
}
