package cn.edu.whut.sept.zuul;

import java.util.Objects;
import java.util.Scanner;

/** 读取输入并解析命令。 */
public class Parser
{
    /** 保存命令表。 */
    private final CommandWords commands;
    /** 读取输入且不由解析器关闭。 */
    private final Scanner reader;

    /**
     * 创建输入解析器。
     * @param commands 已注册命令的命令表，不能为 null
     * @throws NullPointerException 命令表为 null 时抛出
     */
    public Parser(CommandWords commands)
    {
        this(commands, new Scanner(System.in));
    }

    /**
     * 创建输入解析器。
     * @param commands 已注册命令的命令表，不能为 null
     * @param reader 输入扫描器，不能为 null
     * @throws NullPointerException 任一参数为 null 时抛出
     */
    public Parser(CommandWords commands, Scanner reader)
    {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.reader = Objects.requireNonNull(reader, "reader");
    }

    /**
     * 读取并解析一行指令。
     * @return 解析后的命令；输入结束时返回 null，由游戏主循环正常退出
     * @throws IllegalStateException 调用方已关闭输入扫描器时抛出
     */
    public Command getCommand()
    {
        System.out.print("> ");
        // 检查输入是否结束。
        if (!reader.hasNextLine()) {
            return null;
        }

        String word1 = null;
        String word2 = null;
        // 关闭本行扫描器并保留输入源。
        try (Scanner tokenizer = new Scanner(reader.nextLine())) {
            if (tokenizer.hasNext()) {
                word1 = tokenizer.next();
                if (tokenizer.hasNext()) {
                    word2 = tokenizer.next();
                }
            }
            // 拒绝多余参数。
            if (tokenizer.hasNext()) {
                return new Command(null, word2);
            }
        }

        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        return new Command(null, word2);
    }

    /** 输出命令表中的合法命令。 */
    public void showCommands()
    {
        commands.showAll();
    }
}
