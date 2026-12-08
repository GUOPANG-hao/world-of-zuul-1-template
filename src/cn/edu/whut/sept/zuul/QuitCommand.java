package cn.edu.whut.sept.zuul;

/**
 * “quit” 命令的处理类，结束游戏主循环。
 *
 * <p>当用户在 “quit” 后面附加了多余参数时（例如 “quit now”），
 * 认为用户可能误操作，输出提示并继续游戏。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class QuitCommand implements CommandHandler
{
    /**
     * 判断是否退出游戏。
     *
     * @param game 游戏上下文
     * @param command 本次命令
     * @return 需要退出时返回 {@code true}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
