package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Objects;

/**
 * 表示游戏地图中的一个房间，保存房间描述和通往相邻房间的出口。
 * 出口通过方向名称进行查询，每个方向最多对应一个相邻房间。
 */

public class Room
{
    /** 房间的位置或场景描述。 */
    private String description;

    /** 方向名称与相邻房间的映射。 */
    private HashMap<String, Room> exits;

    /** 当前房间内的物品。 */
    private final List<Item> items;

    /**
     * 创建一个尚未设置出口的房间。
     *
     * @param description 房间的位置或场景描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 设置指定方向的出口；如果该方向已有出口，则替换原来的连接。
     * 此操作只设置当前房间的出口，不会自动设置相邻房间的返回出口。
     *
     * @param direction 出口的方向名称，例如 "east"
     * @param neighbor 该出口通往的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 房间描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回包含房间描述、可用出口和物品列表的完整信息。
     *
     * @return 用于显示当前位置的多行文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n"
                + getExitString() + "\n"
                + getItemString();
    }

    /**
     * 根据已设置的出口生成列表，方向的排列顺序不作保证。
     *
     * @return 以 "Exits:" 开头的出口信息
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查询指定方向通往的相邻房间。
     *
     * @param direction 要查询的方向名称
     * @return 相邻房间；未设置该方向的出口时返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 向当前房间添加一个物品。
     *
     * @param item 待添加的物品，不能为 null
     * @throws IllegalArgumentException 物品为 null 时
     */
    public void addItem(Item item)
    {
        if (item == null) {
            throw new IllegalArgumentException("物品不能为 null");
        }
        items.add(item);
    }

    /**
     * 生成房间内的物品列表，包含名称、描述和重量。
     *
     * @return 物品信息；没有物品时返回空房间提示
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: none";
        }

        StringBuilder result = new StringBuilder("Items:");
        for (Item item : items) {
            result.append("\n- ")
                    .append(item.getName())
                    .append(": ")
                    .append(item.getDescription())
                    .append(" (")
                    .append(item.getWeight())
                    .append(" g)");
        }
        return result.toString();
    }

    /**
     * 按名称查询房间内第一个匹配的物品，不移除物品。
     *
     * @param name 要查询的物品名称
     * @return 匹配的物品；不存在时返回 null
     */
    public Item getItem(String name)
    {
        for (Item item : items) {
            if (Objects.equals(name, item.getName())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称移除房间内第一个匹配的物品。
     *
     * @param name 要移除的物品名称
     * @return 被移除的物品；不存在时返回 null
     */
    public Item removeItem(String name)
    {
        Iterator<Item> iterator = items.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (Objects.equals(name, item.getName())) {
                iterator.remove();
                return item;
            }
        }
        return null;
    }

    /**
     * 计算房间内物品的总重量。
     *
     * @return 总重量，单位为克
     */
    public long getTotalWeight()
    {
        long total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }
}


