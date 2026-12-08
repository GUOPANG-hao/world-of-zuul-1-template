package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 玩家类，表示游戏中的探险者。
 *
 * <p>玩家保存两类状态：身份与位置信息（姓名、当前所在房间）以及随身携带的物件列表。
 * 玩家可以携带任意数量的物件，但所有随身物件的总重量不得超过负重上限 {@link #getMaxWeight()}。
 * 负重上限默认取 {@link #DEFAULT_MAX_WEIGHT}，玩家吃掉魔法饼干后可以通过
 * {@link #increaseMaxWeight(double)} 提升该上限。</p>
 *
 * <p>本类只负责状态与规则判断，不直接与终端交互；输入输出的组织交由各命令处理类完成，
 * 这样玩家状态可以脱离控制台进行单元测试。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class Player
{
    /** 玩家默认负重上限，单位：千克。 */
    public static final double DEFAULT_MAX_WEIGHT = 10.0;

    /** 浮点比较容差，避免重量累加产生的精度误差影响边界判断。 */
    private static final double EPSILON = 1e-6;

    private final String name;
    private final List<Item> items;
    private Room currentRoom;
    private double maxWeight;

    /**
     * 使用默认负重上限创建玩家。
     *
     * @param name 玩家姓名
     * @param currentRoom 玩家初始所在房间
     */
    public Player(String name, Room currentRoom)
    {
        this(name, currentRoom, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 创建玩家并指定负重上限。
     *
     * @param name 玩家姓名
     * @param currentRoom 玩家初始所在房间
     * @param maxWeight 负重上限，单位千克，不允许为负数
     */
    public Player(String name, Room currentRoom, double maxWeight)
    {
        if (maxWeight < 0) {
            throw new IllegalArgumentException("max weight must not be negative");
        }
        this.name = name;
        this.currentRoom = currentRoom;
        this.maxWeight = maxWeight;
        this.items = new ArrayList<>();
    }

    /**
     * 获取玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在房间，房间切换的合法性由调用方（{@link Game}）负责判断。
     *
     * @param currentRoom 目标房间
     */
    public void setCurrentRoom(Room currentRoom)
    {
        this.currentRoom = currentRoom;
    }

    /**
     * 获取负重上限。
     *
     * @return 负重上限，单位千克
     */
    public double getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 提升负重上限，非正数增量会被忽略。
     *
     * @param delta 增量，单位千克
     */
    public void increaseMaxWeight(double delta)
    {
        if (delta > 0) {
            maxWeight += delta;
        }
    }

    /**
     * 计算随身物件的总重量。
     *
     * @return 总重量，单位千克
     */
    public double getTotalWeight()
    {
        double total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 获取随身携带的全部物件，返回列表不可修改。
     *
     * @return 物件列表
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    /**
     * 判断玩家是否还能再携带指定物件。
     *
     * <p>总重量恰好等于负重上限时视为可以携带，比较时使用容差 {@link #EPSILON}。</p>
     *
     * @param item 待判断的物件
     * @return 可以携带返回 {@code true}
     */
    public boolean canCarry(Item item)
    {
        if (item == null) {
            return false;
        }
        return getTotalWeight() + item.getWeight() <= maxWeight + EPSILON;
    }

    /**
     * 拾取物件；物件为空或超出负重上限时拾取失败。
     *
     * @param item 待拾取的物件
     * @return 拾取成功返回 {@code true}
     */
    public boolean takeItem(Item item)
    {
        if (!canCarry(item)) {
            return false;
        }
        items.add(item);
        return true;
    }

    /**
     * 按名称查找随身携带的物件。
     *
     * @param name 物件名称，忽略大小写
     * @return 找到的物件；未携带时返回 {@code null}
     */
    public Item findItem(String name)
    {
        if (name == null) {
            return null;
        }
        String key = name.trim().toLowerCase(Locale.ROOT);
        for (Item item : items) {
            if (item.getName().equals(key)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称丢弃一件随身物件。
     *
     * @param name 物件名称，忽略大小写
     * @return 被丢弃的物件；未携带时返回 {@code null}
     */
    public Item dropItem(String name)
    {
        Item item = findItem(name);
        if (item != null) {
            items.remove(item);
        }
        return item;
    }

    /**
     * 丢弃全部随身物件。
     *
     * @return 被丢弃的物件列表，可能为空列表
     */
    public List<Item> dropAllItems()
    {
        List<Item> dropped = new ArrayList<>(items);
        items.clear();
        return dropped;
    }

    /**
     * 拼接随身物件的信息，包含总重量与负重上限。
     *
     * @return 形如 “map (0.2 kg), chalk (0.1 kg)  [total 0.3/10.0 kg]” 的文本
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return String.format(Locale.US, "nothing  [total 0.0/%.1f kg]", maxWeight);
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(items.get(i).getInfo());
        }
        builder.append(String.format(Locale.US, "  [total %.1f/%.1f kg]", getTotalWeight(), maxWeight));
        return builder.toString();
    }
}
