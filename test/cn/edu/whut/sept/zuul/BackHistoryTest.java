package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 验证连续返回和历史边界。 */
public class BackHistoryTest
{
    /** 保存入口房间描述。 */
    private static final String OUTSIDE = "outside the main entrance of the university";
    /** 保存实验室描述。 */
    private static final String LAB = "in a computing lab";
    /** 保存办公室描述。 */
    private static final String OFFICE = "in the computing admin office";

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
     * @param input 输入的命令文本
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
     * 核对完整的房间显示顺序。
     * @param output 游戏输出
     * @param expected 预期的房间描述序列，包含初始欢迎信息
     */
    private static void rooms(String output, String... expected)
    {
        List<String> actual = new ArrayList<>();
        Matcher matcher = Pattern.compile("You are (outside[^.]*|in [^.]*)\\.").matcher(output);
        while (matcher.find()) { actual.add(matcher.group(1)); }
        check(actual.equals(Arrays.asList(expected)), "Wrong room sequence: " + actual);
    }

    /**
     * 验证连续返回和历史边界。
     * @param args 未使用的命令行参数
     */
    public static void main(String[] args)
    {
        String empty = play("back\nback\nquit\n");
        rooms(empty, OUTSIDE);
        check(empty.split("There is no previous room.", -1).length - 1 == 2,
                "Repeated empty back must give feedback without crashing");

        String multiple = play("go south\ngo east\nback\nback\nback\nquit\n");
        rooms(multiple, OUTSIDE, LAB, OFFICE, LAB, OUTSIDE);
        check(multiple.contains("There is no previous room."), "History must stop at start");
        check(multiple.contains("map: A campus map (100 g)"), "Returned room must retain items");

        String invalid = play("go north\ngo\ngo south extra\nback\ngo south\nback east\nback east extra\nback\nback\nquit\n");
        rooms(invalid, OUTSIDE, LAB, OUTSIDE);
        check(invalid.contains("Usage: back"), "Back arguments must be rejected");
        check(invalid.contains("There is no door!") && invalid.contains("Go where?"),
                "Failed movement must retain old feedback");
        check(invalid.split("There is no previous room.", -1).length - 1 == 2,
                "Failed moves and invalid back must not add or consume history");

        // 验证新路线保留剩余历史。
        String branch = play("go south\ngo east\nback\ngo north\nback\nback\nback\nquit\n");
        rooms(branch, OUTSIDE, LAB, OFFICE, LAB, OUTSIDE, LAB, OUTSIDE);
        check(branch.contains("There is no previous room."), "New route must end at original start");

        String loop = play("go south\ngo north\nback\nback\nback\nquit\n");
        rooms(loop, OUTSIDE, LAB, OUTSIDE, LAB, OUTSIDE);
        check(loop.contains("There is no previous room."), "Repeated rooms must remain separate history entries");

        String inspection = play("go south\nlook\nhelp\nunknown\nback\nback\nquit\n");
        rooms(inspection, OUTSIDE, LAB, LAB, OUTSIDE);
        check(inspection.contains("go  quit  look  back  take  drop  items  eat  help"), "Help must include back");
        check(inspection.contains("There is no previous room."), "Nonmovement must not enter history");
        rooms(play("back\nquit\n"), OUTSIDE);
        check(inspection.contains("Good bye."), "Game must still quit normally");
        System.out.println("BackHistoryTest: all checks passed.");
    }
}
