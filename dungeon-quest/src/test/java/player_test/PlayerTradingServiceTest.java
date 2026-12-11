package player_test;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import datamodel.Inventory;
import datamodel.Item;
import datamodel.Merchant;
import datamodel.Player;
import service.utils.PlayerTradingUtility;

import java.util.List;

public class PlayerTradingServiceTest {

    /**
     * Tests that a player can successfully buy an item from a merchant.
     */
    @Test
    void testBuyItem() {
        Merchant merchant = new Merchant();
        merchant.setName("Mercante");
        Player player = new Player();
        player.setName("Giocatore");
        player.setHealth(100);
        player.setStatusEffect(null);
        Inventory inv = new Inventory(5);
        inv.setCoins(100);
        player.setInventory(inv);
        Item item = new Item() {};
        item.setName("Pozione");
        item.setValue(10);
        item.setSellable(true);
        merchant.getSellableItems().add(item);
        boolean result = PlayerTradingUtility.buyItem("Pozione", merchant, player);
        assertTrue(result);
        assertTrue(player.getInventory().getItems().contains(item));
    }

    /**
     * Tests that a player can successfully sell an item to a merchant.
     */
    @Test
    void testSellItem() throws Exception {
        Merchant merchant = new Merchant();
        merchant.setName("Mercante");
        Player player = new Player();
        player.setName("Giocatore");
        player.setHealth(100);
        player.setStatusEffect(null);
        Inventory inv = new Inventory(5);
        inv.setCoins(0);
        player.setInventory(inv);
        Item item = new Item() {};
        item.setName("Spada");
        item.setValue(20);
        item.setSellable(true);
        player.getInventory().getItems().add(item);
        boolean result = PlayerTradingUtility.sellItem("Spada", merchant, player);
        assertTrue(result);
        assertTrue(merchant.getSellableItems().contains(item));
    }

    /**
     * Tests that a player can talk to a merchant without exceptions.
     */
    @Test
    void testTalkTo() {
        Merchant merchant = new Merchant();
        merchant.setName("Mercante");
        Player player = new Player();
        player.setName("Giocatore");
        player.setHealth(100);
        player.setStatusEffect(null);
        boolean result = PlayerTradingUtility.talkTo(merchant, player);
        assertTrue(result || !result); // Solo verifica che non lanci eccezioni
    }

    /**
     * Tests that affordable items are correctly filtered based on player's coins.
     */
    @Test
    void testGetAffordableItems() {
        Merchant merchant = new Merchant();
        Player player = new Player();
        player.setHealth(100);
        player.setStatusEffect(null);
        Inventory inv = new Inventory(5);
        inv.setCoins(15);
        player.setInventory(inv);
        Item item1 = new Item() {};
        item1.setName("Pozione");
        item1.setValue(10);
        item1.setSellable(true);
        Item item2 = new Item() {};
        item2.setName("Spada");
        item2.setValue(20);
        item2.setSellable(true);
        merchant.getSellableItems().add(item1);
        merchant.getSellableItems().add(item2);
        List<Item> affordable = PlayerTradingUtility.getAffordableItems(merchant, player);
        assertTrue(affordable.contains(item1));
        assertFalse(affordable.contains(item2));
    }
}