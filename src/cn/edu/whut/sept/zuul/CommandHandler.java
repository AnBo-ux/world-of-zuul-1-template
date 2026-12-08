package cn.edu.whut.sept.zuul;

/** 定义命令执行接口。 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行对应命令并返回退出标志。
     * @param command 待执行的命令
     * @return true 表示结束游戏，false 表示继续接收输入
     */
    boolean execute(Command command);
}
