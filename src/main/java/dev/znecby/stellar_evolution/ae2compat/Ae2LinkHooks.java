package dev.znecby.stellar_evolution.ae2compat;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * AE2 存在性 / 样板供应器 / ME 接口判断的<strong>安全入口</strong>：无 AE2 时不会加载引用 AE2 类型的类。
 *
 * <p>机械管连接、虚拟缓冲 tick、Jade 状态、大机器物流等热路径都从这里问，避免在无 AE2 的整合包里触发
 * {@code NoClassDefFoundError}。
 */
public final class Ae2LinkHooks {
    public static final boolean AE2_LOADED = ModList.get().isLoaded("ae2");

    /** 这个位置是不是 AE2 样板供应器（本体或实现了同一接口的附属）。 */
    public static boolean isPatternProviderAt(BlockGetter level, BlockPos pos) {
        return AE2_LOADED && Ae2PatternPortIntegration.isPatternProviderAt(level, pos);
    }

    /** 沿整张机械管网找贴着的全部样板供应器（无 AE2 时恒空表）。 */
    public static List<BlockPos> findProviders(BlockGetter level, Collection<BlockPos> pipes) {
        return AE2_LOADED ? Ae2PatternPortIntegration.findProviders(level, pipes) : List.of();
    }

    /** 把缓冲里的物品推到供应器的返回槽（无 AE2 时不动）。 */
    public static int pushToReturn(Level level, BlockPos providerPos, ItemStacksResourceHandler buffer) {
        return AE2_LOADED ? Ae2PatternPortIntegration.pushToReturn(level, providerPos, buffer) : 0;
    }

    /** 把缓冲里的流体推到供应器的返回槽（无 AE2 时不动）。 */
    public static int pushFluidsToReturn(Level level, BlockPos providerPos, FluidStacksResourceHandler buffer) {
        return AE2_LOADED ? Ae2PatternPortIntegration.pushFluidsToReturn(level, providerPos, buffer) : 0;
    }

    /** 热室：在铜箱子四周找唯一贴着的方块形态样板供应器；0 个或多个返回 null。 */
    @Nullable
    public static BlockPos findSingleProviderAround(BlockGetter level, Collection<BlockPos> chestCells) {
        return AE2_LOADED ? Ae2PatternPortIntegration.findSingleProviderAround(level, chestCells) : null;
    }

    /** 热室：把单个成品堆推进供应器返回槽；返回实际移动数量（无 AE2 时不动）。 */
    public static int pushStackToReturn(Level level, BlockPos providerPos, ItemStack stack) {
        return AE2_LOADED ? Ae2PatternPortIntegration.pushStackToReturn(level, providerPos, stack) : 0;
    }

    // ------------------------------------------------------------------ ME 接口

    /** 这个位置是不是 AE2 ME 接口（方块形态）。 */
    public static boolean isInterfaceAt(BlockGetter level, BlockPos pos) {
        return AE2_LOADED && Ae2InterfaceIntegration.isInterfaceAt(level, pos);
    }

    public static long interfaceItemCount(Level level, BlockPos pos, ItemResource resource) {
        return AE2_LOADED ? Ae2InterfaceIntegration.itemCount(level, pos, resource) : 0L;
    }

    public static int interfaceItemInsert(Level level, BlockPos pos, ItemResource resource, int amount,
                                          TransactionContext transaction) {
        return AE2_LOADED ? Ae2InterfaceIntegration.itemInsert(level, pos, resource, amount, transaction) : 0;
    }

    public static int interfaceItemExtract(Level level, BlockPos pos, ItemResource resource, int amount,
                                           TransactionContext transaction) {
        return AE2_LOADED ? Ae2InterfaceIntegration.itemExtract(level, pos, resource, amount, transaction) : 0;
    }

    @Nullable
    public static ItemResource interfaceFirstItem(Level level, BlockPos pos, Predicate<ItemResource> predicate) {
        return AE2_LOADED ? Ae2InterfaceIntegration.firstItem(level, pos, predicate) : null;
    }

    public static int interfaceItemExtract(Level level, BlockPos pos, Predicate<ItemResource> predicate, int amount,
                                           TransactionContext transaction) {
        return AE2_LOADED
                ? Ae2InterfaceIntegration.itemExtract(level, pos, predicate, amount, transaction) : 0;
    }

    public static long interfaceFluidCount(Level level, BlockPos pos, FluidResource resource) {
        return AE2_LOADED ? Ae2InterfaceIntegration.fluidCount(level, pos, resource) : 0L;
    }

    public static int interfaceFluidInsert(Level level, BlockPos pos, FluidResource resource, int amount,
                                           TransactionContext transaction) {
        return AE2_LOADED ? Ae2InterfaceIntegration.fluidInsert(level, pos, resource, amount, transaction) : 0;
    }

    public static int interfaceFluidExtract(Level level, BlockPos pos, FluidResource resource, int amount,
                                            TransactionContext transaction) {
        return AE2_LOADED ? Ae2InterfaceIntegration.fluidExtract(level, pos, resource, amount, transaction) : 0;
    }

    @Nullable
    public static FluidResource interfaceFirstFluid(Level level, BlockPos pos, Predicate<FluidResource> predicate) {
        return AE2_LOADED ? Ae2InterfaceIntegration.firstFluid(level, pos, predicate) : null;
    }

    public static int interfaceFluidExtract(Level level, BlockPos pos, Predicate<FluidResource> predicate, int amount,
                                            TransactionContext transaction) {
        return AE2_LOADED
                ? Ae2InterfaceIntegration.fluidExtract(level, pos, predicate, amount, transaction) : 0;
    }

    private Ae2LinkHooks() {}
}
