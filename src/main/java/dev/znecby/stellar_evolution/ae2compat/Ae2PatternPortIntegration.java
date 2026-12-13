package dev.znecby.stellar_evolution.ae2compat;

import appeng.api.AECapabilities;
import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEItemKey;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

/**
 * AE2 样板供应器兼容层：<strong>只认接口，不认方块 id / 类名 / 槽位数</strong>。
 *
 * <p>识别口径：
 * <ol>
 *   <li>本体与大多数附属：方块实体实现 {@link PatternProviderLogicHost}（本体 {@code PatternProviderBlockEntity}
 *       与基于同一套 Logic 的附属都走这里）；</li>
 *   <li>自定义供应器：通过 {@link IInWorldGridNodeHost} 取 grid 节点，节点服务里存在
 *       {@link ICraftingProvider} 即视为样板供应器。</li>
 * </ol>
 *
 * <p>回推口径（优先级从高到低）：
 * <ol>
 *   <li>{@link PatternProviderLogicHost#getLogic()} 的 <strong>返回槽</strong>（AE2 自己用来判定合成完成的槽）；</li>
 *   <li>{@link AECapabilities#GENERIC_INTERNAL_INV}（自定义供应器暴露的通用内部库存）；</li>
 *   <li>标准 {@link Capabilities.Item#BLOCK} 物品句柄（部分附属会额外暴露）。</li>
 * </ol>
 *
 * <p>本类引用 AE2 API，<strong>只能在 AE2 已加载时加载</strong>；调用方必须先判
 * {@link Ae2LinkHooks#AE2_LOADED}，避免无 AE2 环境触发 {@code NoClassDefFoundError}。
 */
public final class Ae2PatternPortIntegration {
    /** 这个位置是不是样板供应器（本体或实现了同一接口的附属）。 */
    public static boolean isPatternProviderAt(BlockGetter level, BlockPos pos) {
        return isPatternProvider(level.getBlockEntity(pos));
    }

    /**
     * 沿整张机械管网找贴着的<strong>全部</strong>样板供应器（去重，按坐标稳定排序）。
     * <p>管网里允许接 1 个；多于 1 个由调用方报错并停止工作。
     */
    public static List<BlockPos> findProviders(BlockGetter level, Collection<BlockPos> pipes) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos pipe : pipes) {
            for (Direction side : Direction.values()) {
                BlockPos pos = pipe.relative(side);
                if (seen.add(pos) && isPatternProviderAt(level, pos)) {
                    found.add(pos.immutable());
                }
            }
        }
        found.sort(Comparator.comparingLong(BlockPos::asLong));
        return found;
    }

    /** 把缓冲里的物品推进指定供应器的返回槽；返回实际移动数量。 */
    public static int pushToReturn(Level level, BlockPos providerPos, ItemStacksResourceHandler buffer) {
        BlockEntity be = level.getBlockEntity(providerPos);
        if (be == null) {
            return 0;
        }
        GenericInternalInventory generic = null;
        ResourceHandler<ItemResource> items = null;
        if (be instanceof PatternProviderLogicHost host) {
            generic = host.getLogic().getReturnInv();
        } else {
            generic = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, providerPos, null);
            items = level.getCapability(Capabilities.Item.BLOCK, providerPos, null);
            if (generic == null && items == null) {
                for (Direction side : Direction.values()) {
                    generic = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, providerPos, side);
                    if (generic != null) {
                        break;
                    }
                    items = level.getCapability(Capabilities.Item.BLOCK, providerPos, side);
                    if (items != null) {
                        break;
                    }
                }
            }
        }
        if (generic == null && items == null) {
            return 0;
        }

        int total = 0;
        for (int slot = 0; slot < buffer.size(); slot++) {
            ItemResource resource = buffer.getResource(slot);
            long amountLong = buffer.getAmountAsLong(slot);
            if (resource.isEmpty() || amountLong <= 0L) {
                continue;
            }
            int amount = (int) Math.min(amountLong, Integer.MAX_VALUE);
            int moved = generic != null
                    ? insertIntoGeneric(generic, resource, amount)
                    : insertIntoItems(items, resource, amount);
            if (moved > 0) {
                buffer.set(slot, resource, amount - moved);
                total += moved;
            }
        }
        return total;
    }

    private static boolean isPatternProvider(@Nullable BlockEntity be) {
        if (be == null) {
            return false;
        }
        if (be instanceof PatternProviderLogicHost) {
            return true;
        }
        if (be instanceof IInWorldGridNodeHost host) {
            for (Direction side : Direction.values()) {
                IGridNode node = host.getGridNode(side);
                if (node != null && node.getService(ICraftingProvider.class) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    /** AE2 通用内部库存：逐槽先模拟后执行，返回实际插入量。 */
    private static int insertIntoGeneric(GenericInternalInventory inventory, ItemResource resource, int amount) {
        AEItemKey key = AEItemKey.of(resource);
        long remaining = amount;
        int moved = 0;
        for (int slot = 0; slot < inventory.size() && remaining > 0L; slot++) {
            long simulated = inventory.insert(slot, key, remaining, Actionable.SIMULATE);
            if (simulated <= 0L) {
                continue;
            }
            long inserted = inventory.insert(slot, key, simulated, Actionable.MODULATE);
            moved += (int) inserted;
            remaining -= inserted;
        }
        return moved;
    }

    /** 标准物品句柄：一个根事务里尝试所有槽，失败整笔回滚。 */
    private static int insertIntoItems(@Nullable ResourceHandler<ItemResource> handler, ItemResource resource,
                                       int amount) {
        if (handler == null) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int moved = 0;
            for (int slot = 0; slot < handler.size() && moved < amount; slot++) {
                moved += handler.insert(slot, resource, amount - moved, transaction);
            }
            if (moved > 0) {
                transaction.commit();
            }
            return moved;
        }
    }

    private Ae2PatternPortIntegration() {}
}
