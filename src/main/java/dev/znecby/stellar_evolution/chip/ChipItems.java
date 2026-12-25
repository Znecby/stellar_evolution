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
 * 芯片线专属物品：电极 / 刀具 / 硅材料 / 晶圆 / 裸片。
 *
 * <p>掩膜不再使用专属物品：蚀刻仪中心槽改放染色玻璃板（{@code minecraft:*_stained_glass_pane}）。
 * 刀具无等级：钢刀具耐久 {@value #STEEL_TOOL_DURABILITY}、硬质合金刀具
 * {@value #CARBIDE_TOOL_DURABILITY}，稀土合金刀具不注册耐久（永不损毁），全部堆叠 1。
 */
public final class ChipItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarEvolution.MOD_ID);

    /** 钢刀具耐久（每次完成一次切割扣 1 点）。 */
    public static final int STEEL_TOOL_DURABILITY = 128;
    /** 硬质合金刀具耐久。 */
    public static final int CARBIDE_TOOL_DURABILITY = 512;

    // ------------------------------------------------------------------ 电极（石墨电极复用现有 graphite_electrode）

    public static final DeferredItem<ElectrodeItem> TUNGSTEN_ELECTRODE = ITEMS.register(
            "tungsten_electrode", key -> new ElectrodeItem(
                    baseProps(key).durability(ArcFurnaceElectrodes.TUNGSTEN_DURABILITY).stacksTo(1),
                    ArcFurnaceElectrodes.TUNGSTEN));
    /** 稀土合金电极：不注册耐久（永不损毁），堆叠 1。 */
    public static final DeferredItem<ElectrodeItem> RARE_EARTH_ALLOY_ELECTRODE = ITEMS.register(
            "rare_earth_alloy_electrode",
            key -> new ElectrodeItem(baseProps(key).stacksTo(1), ArcFurnaceElectrodes.RARE_EARTH));

    // ------------------------------------------------------------------ 刀具（无等级，按耐久区分）

    public static final DeferredItem<CuttingToolItem> STEEL_CUTTING_TOOL = ITEMS.register(
            "steel_cutting_tool", key -> new CuttingToolItem(
                    baseProps(key).durability(STEEL_TOOL_DURABILITY).stacksTo(1)));
    public static final DeferredItem<CuttingToolItem> CARBIDE_CUTTING_TOOL = ITEMS.register(
            "carbide_cutting_tool", key -> new CuttingToolItem(
                    baseProps(key).durability(CARBIDE_TOOL_DURABILITY).stacksTo(1)));
    public static final DeferredItem<CuttingToolItem> RARE_EARTH_ALLOY_CUTTING_TOOL = ITEMS.register(
            "rare_earth_alloy_cutting_tool", key -> new CuttingToolItem(baseProps(key).stacksTo(1)));

    // ------------------------------------------------------------------ 硅材料 / 化学品

    /** 离子交换树脂：超纯水离子交换工序的催化剂（不消耗）。 */
    public static final DeferredItem<Item> ION_EXCHANGE_RESIN = ITEMS.register(
            "ion_exchange_resin", key -> new Item(baseProps(key)));
    /** 单晶硅锭：硅粉在电弧炉长时烧结的产物，可切硅板（超纯水标准最高 16 片）。 */
    public static final DeferredItem<Item> SINGLE_CRYSTAL_SILICON = ITEMS.register(
            "single_crystal_silicon", key -> new Item(baseProps(key)));
    /** 电子级硅锭：砷化镓掺杂硅粉在电弧炉长时烧结的产物，可切硅板（超纯水标准最高 32 片）。 */
    public static final DeferredItem<Item> ELECTRONIC_SILICON = ITEMS.register(
            "electronic_silicon", key -> new Item(baseProps(key)));
    /** 砷粉：红石冶金副产物，砷化镓掺杂硅粉的原料之一。 */
    public static final DeferredItem<Item> ARSENIC_DUST = ITEMS.register(
            "arsenic_dust", key -> new Item(baseProps(key)));
    /** 砷化镓掺杂硅粉：30 硅粉 + 1 镓粉 + 1 砷粉 在热室混合的产物。 */
    public static final DeferredItem<Item> GAAS_DOPED_SILICON_DUST = ITEMS.register(
            "gaas_doped_silicon_dust", key -> new Item(baseProps(key)));

    // ------------------------------------------------------------------ 硅板 / 晶圆 / 裸片

    /** 硅板（未掺杂）：切割硅锭所得。 */
    public static final DeferredItem<Item> SILICON_WAFER = ITEMS.register(
            "silicon_wafer", key -> new Item(baseProps(key)));
    /** P 型硅板（硼掺杂）。 */
    public static final DeferredItem<Item> P_TYPE_WAFER = ITEMS.register(
            "p_type_wafer", key -> new Item(baseProps(key)));
    /** N 型硅板（磷掺杂）。 */
    public static final DeferredItem<Item> N_TYPE_WAFER = ITEMS.register(
            "n_type_wafer", key -> new Item(baseProps(key)));

    // 六种蚀刻好的晶圆（GT 式英文简称）
    public static final DeferredItem<Item> ILC_WAFER = ITEMS.register("ilc_wafer", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> RAM_WAFER = ITEMS.register("ram_wafer", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> CPU_WAFER = ITEMS.register("cpu_wafer", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> NAND_WAFER = ITEMS.register("nand_wafer", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> NOR_WAFER = ITEMS.register("nor_wafer", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> SOC_WAFER = ITEMS.register("soc_wafer", key -> new Item(baseProps(key)));

    // 六种裸片（划片产物；ILC 裸片供现有芯片封装，其余预留）
    public static final DeferredItem<Item> ILC_DIE = ITEMS.register("ilc_die", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> RAM_DIE = ITEMS.register("ram_die", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> CPU_DIE = ITEMS.register("cpu_die", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> NAND_DIE = ITEMS.register("nand_die", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> NOR_DIE = ITEMS.register("nor_die", key -> new Item(baseProps(key)));
    public static final DeferredItem<Item> SOC_DIE = ITEMS.register("soc_die", key -> new Item(baseProps(key)));

    /** 基础材料页：硅材料与化学品。 */
    public static final List<DeferredItem<? extends Item>> BASE_MATERIALS = List.of(
            ION_EXCHANGE_RESIN, SINGLE_CRYSTAL_SILICON, ELECTRONIC_SILICON,
            ARSENIC_DUST, GAAS_DOPED_SILICON_DUST);

    /** 高级组件页：电极 / 刀具 / 硅板 / 晶圆 / 裸片。 */
    public static final List<DeferredItem<? extends Item>> ADVANCED = List.of(
            TUNGSTEN_ELECTRODE, RARE_EARTH_ALLOY_ELECTRODE,
            STEEL_CUTTING_TOOL, CARBIDE_CUTTING_TOOL, RARE_EARTH_ALLOY_CUTTING_TOOL,
            SILICON_WAFER, P_TYPE_WAFER, N_TYPE_WAFER,
            ILC_WAFER, RAM_WAFER, CPU_WAFER, NAND_WAFER, NOR_WAFER, SOC_WAFER,
            ILC_DIE, RAM_DIE, CPU_DIE, NAND_DIE, NOR_DIE, SOC_DIE);

    private static Item.Properties baseProps(net.minecraft.resources.Identifier id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private ChipItems() {}
}
