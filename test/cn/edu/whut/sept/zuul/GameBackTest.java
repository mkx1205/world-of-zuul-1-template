package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 检查连续回退及历史记录的边界情况。
 */
public class GameBackTest
{
    @Test
    void backAtStartKeepsCurrentRoom()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        assertFalse(game.processCommand(new Command("back", null)));

        assertSame(start, game.getCurrentRoom());
    }

    @Test
    void failedMoveDoesNotCreateHistory()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        game.processCommand(new Command("go", "south"));
        Room lab = game.getCurrentRoom();
        assertNotSame(start, lab);

        // 实验室没有 south 出口，失败移动不应进入历史。
        game.processCommand(new Command("go", "south"));
        assertSame(lab, game.getCurrentRoom());

        game.processCommand(new Command("back", null));
        assertSame(start, game.getCurrentRoom());
    }

    @Test
    void consecutiveBackReturnsAlongRoute()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        game.processCommand(new Command("go", "south"));
        Room lab = game.getCurrentRoom();
        assertNotSame(start, lab);

        game.processCommand(new Command("go", "east"));
        Room office = game.getCurrentRoom();
        assertNotSame(lab, office);

        game.processCommand(new Command("back", null));
        assertSame(lab, game.getCurrentRoom());

        game.processCommand(new Command("back", null));
        assertSame(start, game.getCurrentRoom());

        game.processCommand(new Command("back", null));
        assertSame(start, game.getCurrentRoom());
    }

    @Test
    void invalidBackDoesNotConsumeHistory()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        game.processCommand(new Command("go", "south"));
        Room lab = game.getCurrentRoom();
        assertNotSame(start, lab);

        game.processCommand(new Command("back", "map"));
        assertSame(lab, game.getCurrentRoom());

        game.processCommand(new Command("back", null));
        assertSame(start, game.getCurrentRoom());
    }
}