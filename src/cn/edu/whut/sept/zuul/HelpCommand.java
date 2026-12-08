package cn.edu.whut.sept.zuul;

/**
 * “help” 命令的处理类，向玩家输出帮助信息与可用命令列表。
 *
 * @author  Student
 * @version  2.0
 */
public class HelpCommand implements CommandHandler
{
    /**
     * 输出迷宫的背景说明以及当前版本支持的全部命令字。
     *
     * @param game 游戏上下文
     * @param command 本次命令，本命令不需要参数
     * @return 恒返回 {@code false}，帮助信息不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.printHelp();
        return false;
    }
}
