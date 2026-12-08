package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 房间类，表示迷宫中的一个场景。
 *
 * <p>房间包含三部分状态：文字描述、出口方向与相邻房间的映射、房间内存放的物件列表。
 * 出口使用 {@link LinkedHashMap} 保存，使“Exits:”的输出顺序与代码中设置出口的顺序一致，
 * 保证同一局游戏的输出稳定可复现。</p>
 *
 * <p>房间内的物件数量不限，物件可以按名称查找与移除，移除动作由 {@link Player} 与
 * {@code take} 命令协作完成。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @version  2.0
 */
public class Room
{
    private final String description;
    private final Map<String, Room> exits;
    private final List<Item> items;

    /**
     * 创建一个没有出口、没有物件的房间。
     *
     * @param description 房间的场景描述，例如 “in a lecture theater”
     */
    public Room(String description)
    {
        this.description = description;
        exits = new LinkedHashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 设置房间在指定方向上的出口。
     *
     * @param direction 方向关键字，例如 “east”
     * @param neighbor 该方向上的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 房间描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包含场景描述、出口列表与物件列表。
     *
     * @return 多行描述文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
    }

    /**
     * 拼接房间出口信息。
     *
     * @return 形如 “Exits: north east” 的一行文本
     */
    public String getExitString()
    {
        StringBuilder returnString = new StringBuilder("Exits:");
        for (String exit : exits.keySet()) {
            returnString.append(' ').append(exit);
        }
        return returnString.toString();
    }

    /**
     * 按方向查找相邻房间。
     *
     * @param direction 方向关键字
     * @return 该方向的相邻房间；该方向没有出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 获取房间的全部出口方向，返回集合不可修改。
     *
     * @return 出口方向集合
     */
    public java.util.Set<String> getExitDirections()
    {
        return Collections.unmodifiableSet(exits.keySet());
    }

    /**
     * 向房间中放入一件物件。
     *
     * @param item 待放入的物件
     */
    public void addItem(Item item)
    {
        if (item != null) {
            items.add(item);
        }
    }

    /**
     * 按名称移除房间中的物件。
     *
     * @param name 物件名称，忽略大小写
     * @return 被移除的物件；房间中没有该物件时返回 {@code null}
     */
    public Item removeItem(String name)
    {
        Item item = findItem(name);
        if (item != null) {
            items.remove(item);
        }
        return item;
    }

    /**
     * 按名称查找房间中的物件。
     *
     * @param name 物件名称，忽略大小写
     * @return 找到的物件；不存在时返回 {@code null}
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
     * 判断房间中是否存在指定名称的物件。
     *
     * @param name 物件名称
     * @return 存在返回 {@code true}
     */
    public boolean hasItem(String name)
    {
        return findItem(name) != null;
    }

    /**
     * 获取房间内的全部物件，返回列表不可修改。
     *
     * @return 物件列表
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    /**
     * 拼接房间内物件的信息。
     *
     * @return 形如 “Items: map, stone” 的一行文本；没有物件时为 “Items: none”
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: none";
        }
        StringBuilder builder = new StringBuilder("Items:");
        for (Item item : items) {
            builder.append(' ').append(item.getName());
        }
        return builder.toString();
    }

    /**
     * 计算房间内所有物件的总重量。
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
}
