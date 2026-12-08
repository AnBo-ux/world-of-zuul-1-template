package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Objects;
import java.util.Random;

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
    /** 保存当前玩家。 */
    private Player player;
    /** 记录依次离开的房间。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /** 创建游戏。 */
    public Game()
    {
        this(new Random());
    }

    /**
     * 创建游戏。
     * @param random 放置饼干及选择传送落点的随机源，不能为 null
     * @throws NullPointerException 随机源为 null 时抛出
     */
    public Game(Random random)
    {
        createRooms(Objects.requireNonNull(random, "random"));
        commands = new CommandWords();
        registerCommands();
        parser = new Parser(commands);
    }

    /**
     * 创建房间并连接出口。
     * @param random 饼干位置及传送落点的随机源
     */
    private void createRooms(Random random)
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

        Room[] rooms = {outside, theater, pub, lab, office};
        rooms[random.nextInt(rooms.length)].addItem(new MagicCookie());

        // 连接实验室南侧的传送入口。
        TransportRoom portal = new TransportRoom("in a shimmering transport chamber", Arrays.asList(rooms), random);
        lab.setExit("south", portal);

        player = new Player("Explorer", outside, 2500);  // 检查初始负重上限为 2500 克。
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
        System.out.println(player.getCurrentRoom().getLongDescription());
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
        commands.register("take", this::take);
        commands.register("drop", this::drop);
        commands.register("items", this::items);
        commands.register("eat", this::eat);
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
            System.out.println(player.getCurrentRoom().getLongDescription());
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
            player.setCurrentRoom(roomHistory.pop());
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
        return false;
    }

    /**
     * 拾取指定物品并检查负重。
     * @param command 第二个词为物品名称
     * @return 始终为 false，继续游戏
     */
    private boolean take(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Usage: take <name>");
            return false;
        }
        Player.TakeResult result = player.take(command.getSecondWord());
        switch (result) {
            case TAKEN:
                System.out.println("Taken: " + command.getSecondWord());
                break;
            case TOO_HEAVY:
                System.out.println("Too heavy! Capacity: " + player.getMaxWeight() + " g");
                break;
            default:
                System.out.println("No such item in this room.");
        }
        return false;
    }

    /**
     * 丢弃指定物品或清空背包。
     * @param command 第二个词为物品名称或 all
     * @return 始终为 false，继续游戏
     */
    private boolean drop(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Usage: drop <name|all>");
        }
        else if ("all".equals(command.getSecondWord())) {
            System.out.println("Dropped all: " + player.dropAll() + " item(s)");
        }
        else if (player.drop(command.getSecondWord())) {
            System.out.println("Dropped: " + command.getSecondWord());
        }
        else {
            System.out.println("No such item in your inventory.");
        }
        return false;
    }

    /**
     * 列出房间和背包物品及总重量。
     * @param command 不接受第二个词
     * @return 始终为 false，继续游戏
     */
    private boolean items(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Usage: items");
            return false;
        }
        System.out.println(player.getCurrentRoom().getLongDescription());
        System.out.println("Room weight: " + player.getCurrentRoom().getTotalWeight() + " g");
        System.out.println("Inventory of " + player.getName() + ":");
        if (player.getItems().isEmpty()) { System.out.println("  none"); }
        for (Item item : player.getItems()) {
            System.out.println("  " + item.getLongDescription());
        }
        System.out.println("Carried weight: " + player.getCarriedWeight() + " / " + player.getMaxWeight() + " g");
        return false;
    }

    /**
     * 处理食用魔法饼干的命令。
     * @param command 第二个词必须为 cookie
     * @return 始终返回 false，食用操作不结束游戏
     */
    private boolean eat(Command command)
    {
        if (!"cookie".equals(command.getSecondWord())) {
            System.out.println("Usage: eat cookie");
        }
        else if (player.eatCookie()) {
            System.out.println("Magic cookie eaten! Capacity: " + player.getMaxWeight() + " g");
        }
        else {
            System.out.println("Cannot eat cookie: no magic cookie in inventory or capacity limit reached.");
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
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            // 计算进入房间后的实际落点。
            Room arrival = nextRoom.getArrivalRoom();
            if (arrival != nextRoom) {
                System.out.println("A portal transports you to a random room!");
            }
            // 仅将传送前的位置压栈。
            roomHistory.push(player.getCurrentRoom());
            player.setCurrentRoom(arrival);
            System.out.println(player.getCurrentRoom().getLongDescription());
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