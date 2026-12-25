package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.thermal.CopperHeat;
import dev.znecby.stellar_evolution.thermal.ThermalConsumer;
import dev.znecby.stellar_evolution.thermal.ThermalLoad;
import dev.znecby.stellar_evolution.tank.TankBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

/**
 * 单方块工艺机的公共方块实体底座：热压差消耗端 + 物品槽 + 顶部容器 / 底部储罐 / 顶部储罐交互辅助。
 * <p>四台机器共用同一套热压差与容器 / 储罐口径；各自的加工状态由子类实现。
 */
public abstract class AbstractChipMachineBlockEntity extends BlockEntity implements ThermalConsumer, Container {
    protected final Handler itemHandler;
    protected final NonNullList<ItemStack> items;
    /** 服务端权威：是否在加工（同步给客户端决定工作动画播不播）。 */
    private boolean working;
    /** 客户端动画时钟（仅加工时推进；不存盘）。 */
    private float animAge;
    private float animLastAge;

    protected AbstractChipMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        this.itemHandler = new Handler(slots);
        this.items = this.itemHandler.sharedList();
    }

    protected final class Handler extends ItemStacksResourceHandler {
        Handler(int size) {
            super(size);
        }

        NonNullList<ItemStack> sharedList() {
            return this.stacks;
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    }

    public ResourceHandler<ItemResource> itemCapability() {
        return itemHandler;
    }

    public ChipMachineKind kind() {
        return ChipBlocks.kindOf(getBlockState().getBlock());
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropContents(level, pos, this);
    }

    // ------------------------------------------------------------------ ThermalConsumer

    @Override
    public double thermalResistance() {
        return kind().thermalResistance();
    }

    @Override
    public double baseFlowRate() {
        return kind().baseFlowRate();
    }

    /** 不封顶占用：DP 占用按「热阻 × 网络热流率」全额计费（超频越高越贵）。 */
    @Override
    public double maxUsefulFlowRate() {
        return 0.0D;
    }

    /** 本 tick 的机器级倍速（按机种基准，0 = 未热压 / 超载）。 */
    protected double speedFor(ThermalLoad load) {
        return speedFor(load, baseFlowRate());
    }

    /**
     * 按配方基准热流率计算本 tick 倍速：倍速 = 网络热流率 / 配方基准，<strong>不设超频上限</strong>；
     * 单件时长由 {@code max(1t, 配方刻数 ÷ 超频倍率)} 统一约束（每槽每 tick 最多结算一次）。
     */
    protected double speedFor(ThermalLoad load, double recipeBaseFlowRate) {
        double base = recipeBaseFlowRate > 0.0D ? recipeBaseFlowRate : baseFlowRate();
        double raw = load.speedFor(base);
        return Math.max(0.0D, raw);
    }

    // ------------------------------------------------------------------ 顶部 / 底部交互辅助

    /** 顶部是原版容器或其它模组物品能力（烧结 / 切割 / 蚀刻 / 装配产物容器）。 */
    protected boolean topItemTarget() {
        Level level = getLevel();
        return level != null && CopperHeat.isItemTarget(level, worldPosition.above());
    }

    /** 顶部是我们的储罐（电弧炉熔融模式输出流体）。 */
    @Nullable
    protected TankBlockEntity tankAbove() {
        Level level = getLevel();
        if (level == null) {
            return null;
        }
        return level.getBlockEntity(worldPosition.above()) instanceof TankBlockEntity tank ? tank : null;
    }

    /** 底部是我们的储罐（切割 / 蚀刻 / 装配配方流体来源）。 */
    @Nullable
    protected TankBlockEntity tankBelow() {
        Level level = getLevel();
        if (level == null) {
            return null;
        }
        return level.getBlockEntity(worldPosition.below()) instanceof TankBlockEntity tank ? tank : null;
    }

    protected boolean itemOutputReady(ItemStack output) {
        Level level = getLevel();
        return level != null && !output.isEmpty() && CopperHeat.canFitAt(level, worldPosition.above(), output);
    }

    protected boolean itemOutputsReady(List<ItemStack> outputs) {
        Level level = getLevel();
        return level != null && CopperHeat.canFitAt(level, worldPosition.above(), outputs);
    }

    protected void insertItemOutput(ItemStack output) {
        Level level = getLevel();
        if (level != null && !output.isEmpty()) {
            CopperHeat.insertAt(level, worldPosition.above(), output.copy());
        }
    }

    /** 模拟储罐能否完整接收一桶流体（不提交事务）。 */
    protected static boolean tankCanAccept(TankBlockEntity tank, FluidStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        ResourceHandler<FluidResource> view = tank.fluids();
        try (Transaction transaction = Transaction.openRoot()) {
            return view.insert(0, FluidResource.of(stack.getFluid()), stack.getAmount(), transaction)
                    >= stack.getAmount();
        }
    }

    /** 向储罐插入一桶流体；失败不留下痕迹。 */
    protected static boolean tankInsert(TankBlockEntity tank, FluidStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        ResourceHandler<FluidResource> view = tank.fluids();
        try (Transaction transaction = Transaction.openRoot()) {
            if (view.insert(0, FluidResource.of(stack.getFluid()), stack.getAmount(), transaction)
                    < stack.getAmount()) {
                return false;
            }
            transaction.commit();
            return true;
        }
    }

    /** 储罐当前流体是否与配方所需一致且足量。 */
    protected static boolean tankHas(TankBlockEntity tank, FluidStack required) {
        if (required.isEmpty()) {
            return true;
        }
        FluidStack current = tank.fluid();
        return !current.isEmpty()
                && FluidStack.isSameFluidSameComponents(current, required)
                && current.getAmount() >= required.getAmount();
    }

    /** 从储罐抽走 {@code required}；不足或种类不对返回 false。 */
    protected static boolean tankDrain(TankBlockEntity tank, FluidStack required) {
        if (required.isEmpty()) {
            return true;
        }
        ResourceHandler<FluidResource> view = tank.fluids();
        try (Transaction transaction = Transaction.openRoot()) {
            if (view.extract(0, FluidResource.of(required.getFluid()), required.getAmount(), transaction)
                    < required.getAmount()) {
                return false;
            }
            transaction.commit();
            return true;
        }
    }

    // ------------------------------------------------------------------ 工作动画

    /** 客户端每 tick：加工中推进动画时钟（不加工时冻结）。 */
    public void tickClientAnimation() {
        animLastAge = animAge;
        if (working) {
            animAge += 1.0F;
        }
    }

    /** 服务端每 tick 末尾：state == WORKING 时置 working；变化才写盘 + 发包。 */
    protected void syncWorking() {
        boolean now = state() == ChipMachineState.WORKING;
        if (working == now) {
            return;
        }
        working = now;
        setChanged();
        if (getLevel() instanceof ServerLevel serverLevel) {
            serverLevel.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    /** 渲染器取插值后的动画运行时长（tick）。 */
    public float animAge(float partialTick) {
        return Mth.lerp(partialTick, animLastAge, animAge);
    }

    // ------------------------------------------------------------------ 状态 / Jade 接口

    public abstract ChipMachineState state();

    public int stateOrdinal() {
        return state().ordinal();
    }

    /** Jade：本机最近一次加工槽的剩余刻数（{@code -1} = 没在加工）。 */
    public abstract int jadeRemainingTicks();

    /** Jade：本机最近一次加工槽的进度 0..1。 */
    public abstract double jadeProgress();

    // ------------------------------------------------------------------ Container

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < items.size(); i++) {
            items.set(i, ItemStack.EMPTY);
        }
        setChanged();
    }

    protected void shrink(int slot, int count) {
        ItemStack stack = items.get(slot);
        stack.shrink(count);
        if (stack.isEmpty()) {
            items.set(slot, ItemStack.EMPTY);
        }
        setChanged();
    }

    // ------------------------------------------------------------------ 存盘 / 同步

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("working", working);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        working = input.getBooleanOr("working", false);
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
