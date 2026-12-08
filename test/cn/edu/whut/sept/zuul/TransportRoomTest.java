package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 验证随机传送和历史返回。 */
public class TransportRoomTest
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
            check(type.isInstance(exception), "Unexpected rejection type");
            return;
        }
        throw new AssertionError("Invalid destination config accepted");
    }

    /**
     * 运行模拟输入并捕获游戏输出。
     * @param seed 随机种子
     * @param input 指令文本
     * @return 游戏输出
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
     * 核对完整的房间显示顺序。
     * @param output 游戏输出
     * @param expected 预期房间描述
     */
    private static void rooms(String output, String... expected)
    {
        List<String> actual = new ArrayList<>();
        Matcher matcher = Pattern.compile("You are (outside[^.]*|in [^.]*)\\.").matcher(output);
        while (matcher.find()) { actual.add(matcher.group(1)); }
        check(actual.equals(Arrays.asList(expected)), "Wrong room history: " + actual);
    }

    /**
     * 验证随机传送和历史返回。
     * @param args 未使用的参数
     */
    public static void main(String[] args)
    {
        Room first = new Room("first");
        Room second = new Room("second");
        first.addItem(new Item("key", "Test key", 1));
        check(first.getArrivalRoom() == first, "Ordinary room must remain unchanged");
        List<Room> options = new ArrayList<>(Arrays.asList(first));
        TransportRoom single = new TransportRoom("portal", options, new Random(1));
        options.clear();
        check(single.getArrivalRoom() == first && first.getItems().size() == 1, "Destination copy and object identity");
        TransportRoom multi = new TransportRoom("portal", Arrays.asList(first, second), new Random(1));
        boolean sawFirst = false, sawSecond = false;
        for (int i = 0; i < 50; i++) {
            Room target = multi.getArrivalRoom();
            check(target == first || target == second, "Target must belong to configured rooms");
            sawFirst |= target == first;
            sawSecond |= target == second;
        }
        check(sawFirst && sawSecond, "Repeated entry must choose again");
        rejects(() -> new TransportRoom("portal", null, new Random()), NullPointerException.class);
        rejects(() -> new TransportRoom("portal", Arrays.asList(first), null), NullPointerException.class);
        rejects(() -> new TransportRoom("portal", new ArrayList<Room>(), new Random()), IllegalArgumentException.class);
        rejects(() -> new TransportRoom("portal", Arrays.asList((Room) null), new Random()), IllegalArgumentException.class);
        rejects(() -> new TransportRoom("portal", Arrays.asList(single), new Random()), IllegalArgumentException.class);

        String outside = "outside the main entrance of the university";
        String lab = "in a computing lab";
        String[] targets = {outside, "in a lecture theater", "in the campus pub", lab, "in the computing admin office"};
        boolean[] visited = new boolean[5];
        for (int seed = 0; seed < 40; seed++) {
            Random expected = new Random(seed);
            expected.nextInt(5); // 跳过放置饼干使用的随机数。
            int index = expected.nextInt(5);
            visited[index] = true;
            String output = play(seed, "go south\ngo south\nback\nback\nback\nquit\n");
            rooms(output, outside, lab, targets[index], lab, outside);
            check(output.split("A portal transports you", -1).length - 1 == 1, "Portal must activate once per entry");
            check(output.contains("There is no previous room."), "Portal must add only one history entry");
        }
        for (boolean seen : visited) { check(seen, "Exercise all five destinations"); }

        Random expected = new Random(1);
        expected.nextInt(5);
        String target1 = targets[expected.nextInt(5)];
        String target2 = targets[expected.nextInt(5)];
        String repeated = play(1, "go south\ngo south\nback\ngo south\nback\nback\nquit\n");
        rooms(repeated, outside, lab, target1, lab, target2, lab, outside);
        check(repeated.split("A portal transports you", -1).length - 1 == 2, "Repeated entries must trigger twice");

        // 固定入口饼干并验证传送后的背包。
        String inventory = play(1, "take cookie\neat cookie\ntake map\ngo south\ntake laptop\ngo south\nitems\nback\nitems\nquit\n");
        check(inventory.contains("Magic cookie eaten! Capacity: 3500 g"), "Cookie upgrade before teleport");
        check(inventory.split("Carried weight: 2100 / 3500 g", -1).length - 1 == 2,
                "Teleport and back must preserve items, weight and upgraded capacity");
        String invalid = play(1, "go south\ngo south extra\ngo\nlook\nback\nquit\n");
        rooms(invalid, outside, lab, lab, outside);
        check(!invalid.contains("A portal transports you"), "Invalid commands must not teleport");
        System.out.println("TransportRoomTest: all checks passed.");
    }
}
