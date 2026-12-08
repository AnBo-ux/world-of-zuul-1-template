package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** 管理玩家位置、背包和负重。 */
public class Player
{
    /** 区分拾取成功、物品缺失和超重。 */
    public enum TakeResult {
        /** 表示拾取成功。 */
        TAKEN,
        /** 表示物品不存在。 */
        NOT_FOUND,
        /** 表示拾取后超重。 */
        TOO_HEAVY
    }

    /** 保存名称。 */
    private final String name;
    /** 保存玩家当前位置。 */
    private Room currentRoom;
    /** 限制背包总重量。 */
    private int maxWeight;
    /** 保存按拾取顺序排列的背包物品。 */
    private final List<Item> inventory = new ArrayList<>();

    /**
     * 创建玩家。
     * @param name 非空白的玩家姓名
     * @param startRoom 起始房间，不能为 null
     * @param maxWeight 非负负重上限，单位为克
     * @throws IllegalArgumentException 姓名为空白或上限为负数时抛出
     * @throws NullPointerException 起始房间为 null 时抛出
     */
    public Player(String name, Room startRoom, int maxWeight)
    {
        if (name == null || name.trim().isEmpty() || maxWeight < 0) {
            throw new IllegalArgumentException("Player requires a name and non-negative capacity");
        }
        this.name = name.trim();
        this.currentRoom = Objects.requireNonNull(startRoom, "startRoom");
        this.maxWeight = maxWeight;
    }

    /**
     * 返回名称。
     * @return 姓名
     */
    public String getName() { return name; }

    /**
     * 返回玩家当前位置。
     * @return 当前房间
     */
    public Room getCurrentRoom() { return currentRoom; }

    /**
     * 更新玩家当前位置。
     * @param room 目标房间，不能为 null
     * @throws NullPointerException 房间为 null 时抛出
     */
    public void setCurrentRoom(Room room)
    {
        currentRoom = Objects.requireNonNull(room, "room");
    }

    /**
     * 返回负重上限。
     * @return 负重上限，单位为克
     */
    public int getMaxWeight() { return maxWeight; }

    /**
     * 累加背包物品的总重量。
     * @return 总重量，单位为克
     */
    public long getCarriedWeight()
    {
        long total = 0;
        for (Item item : inventory) { total += item.getWeight(); }
        return total;
    }

    /**
     * 返回物品列表的只读副本。
     * @return 携带物品的只读快照
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(new ArrayList<>(inventory));
    }

    /**
     * 拾取指定物品并检查负重。
     * @param itemName 物品名称，null 或不存在的名称视为未找到
     * @return 拾取成功、未找到或超重
     */
    public TakeResult take(String itemName)
    {
        Item item = currentRoom.findItem(itemName);
        if (item == null) { return TakeResult.NOT_FOUND; }
        if (getCarriedWeight() + item.getWeight() > maxWeight) {
            return TakeResult.TOO_HEAVY;
        }
        currentRoom.removeItem(item);
        inventory.add(item);
        return TakeResult.TAKEN;
    }

    /**
     * 丢弃指定物品。
     * @param itemName 物品名称，区分大小写
     * @return 成功转移时为 true，未找到时为 false
     */
    public boolean drop(String itemName)
    {
        for (int i = 0; i < inventory.size(); i++) {
            Item item = inventory.get(i);
            if (item.getName().equals(itemName)) {
                currentRoom.addItem(item);
                inventory.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * 消耗一块魔法饼干并增加负重上限。
     * @return 成功食用时返回 true，未携带魔法饼干或容量将溢出时返回 false
     */
    public boolean eatCookie()
    {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i) instanceof MagicCookie) {
                // 检查容量溢出后再消耗饼干。
                if (maxWeight > Integer.MAX_VALUE - MagicCookie.CAPACITY_BONUS) {
                    return false;
                }
                maxWeight += MagicCookie.CAPACITY_BONUS;
                inventory.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * 将背包物品全部放回当前房间。
     * @return 本次丢弃的物品数量，空背包返回 0
     */
    public int dropAll()
    {
        int count = inventory.size();
        for (Item item : inventory) { currentRoom.addItem(item); }
        inventory.clear();
        return count;
    }
}
