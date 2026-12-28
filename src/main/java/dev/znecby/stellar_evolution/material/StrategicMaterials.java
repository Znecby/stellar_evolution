package dev.znecby.stellar_evolution.material;

import dev.znecby.stellar_evolution.StellarEvolution;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 战略元素线（2026-12-27）：铂系金属（Pt / Pd / Ru / Rh / Ir / Os）、铋 / 锶 / 镧、钽、钶钽铁矿与 PBI 单体。
 *
 * <p>贴图 / 模型 / items 定义由 {@code docs/tools/gen_strategic_materials.ps1} 生成（普通模板上色）。
 */
public final class StrategicMaterials {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarEvolution.MOD_ID);

    // ---- 铂系：独居石精矿浸出渣 → 矿泥 → 活化 → 三组富集精矿粉 → 6 种元素粉（离心机拆分）
    /** 铂系矿泥：独居石精矿浸出渣副产（基础 1 + 概率额外 1）。 */
    public static final DeferredItem<Item> PGM_SLUDGE = register("pgm_sludge");
    /** 活化铂系矿泥：矿泥 + 磷酸除杂后的中间体。 */
    public static final DeferredItem<Item> ACTIVATED_PGM_SLUDGE = register("activated_pgm_sludge");
    /** 富铂钯精矿粉：活化矿泥 + 王水分组产物之一。 */
    public static final DeferredItem<Item> PT_PD_CONCENTRATE = register("pt_pd_concentrate");
    /** 富钌铑精矿粉。 */
    public static final DeferredItem<Item> RU_RH_CONCENTRATE = register("ru_rh_concentrate");
    /** 富铱锇精矿粉。 */
    public static final DeferredItem<Item> IR_OS_CONCENTRATE = register("ir_os_concentrate");
    public static final DeferredItem<Item> PLATINUM_DUST = register("platinum_dust");
    public static final DeferredItem<Item> PALLADIUM_DUST = register("palladium_dust");
    public static final DeferredItem<Item> RUTHENIUM_DUST = register("ruthenium_dust");
    public static final DeferredItem<Item> RHODIUM_DUST = register("rhodium_dust");
    public static final DeferredItem<Item> IRIDIUM_DUST = register("iridium_dust");
    public static final DeferredItem<Item> OSMIUM_DUST = register("osmium_dust");

    // ---- 铋 / 锶 / 镧 / 钽
    /** 铋粉：铅精砂浸出副产。 */
    public static final DeferredItem<Item> BISMUTH_DUST = register("bismuth_dust");
    /** 锶粉：独居石精矿浸出渣概率副产。 */
    public static final DeferredItem<Item> STRONTIUM_DUST = register("strontium_dust");
    /** 镧粉：独居石稀土分离产出（当前无下游，预留）。 */
    public static final DeferredItem<Item> LANTHANUM_DUST = register("lanthanum_dust");
    /** 钽粉：钶钽铁矿精矿浸出产出。 */
    public static final DeferredItem<Item> TANTALUM_DUST = register("tantalum_dust");

    // ---- 铂 / 钯 / 钽：粉在电弧炉熔铸成锭（1:1）→ 锭经轧机 / 压模机成型；锭可拆为 9 粒、9 粒合回 1 锭
    /** 铂锭：铂粉在电弧炉 1,800℃ 熔铸而成。 */
    public static final DeferredItem<Item> PLATINUM_INGOT = register("platinum_ingot");
    public static final DeferredItem<Item> PLATINUM_NUGGET = register("platinum_nugget");
    /** 铂线：铂锭经轧机轧制（×8），高级贴片电阻增产配方用。 */
    public static final DeferredItem<Item> PLATINUM_WIRE = register("platinum_wire");
    /** 钯锭：钯粉在电弧炉 1,800℃ 熔铸而成。 */
    public static final DeferredItem<Item> PALLADIUM_INGOT = register("palladium_ingot");
    public static final DeferredItem<Item> PALLADIUM_NUGGET = register("palladium_nugget");
    /** 钯线：钯锭经轧机轧制（×8），高级贴片电感 / 晶体管增产与内存芯片配方用。 */
    public static final DeferredItem<Item> PALLADIUM_WIRE = register("palladium_wire");
    /** 钽锭：钽粉在电弧炉 2,200℃ 熔铸而成。 */
    public static final DeferredItem<Item> TANTALUM_INGOT = register("tantalum_ingot");
    public static final DeferredItem<Item> TANTALUM_NUGGET = register("tantalum_nugget");
    /** 钽板：钽锭经压模机（板模具）压成，高级贴片电容增产配方用。 */
    public static final DeferredItem<Item> TANTALUM_PLATE = register("tantalum_plate");

    // ---- 钶钽铁矿线
    public static final DeferredItem<Item> RAW_COLTAN = register("raw_coltan");
    public static final DeferredItem<Item> COLTAN_SAND = register("coltan_sand");
    public static final DeferredItem<Item> COLTAN_CONCENTRATE = register("coltan_concentrate");

    // ---- PBI（聚苯并咪唑）三步链的抽象中间单体
    /** 芳香二胺单体：硝基苯加氢制得。 */
    public static final DeferredItem<Item> AROMATIC_DIAMINE_MONOMER = register("aromatic_diamine_monomer");
    /** 芳香二酯单体：苯 / 甲醇 / 氧气缩合制得。 */
    public static final DeferredItem<Item> AROMATIC_DIESTER_MONOMER = register("aromatic_diester_monomer");

    /** 全部物品（生成脚本 / 创造页按这个顺序走）。 */
    public static final List<DeferredItem<Item>> ALL = List.of(
            PGM_SLUDGE, ACTIVATED_PGM_SLUDGE,
            PT_PD_CONCENTRATE, RU_RH_CONCENTRATE, IR_OS_CONCENTRATE,
            PLATINUM_DUST, PALLADIUM_DUST, RUTHENIUM_DUST, RHODIUM_DUST, IRIDIUM_DUST, OSMIUM_DUST,
            BISMUTH_DUST, STRONTIUM_DUST, LANTHANUM_DUST,
            TANTALUM_DUST,
            PLATINUM_INGOT, PLATINUM_NUGGET, PLATINUM_WIRE,
            PALLADIUM_INGOT, PALLADIUM_NUGGET, PALLADIUM_WIRE,
            TANTALUM_INGOT, TANTALUM_NUGGET, TANTALUM_PLATE,
            RAW_COLTAN, COLTAN_SAND, COLTAN_CONCENTRATE,
            AROMATIC_DIAMINE_MONOMER, AROMATIC_DIESTER_MONOMER);

    private static DeferredItem<Item> register(String name) {
        return ITEMS.register(name, key -> new Item(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, key))));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private StrategicMaterials() {}
}
