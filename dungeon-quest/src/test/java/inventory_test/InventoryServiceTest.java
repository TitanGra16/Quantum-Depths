package inventory_test;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import datamodel.Inventory;
import datamodel.Item;
import service.impl.InventoryService;

public class InventoryServiceTest {
    /**
     * Tests that items can be added and removed from inventory correctly.
     */
    @Test
    void testAddAndRemoveItem() throws Exception {
        Inventory inv = new Inventory(2);
        Item item = new Item() {};
        item.setName("Pozione");
        InventoryService.addItem(inv, item);
        assertFalse(InventoryService.isEmpty(inv));
        InventoryService.removeItem(inv, item);
        assertTrue(InventoryService.isEmpty(inv));
    }

    /**
     * Tests that inventory full status is detected correctly.
     */
    @Test
    void testIsFull() throws Exception {
        Inventory inv = new Inventory(1);
        Item item = new Item() {};
        item.setName("Spada");
        InventoryService.addItem(inv, item);
        assertTrue(InventoryService.isFull(inv));
    }

    /**
     * Tests that item count is calculated correctly for duplicate items.
     */
    @Test
    void testGetItemCount() throws Exception {
        Inventory inv = new Inventory(3);
        Item item = new Item() {};
        item.setName("Chiave");
        InventoryService.addItem(inv, item);
        InventoryService.addItem(inv, item);
        assertEquals(2, InventoryService.getItemCount(inv, item));
    }

    /**
     * Tests that items can be retrieved by name correctly.
     */
    @Test
    void testGetItemByName() throws Exception {
        Inventory inv = new Inventory(2);
        Item item = new Item() {};
        item.setName("Anello");
        InventoryService.addItem(inv, item);
        assertEquals(item, InventoryService.getItemByName(inv, "Anello"));
    }
}