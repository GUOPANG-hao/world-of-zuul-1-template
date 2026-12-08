package cn.edu.whut.sept.zuul;

import java.util.Locale;

/**
 * “items” 命令的处理类，列出当前房间与玩家背包中的物件及重量信息。
 *
 * <p>输出包含四部分：房间内物件的数量与总重量、每件物件的明细、
 * 玩家随身物件的明细，以及背包的总重量与负重上限，
 * 便于玩家判断还能不能继续搬运房间里的东西。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class ItemsCommand implements CommandHandler
{
    /**
     * 打印房间与背包的物件清单。
     *
     * @param game 游戏上下文
     * @param command 本次命令，本命令不需要参数
     * @return 恒返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        System.out.println(String.format(Locale.US, "Items in this room (%d, total %.1f kg):",
                room.getItems().size(), room.getTotalWeight()));
        if (room.getItems().isEmpty()) {
            System.out.println("  none");
        } else {
            for (Item item : room.getItems()) {
                System.out.println("  " + item.getInfo());
            }
        }

        System.out.println(String.format(Locale.US, "You are carrying (%d):", player.getItems().size()));
        System.out.println("  " + player.getItemString());
        return false;
    }
}
