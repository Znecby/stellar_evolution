package dev.znecby.stellar_evolution.ae2compat;

import dev.znecby.stellar_evolution.large.LargeMachine;
import dev.znecby.stellar_evolution.large.LargeMachines;
import dev.znecby.stellar_evolution.large.VirtualLogisticsPort;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * <strong>ME 样板端口</strong>方块实体：机械管网里的共享虚拟容器。
 *
 * <p>口径（2026-12-13 定稿）：
 * <ul>
 *   <li>一张机械管网<strong>只允许一个</strong>样板端口；一个端口<strong>只允许一个</strong>样板供应器；</li>
 *   <li>端口内部拆成<strong>输入缓冲</strong>（供应器推料 → 机器抽料）与<strong>输出缓冲</strong>
 *       （机器放产物 → 端口回推供应器）；</li>
 *   <li>端口对其它模组<strong>不出现在大机器对外能力里</strong>，避免管道把供应器的料抽走；</li>
 *   <li>产物 / 剩余料回推供应器的<strong>返回槽</strong>；找不到供应器就留在缓冲里并报错，不吞物品；</li>
 *   <li>无 AE2 时端口不工作（状态 {@link Status#NO_AE2}），不影响机械管网本身。</li>
 * </ul>
 *
 * <p>AE2 API 只在 {@link #AE2_LOADED} 为真时才会触碰；本类本身不引用 AE2 类型，
 * 无 AE2 环境不会触发类加载错误。
 */
public class MePatternPortBlockEntity extends BlockEntity implements VirtualLogisticsPort {
    /** 每条缓冲的槽位数：一个样板批次绰绰有余。 */
    public static final int BUFFER_SLOTS = 18;
    /** 状态刷新间隔（刻）：拓扑 / 供应器变化最多半秒内反映。 */
    private static final int REFRESH_INTERVAL = 10;
    /** 输入缓冲静置多久后视为「剩余料」并回推（刻）。 */
    private static final int LEFTOVER_RETURN_TICKS = 600;

    private static final boolean AE2_LOADED = ModList.get().isLoaded("ae2");

    /** 端口状态（Jade 按 ordinal / name 显示）。 */
    public enum Status {
        NO_AE2,
        NOT_CONNECTED,
        NO_PROVIDER,
        OK,
        MULTIPLE_PROVIDERS,
        MULTIPLE_PORTS
    }

    private final ItemStacksResourceHandler input = new ItemStacksResourceHandler(BUFFER_SLOTS) {
        @Override
        protected void onContentsChanged(int slot, ItemStack stack) {
            lastInputChange = level == null ? 0L : level.getGameTime();
            setChanged();
        }
    };

    private final ItemStacksResourceHandler output = new ItemStacksResourceHandler(BUFFER_SLOTS) {
        @Override
        protected void onContentsChanged(int slot, ItemStack stack) {
            setChanged();
        }
    };

    /**
     * 对外暴露给样板供应器的句柄：只可插入、不可抽取；状态不是 {@link Status#OK} 时拒收。
     * <p>容量 / 合法性仍按真实缓冲返回，让供应器的目标缓存认为这里「有空间」，
     * 状态恢复后下一 tick 就能推入。
     */
    private final ResourceHandler<ItemResource> externalInput = new ResourceHandler<>() {
        @Override
        public int size() {
            return input.size();
        }

        @Override
        public ItemResource getResource(int index) {
            return input.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return input.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return input.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return input.isValid(index, resource);
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return status == Status.OK ? input.insert(index, resource, amount, transaction) : 0;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;   // 外部只能进，不能从端口抽料
        }
    };

    private Status status = Status.NOT_CONNECTED;
    @Nullable
    private BlockPos providerPos;
    private long lastInputChange;
    private long lastRefresh;

    public MePatternPortBlockEntity(BlockPos pos, BlockState state) {
        super(MePatternPortBlocks.PORT_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MePatternPortBlockEntity port) {
        if (level.isClientSide()) {
            return;
        }
        long now = level.getGameTime();
        if (port.lastRefresh == 0L || now - port.lastRefresh >= REFRESH_INTERVAL) {
            port.lastRefresh = now;
            port.refreshStatus(level);
        }
        if (port.status == Status.OK && port.providerPos != null) {
            // 产物先回推；再处理输入缓冲里静置的剩余料
            Ae2PatternPortIntegration.push(level, pos, port.providerPos, port.output);
            if (now - port.lastInputChange > LEFTOVER_RETURN_TICKS) {
                Ae2PatternPortIntegration.push(level, pos, port.providerPos, port.input);
            }
        }
    }

    private void refreshStatus(Level level) {
        if (!AE2_LOADED) {
            status = Status.NO_AE2;
            providerPos = null;
            return;
        }
        LargeMachine machine = LargeMachines.containerMachine(level, worldPosition);
        if (machine == null) {
            status = Status.NOT_CONNECTED;
            providerPos = null;
            return;
        }
        List<BlockPos> providers = Ae2PatternPortIntegration.findProviders(level, worldPosition);
        if (providers.isEmpty()) {
            status = Status.NO_PROVIDER;
            providerPos = null;
            return;
        }
        if (providers.size() > 1) {
            status = Status.MULTIPLE_PROVIDERS;
            providerPos = null;
            return;
        }
        int ports = 0;
        for (LargeMachines.Connected connected : LargeMachines.connectedContainers(level, machine)) {
            if (level.getBlockEntity(connected.pos()) instanceof VirtualLogisticsPort) {
                ports++;
            }
        }
        if (ports > 1) {
            status = Status.MULTIPLE_PORTS;
            providerPos = null;
            return;
        }
        providerPos = providers.get(0).immutable();
        status = Status.OK;
    }

    public Status status() {
        return status;
    }

    public ResourceHandler<ItemResource> externalInputHandler() {
        return externalInput;
    }

    @Override
    public ResourceHandler<ItemResource> portInputHandler() {
        return input;
    }

    @Override
    public ResourceHandler<ItemResource> portOutputHandler() {
        return output;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        input.serialize(output.child("input"));
        this.output.serialize(output.child("output"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.input.deserialize(input.childOrEmpty("input"));
        output.deserialize(input.childOrEmpty("output"));
    }
}
