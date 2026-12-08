package cn.edu.whut.sept.zuul;

/**
 * “back” 命令的处理类，让玩家沿着来时的路线逐层回退。
 *
 * <p>回退历史保存在 {@link Game} 内部的双端队列里，每进入一个新房间就压入原房间，
 * 因此连续使用 “back” 可以一层一层退到起点，退到起点后再执行会给出提示而不是报错。
 * 历史长度设有上限，避免长时间游戏时无限占用内存。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class BackCommand implements CommandHandler
{
    /**
     * 退回到上一个房间。
     *
     * @param game 游戏上下文
     * @param command 本次命令，本命令不需要参数
     * @return 恒返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!game.goBack()) {
            System.out.println("You are already at the starting point, there is no way back.");
        }
        return false;
    }
}
