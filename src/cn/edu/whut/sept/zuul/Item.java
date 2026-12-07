package cn.edu.whut.sept.zuul;

/** 保存物品名称、描述和克数。 */
public final class Item
{
    /** 保存名称。 */
    private final String name;
    /** 保存描述文本。 */
    private final String description;
    /** 保存物品克数。 */
    private final int weight;

    /**
     * 创建物品。
     * @param name 非空白的物品名称
     * @param description 非空白的物品描述
     * @param weight 非负重量，单位为克
     * @throws IllegalArgumentException 名称或描述为空，或重量为负数时抛出
     */
    public Item(String name, String description, int weight)
    {
        if (name == null || name.trim().isEmpty()
                || description == null || description.trim().isEmpty() || weight < 0) {
            throw new IllegalArgumentException("Item requires a name, description and non-negative weight");
        }
        this.name = name.trim();
        this.description = description.trim();
        this.weight = weight;
    }

    /**
     * 返回名称。
     * @return 物品名称
     */
    public String getName() { return name; }

    /**
     * 返回物品描述。
     * @return 描述文本
     */
    public String getDescription() { return description; }

    /**
     * 返回物品克数。
     * @return 重量，单位为克
     */
    public int getWeight() { return weight; }

    /**
     * 生成物品名称、描述和重量信息。
     * @return 包含名称、描述及克数的文本
     */
    public String getLongDescription()
    {
        return name + ": " + description + " (" + weight + " g)";
    }
}
