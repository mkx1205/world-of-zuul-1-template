package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 根据已注册的命令词，提供命令识别和帮助列表输出功能。
 * 匹配区分大小写，输出顺序与传入集合的遍历顺序一致。
 */
public class CommandWords
{
    /** 有效命令词的独立副本。 */
    private final Set<String> validCommands;

    /**
     * 根据注册信息创建命令词管理对象。
     *
     * @param commandWords 已注册的命令词集合，不能为 null
     */
    public CommandWords(Collection<String> commandWords)
    {
        validCommands = new LinkedHashSet<>(commandWords);
    }

    /**
     * 判断字符串是否为有效命令词。
     *
     * @param word 待检查的字符串
     * @return 存在于命令集合中时返回 true，否则返回 false
     */
    public boolean isCommand(String word)
    {
        return validCommands.contains(word);
    }

    /**
     * 向控制台输出全部有效命令词，最后换行。
     */
    public void showAll()
    {
        for (String command : validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}