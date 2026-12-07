package cn.edu.whut.sept.zuul;

/** 定义命令执行接口。 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行对应命令并返回退出标志。
     * @param command 待执行的命令
     * @return 需要结束游戏时返回 true，否则返回 false
     */
    boolean execute(Command command);
}
