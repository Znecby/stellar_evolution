package dev.znecby.stellar_evolution.ae2compat;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.helpers.InterfaceLogicHost;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * AE2 <strong>ME 接口</strong>兼容层：接口贴机械管即成为大机器的「按资源直连」容器。
 *
 * <p>识别口径：方块实体实现 {@link InterfaceLogicHost}（本体 {@code interface} 与走同一套 Logic 的附属）。
 *
 * <p>为什么不做成普通的「摊平容器」：ME 接口背后是<strong>整张网络</strong>（或配置好的本地库存），
 * 键可能有成千上万，摊平成 refs 会每 tick 枚举整网。这里改为<strong>按资源直接存取</strong>：
 * <ul>
 *   <li><strong>输出</strong>（剪刀切成输出）：机器产物直接 insert 进接口的 {@code ME_STORAGE} → 进 ME 网络；</li>
 *   <li><strong>输入</strong>（默认输入）：机器按配方资源直接 extract（模拟 + 事务日志，回滚会还回去）。</li>
 * </ul>
 *
 * <p>本类引用 AE2 API，<strong>只能在 AE2 已加载时加载</strong>；调用方先判 {@link Ae2LinkHooks#AE2_LOADED}。
 */
public final class Ae2InterfaceIntegration {
    private static final IActionSource SOURCE = IActionSource.empty();

    /** 这个位置是不是 AE2 ME 接口（方块形态）。 */
    public static boolean isInterfaceAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InterfaceLogicHost;
    }

    @Nullable
    private static MEStorage storageAt(Level level, BlockPos pos) {
        // 只用接口本地 9 格库存（getStorage）；不能用 getInventory()：
        // AE2 在接口清空库存配置（hasConfig=false）时，getInventory() 会返回整张 ME 网络的存储，
        // 机器会直接整网取料并把产物写进整网（清空配置后仍持续产出）；本地库存才符合「接口库存」口径。
        return level.getBlockEntity(pos) instanceof InterfaceLogicHost host
                ? host.getInterfaceLogic().getStorage() : null;
    }

    // ------------------------------------------------------------------ 物品

    /** 接口当前能提供的物品数量（模拟抽取，不动库存）。 */
    public static long itemCount(Level level, BlockPos pos, ItemResource resource) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null || resource.isEmpty()) {
            return 0L;
        }
        return storage.extract(AEItemKey.of(resource), Integer.MAX_VALUE, Actionable.SIMULATE, SOURCE);
    }

    /** 机器产物写进接口（→ ME 网络 / 本地库存）；返回实际写入数量（带事务回滚日志）。 */
    public static int itemInsert(Level level, BlockPos pos, ItemResource resource, int amount,
                                 TransactionContext transaction) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null) {
            return 0;
        }
        return (int) insertKey(storage, AEItemKey.of(resource), amount, transaction);
    }

    /** 机器从接口抽物品（带事务回滚日志：事务回滚会把抽走的料还回 ME）。 */
    public static int itemExtract(Level level, BlockPos pos, ItemResource resource, int amount,
                                  TransactionContext transaction) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null) {
            return 0;
        }
        return (int) extractKey(storage, AEItemKey.of(resource), amount, transaction);
    }

    /** 按谓词找接口里第一个匹配的物品（谓词输入 / 标签输入用）。 */
    @Nullable
    public static ItemResource firstItem(Level level, BlockPos pos, Predicate<ItemResource> predicate) {
        for (AEKey key : availableKeys(level, pos)) {
            if (key instanceof AEItemKey itemKey) {
                ItemResource resource = itemKey.toResource();
                if (predicate.test(resource)) {
                    return resource;
                }
            }
        }
        return null;
    }

    /** 按谓词从接口抽物品（标签输入用）；返回实际抽取数量。 */
    public static int itemExtract(Level level, BlockPos pos, Predicate<ItemResource> predicate, int amount,
                                  TransactionContext transaction) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null) {
            return 0;
        }
        int moved = 0;
        for (AEKey key : availableKeys(storage)) {
            if (!(key instanceof AEItemKey itemKey) || !predicate.test(itemKey.toResource())) {
                continue;
            }
            moved += (int) extractKey(storage, itemKey, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    // ------------------------------------------------------------------ 流体

    public static long fluidCount(Level level, BlockPos pos, FluidResource resource) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null || resource.isEmpty()) {
            return 0L;
        }
        return storage.extract(AEFluidKey.of(resource), Integer.MAX_VALUE, Actionable.SIMULATE, SOURCE);
    }

    public static int fluidInsert(Level level, BlockPos pos, FluidResource resource, int amount,
                                  TransactionContext transaction) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null) {
            return 0;
        }
        return (int) insertKey(storage, AEFluidKey.of(resource), amount, transaction);
    }

    public static int fluidExtract(Level level, BlockPos pos, FluidResource resource, int amount,
                                   TransactionContext transaction) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null) {
            return 0;
        }
        return (int) extractKey(storage, AEFluidKey.of(resource), amount, transaction);
    }

    @Nullable
    public static FluidResource firstFluid(Level level, BlockPos pos, Predicate<FluidResource> predicate) {
        for (AEKey key : availableKeys(level, pos)) {
            if (key instanceof AEFluidKey fluidKey) {
                FluidResource resource = fluidKey.toResource();
                if (predicate.test(resource)) {
                    return resource;
                }
            }
        }
        return null;
    }

    public static int fluidExtract(Level level, BlockPos pos, Predicate<FluidResource> predicate, int amount,
                                   TransactionContext transaction) {
        MEStorage storage = storageAt(level, pos);
        if (storage == null) {
            return 0;
        }
        int moved = 0;
        for (AEKey key : availableKeys(storage)) {
            if (!(key instanceof AEFluidKey fluidKey) || !predicate.test(fluidKey.toResource())) {
                continue;
            }
            moved += (int) extractKey(storage, fluidKey, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    // ------------------------------------------------------------------ 内部

    private static List<AEKey> availableKeys(Level level, BlockPos pos) {
        MEStorage storage = storageAt(level, pos);
        return storage == null ? List.of() : availableKeys(storage);
    }

    private static List<AEKey> availableKeys(MEStorage storage) {
        KeyCounter counter = storage.getAvailableStacks();
        List<AEKey> keys = new ArrayList<>(counter.size());
        for (var entry : counter) {
            if (entry.getLongValue() > 0L) {
                keys.add(entry.getKey());
            }
        }
        return keys;
    }

    /** 模拟 + 事务日志 + 写入：回滚时把写进去的量抽回来。 */
    private static long insertKey(MEStorage storage, @Nullable AEKey key, int amount,
                                  TransactionContext transaction) {
        if (key == null || amount <= 0) {
            return 0L;
        }
        int toInsert = (int) Math.min(storage.insert(key, amount, Actionable.SIMULATE, SOURCE), amount);
        if (toInsert <= 0) {
            return 0L;
        }
        MeJournal journal = new MeJournal(storage);
        journal.updateSnapshots(transaction);
        long inserted = storage.insert(key, toInsert, Actionable.MODULATE, SOURCE);
        journal.record(key, inserted);
        return inserted;
    }

    /** 模拟 + 事务日志 + 抽取：回滚时把抽走的量塞回去。 */
    private static long extractKey(MEStorage storage, @Nullable AEKey key, int amount,
                                   TransactionContext transaction) {
        if (key == null || amount <= 0) {
            return 0L;
        }
        int toExtract = (int) Math.min(storage.extract(key, amount, Actionable.SIMULATE, SOURCE), amount);
        if (toExtract <= 0) {
            return 0L;
        }
        MeJournal journal = new MeJournal(storage);
        journal.updateSnapshots(transaction);
        long extracted = storage.extract(key, toExtract, Actionable.MODULATE, SOURCE);
        journal.record(key, -extracted);
        return extracted;
    }

    /** ME 存取的回滚日志：按 key 记净变化，事务回滚时反向补回。 */
    private static final class MeJournal extends SnapshotJournal<Map<AEKey, Long>> {
        private final MEStorage storage;
        private final Map<AEKey, Long> net = new HashMap<>();

        private MeJournal(MEStorage storage) {
            this.storage = storage;
        }

        @Override
        protected Map<AEKey, Long> createSnapshot() {
            return new HashMap<>(net);
        }

        @Override
        protected void revertToSnapshot(Map<AEKey, Long> snapshot) {
            for (Map.Entry<AEKey, Long> entry : net.entrySet()) {
                long delta = entry.getValue() - snapshot.getOrDefault(entry.getKey(), 0L);
                if (delta > 0L) {
                    storage.extract(entry.getKey(), delta, Actionable.MODULATE, SOURCE);
                } else if (delta < 0L) {
                    storage.insert(entry.getKey(), -delta, Actionable.MODULATE, SOURCE);
                }
            }
            net.clear();
            net.putAll(snapshot);
        }

        private void record(AEKey key, long delta) {
            if (delta != 0L) {
                net.merge(key, delta, Long::sum);
            }
        }
    }

    private Ae2InterfaceIntegration() {}
}
