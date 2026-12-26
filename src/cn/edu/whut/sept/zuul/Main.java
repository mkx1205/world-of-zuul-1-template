package cn.edu.whut.sept.zuul;

/**
 * 提供游戏程序的启动入口。
 */
public class Main {

    /**
     * 创建游戏对象并启动游戏主循环。
     *
     * @param args 命令行参数，当前未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
