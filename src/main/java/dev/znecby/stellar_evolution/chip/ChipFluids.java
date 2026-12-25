package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.StellarEvolution;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 芯片线的<strong>流体</strong>：三档纯水（蒸馏水 / 去离子水 / 超纯水）与六种光刻化学品
 * （酚醛树脂、PGMEA、DNQ 感光剂、光刻胶、TMAH 显影液、异丙醇）。
 *
 * <p>照 {@code AirFluids} 口径：不落地（只注册 {@code FluidType + Source + Flowing}，无方块），
 * 每条流体各配一只桶；贴图由 {@code docs/tools/gen_chip_materials.ps1} 走 {@code lib_water_fluid.ps1} 生成。
 */
public final class ChipFluids {
    private static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, StellarEvolution.MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, StellarEvolution.MOD_ID);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(StellarEvolution.MOD_ID);

    /** 一条流体：名字 + 类型 + 源 + 流动 + 桶（五项同生共死）。 */
    public record Entry(String name,
                        DeferredHolder<FluidType, FluidType> type,
                        DeferredHolder<Fluid, BaseFlowingFluid.Source> source,
                        DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing,
                        DeferredItem<BucketItem> bucket) {}

    /** 蒸馏水：灭菌罐蒸馏原水的产物，去离子水的原料。 */
    public static final Entry DISTILLED_WATER = entry("distilled_water", 0, 10, 300);
    /** 去离子水：蒸馏水经离子交换树脂后的产物。 */
    public static final Entry DEIONIZED_WATER = entry("deionized_water", 0, 10, 300);
    /** 超纯水：去离子水经超滤抛光后的产物；切割机最高档冷却水。 */
    public static final Entry ULTRAPURE_WATER = entry("ultrapure_water", 0, 10, 300);
    /** 酚醛树脂：光刻胶成膜树脂（苯酚 + 甲醛缩聚）。 */
    public static final Entry PHENOL_RESIN = entry("phenol_resin", 1200, 400, 360);
    /** 丙二醇甲醚醋酸酯（PGMEA）：光刻胶溶剂。 */
    public static final Entry PGMEA = entry("pgmea", 900, 120, 300);
    /** 重氮萘醌感光剂（DNQ）：光刻胶感光组分。 */
    public static final Entry DNQ_SENSITIZER = entry("dnq_sensitizer", 1300, 300, 300);
    /** 光刻胶：晶圆图形化的主耗材。 */
    public static final Entry PHOTORESIST = entry("photoresist", 1100, 600, 300);
    /** 四甲基氢氧化铵显影液（TMAH）：N 型晶圆工序主耗材。 */
    public static final Entry TMAH_DEVELOPER = entry("tmah_developer", 1050, 20, 300);
    /** 异丙醇（IPA）：掺杂前漂洗 / 清洗。 */
    public static final Entry IPA = entry("ipa", 790, 30, 300);

    /** 全部流体（客户端登记外观时按这个顺序走）。 */
    public static final List<Entry> ALL = List.of(
            DISTILLED_WATER, DEIONIZED_WATER, ULTRAPURE_WATER,
            PHENOL_RESIN, PGMEA, DNQ_SENSITIZER, PHOTORESIST, TMAH_DEVELOPER, IPA);

    private static Entry entry(String name, int density, int viscosity, int temperature) {
        DeferredHolder<FluidType, FluidType> type = TYPES.register(name, () -> new FluidType(
                FluidType.Properties.create()
                        .density(density)
                        .viscosity(viscosity)
                        .temperature(temperature)
                        .canConvertToSource(false)
                        .canDrown(false)
                        .canPushEntity(false)
                        .supportsBoating(false)));
        BaseFlowingFluid.Properties[] properties = new BaseFlowingFluid.Properties[1];
        DeferredHolder<Fluid, BaseFlowingFluid.Source> source =
                FLUIDS.register(name, () -> new BaseFlowingFluid.Source(properties[0]));
        DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing =
                FLUIDS.register(name + "_flowing", () -> new BaseFlowingFluid.Flowing(properties[0]));
        DeferredItem<BucketItem> bucket = ITEMS.registerItem(name + "_bucket",
                props -> new BucketItem(source.get(),
                        props.craftRemainder(Items.BUCKET).stacksTo(1)));
        properties[0] = new BaseFlowingFluid.Properties(type, () -> source.get(), () -> flowing.get())
                .bucket(() -> bucket.get());
        return new Entry(name, type, source, flowing, bucket);
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
        ITEMS.register(bus);
    }

    private ChipFluids() {}
}
