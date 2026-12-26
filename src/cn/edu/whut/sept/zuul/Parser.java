package cn.edu.whut.sept.zuul;

import java.util.Scanner;
import java.util.Collection;

/**
 * 从控制台读取用户输入，并将输入解析为 Command 对象。
 * 最多提取命令词和一个参数，多余的词会被忽略。
 */
public class Parser
{
    /** 用于检查和显示有效命令词。 */
    private CommandWords commands;

    /** 用于从标准输入读取用户输入。 */
    private Scanner reader;

    /**
     * 根据已注册命令创建解析器，并初始化标准输入读取器。
     *
     * @param commandWords 已注册的命令词集合
     */
    public Parser(Collection<String> commandWords)
    {
        commands = new CommandWords(commandWords);
        reader = new Scanner(System.in);
    }

    /**
     * 显示输入提示符，读取一行输入并解析命令词及可选参数。
     * 输入按空白字符分隔，命令词的识别区分大小写。
     *
     * @return 解析后的命令；空行或无法识别的命令，其命令词为 null
     * @throws java.util.NoSuchElementException 标准输入已结束，无法读取下一行时
     * @throws IllegalStateException 输入读取器已关闭时
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        // 按空白拆分整行输入，只取前两个词作为命令词和参数。
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        // 将不在有效命令列表中的命令词设为 null，供 Game 判断未知命令。
        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 通过命令词管理对象向控制台输出全部有效命令。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
