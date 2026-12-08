package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** 验证背包转移和负重限制。 */
public class PlayerInventoryTest
{
    /**
     * 验证测试条件并报告失败。
     * @param condition 预期成立的条件
     * @param message 失败提示
     */
    private static void check(boolean condition, String message)
    {
        if (!condition) { throw new AssertionError(message); }
    }

    /**
     * 验证指定操作抛出预期异常。
     * @param action 待执行操作
     * @param type 预期异常类型
     */
    private static void rejects(Runnable action, Class<? extends RuntimeException> type)
    {
        try { action.run(); }
        catch (RuntimeException exception) {
            check(type.isInstance(exception), "Wrong exception type");
            return;
        }
        throw new AssertionError("Expected rejection");
    }

    /**
     * 运行模拟输入并捕获游戏输出。
     * @param input 命令文本
     * @return 游戏输出
     */
    private static String play(String input)
    {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            new Game(new java.util.Random(1)).play();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    /**
     * 验证背包转移和负重限制。
     * @param args 未使用的参数
     */
    public static void main(String[] args)
    {
        Room start = new Room("at start");
        Room other = new Room("in another room");
        Player player = new Player(" Alice ", start, 100);
        check("Alice".equals(player.getName()) && player.getCurrentRoom() == start, "Player identity and location");
        check(player.getMaxWeight() == 100 && player.getCarriedWeight() == 0, "Empty inventory");
        rejects(() -> new Player(null, start, 100), IllegalArgumentException.class);
        rejects(() -> new Player(" ", start, 100), IllegalArgumentException.class);
        rejects(() -> new Player("Alice", start, -1), IllegalArgumentException.class);
        rejects(() -> new Player("Alice", null, 100), NullPointerException.class);
        rejects(() -> player.setCurrentRoom(null), NullPointerException.class);
        check(player.getCurrentRoom() == start, "Invalid room must not change location");

        Item first = new Item("coin", "First coin", 40);
        Item second = new Item("coin", "Second coin", 60);
        Item extra = new Item("stone", "A stone", 1);
        start.addItem(first); start.addItem(second); start.addItem(extra);
        check(start.getTotalWeight() == 101, "Room total must include all items");
        check(player.take("missing") == Player.TakeResult.NOT_FOUND, "Unknown item");
        check(player.take(null) == Player.TakeResult.NOT_FOUND, "Null name");
        check(player.take("Coin") == Player.TakeResult.NOT_FOUND, "Names are case sensitive");
        check(player.take("coin") == Player.TakeResult.TAKEN && player.getItems().get(0) == first, "First matching object transfers");
        List<Item> snapshot = player.getItems();
        check(player.take("coin") == Player.TakeResult.TAKEN, "Exact capacity must succeed");
        check(player.getCarriedWeight() == 100 && start.getTotalWeight() == 1, "Weight conservation");
        check(snapshot.size() == 1 && player.getItems().size() == 2, "Snapshot must be independent");
        rejects(() -> snapshot.clear(), UnsupportedOperationException.class);
        check(player.take("stone") == Player.TakeResult.TOO_HEAVY, "One gram over limit must fail");
        check(start.findItem("stone") == extra && player.getCarriedWeight() == 100, "Failure must leave both inventories intact");
        check(player.take("coin") == Player.TakeResult.NOT_FOUND, "Taken item cannot be duplicated");
        player.setCurrentRoom(other);
        check(!player.drop("missing") && player.getCarriedWeight() == 100, "Unknown drop must be harmless");
        check(player.drop("coin") && other.findItem("coin") == first, "Drop to current room preserving object identity");
        check(player.getCarriedWeight() == 60, "Single drop weight");
        check(player.dropAll() == 1 && player.dropAll() == 0, "Drop all and empty drop all");
        check(other.getItems().size() == 2 && player.getCarriedWeight() == 0, "No lost or duplicated items");
        check(player.take("coin") == Player.TakeResult.TAKEN, "Dropped item can be picked up again");

        Room large = new Room("with heavy objects");
        large.addItem(new Item("heavy", "Heavy object", Integer.MAX_VALUE));
        large.addItem(new Item("extra", "Extra object", 1));
        Player strong = new Player("Strong", large, Integer.MAX_VALUE);
        check(large.getTotalWeight() == 2147483648L, "Room weight must not overflow int");
        check(strong.take("heavy") == Player.TakeResult.TAKEN, "Maximum capacity boundary");
        check(strong.take("extra") == Player.TakeResult.TOO_HEAVY, "Overflow must not bypass capacity");
        Room zero = new Room("with a note");
        zero.addItem(new Item("note", "Weightless note", 0));
        check(new Player("Zero", zero, 0).take("note") == Player.TakeResult.TAKEN, "Zero capacity permits zero weight");

        String game = play("take map\ntake key\ngo south\ntake laptop\nback\ngo west\ntake bottle\nitems\ndrop laptop\ntake bottle\nitems\ndrop all\nitems\nquit\n");
        check(game.contains("Taken: laptop") && game.contains("Too heavy! Capacity: 2500 g"), "Integrated capacity check");
        check(game.contains("Room weight: 500 g") && game.contains("Carried weight: 2150 / 2500 g"), "Failed pickup leaves room weight unchanged");
        check(game.contains("Taken: bottle") && game.contains("Carried weight: 650 / 2500 g")
                && !game.contains("Carried weight: 2550 / 2500 g"), "No overweight inventory");
        // 验证丢弃后拾取和批量丢弃。
        String retry = play("take map\ngo south\ntake laptop\nitems\ndrop laptop\ntake laptop\ndrop all\nitems\nquit\n");
        check(retry.contains("Dropped: laptop") && retry.contains("Dropped all: 2 item(s)"), "Named drop, retake and all drop");
        check(retry.contains("Carried weight: 0 / 2500 g") && retry.contains("Room weight: 2100 g"), "All drop total");
        String transfer = play("take map\ngo south\ndrop map\nback\nlook\ngo south\nlook\nquit\n");
        String end = transfer.substring(transfer.lastIndexOf("You are in a computing lab."));
        check(end.contains("map: A campus map") && end.contains("laptop: A portable computer"), "Cross-room drop persists through back");
        String invalid = play("take\ndrop\nitems extra\ntake map extra\ntake missing\ndrop missing\ndrop all\nitems\nquit\n");
        for (String message : new String[] {"Usage: take <name>", "Usage: drop <name|all>", "Usage: items",
                "I don't know what you mean...", "No such item in this room.", "No such item in your inventory.",
                "Dropped all: 0 item(s)", "Carried weight: 0 / 2500 g", "Room weight: 150 g"}) {
            check(invalid.contains(message), "Missing error feedback: " + message);
        }
        System.out.println("PlayerInventoryTest: all checks passed.");
    }
}
