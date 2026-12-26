package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 检查拾取和丢弃命令中的物品转移及失败处理。
 */
public class GameInventoryTest
{
    @Test
    void takeAndDropTransferSameItem()
    {
        Game game = new Game();
        Room room = game.getCurrentRoom();
        Item map = room.getItem("map");
        assertNotNull(map);

        game.processCommand(new Command("take", "map"));

        assertNull(room.getItem("map"));
        assertEquals(100, game.getPlayer().getCurrentWeight());

        game.processCommand(new Command("drop", "map"));

        assertSame(map, room.getItem("map"));
        assertEquals(0, game.getPlayer().getCurrentWeight());
        assertNull(game.getPlayer().removeItem("map"));
        assertEquals(150L, room.getTotalWeight());
    }

    @Test
    void overweightTakeLeavesItemInRoom()
    {
        Game game = new Game();
        game.processCommand(new Command("take", "map"));
        game.processCommand(new Command("take", "key"));
        game.processCommand(new Command("go", "south"));

        Room lab = game.getCurrentRoom();
        Item book = lab.getItem("book");
        assertNotNull(book);

        game.processCommand(new Command("take", "book"));

        assertSame(book, lab.getItem("book"));
        assertEquals(150, game.getPlayer().getCurrentWeight());
        assertNull(game.getPlayer().removeItem("book"));
    }

    @Test
    void droppingItemAllowsTakeAtExactLimit()
    {
        Game game = new Game();
        game.processCommand(new Command("take", "map"));
        game.processCommand(new Command("take", "key"));
        game.processCommand(new Command("go", "south"));

        Room lab = game.getCurrentRoom();
        Item book = lab.getItem("book");
        assertNotNull(book);

        game.processCommand(new Command("drop", "key"));
        game.processCommand(new Command("take", "book"));

        assertNull(lab.getItem("book"));
        assertNotNull(lab.getItem("key"));
        assertEquals(50L, lab.getTotalWeight());
        assertEquals(600, game.getPlayer().getCurrentWeight());
        assertSame(book, game.getPlayer().removeItem("book"));
    }

    @Test
    void takingSameItemTwiceDoesNotDuplicateIt()
    {
        Game game = new Game();
        Room room = game.getCurrentRoom();
        Item map = room.getItem("map");
        assertNotNull(map);

        game.processCommand(new Command("take", "map"));
        game.processCommand(new Command("take", "map"));

        assertNull(room.getItem("map"));
        assertEquals(100, game.getPlayer().getCurrentWeight());
        assertSame(map, game.getPlayer().removeItem("map"));
        assertNull(game.getPlayer().removeItem("map"));
    }

    @Test
    void invalidCommandsKeepExistingItems()
    {
        Game game = new Game();
        Room room = game.getCurrentRoom();
        Item map = room.getItem("map");
        Item key = room.getItem("key");

        game.processCommand(new Command("take", null));
        game.processCommand(new Command("take", "missing"));
        game.processCommand(new Command("drop", null));
        game.processCommand(new Command("drop", "missing"));

        assertSame(map, room.getItem("map"));
        assertSame(key, room.getItem("key"));
        assertEquals(150L, room.getTotalWeight());
        assertEquals(0, game.getPlayer().getCurrentWeight());
    }
}