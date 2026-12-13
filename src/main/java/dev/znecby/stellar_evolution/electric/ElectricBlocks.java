package dev.znecby.stellar_evolution.electric;

import dev.znecby.stellar_evolution.StellarEvolution;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * FE 双向桥接的注册表：<strong>温差模块</strong>（热 → FE）与<strong>电热模块</strong>（FE → 热）。
 *
 * <p>两者都是单方块、带水平朝向，造型照材料加工机械口径（{@code machine.MachineBlocks}）；
 * 能量侧统一走 NeoForge 新传输 API 的 {@code Capabilities.Energy.BLOCK}（{@code EnergyHandler}），
 * 所有面都可进 / 可抽，不额外做面配置。
 */
public final class ElectricBlocks {
    public static final String THERMOELECTRIC_NAME = "thermoelectric_module";
    public static final String ELECTRIC_HEATER_NAME = "electric_heater";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StellarEvolution.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarEvolution.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, StellarEvolution.MOD_ID);

    /** 单方块机器的公共属性：与材料加工机械同档（金属、需正确工具、非整方块造型）。 */
    private static BlockBehaviour.Properties properties(String name) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.5F, 6.0F)
                .requiresCorrectToolForDrops()
                .noOcclusion()
                .forceSolidOn()
                .setId(ResourceKey.create(Registries.BLOCK, StellarEvolution.id(name)));
    }

    public static final DeferredBlock<ThermoelectricBlock> THERMOELECTRIC_MODULE =
            BLOCKS.register(THERMOELECTRIC_NAME, () -> new ThermoelectricBlock(properties(THERMOELECTRIC_NAME)));

    public static final DeferredBlock<ElectricHeaterBlock> ELECTRIC_HEATER =
            BLOCKS.register(ELECTRIC_HEATER_NAME, () -> new ElectricHeaterBlock(properties(ELECTRIC_HEATER_NAME)));

    public static final DeferredItem<BlockItem> THERMOELECTRIC_MODULE_ITEM =
            ITEMS.register(THERMOELECTRIC_NAME, key -> new BlockItem(THERMOELECTRIC_MODULE.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(Registries.ITEM, key))
                            .useBlockDescriptionPrefix()));

    public static final DeferredItem<BlockItem> ELECTRIC_HEATER_ITEM =
            ITEMS.register(ELECTRIC_HEATER_NAME, key -> new BlockItem(ELECTRIC_HEATER.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(Registries.ITEM, key))
                            .useBlockDescriptionPrefix()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThermoelectricBlockEntity>>
            THERMOELECTRIC_ENTITY = BLOCK_ENTITIES.register(THERMOELECTRIC_NAME,
                    () -> new BlockEntityType<>(ThermoelectricBlockEntity::new, THERMOELECTRIC_MODULE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricHeaterBlockEntity>>
            ELECTRIC_HEATER_ENTITY = BLOCK_ENTITIES.register(ELECTRIC_HEATER_NAME,
                    () -> new BlockEntityType<>(ElectricHeaterBlockEntity::new, ELECTRIC_HEATER.get()));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        bus.addListener(ElectricBlocks::onRegisterCapabilities);
    }

    /** FE 能力：温差模块只能抽、电热模块只能进（句柄内部已限定方向含义，所有面同一份）。 */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, THERMOELECTRIC_ENTITY.get(),
                (module, side) -> module.energyHandler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ELECTRIC_HEATER_ENTITY.get(),
                (heater, side) -> heater.energyHandler());
    }

    private ElectricBlocks() {}
}
