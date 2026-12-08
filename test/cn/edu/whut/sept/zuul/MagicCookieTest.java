package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/** 验证饼干消耗和负重增长。 */
public class MagicCookieTest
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
     * 运行模拟输入并捕获游戏输出。
     * @param seed 随机种子
     * @param input 指令文本
     * @return 捕获的游戏输出
     */
    private static String play(int seed, String input)
    {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            new Game(new Random(seed)).play();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    /**
     * 验证饼干消耗和负重增长。
     * @param args 未使用的参数
     */
    public static void main(String[] args)
    {
        Room room = new Room("in test room");
        Player player = new Player("Tester", room, 100);
        MagicCookie cookie = new MagicCookie();
        check(cookie.getWeight() == 0 && "cookie".equals(cookie.getName()), "Cookie identity");
        check(!player.eatCookie() && player.getMaxWeight() == 100, "Missing cookie must not grant capacity");
        room.addItem(new Item("cookie", "A fake cookie", 0));
        check(player.take("cookie") == Player.TakeResult.TAKEN, "Take ordinary same-name item");
        check(!player.eatCookie() && player.getItems().size() == 1, "Name alone must not grant magic effect");
        player.dropAll();
        room.removeItem(room.findItem("cookie"));
        room.addItem(cookie);
        room.addItem(new Item("heavy", "Heavy item", 101));
        check(player.take("heavy") == Player.TakeResult.TOO_HEAVY, "Item too heavy before eating");
        check(!player.eatCookie(), "Cookie on floor cannot be eaten");
        check(player.take("cookie") == Player.TakeResult.TAKEN, "Cookie can be picked up");
        check(player.drop("cookie") && !player.eatCookie(), "Dropped cookie cannot be eaten");
        player.take("cookie");
        check(player.eatCookie() && player.getMaxWeight() == 1100, "Cookie must grant exactly 1000 g");
        check(player.getItems().isEmpty() && room.findItem("cookie") == null, "Cookie must be consumed");
        check(!player.eatCookie() && player.getMaxWeight() == 1100, "Consumed cookie cannot be reused");
        check(player.take("heavy") == Player.TakeResult.TAKEN, "Increased capacity must affect take");
        room.addItem(new MagicCookie()); player.take("cookie");
        check(player.eatCookie() && player.getMaxWeight() == 2100, "Distinct cookies each work once");
        Room fullRoom = new Room("full");
        fullRoom.addItem(new Item("weight", "Weight", 100));
        fullRoom.addItem(new MagicCookie());
        Player full = new Player("Full", fullRoom, 100);
        full.take("weight");
        check(full.take("cookie") == Player.TakeResult.TAKEN && full.eatCookie(), "Full inventory can take zero-weight cookie");
        Room limitRoom = new Room("limit"); limitRoom.addItem(new MagicCookie());
        Player limit = new Player("Limit", limitRoom, Integer.MAX_VALUE);
        limit.take("cookie");
        check(!limit.eatCookie() && limit.getMaxWeight() == Integer.MAX_VALUE && limit.getItems().size() == 1,
                "Overflow must not change capacity or consume cookie");
        Room edgeRoom = new Room("edge"); edgeRoom.addItem(new MagicCookie());
        Player edge = new Player("Edge", edgeRoom, Integer.MAX_VALUE - 1000);
        edge.take("cookie");
        check(edge.eatCookie() && edge.getMaxWeight() == Integer.MAX_VALUE, "Exact integer limit must succeed");

        String[] routes = {"", "go east\n", "go west\n", "go south\n", "go south\ngo east\n"};
        boolean[] visited = new boolean[5];
        for (int seed = 0; seed < 40; seed++) {
            int index = new Random(seed).nextInt(5);
            visited[index] = true;
            String output = play(seed, routes[index] + "take cookie\neat cookie\neat cookie\ntake cookie\nitems\nquit\n");
            check(output.contains("Magic cookie eaten! Capacity: 3500 g"), "Seed must place cookie in selected reachable room");
            check(output.split("Magic cookie eaten!", -1).length - 1 == 1, "Only one cookie per game");
            check(output.contains("Cannot eat cookie:") && output.contains("No such item in this room."), "Consumed cookie stays absent");
            check(output.contains("Carried weight: 0 / 3500 g"), "Items must display upgraded capacity");
        }
        for (boolean value : visited) { check(value, "Tests must exercise all five placement choices"); }
        String invalid = play(1, "eat\neat map\neat cookie extra\neat cookie\nhelp\nquit\n");
        check(invalid.contains("Usage: eat cookie") && invalid.contains("I don't know what you mean..."), "Invalid eat syntax");
        check(!invalid.contains("Magic cookie eaten!") && invalid.contains("Cannot eat cookie:"), "Floor cookie must not be eaten");
        check(invalid.contains("items  eat  help"), "Help must include eat");
        System.out.println("MagicCookieTest: all checks passed.");
    }
}
