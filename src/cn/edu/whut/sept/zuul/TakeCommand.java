package cn.edu.whut.sept.zuul;

import java.util.Locale;

/**
 * “take” 命令的处理类，把房间内的物件放进玩家背包。
 *
 * <p>处理流程分三步：定位物件、校验负重、转移所有权。三步中任何一步失败都只输出提示，
 * 房间与玩家背包均保持原状，从而保证状态的一致性。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class TakeCommand implements CommandHandler
{
    /**
     * 拾取当前房间中的指定物件。
     *
     * @param game 游戏上下文
     * @param command 形如 “take map” 的命令
     * @return 恒返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        Item item = room.findItem(itemName);
        if (item == null) {
            System.out.println("There is no " + itemName + " here.");
            return false;
        }

        if (!player.canCarry(item)) {
            System.out.println(String.format(Locale.US,
                    "The %s is too heavy: %.1f kg. You are carrying %.1f kg and can carry at most %.1f kg.",
                    item.getName(), item.getWeight(), player.getTotalWeight(), player.getMaxWeight()));
            return false;
        }

        room.removeItem(itemName);
        player.takeItem(item);
        System.out.println(String.format(Locale.US,
                "You take the %s (%s, %.1f kg).", item.getName(), item.getDescription(), item.getWeight()));
        return false;
    }
}
