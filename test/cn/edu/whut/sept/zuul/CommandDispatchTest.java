package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** 验证命令注册和分派。 */
public class CommandDispatchTest
{
    /**
     * 验证测试条件并报告失败。
     * @param condition 预期成立的条件
     * @param message 失败时的说明
     */
    private static void check(boolean condition, String message)
    {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * 验证命令注册和分派。
     * @param args 未使用的命令行参数
     */
    public static void main(String[] args)
    {
        CommandWords words = new CommandWords();
        check(!words.isCommand(null), "null must be unknown");
        final int[] calls = {0};
        words.register("probe", command -> {
            check("east".equals(command.getSecondWord()), "parameter must reach handler");
            calls[0]++;
            return false;
        });
        check(words.isCommand("probe"), "registered word must be valid");
        check(!words.isCommand("Probe"), "matching must be case sensitive");
        check(!words.execute(new Command("probe", "east")), "normal command must continue");
        check(calls[0] == 1, "handler must run exactly once");
        words.register("probe", command -> true);
        check(words.execute(new Command("probe", null)), "replacement must take effect");
        check(!words.execute(new Command(null, null)), "unknown command must continue");
        check(!words.execute(new Command("missing", null)), "unregistered word must continue");

        // 检查帮助列表是否来自注册表。
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream capture = new PrintStream(output);
        try {
            System.setOut(capture);
            words.showAll();
        } finally {
            System.setOut(originalOut);
            capture.close();
        }
        check(output.toString().contains("probe"), "help must include registered word");

        // 验证解析器共享命令表。
        java.io.InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream("later east\nunknown\n\n".getBytes(StandardCharsets.UTF_8)));
            Parser parser = new Parser(words);
            words.register("later", command -> false);
            Command parsed = parser.getCommand();
            check("later".equals(parsed.getCommandWord()), "parser must see new registration");
            check("east".equals(parsed.getSecondWord()), "parser must preserve parameter");
            check(parser.getCommand().isUnknown(), "unknown input must remain unknown");
            check(parser.getCommand().isUnknown(), "blank input must remain unknown");
        } finally {
            System.setIn(originalIn);
        }
        for (String invalid : new String[] {null, "", "two words", "tab\tword"}) {
            boolean rejected = false;
            try {
                words.register(invalid, command -> false);
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            check(rejected, "invalid command word must be rejected");
        }
        boolean rejected = false;
        try {
            words.register("bad", null);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        check(rejected, "null handler must be rejected");
        System.out.println("CommandDispatchTest: all checks passed.");
    }
}
