package service.impl;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import datamodel.GameConstants;
import datamodel.Merchant;
import lombok.NonNull;

/**
 * Service for managing merchant dialogues.
 */
public class DialogueService {

    private static final Random RANDOM = new Random();

    /**
     * Default dialogue for merchants when no specific dialogues are available.
     * This dialogue is used when the merchant has no custom dialogues set.
     */
    private static final String DEFAULT_DIALOGUE = "Welcome to my shop, traveler! What can I get for you today?";

    private DialogueService() {
    }

    /**
     * Returns a random dialogue from the merchant.
     *
     * @param merchant The merchant whose dialogue is requested.
     * @return A random dialogue string.
     */
    public static String talkTo(@NonNull Merchant merchant) {
        if (merchant.getDialogues().isEmpty()) {
            initializeMerchantDialogues(merchant);
        }

        if (!merchant.getDialogues().isEmpty()) {
            String[] dialogueArray = merchant.getDialogues().toArray(new String[0]);
            return dialogueArray[RANDOM.nextInt(dialogueArray.length)];
        }
        return DEFAULT_DIALOGUE;
    }

    /**
     * Returns all dialogues of the merchant.
     *
     * @param merchant The merchant whose dialogues are requested.
     * @return A set of all dialogues.
     */
    public static Set<String> getDialogues(@NonNull Merchant merchant) {
        if (merchant.getDialogues().isEmpty()) {
            initializeMerchantDialogues(merchant);
        }
        return new HashSet<>(merchant.getDialogues());
    }

    /**
     * Returns a specific type of dialogue.
     *
     * @param merchant     The merchant whose dialogue is requested.
     * @param dialogueType The type of dialogue (e.g., greeting, shop, story).
     * @return A dialogue string of the specified type.
     */
    public static String getDialogueByType(@NonNull Merchant merchant, @NonNull String dialogueType) {
        String[] dialogues;

        switch (dialogueType.toLowerCase()) {
            case "greeting":
                dialogues = GameConstants.GREETING_DIALOGUES;
                break;
            case "shop":
                dialogues = GameConstants.SHOP_DIALOGUES;
                break;
            case "story":
                dialogues = GameConstants.STORY_DIALOGUES;
                break;
            default:
                return talkTo(merchant);
        }

        return dialogues[RANDOM.nextInt(dialogues.length)];
    }

    /**
     * Adds a dialogue to the merchant.
     *
     * @param merchant The merchant to add the dialogue to.
     * @param dialogue The dialogue string to add.
     * @return true if the dialogue was added, false otherwise.
     */
    public static boolean addDialogue(@NonNull Merchant merchant, @NonNull String dialogue) {
        if (dialogue.trim().isEmpty() ||
                merchant.getDialogues().size() >= GameConstants.MAX_MERCHANT_DIALOGUES) {
            return false;
        }
        return merchant.getDialogues().add(dialogue.trim());
    }

    /**
     * Removes a dialogue from the merchant.
     *
     * @param merchant The merchant to remove the dialogue from.
     * @param dialogue The dialogue string to remove.
     * @return true if the dialogue was removed, false otherwise.
     */
    public static boolean removeDialogue(@NonNull Merchant merchant, @NonNull String dialogue) {
        if (merchant.getDialogues().size() <= GameConstants.MIN_MERCHANT_DIALOGUES) {
            return false;
        }
        return merchant.getDialogues().remove(dialogue);
    }

    /**
     * Generates a random set of dialogues for merchants.
     *
     * @return A set of randomly selected dialogues.
     */
    public static Set<String> generateMerchantDialogues() {
        Set<String> dialogues = new HashSet<>();
        int dialogueCount = GameConstants.MIN_MERCHANT_DIALOGUES +
                RANDOM.nextInt(GameConstants.MAX_MERCHANT_DIALOGUES - GameConstants.MIN_MERCHANT_DIALOGUES + 1);

        while (dialogues.size() < dialogueCount && dialogues.size() < GameConstants.MERCHANT_DIALOGUES.length) {
            String randomDialogue = GameConstants.MERCHANT_DIALOGUES[RANDOM
                    .nextInt(GameConstants.MERCHANT_DIALOGUES.length)];
            dialogues.add(randomDialogue);
        }

        return dialogues;
    }

    /**
     * Initializes the merchant's dialogues with a random set.
     *
     * @param merchant The merchant to initialize dialogues for.
     */
    private static void initializeMerchantDialogues(@NonNull Merchant merchant) {
        Set<String> merchantDialogues = new HashSet<>();
        int dialogueCount = GameConstants.MIN_MERCHANT_DIALOGUES +
                RANDOM.nextInt(GameConstants.MAX_MERCHANT_DIALOGUES - GameConstants.MIN_MERCHANT_DIALOGUES + 1);

        while (merchantDialogues.size() < dialogueCount &&
                merchantDialogues.size() < GameConstants.MERCHANT_DIALOGUES.length) {
            String randomDialogue = GameConstants.MERCHANT_DIALOGUES[RANDOM
                    .nextInt(GameConstants.MERCHANT_DIALOGUES.length)];
            merchantDialogues.add(randomDialogue);
        }

        merchant.setDialogues(merchantDialogues);
    }
}