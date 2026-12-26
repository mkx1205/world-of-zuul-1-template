package cn.edu.whut.sept.zuul;

/**
 * 管理游戏支持的命令词，提供命令合法性检查和命令列表输出功能。
 * 命令词的匹配区分大小写。
 */
public class CommandWords
{
    /** 当前支持的命令词，同时用于合法性检查和帮助列表输出。 */
    private static final String[] validCommands = {
            "go", "quit", "help", "look", "back",
            "take", "drop", "items"
    };

    /**
     * 创建命令词管理对象，有效命令由静态数组预先定义。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 检查给定字符串是否为有效命令词。
     *
     * @param aString 待检查的字符串，可以为 null
     * @return 与有效命令词完全匹配时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 向控制台输出全部有效命令词，以空格分隔，最后换行。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
