package dev.znecby.stellar_evolution.chip;

import net.minecraft.world.item.Item;

/** 切割机刀具物品：tier 1 钢 / 2 硬质合金 / 3 稀土合金（后续配方可按 tier 或物品 id 限定）。 */
public class CuttingToolItem extends Item {
    private final int tier;

    public CuttingToolItem(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    public int tier() {
        return tier;
    }
}
