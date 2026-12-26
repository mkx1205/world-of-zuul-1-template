package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 检查房间物品的存储和显示行为。
 */
public class RoomTest
{
    @Test
    void emptyRoomShowsNoItems()
    {
        Room room = new Room("in an empty room");

        assertEquals("Items: none", room.getItemString());
    }

    @Test
    void showsAllItemsWithDescriptionsAndWeights()
    {
        Room room = new Room("outside");
        room.addItem(new Item("map", "一张校园地图", 100));
        room.addItem(new Item("key", "一把旧钥匙", 50));

        String text = room.getItemString();

        assertTrue(text.contains("map: 一张校园地图 (100 g)"));
        assertTrue(text.contains("key: 一把旧钥匙 (50 g)"));
    }

    @Test
    void itemsBelongToTheirOwnRoom()
    {
        Room first = new Room("in the first room");
        Room second = new Room("in the second room");
        first.addItem(new Item("book", "一本编程书", 500));

        assertTrue(first.getItemString().contains("book"));
        assertEquals("Items: none", second.getItemString());
    }

    @Test
    void longDescriptionIncludesLocationExitsAndItems()
    {
        Room room = new Room("in a lab");
        Room neighbor = new Room("outside");
        room.setExit("north", neighbor);
        room.addItem(new Item("book", "一本编程书", 500));

        String text = room.getLongDescription();

        assertTrue(text.contains("You are in a lab."));
        assertTrue(text.contains("Exits: north"));
        assertTrue(text.contains("book: 一本编程书 (500 g)"));
        assertSame(neighbor, room.getExit("north"));
    }

    @Test
    void rejectsNullItemWithoutChangingRoom()
    {
        Room room = new Room("outside");

        assertThrows(IllegalArgumentException.class,
                () -> room.addItem(null));
        assertEquals("Items: none", room.getItemString());
    }
}