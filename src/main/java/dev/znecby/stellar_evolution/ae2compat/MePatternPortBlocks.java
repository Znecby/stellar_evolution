package dev.znecby.stellar_evolution.ae2compat;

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
 * <strong>ME 样板端口</strong>的注册表。
 *
 * <p>端口本身不依赖 AE2：它只暴露标准物品能力，AE2 是否存在由方块实体运行时判断。
 * 这样无 AE2 的整合包也不会因为注册/类加载而报错，只是端口不工作。
 */
public final class MePatternPortBlocks {
    public static final String PORT_ID = "me_pattern_port";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StellarEvolution.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarEvolution.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, StellarEvolution.MOD_ID);

    public static final DeferredBlock<MePatternPortBlock> ME_PATTERN_PORT =
            BLOCKS.register(PORT_ID, () -> new MePatternPortBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .forceSolidOn()
                    .setId(ResourceKey.create(Registries.BLOCK, StellarEvolution.id(PORT_ID)))));

    public static final DeferredItem<BlockItem> ME_PATTERN_PORT_ITEM =
            ITEMS.register(PORT_ID, key -> new BlockItem(ME_PATTERN_PORT.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, key))
                    .useBlockDescriptionPrefix()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MePatternPortBlockEntity>> PORT_ENTITY =
            BLOCK_ENTITIES.register(PORT_ID, () -> new BlockEntityType<>(MePatternPortBlockEntity::new,
                    ME_PATTERN_PORT.get()));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        bus.addListener(MePatternPortBlocks::onRegisterCapabilities);
    }

    /** 端口对样板供应器只暴露「输入缓冲」句柄：可插、不可抽。 */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, PORT_ENTITY.get(),
                (port, side) -> port.externalInputHandler());
    }

    private MePatternPortBlocks() {}
}
