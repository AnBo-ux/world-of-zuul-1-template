package cn.edu.whut.sept.zuul;

/** 保存解析后的命令词和参数。 */
public class Command
{
    /** 保存命令词，null 表示未知命令。 */
    private String commandWord;
    /** 保存可选参数，未输入时为 null。 */
    private String secondWord;

    /**
     * 创建命令对象。
     * @param firstWord 命令词，未知命令传入 null
     * @param secondWord 第二个词，没有时传入 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令词。
     * @return 命令词，未知命令返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回命令参数。
     * @return 第二个词，没有时返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否无法识别。
     * @return 命令词为 null 时返回 true，否则返回 false
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断是否输入参数。
     * @return 第二个词不为 null 时返回 true，否则返回 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
