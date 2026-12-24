package dev.znecby.stellar_evolution.chip;

import net.minecraft.world.item.Item;

/** 蚀刻仪掩膜物品：tier 1 标准 / 2 高分 / 3 多层（后续配方可按 tier 或物品 id 限定）。 */
public class EtchMaskItem extends Item {
    private final int tier;

    public EtchMaskItem(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    public int tier() {
        return tier;
    }
}
