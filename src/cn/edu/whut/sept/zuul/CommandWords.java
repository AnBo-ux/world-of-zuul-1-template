package cn.edu.whut.sept.zuul;

/** 管理合法命令词及命令处理。 */
public class CommandWords
{
    /** 列出支持的命令词。 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /** 创建命令表。 */
    public CommandWords()
    {
        // 使用预设命令列表。
    }

    /**
     * 判断命令词是否合法。
     * @param aString 待检查的字符串，可以为 null
     * @return 与某个合法命令词完全相同时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /** 输出合法命令词。 */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
