package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * 表示游戏玩家，保存姓名、当前位置、背包和负重上限。
 */
public class Player
{
    /** 玩家姓名。 */
    private final String name;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 最大携带重量，单位为克。 */
    private final int maxWeight;

    /** 玩家携带的物品，不直接向外部暴露。 */
    private final List<Item> inventory = new ArrayList<>();

    /**
     * 创建玩家。
     *
     * @param name 玩家姓名
     * @param currentRoom 初始房间，不能为 null
     * @param maxWeight 负重上限，单位为克，不能为负数
     * @throws IllegalArgumentException 初始房间为 null 或上限为负数时
     */
    public Player(String name, Room currentRoom, int maxWeight)
    {
        if (currentRoom == null) {
            throw new IllegalArgumentException("玩家所在房间不能为 null");
        }
        if (maxWeight < 0) {
            throw new IllegalArgumentException("负重上限不能为负数");
        }
        this.name = name;
        this.currentRoom = currentRoom;
        this.maxWeight = maxWeight;
    }

    /**
     * 返回玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回玩家当前位置。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 更新玩家当前位置。
     *
     * @param room 新位置，不能为 null
     * @throws IllegalArgumentException 新位置为 null 时
     */
    public void setCurrentRoom(Room room)
    {
        if (room == null) {
            throw new IllegalArgumentException("玩家所在房间不能为 null");
        }
        currentRoom = room;
    }

    /**
     * 返回负重上限。
     *
     * @return 最大携带重量，单位为克
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 计算当前背包总重量。
     *
     * @return 总重量，单位为克
     */
    public int getCurrentWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 尝试将物品加入背包。
     * 超重或同一个物品对象已经在背包中时，背包保持不变。
     *
     * @param item 待加入的物品，不能为 null
     * @return 成功加入时返回 true，否则返回 false
     * @throws IllegalArgumentException 物品为 null 时
     */
    public boolean addItem(Item item)
    {
        if (item == null) {
            throw new IllegalArgumentException("物品不能为 null");
        }

        if (inventory.contains(item)) {
            return false;
        }

        if (item.getWeight() > maxWeight - getCurrentWeight()) {
            return false;
        }

        inventory.add(item);
        return true;
    }

    /**
     * 按名称移除背包中第一个匹配的物品。
     *
     * @param name 要移除的物品名称
     * @return 被移除的物品；没有匹配项时返回 null
     */
    public Item removeItem(String name)
    {
        Iterator<Item> iterator = inventory.iterator();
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
     * 生成背包物品列表和当前负重信息。
     *
     * @return 背包内容及当前重量、负重上限
     */
    public String getInventoryString()
    {
        StringBuilder result = new StringBuilder("Inventory:");

        if (inventory.isEmpty()) {
            result.append(" none");
        }
        else {
            for (Item item : inventory) {
                result.append("\n- ")
                        .append(item.getName())
                        .append(": ")
                        .append(item.getDescription())
                        .append(" (")
                        .append(item.getWeight())
                        .append(" g)");
            }
        }

        result.append("\nWeight: ")
                .append(getCurrentWeight())
                .append(" / ")
                .append(maxWeight)
                .append(" g");

        return result.toString();
    }
}