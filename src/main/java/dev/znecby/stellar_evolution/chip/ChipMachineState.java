package dev.znecby.stellar_evolution.chip;

/**
 * 四台工艺机共用的运行状态（Jade 用；{@link #ordinal()} 写进服务端 → 客户端 NBT）。
 * <p>顺序改动即改动协议，后续只在末尾追加。
 */
public enum ChipMachineState {
    /** 顶部没有物品容器（或顶部储罐）。 */
    NO_CONTAINER,
    /** 底部没有储罐。 */
    NO_TANK,
    /** 切割机两侧刀具没有装齐。 */
    NO_TOOL,
    /** 蚀刻仪中心掩膜槽为空。 */
    NO_MASK,
    /** 电弧炉没有安装任何电极。 */
    NO_ELECTRODE,
    /** 配方所需流体不足 / 流体种类不对。 */
    NO_FLUID,
    /** 没有可开工的原料 / 产物放不下。 */
    WAITING,
    /** 有原料但网络热流率不足（未热压 / 超载 / 未达到电极 HP 需求）。 */
    NO_HEAT,
    /** 电弧炉温度低于配方要求温度。 */
    TEMP_LOW,
    /** 正在加工。 */
    WORKING
}
