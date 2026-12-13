package dev.znecby.stellar_evolution.ae2compat;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

/**
 * AE2 存在性 / 样板供应器判断的<strong>安全入口</strong>：无 AE2 时不会加载引用 AE2 类型的类。
 *
 * <p>机械管连接、虚拟缓冲 tick、Jade 状态等热路径都从这里问，避免在无 AE2 的整合包里触发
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

    private Ae2LinkHooks() {}
}
