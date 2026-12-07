package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 创建地图并控制游戏循环。
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /** 解析控制台输入。 */
    private Parser parser;
    /** 保存命令表。 */
    private CommandWords commands;
    /** 保存玩家当前位置。 */
    private Room currentRoom;
    /** 记录依次离开的房间。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /** 创建游戏。 */
    public Game()
    {
        createRooms();
        commands = new CommandWords();
        registerCommands();
        parser = new Parser(commands);
    }

    /** 创建房间并连接出口。 */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // 创建五个普通房间。
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 分别设置往返出口。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 使用英文物品名并以克计重。
        outside.addItem(new Item("map", "A campus map", 100));
        outside.addItem(new Item("key", "A small brass key", 50));
        lab.addItem(new Item("laptop", "A portable computer", 2000));
        pub.addItem(new Item("bottle", "A bottle of water", 500));

        currentRoom = outside;  // 从大学入口开始游戏。
    }

    /** 读取并执行输入指令。 */
    public void play()
    {
        printWelcome();

        // 重复读取并执行命令。
        // 执行到游戏结束。

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            // 使用 null 标记未知命令。
            if (command == null) {
                System.out.println();
                break;
            }
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /** 显示欢迎信息和起始房间。 */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行解析后的命令。
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    private boolean processCommand(Command command)
    {
        return commands.execute(command);
    }

    /** 登记命令词和处理方法。 */
    private void registerCommands()
    {
        commands.register("go", command -> {
            goRoom(command);
            return false;
        });
        commands.register("quit", this::quit);
        commands.register("look", this::look);
        commands.register("back", this::back);
        commands.register("help", command -> {
            printHelp();
            return false;
        });
    }

    /**
     * 显示当前房间和物品。
     * @param command 查看命令，不接受第二个词
     * @return 始终返回 false，查看操作不结束游戏也不改变位置
     */
    private boolean look(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Usage: look");
        }
        else {
            System.out.println(currentRoom.getLongDescription());
        }
        return false;
    }

    /**
     * 弹出历史并返回上次离开的房间。
     * @param command 返回命令，不接受第二个词
     * @return 始终返回 false，返回操作不结束游戏
     */
    private boolean back(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Usage: back");
        }
        else if (roomHistory.isEmpty()) {
            System.out.println("There is no previous room.");
        }
        else {
            // 恢复原房间并保留物品。
            currentRoom = roomHistory.pop();
            System.out.println(currentRoom.getLongDescription());
        }
        return false;
    }

    // 实现帮助、移动和退出命令。

    /** 显示帮助和命令列表。 */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 沿指定出口移动玩家。
     * @param command 移动命令，第二个词表示出口方向
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // 拒绝缺少方向的移动。
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // 查找出口并保留无出口时的位置。
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            // 仅在成功移动前记录历史。
            roomHistory.push(currentRoom);
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 判断是否执行无参数退出。
     * @param command 待处理的退出命令
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // 通知主循环退出。
        }
    }
}