package dev.znecby.stellar_evolution.chip;

import net.minecraft.world.item.Item;

/**
 * 切割机刀具物品（无等级，只按耐久区分材料）。
 *
 * <p>钢刀具耐久 {@value ChipItems#STEEL_TOOL_DURABILITY}、硬质合金刀具
 * {@value ChipItems#CARBIDE_TOOL_DURABILITY}，均为堆叠 1；稀土合金刀具不注册耐久（永不损毁）。
 * 每次完成一次切割，两把刀具各扣 1 点耐久。
 */
public class CuttingToolItem extends Item {
    public CuttingToolItem(Properties properties) {
        super(properties);
    }
}
