package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.machine.MachinePart;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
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
 * 芯片线四台单方块工艺机的注册表：电弧炉 / 切割机 / 蚀刻仪 / 装配机。
 * <p>沿用材料机的 2px 铜框单方块口径：非整方块造型、任意面贴铜管 / 铜块接入热压差、
 * 正上方容器 / 正下方储罐交互。
 */
public final class ChipBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StellarEvolution.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarEvolution.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, StellarEvolution.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, StellarEvolution.MOD_ID);

    private static final Map<Block, ChipMachineKind> KINDS = new IdentityHashMap<>();
    /** 隐藏载体方块名 → 载体方块（只提供 blockstate→模型，给工作动画渲染器取）。 */
    private static final Map<String, Block> CARRIERS = new LinkedHashMap<>();

    private static BlockBehaviour.Properties machineProperties(String name) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.5F, 6.0F)
                .requiresCorrectToolForDrops()
                .noOcclusion()
                .forceSolidOn()
                .setId(ResourceKey.create(Registries.BLOCK, StellarEvolution.id(name)));
    }

    private static DeferredBlock<ChipMachineBlock> machine(ChipMachineKind kind) {
        return BLOCKS.register(kind.id(), () -> {
            ChipMachineBlock block = new ChipMachineBlock(machineProperties(kind.id()));
            KINDS.put(block, kind);
            return block;
        });
    }

    private static DeferredItem<BlockItem> item(String name, DeferredBlock<ChipMachineBlock> block) {
        return ITEMS.register(name, key -> new BlockItem(block.get(), new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, key))
                .useBlockDescriptionPrefix()));
    }

    public static final DeferredBlock<ChipMachineBlock> ARC_FURNACE = machine(ChipMachineKind.ARC_FURNACE);
    public static final DeferredBlock<ChipMachineBlock> CUTTER = machine(ChipMachineKind.CUTTER);
    public static final DeferredBlock<ChipMachineBlock> ETCHER = machine(ChipMachineKind.ETCHER);
    public static final DeferredBlock<ChipMachineBlock> ASSEMBLER = machine(ChipMachineKind.ASSEMBLER);

    public static final DeferredItem<BlockItem> ARC_FURNACE_ITEM = item("arc_furnace", ARC_FURNACE);
    public static final DeferredItem<BlockItem> CUTTER_ITEM = item("cutter", CUTTER);
    public static final DeferredItem<BlockItem> ETCHER_ITEM = item("etcher", ETCHER);
    public static final DeferredItem<BlockItem> ASSEMBLER_ITEM = item("assembler", ASSEMBLER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcFurnaceBlockEntity>> ARC_FURNACE_ENTITY =
            BLOCK_ENTITIES.register("arc_furnace", () -> new BlockEntityType<>(
                    ArcFurnaceBlockEntity::new, ARC_FURNACE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CutterBlockEntity>> CUTTER_ENTITY =
            BLOCK_ENTITIES.register("cutter", () -> new BlockEntityType<>(
                    CutterBlockEntity::new, CUTTER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EtcherBlockEntity>> ETCHER_ENTITY =
            BLOCK_ENTITIES.register("etcher", () -> new BlockEntityType<>(
                    EtcherBlockEntity::new, ETCHER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblerBlockEntity>> ASSEMBLER_ENTITY =
            BLOCK_ENTITIES.register("assembler", () -> new BlockEntityType<>(
                    AssemblerBlockEntity::new, ASSEMBLER.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<ArcFurnaceMenu>> ARC_FURNACE_MENU =
            MENUS.register("arc_furnace", () -> new MenuType<>(ArcFurnaceMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<CutterMenu>> CUTTER_MENU =
            MENUS.register("cutter", () -> new MenuType<>(CutterMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<EtcherMenu>> ETCHER_MENU =
            MENUS.register("etcher", () -> new MenuType<>(EtcherMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<AssemblerMenu>> ASSEMBLER_MENU =
            MENUS.register("assembler", () -> new MenuType<>(AssemblerMenu::new, FeatureFlags.VANILLA_SET));

    // ---- 隐藏载体方块：按动画规格声明的载体名逐个注册（去重；无物品、不进创造页） ----
    static {
        Set<String> names = new LinkedHashSet<>();
        for (ChipMachineKind kind : ChipMachineKind.values()) {
            for (MachinePart part : kind.parts()) {
                names.add(part.carrier());
            }
        }
        for (String name : names) {
            BLOCKS.register(name, () -> {
                Block block = new Block(machineProperties(name));
                CARRIERS.put(name, block);
                return block;
            });
        }
    }

    /** 载体方块名 → 载体方块（工作动画渲染器用）。 */
    public static Block carrier(String name) {
        return CARRIERS.get(name);
    }

    public static ChipMachineKind kindOf(Block block) {
        ChipMachineKind kind = KINDS.get(block);
        return kind != null ? kind : ChipMachineKind.ARC_FURNACE;
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        bus.addListener(ChipBlocks::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ARC_FURNACE_ENTITY.get(),
                (machine, side) -> machine.itemCapability());
        event.registerBlockEntity(Capabilities.Item.BLOCK, CUTTER_ENTITY.get(),
                (machine, side) -> machine.itemCapability());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ETCHER_ENTITY.get(),
                (machine, side) -> machine.itemCapability());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ASSEMBLER_ENTITY.get(),
                (machine, side) -> machine.itemCapability());
    }

    private ChipBlocks() {}
}
