package cn.edu.whut.sept.zuul;

/**
 * 定义命令处理器的统一执行方式。
 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行命令。
     *
     * @param command 待执行的命令
     * @return 需要结束游戏时返回 true，否则返回 false
     */
    boolean execute(Command command);
}