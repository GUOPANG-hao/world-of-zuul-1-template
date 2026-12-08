package cn.edu.whut.sept.zuul;

import java.util.List;
import java.util.Locale;

/**
 * “drop” 命令的处理类，把玩家背包中的物件放回当前房间。
 *
 * <p>命令支持两种形式：{@code drop <物件名>} 丢弃指定物件，
 * {@code drop all} 一次性丢弃全部随身物件。丢弃后的物件重新出现在
 * 当前房间的物件列表中，可以被再次拾取。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class DropCommand implements CommandHandler
{
    /** 表示“全部丢弃”的参数关键字。 */
    public static final String ALL_KEYWORD = "all";

    /**
     * 执行丢弃操作。
     *
     * @param game 游戏上下文
     * @param command 形如 “drop map” 或 “drop all” 的命令
     * @return 恒返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Player player = game.getPlayer();
        Room room = game.getCurrentRoom();

        if (ALL_KEYWORD.equals(itemName)) {
            return dropAll(player, room);
        }

        Item item = player.dropItem(itemName);
        if (item == null) {
            System.out.println("You are not carrying " + itemName + ".");
            return false;
        }

        room.addItem(item);
        System.out.println(String.format(Locale.US,
                "You drop the %s (%s, %.1f kg).", item.getName(), item.getDescription(), item.getWeight()));
        return false;
    }

    /**
     * 丢弃玩家携带的全部物件。
     *
     * @param player 玩家
     * @param room 当前房间
     * @return 恒返回 {@code false}
     */
    private boolean dropAll(Player player, Room room)
    {
        List<Item> dropped = player.dropAllItems();
        if (dropped.isEmpty()) {
            System.out.println("You are not carrying anything.");
            return false;
        }
        for (Item item : dropped) {
            room.addItem(item);
        }
        System.out.println(String.format(Locale.US, "You drop everything: %d item(s), %.1f kg.",
                dropped.size(), sumWeight(dropped)));
        return false;
    }

    /**
     * 计算一组物件的总重量。
     *
     * @param items 物件列表
     * @return 总重量，单位千克
     */
    private double sumWeight(List<Item> items)
    {
        double total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }
}
