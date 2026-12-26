package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */

public class Game
{
    /** 读取用户输入并解析命令的解析器。 */
    private Parser parser;

    /** 保存玩家位置、背包和负重上限的玩家对象。 */
    private Player player;

    /** 成功移动前的位置历史，最近离开的房间位于栈顶。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /** 命令词与处理器的对应关系，按注册顺序保存。 */
    private final Map<String, CommandHandler> commandHandlers =
            new LinkedHashMap<>();

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        createRooms();
        registerCommands();
        parser = new Parser(commandHandlers.keySet());
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 设置房间初始物品，重量单位为克。
        outside.addItem(new Item("map", "一张校园地图", 100));
        outside.addItem(new Item("key", "一把旧钥匙", 50));
        lab.addItem(new Item("book", "一本编程书", 500));

        player = new Player("Adventurer", outside, 600);
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    boolean processCommand(Command command)
    {
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler =
                commandHandlers.get(command.getCommandWord());

        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        return handler.execute(command);
    }
    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 根据命令中的方向尝试移动到相邻房间。
     * 缺少方向或对应出口不存在时输出提示，当前位置保持不变。
     *
     * @param command 包含移动方向的命令
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            roomHistory.push(player.getCurrentRoom());
            player.setCurrentRoom(nextRoom);
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 沿移动历史返回上一个房间。
     * 参数错误或没有历史时，当前位置和历史保持不变。
     *
     * @param command 回退命令，不接受第二个词
     */
    private void back(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Please enter 'back' without a second word.");
            return;
        }

        if (roomHistory.isEmpty()) {
            System.out.println("There is no previous room.");
            return;
        }

        player.setCurrentRoom(roomHistory.pop());
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 显示当前房间的描述、出口和物品，当前位置保持不变。
     *
     * @param command 查看命令，不接受第二个词
     */
    private void look(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Please enter 'look' without a second word.");
            return;
        }
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 返回当前位置，供同包代码查询游戏状态。
     *
     * @return 玩家当前所在的房间
     */
    Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 返回当前玩家，供同包代码查询游戏状态。
     *
     * @return 当前玩家
     */
    Player getPlayer()
    {
        return player;
    }

    /**
     * 拾取当前房间中的指定物品。
     * 物品不存在或无法加入背包时，房间物品保持不变。
     *
     * @param command 包含物品名称的拾取命令
     */
    private void take(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }

        Room room = player.getCurrentRoom();
        String name = command.getSecondWord();
        Item item = room.getItem(name);

        if (item == null) {
            System.out.println("There is no such item in this room.");
            return;
        }

        if (!player.addItem(item)) {
            System.out.println("Cannot carry this item: weight limit exceeded "
                    + "or item already carried.");
            return;
        }

        room.removeItem(name);
        System.out.println("Taken: " + item.getName());
    }

    /**
     * 将背包中的指定物品放入当前房间。
     *
     * @param command 包含物品名称的丢弃命令
     */
    private void drop(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        Item item = player.removeItem(command.getSecondWord());
        if (item == null) {
            System.out.println("You are not carrying that item.");
            return;
        }

        player.getCurrentRoom().addItem(item);
        System.out.println("Dropped: " + item.getName());
    }

    /**
     * 显示当前房间物品及总重量、背包物品及负重信息。
     *
     * @param command 物品查看命令，不接受第二个词
     */
    private void items(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Please enter 'items' without a second word.");
            return;
        }

        Room room = player.getCurrentRoom();
        System.out.println(room.getItemString());
        System.out.println("Room weight: " + room.getTotalWeight() + " g");
        System.out.println(player.getInventoryString());
    }

    /**
     * 注册游戏支持的命令及对应处理器。
     */
    private void registerCommands()
    {
        commandHandlers.put("go", command -> {
            goRoom(command);
            return false;
        });

        commandHandlers.put("quit", this::quit);

        commandHandlers.put("help", command -> {
            printHelp();
            return false;
        });

        commandHandlers.put("look", command -> {
            look(command);
            return false;
        });

        commandHandlers.put("back", command -> {
            back(command);
            return false;
        });

        commandHandlers.put("take", command -> {
            take(command);
            return false;
        });

        commandHandlers.put("drop", command -> {
            drop(command);
            return false;
        });

        commandHandlers.put("items", command -> {
            items(command);
            return false;
        });
    }

    /**
     * 判断退出命令是否有效。
     * 命令带有第二个词时输出提示并继续游戏，否则允许退出。
     *
     * @param command 待检查的退出命令
     * @return 不包含第二个词时返回 true，否则返回 false
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}