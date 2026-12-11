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
        assertValidMapWideQuest(RandomizerService.randomizeQuest());
    }

    @Test
    public void testMultipleQuestGeneration() {
        for (int i = 0; i < 20; i++) {
            assertValidMapWideQuest(RandomizerService.randomizeQuest());
        }
    }

    private void assertValidMapWideQuest(Quest quest) {
        assertNotNull(quest);
        assertNotNull(quest.getName());
        assertNotNull(quest.getDescription());
        assertNotNull(quest.getObjective());
        assertNotNull(quest.getReward());
        assertEquals(0, quest.getProgress());
        assertFalse(quest.isCompleted());

        QuestObjective objective = quest.getObjective();
        assertTrue(objective.getType() == ObjectiveType.KILL_ENEMIES
                || objective.getType() == ObjectiveType.EXPLORE_ROOM);
        assertNotNull(objective.getDescription());
        assertTrue(objective.getTargetAmount() > 0);
        assertEquals(0, objective.getCurrentAmount());
        assertFalse(objective.isCompleted());

        assertTrue(quest.getReward().getCoins() >= 200);
        assertTrue(quest.getReward().getCoins() <= 500);
        assertTrue(quest.getReward().getItems().size() >= 2);
        assertTrue(quest.getReward().getItems().size() <= 4);
    }
}
