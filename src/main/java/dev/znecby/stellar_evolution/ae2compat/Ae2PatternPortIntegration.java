package dev.znecby.stellar_evolution.ae2compat;

import appeng.api.AECapabilities;
import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import dev.znecby.stellar_evolution.pipe.MachinePipeBlock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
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
     * <p>只看<strong>真正接通的管口</strong>（{@code CONNECTIONS} 为 true）：剪刀切断的面不算接入，
     * 视觉上的管臂与功能保持一致。
     * <p>若供应器明明贴着、但该管口的连接臂漏了（AE2 方块实体晚一拍创建），顺手给它排一次延迟重算，
     * 下一 tick 连接臂就会补上（旧存档 / 先放管后放供应器的场景）。
     */
    public static List<BlockPos> findProviders(BlockGetter level, Collection<BlockPos> pipes) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos pipe : pipes) {
            BlockState state = level.getBlockState(pipe);
            if (!(state.getBlock() instanceof MachinePipeBlock pipeBlock)) {
                continue;
            }
            for (Direction side : Direction.values()) {
                BlockPos pos = pipe.relative(side);
                if (!seen.add(pos) || !isPatternProviderAt(level, pos)) {
                    continue;
                }
                BooleanProperty connection = MachinePipeBlock.CONNECTIONS.get(side);
                BooleanProperty cut = MachinePipeBlock.CUTS.get(side);
                if (connection == null) {
                    continue;
                }
                if (state.getValue(connection)) {
                    found.add(pos.immutable());
                } else if (level instanceof ServerLevel serverLevel && cut != null && !state.getValue(cut)) {
                    // 不是被剪刀切断、只是没连上：补一次延迟重算，把管口接上
                    serverLevel.scheduleTick(pipe, pipeBlock, 1);
                }
            }
        }
        found.sort(Comparator.comparingLong(BlockPos::asLong));
        return found;
    }

    /**
     * 热室：在铜箱子（单箱或双联）四周找<strong>唯一</strong>贴着的方块形态样板供应器。
     * <p>0 个或多个都返回 {@code null}（多个时不吃产物，回退原逻辑：产物进铜箱子）。
     */
    @Nullable
    public static BlockPos findSingleProviderAround(BlockGetter level, Collection<BlockPos> chamberCells) {
        BlockPos found = null;
        Set<BlockPos> checked = new HashSet<>();
        for (BlockPos cell : chamberCells) {
            for (Direction side : Direction.values()) {
                BlockPos neighbor = cell.relative(side);
                if (!checked.add(neighbor) || !isPatternProviderAt(level, neighbor)) {
                    continue;
                }
                if (found != null) {
                    return null;
                }
                found = neighbor.immutable();
            }
        }
        return found;
    }

    /** 把缓冲里的物品推进指定供应器的返回槽；返回实际移动数量。 */
    public static int pushToReturn(Level level, BlockPos providerPos, ItemStacksResourceHandler buffer) {
        BlockEntity be = level.getBlockEntity(providerPos);
        if (be == null) {
            return 0;
        }
        GenericInternalInventory generic = resolveGeneric(level, be, providerPos);
        ResourceHandler<ItemResource> items = generic == null ? resolveItemHandler(level, providerPos) : null;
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
                    ? insertIntoGeneric(generic, AEItemKey.of(resource), amount)
                    : insertIntoItems(items, resource, amount);
            if (moved > 0) {
                buffer.set(slot, resource, amount - moved);
                total += moved;
            }
        }
        return total;
    }

    /** 把单个成品堆推进指定供应器的返回槽；返回实际移动数量（不修改入参堆本身）。 */
    public static int pushStackToReturn(Level level, BlockPos providerPos, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        BlockEntity be = level.getBlockEntity(providerPos);
        if (be == null) {
            return 0;
        }
        GenericInternalInventory generic = resolveGeneric(level, be, providerPos);
        ItemResource resource = ItemResource.of(stack);
        int amount = stack.getCount();
        if (generic != null) {
            return insertIntoGeneric(generic, AEItemKey.of(resource), amount);
        }
        ResourceHandler<ItemResource> items = resolveItemHandler(level, providerPos);
        return items == null ? 0 : insertIntoItems(items, resource, amount);
    }

    /** 把缓冲里的<strong>流体</strong>推进指定供应器的返回槽；返回实际移动数量（mB）。 */
    public static int pushFluidsToReturn(Level level, BlockPos providerPos, FluidStacksResourceHandler buffer) {
        BlockEntity be = level.getBlockEntity(providerPos);
        if (be == null) {
            return 0;
        }
        GenericInternalInventory generic = resolveGeneric(level, be, providerPos);
        if (generic == null) {
            return 0;
        }
        int total = 0;
        for (int slot = 0; slot < buffer.size(); slot++) {
            FluidResource resource = buffer.getResource(slot);
            long amountLong = buffer.getAmountAsLong(slot);
            if (resource.isEmpty() || amountLong <= 0L) {
                continue;
            }
            int amount = (int) Math.min(amountLong, Integer.MAX_VALUE);
            int moved = insertIntoGeneric(generic, AEFluidKey.of(resource), amount);
            if (moved > 0) {
                buffer.set(slot, resource, amount - moved);
                total += moved;
            }
        }
        return total;
    }

    /** 供应器返回槽：本体走 Logic 的返回库存，其它附属按 GENERIC_INTERNAL_INV 能力找。 */
    @Nullable
    private static GenericInternalInventory resolveGeneric(Level level, BlockEntity be, BlockPos providerPos) {
        if (be instanceof PatternProviderLogicHost host) {
            return host.getLogic().getReturnInv();
        }
        GenericInternalInventory generic =
                level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, providerPos, null);
        if (generic != null) {
            return generic;
        }
        for (Direction side : Direction.values()) {
            generic = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, providerPos, side);
            if (generic != null) {
                return generic;
            }
        }
        return null;
    }

    @Nullable
    private static ResourceHandler<ItemResource> resolveItemHandler(Level level, BlockPos providerPos) {
        ResourceHandler<ItemResource> items = level.getCapability(Capabilities.Item.BLOCK, providerPos, null);
        if (items != null) {
            return items;
        }
        for (Direction side : Direction.values()) {
            items = level.getCapability(Capabilities.Item.BLOCK, providerPos, side);
            if (items != null) {
                return items;
            }
        }
        return null;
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
    private static int insertIntoGeneric(GenericInternalInventory inventory, AEKey key, int amount) {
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
