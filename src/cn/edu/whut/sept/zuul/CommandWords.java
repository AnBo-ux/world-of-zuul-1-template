package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;

/** 管理合法命令词及命令处理。 */
public class CommandWords
{
    /** 保存按注册顺序排列的命令处理方法。 */
    private final Map<String, CommandHandler> handlers = new LinkedHashMap<>();

    /** 创建命令表。 */
    public CommandWords()
    {
    }

    /**
     * 注册命令处理方法并覆盖同名记录。
     * @param word 非空且不含空白的命令词
     * @param handler 非 null 的命令处理对象
     * @throws IllegalArgumentException 命令词或处理对象不合法时抛出
     */
    public void register(String word, CommandHandler handler)
    {
        if (word == null || word.isEmpty() || word.matches(".*\\s.*") || handler == null) {
            throw new IllegalArgumentException("Invalid command registration");
        }
        handlers.put(word, handler);
    }

    /**
     * 判断命令词是否合法。
     * @param aString 待检查的字符串，可以为 null
     * @return 已注册时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        return handlers.containsKey(aString);
    }

    /** 输出合法命令词。 */
    public void showAll()
    {
        for (String word : handlers.keySet()) {
            System.out.print(word + "  ");
        }
        System.out.println();
    }

    /**
     * 执行对应命令并返回退出标志。
     * @param command 已解析的非 null 命令对象
     * @return 具体处理对象要求结束游戏时返回 true，否则返回 false
     */
    public boolean execute(Command command)
    {
        CommandHandler handler = handlers.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(command);
    }
}
