package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** 验证输入边界和游戏退出。 */
public class ParserInputTest
{
    /**
     * 验证测试条件并报告失败。
     * @param condition 预期成立的条件
     * @param message 失败说明
     */
    private static void check(boolean condition, String message)
    {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * 运行模拟输入并捕获游戏输出。
     * @param input 模拟的命令输入
     * @return 游戏运行期间的控制台输出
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
     * 验证输入边界和游戏退出。
     * @param args 未使用的命令行参数
     */
    public static void main(String[] args)
    {
        CommandWords words = new CommandWords();
        words.register("go", command -> false);
        words.register("quit", command -> true);
        // 关闭测试提供的扫描器。
        try (Scanner input = new Scanner("  go\tsouth  \n\n   \nunknown\ngo south extra\nquit now extra\nquit now\nquit")) {
            Parser parser = new Parser(words, input);
            Command first = parser.getCommand();
            check("go".equals(first.getCommandWord()), "leading whitespace and tab must work");
            check("south".equals(first.getSecondWord()), "direction must be preserved");
            check(parser.getCommand().isUnknown(), "empty line must be unknown, not EOF");
            check(parser.getCommand().isUnknown(), "whitespace-only line must be unknown");
            check(parser.getCommand().isUnknown(), "unregistered word must be unknown");
            check(parser.getCommand().isUnknown(), "third token must invalidate movement");
            check(parser.getCommand().isUnknown(), "third token must invalidate quit");
            Command invalidQuit = parser.getCommand();
            check("quit".equals(invalidQuit.getCommandWord()) && invalidQuit.hasSecondWord(),
                    "two-word quit must reach existing argument validation");
            Command quit = parser.getCommand();
            check("quit".equals(quit.getCommandWord()) && !quit.hasSecondWord(),
                    "last line without newline must be read");
            check(parser.getCommand() == null, "EOF must return null");
            check(parser.getCommand() == null, "repeated EOF must remain safe");
            check(!input.hasNextLine(), "Parser must leave caller scanner open");
        }
        try (Scanner input = new Scanner("")) {
            check(new Parser(words, input).getCommand() == null, "empty input must be EOF");
        }
        String goodbye = "Thank you for playing.  Good bye.";
        check(play("").contains(goodbye), "game must exit normally on immediate EOF");
        check(play("help").contains(goodbye), "game must exit on EOF after a command");
        String rejectedMove = play("go south extra\nhelp\nquit\n");
        check(!rejectedMove.contains("You are in a computing lab."), "invalid move must not change room");
        check(rejectedMove.contains("Your command words are:"), "invalid line must not consume next command");
        String rejectedQuit = play("quit now extra\nhelp\nquit\n");
        check(rejectedQuit.contains("Your command words are:"), "invalid quit must not terminate game");
        check(play("quit now\nquit\n").contains("Quit what?"), "existing quit validation must remain");
        System.out.println("ParserInputTest: all checks passed.");
    }
}
