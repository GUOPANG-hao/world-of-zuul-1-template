package cn.edu.whut.sept.zuul;

import java.util.Locale;

/**
 * 物件类，表示游戏中可以被拾取、携带、丢弃和查看的物品。
 *
 * <p>每个物件包含名称、描述和重量三个基本属性。名称在同一房间、同一玩家背包内要求唯一，
 * 它是 {@code take}、{@code drop}、{@code eat} 等命令的参数标识。重量用于参与玩家负重上限
 * 的计算，单位约定为千克（kg）。</p>
 *
 * <p>物件默认是普通物件；当 {@link #isMagic()} 返回 {@code true} 时表示该物件带有特殊效果，
 * 目前仅用于魔法饼干，玩家吃掉它可以提升负重上限。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class Item
{
    /** 魔法饼干提升的负重上限，单位：千克。 */
    public static final double MAGIC_COOKIE_BONUS = 5.0;

    private final String name;
    private final String description;
    private final double weight;
    private final boolean magic;

    /**
     * 创建一个普通物件。
     *
     * @param name 物件名称，用于命令参数匹配
     * @param description 物件的文字描述
     * @param weight 物件重量，单位千克，不允许为负数
     */
    public Item(String name, String description, double weight)
    {
        this(name, description, weight, false);
    }

    /**
     * 创建一个物件，可指定其是否为特殊（魔法）物件。
     *
     * @param name 物件名称
     * @param description 物件描述
     * @param weight 物件重量，单位千克
     * @param magic 是否为魔法物件
     */
    public Item(String name, String description, double weight, boolean magic)
    {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("item name must not be empty");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("item weight must not be negative");
        }
        this.name = name.trim().toLowerCase(Locale.ROOT);
        this.description = description;
        this.weight = weight;
        this.magic = magic;
    }

    /**
     * 工厂方法，创建一个魔法饼干物件。
     *
     * @return 重量为 0.2 千克的魔法饼干
     */
    public static Item createMagicCookie()
    {
        return new Item("cookie", "a magic cookie that glows faintly", 0.2, true);
    }

    /**
     * 获取物件名称，名称统一存放为小写形式，便于命令参数匹配。
     *
     * @return 物件名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物件描述。
     *
     * @return 物件描述文本
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物件重量。
     *
     * @return 重量，单位千克
     */
    public double getWeight()
    {
        return weight;
    }

    /**
     * 判断该物件是否为魔法物件。
     *
     * @return 是魔法物件返回 {@code true}，否则返回 {@code false}
     */
    public boolean isMagic()
    {
        return magic;
    }

    /**
     * 生成用于终端展示的物件信息，形如 “map (0.2 kg): a campus map”。
     *
     * @return 单行物件信息
     */
    public String getInfo()
    {
        return String.format(Locale.US, "%s (%.1f kg): %s", name, weight, description);
    }

    /**
     * 返回物件名称，便于在集合中以字符串形式展示。
     *
     * @return 物件名称
     */
    @Override
    public String toString()
    {
        return name;
    }
}
