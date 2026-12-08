package cn.edu.whut.sept.zuul;

/**
 * “look” 命令的处理类，用于重新观察玩家当前所在的房间。
 *
 * <p>在原来的样例工程中，房间描述只在进入房间时打印一次；扩充了房间物件之后，
 * 玩家放下或拾取物件都会改变房间状态，因此需要一个随时可用的观察命令。
 * 输出内容与进入房间时一致，包含场景描述、出口列表和房间内的物件列表。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class LookCommand implements CommandHandler
{
    /**
     * 打印当前房间的完整描述。
     *
     * @param game 游戏上下文
     * @param command 本次命令，本命令不需要参数
     * @return 恒返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Look where?  You can only look around where you are.");
        }
        System.out.println(game.getCurrentRoom().getLongDescription());
        return false;
    }
}
