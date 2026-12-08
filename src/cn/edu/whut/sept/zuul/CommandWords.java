package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 合法命令字集合。
 *
 * <p>命令字不再写死在静态数组中，而是由 {@link CommandRegistry} 在注册命令时动态加入，
 * 从而保证“命令字表”与“命令处理类”只有一份数据来源：新增一个命令时，
 * 只需在 {@link Game#registerCommands()} 中注册一次，帮助信息与解析校验会自动同步。</p>
 *
 * <p>集合使用 {@link LinkedHashSet}，使 {@link #showAll()} 的输出顺序与注册顺序一致。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @version  2.0
 */
public class CommandWords
{
    private final Set<String> validCommands;

    /**
     * 创建一个空的命令字集合。
     */
    public CommandWords()
    {
        validCommands = new LinkedHashSet<>();
    }

    /**
     * 加入一个合法命令字，空白字符会被忽略，字母统一转为小写保存，
     * 使 {@link #isCommand(String)} 的匹配不受输入大小写影响。
     *
     * @param word 命令字
     */
    public void add(String word)
    {
        if (word != null && !word.trim().isEmpty()) {
            validCommands.add(word.trim().toLowerCase(java.util.Locale.ROOT));
        }
    }

    /**
     * 判断给定单词是否为合法命令字，匹配时忽略大小写。
     *
     * @param aString 待判断的单词，可以为 {@code null}
     * @return 是合法命令字返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        return aString != null && validCommands.contains(aString.trim().toLowerCase(java.util.Locale.ROOT));
    }

    /**
     * 获取全部合法命令字，返回集合不可修改。
     *
     * @return 命令字集合
     */
    public Set<String> getValidCommands()
    {
        return Collections.unmodifiableSet(validCommands);
    }

    /**
     * 在终端上输出全部合法命令字，以两个空格分隔。
     */
    public void showAll()
    {
        for (String command : validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
