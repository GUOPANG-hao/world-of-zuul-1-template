package cn.edu.whut.sept.zuul;

/**
 * “go” 命令的处理类，负责沿着房间出口移动玩家。
 *
 * <p>命令参数为方向关键字；参数缺失或该方向没有出口时只给出提示，玩家位置保持不变。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class GoCommand implements CommandHandler
{
    /**
     * 执行移动：校验参数、查找出口、切换房间并输出新房间的描述。
     *
     * @param game 游戏上下文
     * @param command 形如 “go east” 的命令
     * @return 恒返回 {@code false}，移动不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
            return false;
        }

        game.moveTo(nextRoom);
        return false;
    }
}
