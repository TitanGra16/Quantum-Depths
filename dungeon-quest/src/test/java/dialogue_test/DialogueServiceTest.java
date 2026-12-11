package dialogue_test;
import org.junit.jupiter.api.Test;

import datamodel.Merchant;
import service.impl.DialogueService;

import static org.junit.jupiter.api.Assertions.*;


public class DialogueServiceTest {
    /**
     * Tests that talking to a merchant returns a non-null dialogue string.
     */
    @Test
    void testTalkTo() {
        Merchant m = new Merchant();
        m.setName("TestMerchant");
        String dialogue = DialogueService.talkTo(m);
        assertNotNull(dialogue);
        assertFalse(dialogue.isBlank());
    }

    /**
     * Tests that adding and removing a dialogue from a merchant works without exceptions.
     */
    @Test
    void testAddAndRemoveDialogue() {
        Merchant m = new Merchant();
        m.setName("TestMerchant");
        boolean added = DialogueService.addDialogue(m, "Ciao!");
        assertTrue(added);
        boolean removed = DialogueService.removeDialogue(m, "Ciao!");
        assertFalse(removed, "A merchant must retain at least the minimum number of dialogues");
        assertTrue(m.getDialogues().contains("Ciao!"));
    }

    /**
     * Tests that getting all dialogues from a merchant returns a non-null list.
     */
    @Test
    void testGetDialogues() {
        Merchant m = new Merchant();
        m.setName("TestMerchant");
        assertNotNull(DialogueService.getDialogues(m));
    }

    /**
     * Tests that getting a dialogue by type from a merchant returns a non-null string.
     */
    @Test
    void testGetDialogueByType() {
        Merchant m = new Merchant();
        m.setName("TestMerchant");
        String dialogue = DialogueService.getDialogueByType(m, "greeting");
        assertNotNull(dialogue);
        assertFalse(dialogue.isBlank());
    }
}