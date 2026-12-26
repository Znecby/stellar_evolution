package dev.znecby.stellar_evolution.hep;

import dev.znecby.stellar_evolution.StellarEvolution;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 高能物理线专属材料（2026-12-26）：BSCCO 合金（铋锶钙铜氧高温超导体）与陶瓷链（陶瓷粉 / 生坯板 / 陶瓷板）。
 *
 * <p>均走项目「普通材料模板上色」（浅色灰度模板 + 基色），贴图 / 模型 / items 定义由
 * {@code docs/tools/gen_hep_materials.ps1} 生成：
 * <ul>
 *   <li>BSCCO 合金：粉 / 锭 / 板 / 杆 / 线 / 齿轮（青蓝色）；</li>
 *   <li>陶瓷链：陶瓷粉（氧化铝 + 石英 / 镁烧结助剂）→ 陶瓷生坯板（压模机压坯）→ 陶瓷板（电弧炉烧结，暖白陶瓷色）。</li>
 * </ul>
 */
public final class HepMaterials {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarEvolution.MOD_ID);

    /** BSCCO 合金粉：高能物理线原料（暂未接产出配方）。 */
    public static final DeferredItem<Item> BSCCO_DUST = register("bscco_dust");
    /** BSCCO 合金锭：BSCCO 合金粉在电弧炉烧结。 */
    public static final DeferredItem<Item> BSCCO_INGOT = register("bscco_ingot");
    public static final DeferredItem<Item> BSCCO_PLATE = register("bscco_plate");
    public static final DeferredItem<Item> BSCCO_ROD = register("bscco_rod");
    public static final DeferredItem<Item> BSCCO_WIRE = register("bscco_wire");
    public static final DeferredItem<Item> BSCCO_GEAR = register("bscco_gear");

    /** 陶瓷粉：氧化铝 + 石英粉 + 镁粉在热室混料造粒的中间产物。 */
    public static final DeferredItem<Item> CERAMIC_POWDER = register("ceramic_powder");
    /** 陶瓷生坯板：陶瓷粉在压模机（板模具）干压成型，尚未烧结。 */
    public static final DeferredItem<Item> CERAMIC_GREEN_PLATE = register("ceramic_green_plate");
    /** 陶瓷板：陶瓷生坯板在电弧炉高温烧结后的耐高温绝缘陶瓷基板。 */
    public static final DeferredItem<Item> CERAMIC_PLATE = register("ceramic_plate");

    /** BSCCO 合金全部形态（创造页「合金材料」按这个顺序走）。 */
    public static final List<DeferredItem<Item>> BSCCO = List.of(
            BSCCO_DUST, BSCCO_INGOT, BSCCO_PLATE, BSCCO_ROD, BSCCO_WIRE, BSCCO_GEAR);

    /** 陶瓷链（创造页「基础材料」按 粉 → 生坯板 → 陶瓷板 顺序走）。 */
    public static final List<DeferredItem<Item>> CERAMICS = List.of(
            CERAMIC_POWDER, CERAMIC_GREEN_PLATE, CERAMIC_PLATE);

    /** 全部物品（生成脚本 / 创造页对齐用）。 */
    public static final List<DeferredItem<Item>> ALL = List.of(
            BSCCO_DUST, BSCCO_INGOT, BSCCO_PLATE, BSCCO_ROD, BSCCO_WIRE, BSCCO_GEAR,
            CERAMIC_POWDER, CERAMIC_GREEN_PLATE, CERAMIC_PLATE);

    private static DeferredItem<Item> register(String name) {
        return ITEMS.register(name, key -> new Item(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, key))));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private HepMaterials() {}
}
