package cn.edu.whut.sept.zuul;

/**
 * 保存一条解析后的用户命令，包括命令词和可选的第二个词。
 * 命令词为 null 表示无法识别的命令。
 */
public class Command
{
    /** 已识别的命令词；无法识别时为 null。 */
    private String commandWord;

    /** 命令的第二个词；未提供时为 null。 */
    private String secondWord;

    /**
     * 创建一条命令，保存命令词及其参数。
     *
     * @param firstWord 已识别的命令词，无法识别时为 null
     * @param secondWord 第二个词，未提供时为 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令词。
     *
     * @return 命令词；无法识别时返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回命令的第二个词。
     *
     * @return 第二个词；未提供时返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否无法识别。
     *
     * @return 命令词为 null 时返回 true，否则返回 false
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否包含第二个词。
     *
     * @return 第二个词不为 null 时返回 true，否则返回 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
