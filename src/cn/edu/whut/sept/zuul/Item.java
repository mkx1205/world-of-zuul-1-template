package cn.edu.whut.sept.zuul;

/**
 * 表示游戏中的一个物品，保存名称、描述和重量。
 * 重量统一使用克作为单位。
 */
public class Item
{
    private final String name;
    private final String description;
    private final int weight;

    /**
     * 创建物品。
     *
     * @param name 物品名称，用于命令中的识别
     * @param description 物品描述
     * @param weight 重量，单位为克，不能为负数
     * @throws IllegalArgumentException 重量为负数时
     */
    public Item(String name, String description, int weight)
    {
        if (weight < 0) {
            throw new IllegalArgumentException("物品重量不能为负数");
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 返回物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物品描述。
     *
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物品重量。
     *
     * @return 重量，单位为克
     */
    public int getWeight()
    {
        return weight;
    }
}