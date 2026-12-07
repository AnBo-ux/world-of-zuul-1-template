package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/** 保存房间描述和出口。 */
public class Room
{
    /** 保存描述文本。 */
    private String description;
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
     * @return 以换行符分隔的位置描述与出口信息
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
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
     * 返回指定方向连接的房间。
     * @param direction 要查找的出口方向
     * @return 相邻房间，没有对应出口时返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


