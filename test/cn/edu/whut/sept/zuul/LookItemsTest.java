package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** 验证物品管理和查看命令。 */
public class LookItemsTest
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
     * 验证非法物品参数会被拒绝。
     * @param name 待测试名称
     * @param description 待测试描述
     * @param weight 待测试重量
     */
    private static void rejectItem(String name, String description, int weight)
    {
        boolean rejected = false;
        try {
            new Item(name, description, weight);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        check(rejected, "Invalid item must be rejected");
    }

    /**
     * 运行模拟输入并捕获游戏输出。
     * @param input 命令文本
     * @return 捕获的游戏输出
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
     * 验证物品管理和查看命令。
     * @param args 未使用的命令行参数
     */
    public static void main(String[] args)
    {
        Item map = new Item(" map ", " A campus map ", 100);
        check("map".equals(map.getName()), "Name must be trimmed");
        check("A campus map".equals(map.getDescription()), "Description must be trimmed");
        check(map.getWeight() == 100, "Weight must be stored in grams");
        check("map: A campus map (100 g)".equals(map.getLongDescription()), "All item fields must be shown");
        check(new Item("note", "A note", 0).getWeight() == 0, "Zero weight is allowed");
        rejectItem(null, "Description", 1);
        rejectItem(" ", "Description", 1);
        rejectItem("name", null, 1);
        rejectItem("name", " ", 1);
        rejectItem("name", "Description", -1);

        Room room = new Room("in a test room");
        check(room.getLongDescription().contains("Items: none"), "Empty rooms must be explicit");
        room.addItem(map);
        List<Item> snapshot = room.getItems();
        room.addItem(new Item("map", "Another map", 200));
        check(snapshot.size() == 1 && room.getItems().size() == 2, "Same-name items must not overwrite");
        boolean readOnly = false;
        try { snapshot.clear(); } catch (UnsupportedOperationException expected) { readOnly = true; }
        check(readOnly && room.getItems().size() == 2, "Callers must not mutate room inventory");
        boolean nullRejected = false;
        try { room.addItem(null); } catch (NullPointerException expected) { nullRejected = true; }
        check(nullRejected && room.getItems().size() == 2, "Null item must not modify room");
        String description = room.getLongDescription();
        check(description.contains("A campus map (100 g)") && description.contains("Another map (200 g)"),
                "Every item must appear");
        check(description.equals(room.getLongDescription()), "Repeated inspection must not modify room");
        for (int i = 0; i < 100; i++) { room.addItem(new Item("note", "A note", 1)); }
        check(room.getItems().size() == 102, "Room must support many items");

        // 验证查看操作不改变位置。
        String game = play("help\nlook\nlook\ngo south\nlook\ngo east\nlook\nquit\n");
        check(game.contains("go  quit  look  back  take  drop  items  eat  help"), "Help must include look from registry");
        check(game.contains("map: A campus map (100 g)") && game.contains("key: A small brass key (50 g)"),
                "Entrance must contain multiple sample items");
        check(game.contains("You are in a computing lab.") && game.contains("laptop: A portable computer (2000 g)"),
                "Inspection must follow the current room");
        check(game.contains("You are in the computing admin office.") && game.contains("Items: none"),
                "Empty office must be viewable");
        // 验证重复查看不消耗物品。
        String repeated = play("look\nlook\nquit\n");
        check(repeated.split("map: A campus map", -1).length - 1 == 3,
                "Welcome and two look commands must all show the same item");
        check(repeated.split("Exits:", -1).length - 1 == 3, "Look must display exits each time");
        String invalid = play("look map\nlook map extra\nhelp\nquit\n");
        check(invalid.contains("Usage: look"), "Look must reject an argument");
        check(invalid.contains("I don't know what you mean..."), "Extra words must remain invalid");
        check(invalid.contains("Your command words are:") && invalid.contains("Good bye."),
                "Invalid look must not stop later commands");
        System.out.println("LookItemsTest: all checks passed.");
    }
}
