package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.HashMap;

/** 保存房间描述和出口。 */
public class Room
{
    /** 保存描述文本。 */
    private String description;
    /** 保存按放入顺序排列的物品。 */
    private final List<Item> items = new ArrayList<>();
    /** 保存方向对应的出口房间。 */
    private HashMap<String, Room> exits;

    /**
     * 创建房间。
     * @param description 房间的简短描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置指定方向连接的房间。
     * @param direction 出口方向，例如 east
     * @param neighbor 该出口连接的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间描述。
     * @return 房间描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 生成房间和物品的显示信息。
     * @return 以换行符分隔的位置描述、出口与物品信息
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
    }

    /**
     * 向房间添加物品。
     * @param item 要添加的物品，不能为 null
     * @throws NullPointerException 物品为 null 时抛出
     */
    public void addItem(Item item)
    {
        items.add(Objects.requireNonNull(item, "item"));
    }

    /**
     * 返回物品列表的只读副本。
     * @return 按放入顺序排列的物品快照
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    /**
     * 查找第一件同名物品。
     * @param name 物品名称，区分大小写
     * @return 找到的物品，未找到时返回 null
     */
    public Item findItem(String name)
    {
        for (Item item : items) {
            if (item.getName().equals(name)) { return item; }
        }
        return null;
    }

    /**
     * 移除指定物品对象。
     * @param item 要移除的物品
     * @return 找到并移除时返回 true，否则返回 false
     */
    public boolean removeItem(Item item)
    {
        return items.remove(item);
    }

    /**
     * 累加房间物品的总重量。
     * @return 总重量，单位为克
     */
    public long getTotalWeight()
    {
        long total = 0;
        for (Item item : items) { total += item.getWeight(); }
        return total;
    }

    /**
     * 生成房间物品列表。
     * @return 物品列表文本
     */
    private String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: none";
        }
        StringBuilder text = new StringBuilder("Items:");
        for (Item item : items) {
            text.append("\n  ").append(item.getLongDescription());
        }
        return text.toString();
    }

    /**
     * 列出房间出口方向。
     * @return 以 Exits: 开头的出口描述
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
     * 返回进入后的实际房间。
     * @return 非 null 的实际到达房间
     */
    public Room getArrivalRoom()
    {
        return this;
    }

    /**
     * 返回指定方向连接的房间。
     * @param direction 要查找的出口方向
     * @return 相邻房间，没有对应出口时返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


