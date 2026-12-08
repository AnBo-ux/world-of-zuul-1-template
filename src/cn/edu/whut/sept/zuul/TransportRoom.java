package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** 选择普通房间作为随机传送落点。 */
public final class TransportRoom extends Room
{
    /** 复制并保存可选落点。 */
    private final List<Room> destinations;
    /** 选择随机落点。 */
    private final Random random;

    /**
     * 创建传送房间。
     * @param description 房间描述
     * @param destinations 非空的普通房间列表，不允许 null 或传送房间
     * @param random 非 null 的随机源
     * @throws NullPointerException 列表或随机源为 null 时抛出
     * @throws IllegalArgumentException 列表为空或包含非法落点时抛出
     */
    public TransportRoom(String description, List<Room> destinations, Random random)
    {
        super(description);
        this.random = Objects.requireNonNull(random, "random");
        this.destinations = new ArrayList<>(Objects.requireNonNull(destinations, "destinations"));
        if (this.destinations.isEmpty()) {
            throw new IllegalArgumentException("Transport room needs a destination");
        }
        for (Room room : this.destinations) {
            if (room == null || room instanceof TransportRoom) {
                throw new IllegalArgumentException("Transport destinations must be ordinary rooms");
            }
        }
    }

    /**
     * 返回进入后的实际房间。
     * @return 目的地列表中的房间对象，保留物品和出口状态
     */
    @Override
    public Room getArrivalRoom()
    {
        return destinations.get(random.nextInt(destinations.size()));
    }
}
