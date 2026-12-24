package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.StellarEvolution;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 芯片线专属物品：电极（钨 / 稀土合金；石墨电极复用现有 {@code graphite_electrode}）、
 * 掩膜（标准 / 高分 / 多层）与刀具（钢 / 硬质合金 / 稀土合金）。
 */
public final class ChipItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarEvolution.MOD_ID);

    public static final DeferredItem<ElectrodeItem> TUNGSTEN_ELECTRODE = ITEMS.register(
            "tungsten_electrode", key -> new ElectrodeItem(baseProps(key), ArcFurnaceElectrodes.TUNGSTEN));
    public static final DeferredItem<ElectrodeItem> RARE_EARTH_ALLOY_ELECTRODE = ITEMS.register(
            "rare_earth_alloy_electrode",
            key -> new ElectrodeItem(baseProps(key), ArcFurnaceElectrodes.RARE_EARTH));

    public static final DeferredItem<EtchMaskItem> STANDARD_MASK = ITEMS.register(
            "standard_mask", key -> new EtchMaskItem(baseProps(key), 1));
    public static final DeferredItem<EtchMaskItem> HIGH_RESOLUTION_MASK = ITEMS.register(
            "high_resolution_mask", key -> new EtchMaskItem(baseProps(key), 2));
    public static final DeferredItem<EtchMaskItem> MULTILAYER_MASK = ITEMS.register(
            "multilayer_mask", key -> new EtchMaskItem(baseProps(key), 3));

    public static final DeferredItem<CuttingToolItem> STEEL_CUTTING_TOOL = ITEMS.register(
            "steel_cutting_tool", key -> new CuttingToolItem(baseProps(key), 1));
    public static final DeferredItem<CuttingToolItem> CARBIDE_CUTTING_TOOL = ITEMS.register(
            "carbide_cutting_tool", key -> new CuttingToolItem(baseProps(key), 2));
    public static final DeferredItem<CuttingToolItem> RARE_EARTH_ALLOY_CUTTING_TOOL = ITEMS.register(
            "rare_earth_alloy_cutting_tool", key -> new CuttingToolItem(baseProps(key), 3));

    public static final List<DeferredItem<? extends Item>> ALL = List.of(
            TUNGSTEN_ELECTRODE, RARE_EARTH_ALLOY_ELECTRODE,
            STANDARD_MASK, HIGH_RESOLUTION_MASK, MULTILAYER_MASK,
            STEEL_CUTTING_TOOL, CARBIDE_CUTTING_TOOL, RARE_EARTH_ALLOY_CUTTING_TOOL);

    private static Item.Properties baseProps(net.minecraft.resources.Identifier id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private ChipItems() {}
}
