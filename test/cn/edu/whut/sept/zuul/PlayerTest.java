package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 检查背包的负重边界、重复添加和移除行为。
 */
public class PlayerTest
{
    @Test
    void newPlayerHasEmptyInventory()
    {
        Player player = new Player("Tester", new Room("outside"), 600);

        assertEquals(0, player.getCurrentWeight());
        assertEquals(600, player.getMaxWeight());
        assertTrue(player.getInventoryString().contains("Inventory: none"));
    }

    @Test
    void allowsExactlyMaximumWeight()
    {
        Player player = new Player("Tester", new Room("outside"), 600);
        Item map = new Item("map", "地图", 100);
        Item book = new Item("book", "书", 500);

        assertTrue(player.addItem(map));
        assertTrue(player.addItem(book));
        assertEquals(600, player.getCurrentWeight());
    }

    @Test
    void overweightItemIsNotAdded()
    {
        Player player = new Player("Tester", new Room("outside"), 600);
        Item map = new Item("map", "地图", 100);
        Item book = new Item("book", "书", 501);

        assertTrue(player.addItem(map));
        assertFalse(player.addItem(book));

        assertEquals(100, player.getCurrentWeight());
        assertNull(player.removeItem("book"));
        assertSame(map, player.removeItem("map"));
    }

    @Test
    void sameItemCannotBeAddedTwice()
    {
        Player player = new Player("Tester", new Room("outside"), 600);
        Item map = new Item("map", "地图", 100);

        assertTrue(player.addItem(map));
        assertFalse(player.addItem(map));
        assertEquals(100, player.getCurrentWeight());

        assertSame(map, player.removeItem("map"));
        assertNull(player.removeItem("map"));
    }

    @Test
    void removalUpdatesWeightAndFreesCapacity()
    {
        Player player = new Player("Tester", new Room("outside"), 600);
        Item key = new Item("key", "钥匙", 50);
        Item book = new Item("book", "书", 600);

        assertTrue(player.addItem(key));
        assertFalse(player.addItem(book));

        assertSame(key, player.removeItem("key"));
        assertEquals(0, player.getCurrentWeight());

        assertTrue(player.addItem(book));
        assertEquals(600, player.getCurrentWeight());
    }

    @Test
    void removingMissingItemKeepsInventory()
    {
        Player player = new Player("Tester", new Room("outside"), 600);
        Item map = new Item("map", "地图", 100);
        assertTrue(player.addItem(map));

        assertNull(player.removeItem("missing"));

        assertEquals(100, player.getCurrentWeight());
        assertSame(map, player.removeItem("map"));
    }

    @Test
    void rejectsNullWithoutChangingInventory()
    {
        Player player = new Player("Tester", new Room("outside"), 600);

        assertThrows(IllegalArgumentException.class,
                () -> player.addItem(null));

        assertEquals(0, player.getCurrentWeight());
    }

    @Test
    void zeroCapacityAllowsOnlyZeroWeightItems()
    {
        Player player = new Player("Tester", new Room("outside"), 0);

        assertTrue(player.addItem(new Item("note", "纸条", 0)));
        assertFalse(player.addItem(new Item("key", "钥匙", 1)));
        assertEquals(0, player.getCurrentWeight());
    }
}