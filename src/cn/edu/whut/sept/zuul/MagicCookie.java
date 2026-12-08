package cn.edu.whut.sept.zuul;

/** 提供增加负重上限的零重量饼干。 */
public final class MagicCookie extends Item
{
    /** 指定饼干增加的负重克数。 */
    public static final int CAPACITY_BONUS = 1000;

    /** 创建魔法饼干。 */
    public MagicCookie()
    {
        super("cookie", "A magic cookie that adds 1000 g of carrying capacity", 0);
    }
}
