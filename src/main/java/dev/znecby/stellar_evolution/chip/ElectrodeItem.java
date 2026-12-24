package dev.znecby.stellar_evolution.chip;

import net.minecraft.world.item.Item;

/** 电弧炉电极物品：携带温度上限 / 升温速率 / HP 需求属性。 */
public class ElectrodeItem extends Item {
    private final ArcFurnaceElectrodes.Spec spec;

    public ElectrodeItem(Properties properties, ArcFurnaceElectrodes.Spec spec) {
        super(properties);
        this.spec = spec;
    }

    public ArcFurnaceElectrodes.Spec spec() {
        return spec;
    }
}
