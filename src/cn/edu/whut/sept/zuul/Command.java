package cn.edu.whut.sept.zuul;

/**
 * 命令类，表示一条已解析的用户指令。
 *
 * <p>一条命令由命令字（第一个单词，如 “go”）和可选的第二参数（如 “east”）组成。
 * 命令对象只负责承载数据，不包含任何执行逻辑，具体行为由
 * {@link CommandHandler} 的实现类完成。这样解析过程与执行过程相互独立，
 * 有利于单元测试。</p>
 *
 * <p>当第一个单词不在合法命令字表中时，{@code commandWord} 为 {@code null}，
 * {@link #isUnknown()} 返回 {@code true}；此时第二参数仍被保留，
 * 便于后续诊断用户到底想做什么。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @version  2.0
 */
public class Command
{
    private final String commandWord;
    private final String secondWord;

    /**
     * 创建一条命令。
     *
     * @param firstWord 命令字，非法命令时为 {@code null}
     * @param secondWord 命令的第二参数，没有时为 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令字。
     *
     * @return 命令字，非法命令时返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二参数。
     *
     * @return 第二参数，没有时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该命令是否无法被识别。
     *
     * @return 命令字缺失时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return commandWord == null;
    }

    /**
     * 判断该命令是否带有第二参数。
     *
     * @return 带有第二参数返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return secondWord != null;
    }
}
