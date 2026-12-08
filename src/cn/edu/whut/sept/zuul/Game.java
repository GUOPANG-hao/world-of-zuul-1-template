package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 该类是 “World of Zuul” 应用程序的主类，负责组装并驱动整个游戏。
 *
 * <p>《World of Zuul》是一款简单的文本冒险游戏，玩家可以在若干房间组成的迷宫中移动、
 * 观察房间、搬运物件，并在负重上限内携带物品。</p>
 *
 * <p>Game 实例承担三方面职责：</p>
 * <ol>
 *   <li><b>构建世界</b>：在 {@link #createRooms()} 中创建房间、连接出口并放置初始物件；</li>
 *   <li><b>注册命令</b>：在 {@link #registerCommands()} 中把命令字与具体处理对象登记到
 *       {@link CommandRegistry}，替代原先 {@code processCommand()} 中的 if-else 分派；</li>
 *   <li><b>维护游戏状态</b>：保存玩家对象与“来路”历史，向命令处理类提供受控的状态变更入口
 *       （{@link #moveTo(Room)}、{@link #goBack()}）。</li>
 * </ol>
 *
 * <p>房间切换与回退这类状态变更统一收口在本类，命令处理类只描述“做什么”，
 * 由 Game 决定“如何改状态”，避免状态管理逻辑散落在各个命令中。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @version  2.0
 */
public class Game
{
    /** 回退历史的容量上限，超出后丢弃最早的一条记录。 */
    private static final int HISTORY_LIMIT = 50;

    /** 房间登记表，键为房间的短标识，便于以后按名称定位房间。 */
    private final Map<String, Room> rooms;

    /** 命令注册表，保存命令字到处理对象的映射。 */
    private final CommandRegistry registry;

    /** 来路历史，用双端队列模拟栈：队首是最近一次所在的房间。 */
    private final Deque<Room> history;

    private final Parser parser;
    private Player player;

    /**
     * 创建一个新游戏：搭建迷宫、放置物件、注册命令并准备好解析器。
     */
    public Game()
    {
        rooms = new LinkedHashMap<>();
        history = new ArrayDeque<>();
        registry = new CommandRegistry();
        createRooms();
        registerCommands();
        parser = new Parser(registry.getCommandWords());
    }

    /**
     * 创建所有房间对象、连接出口，并放置初始物件与玩家。
     *
     * <p>迷宫结构：outside 为起点，东侧通向 theater，南侧通向 lab，西侧通向 pub；
     * lab 的东侧继续通向 office，是当前地图中位置最深、也是魔法饼干所在的房间。</p>
     */
    private void createRooms()
    {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        // 设置房间出口，构成有向图形式的迷宫
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        outside.addItem(new Item("map", "a campus map", 0.2));
        outside.addItem(new Item("stone", "a heavy stone", 15.0));
        theater.addItem(new Item("chalk", "a piece of chalk", 0.1));
        pub.addItem(new Item("beer", "a glass of beer", 0.4));
        lab.addItem(new Item("laptop", "a laptop", 2.5));
        office.addItem(new Item("stapler", "a stapler", 0.6));
        office.addItem(Item.createMagicCookie());

        rooms.put("outside", outside);
        rooms.put("theater", theater);
        rooms.put("pub", pub);
        rooms.put("lab", lab);
        rooms.put("office", office);

        // 玩家从学校大门外开始游戏
        player = new Player("Explorer", outside);
    }

    /**
     * 注册全部命令。
     *
     * <p>新增命令只需新增一个 {@link CommandHandler} 实现类，并在此处增加一行注册语句，
     * 不必修改 {@link #processCommand(Command)}，因此命令的扩展不会影响已有的代码。</p>
     */
    private void registerCommands()
    {
        registry.register("help", new HelpCommand());
        registry.register("go", new GoCommand());
        registry.register("look", new LookCommand());
        registry.register("back", new BackCommand());
        registry.register("take", new TakeCommand());
        registry.register("drop", new DropCommand());
        registry.register("items", new ItemsCommand());
        registry.register("eat", new EatCommand());
        registry.register("quit", new QuitCommand());
    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序。
     */
    public void play()
    {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 输出欢迎信息、玩家当前位置以及快速上手提示。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help, 'look' to look around, 'items' to list things.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 分派并执行一条命令。
     *
     * <p>与样例工程相比，这里不再使用 if-else 链判断命令类型，而是按命令字从
     * {@link CommandRegistry} 取出处理对象并统一调用 {@link CommandHandler#execute(Game, Command)}。
     * 该方法因此不再随命令数量增长而膨胀。</p>
     *
     * @param command 待处理的命令，由解析器从用户输入内容生成
     * @return 如果执行的是游戏结束命令，则返回 {@code true}，否则返回 {@code false}
     */
    private boolean processCommand(Command command)
    {
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...  Type 'help' to see the command words.");
            return false;
        }

        CommandHandler handler = registry.getHandler(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...  Type 'help' to see the command words.");
            return false;
        }
        return handler.execute(this, command);
    }

    /**
     * 输出帮助信息：迷宫背景与当前支持的全部命令字。
     */
    void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 把玩家移动到目标房间，并记录来路，供 “back” 命令回退。
     *
     * <p>历史长度超过 {@link #HISTORY_LIMIT} 时丢弃最早的记录，保证内存占用有界。</p>
     *
     * @param next 目标房间
     */
    void moveTo(Room next)
    {
        history.push(player.getCurrentRoom());
        if (history.size() > HISTORY_LIMIT) {
            history.removeLast();
        }
        player.setCurrentRoom(next);
        System.out.println(next.getLongDescription());
    }

    /**
     * 退回到上一个房间。
     *
     * @return 回退成功返回 {@code true}；已经位于起点、没有历史记录时返回 {@code false}
     */
    boolean goBack()
    {
        if (history.isEmpty()) {
            return false;
        }
        Room previous = history.pop();
        player.setCurrentRoom(previous);
        System.out.println("You walk back the way you came.");
        System.out.println(previous.getLongDescription());
        return true;
    }

    /**
     * 获取玩家对象。
     *
     * @return 当前玩家
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 获取玩家当前所在房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 按登记标识获取房间，主要用于测试与后续扩展（如随机传送）。
     *
     * @param key 房间标识，例如 “outside”
     * @return 对应房间；标识不存在时返回 {@code null}
     */
    public Room getRoom(String key)
    {
        return rooms.get(key);
    }
}
