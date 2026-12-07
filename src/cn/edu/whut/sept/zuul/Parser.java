package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/** 读取输入并解析命令。 */
public class Parser
{
    /** 保存命令表。 */
    private CommandWords commands;
    /** 读取输入且不由解析器关闭。 */
    private Scanner reader;

    /**
     * 创建输入解析器。
     * @param commands 已注册命令的命令表，不能为 null
     */
    public Parser(CommandWords commands)
    {
        this.commands = commands;
        reader = new Scanner(System.in);
    }

    /**
     * 读取并解析一行指令。
     * @return 封装命令词和第二个词的命令对象
     * @throws java.util.NoSuchElementException 标准输入结束，无法读取下一行时抛出
     * @throws IllegalStateException 输入扫描器已关闭时抛出
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        // 提取命令词和一个参数。
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            // 使用 null 标记未知命令。
            return new Command(null, word2);
        }
    }

    /** 输出命令表中的合法命令。 */
    public void showCommands()
    {
        commands.showAll();
    }
}
