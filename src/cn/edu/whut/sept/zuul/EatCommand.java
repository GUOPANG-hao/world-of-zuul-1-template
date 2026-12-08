package cn.edu.whut.sept.zuul;

import java.util.Locale;

/**
 * “eat” 命令的处理类，用于吃掉背包中的魔法饼干并提升负重上限。
 *
 * <p>只有魔法物件可以被吃掉。吃掉之后物件从背包中移除，
 * 玩家的负重上限增加 {@link Item#MAGIC_COOKIE_BONUS} 千克，
 * 同时输出提示，让玩家知道自己的负重能力发生了变化。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class EatCommand implements CommandHandler
{
    /**
     * 执行进食操作。
     *
     * @param game 游戏上下文
     * @param command 形如 “eat cookie” 的命令
     * @return 恒返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Eat what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Player player = game.getPlayer();

        Item item = player.findItem(itemName);
        if (item == null) {
            System.out.println("You are not carrying " + itemName + ".");
            return false;
        }

        if (!item.isMagic()) {
            System.out.println("The " + item.getName() + " is not edible.");
            return false;
        }

        player.dropItem(itemName);
        player.increaseMaxWeight(Item.MAGIC_COOKIE_BONUS);
        System.out.println(String.format(Locale.US,
                "You eat the %s. A warm feeling spreads over you, your carrying capacity grows by %.1f kg (now %.1f kg).",
                item.getName(), Item.MAGIC_COOKIE_BONUS, player.getMaxWeight()));
        return false;
    }
}
