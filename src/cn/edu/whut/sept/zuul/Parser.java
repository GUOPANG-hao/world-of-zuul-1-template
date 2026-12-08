package cn.edu.whut.sept.zuul;

import java.util.Locale;
import java.util.Scanner;

/**
 * 解析器类，负责把用户的原始输入转换成 {@link Command} 对象。
 *
 * <p>解析过程分为两步：先按空白字符切分输入行，取出第一个单词作为命令字、
 * 第二个单词作为命令参数；再用 {@link CommandWords} 校验命令字是否合法。
 * 解析只做语法层面的处理，不认识具体命令的语义，因此新增命令不需要修改本类。</p>
 *
 * <p>为了便于单元测试，本类把“读取一行输入”和“解析一行文本”拆成了两个方法：
 * {@link #getCommand()} 依赖标准输入，{@link #parseLine(String)} 只依赖传入的字符串。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @version  2.0
 */
public class Parser
{
    private final CommandWords commands;
    private final Scanner reader;

    /**
     * 创建解析器。
     *
     * @param commands 合法命令字集合，通常取自 {@link CommandRegistry#getCommandWords()}
     */
    public Parser(CommandWords commands)
    {
        this.commands = commands;
        this.reader = new Scanner(System.in);
    }

    /**
     * 从标准输入读取一行，并解析为命令。
     *
     * @return 解析得到的命令对象，无法识别时 {@link Command#isUnknown()} 为 {@code true}
     */
    public Command getCommand()
    {
        System.out.print("> ");
        String inputLine = reader.nextLine();
        return parseLine(inputLine);
    }

    /**
     * 解析一行文本，不涉及任何输入输出。
     *
     * @param inputLine 用户输入的一行文本，可以为 {@code null}
     * @return 解析得到的命令对象
     */
    public Command parseLine(String inputLine)
    {
        String word1 = null;
        String word2 = null;

        if (inputLine != null) {
            Scanner tokenizer = new Scanner(inputLine.trim());
            if (tokenizer.hasNext()) {
                word1 = tokenizer.next().toLowerCase(Locale.ROOT);
            }
            if (tokenizer.hasNext()) {
                word2 = tokenizer.next().toLowerCase(Locale.ROOT);
            }
            tokenizer.close();
        }

        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        return new Command(null, word2);
    }

    /**
     * 在终端上输出全部合法命令字，供帮助信息使用。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
