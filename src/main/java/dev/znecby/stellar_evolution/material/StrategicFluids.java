package dev.znecby.stellar_evolution.material;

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
 * 战略元素线的流体：磷酸 / 王水（铂系处理）、聚苯并咪唑（PBI 航天聚合物）、熔融 BSCCO 与熔融锝钢（电弧炉熔融）。
 *
 * <p>照 {@code ChipFluids} 口径：不落地（只注册 {@code FluidType + Source + Flowing}，无方块），
 * 每条流体各配一只桶；贴图由 {@code docs/tools/gen_strategic_materials.ps1} 走 {@code lib_water_fluid.ps1} 生成。
 */
public final class StrategicFluids {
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

    /** 磷酸：磷酸盐 + 硫酸 + 水制得，用于铂系矿泥活化除杂。 */
    public static final Entry PHOSPHORIC_ACID = entry("phosphoric_acid", 1700, 300, 300);
    /** 王水：硝酸 250 + 盐酸 750 配得，用于活化铂系矿泥分组。 */
    public static final Entry AQUA_REGIA = entry("aqua_regia", 1500, 100, 300);
    /** 聚苯并咪唑（PBI）：航天级高温聚合物，高级贴片封装与航天结构用。 */
    public static final Entry POLYBENZIMIDAZOLE = entry("polybenzimidazole", 1300, 2000, 400);
    /** 熔融 BSCCO：铋/锶/钙/铜粉 + 氧气在电弧炉熔融模式烧成的超导陶瓷熔体（144 mB = 1 锭）。 */
    public static final Entry MOLTEN_BSCCO = entry("molten_bscco", 4200, 6000, 1500);
    /** 熔融锝钢：锝-99 + 钢锭 / 不锈钢锭在电弧炉熔融模式熔成的耐蚀合金熔体（陶瓷板催化铸锭）。 */
    public static final Entry MOLTEN_TECHNETIUM_STEEL = entry("molten_technetium_steel", 7800, 5000, 1600);

    /** 全部流体（客户端登记外观时按这个顺序走）。 */
    public static final List<Entry> ALL = List.of(
            PHOSPHORIC_ACID, AQUA_REGIA, POLYBENZIMIDAZOLE, MOLTEN_BSCCO, MOLTEN_TECHNETIUM_STEEL);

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

    private StrategicFluids() {}
}
