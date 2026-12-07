package cn.edu.whut.sept.zuul;

/** 提供游戏启动入口。 */
public class Main {

    /** 限制启动类实例化。 */
    private Main() {
    }

    /**
     * 启动游戏。
     * @param args 命令行参数，本程序未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
