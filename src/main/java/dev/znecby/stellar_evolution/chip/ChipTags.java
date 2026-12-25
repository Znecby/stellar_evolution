package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.StellarEvolution;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** 芯片工艺机专属物品标签（电极 / 掩膜 / 刀具）。 */
public final class ChipTags {
    /** 电弧炉电极：石墨 / 钨 / 稀土合金电极。 */
    public static final TagKey<Item> ARC_ELECTRODES =
            TagKey.create(Registries.ITEM, StellarEvolution.id("arc_electrodes"));
    /** 蚀刻仪掩膜：16 种染色玻璃板（{@code minecraft:*_stained_glass_pane}）。 */
    public static final TagKey<Item> ETCH_MASKS =
            TagKey.create(Registries.ITEM, StellarEvolution.id("etch_masks"));
    /** 切割机刀具：钢 / 硬质合金 / 稀土合金刀具。 */
    public static final TagKey<Item> CUTTING_TOOLS =
            TagKey.create(Registries.ITEM, StellarEvolution.id("cutting_tools"));

    private ChipTags() {}
}
