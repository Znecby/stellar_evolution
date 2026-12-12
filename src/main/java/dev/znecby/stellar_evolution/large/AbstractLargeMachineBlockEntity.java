package dev.znecby.stellar_evolution.large;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * 2×2×2 大机器方块实体的公共状态层：物流方向、动画时长、进度、工作状态、Jade 进度与存盘 / 同步。
 * <p>结构层仍由 {@link LargeMachineStructure} / {@link LargeMachineStructureOps} 负责；本类只收敛
 * Bio / Petro / Fission / Engine 各自重复的 BE 字段与方法。
 */
public abstract class AbstractLargeMachineBlockEntity extends BlockEntity implements LargeMachine {
    /** 物流容器的方向（只记 {@link LargeMachineIo#OUTPUT}；缺省即输入）。 */
    protected final LargeMachineIoState io = new LargeMachineIoState();

    /** 已运行时长（tick，供可动部件；只在工作时推进）。 */
    protected float age;
    /** 上一 tick 的时长，供插值。 */
    protected float lastAge;
    /** 当前周期进度（刻·倍速）。 */
    protected double progress;
    /** 服务端权威：当前是否在工作（有热压差、未超载、且真的有活干）。 */
    protected boolean working;
    /** Jade：工作中的「剩余配方时长」（刻）—— {@code -1} 没在工作 / {@code 0} 已饱和。 */
    protected int jadeRecipeTicks = -1;
    /** Jade：当前周期进度 0..1。 */
    protected double jadeRecipeProgress;

    protected AbstractLargeMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Level level() {
        return getLevel();
    }

    @Override
    public BlockPos origin() {
        return getBlockPos();
    }

    @Override
    public LargeMachineIo ioMode(BlockPos container) {
        return io.mode(container);
    }

    @Override
    public void setIoMode(BlockPos container, LargeMachineIo mode) {
        io.set(container, mode);
        setChanged();
    }

    /** 供渲染器取插值后的运行时长。 */
    public float age(float partialTick) {
        return Mth.lerp(partialTick, lastAge, age);
    }

    @Override
    public int remainingRecipeTicks() {
        return isLargeMachine() && working ? jadeRecipeTicks : -1;
    }

    @Override
    public double recipeProgress() {
        return isLargeMachine() ? jadeRecipeProgress : 0.0D;
    }

    /** 清空进度与 Jade 快照（机器停机 / 结构失效时用）。 */
    protected void resetProgress() {
        progress = 0.0D;
        jadeRecipeTicks = -1;
        jadeRecipeProgress = 0.0D;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        io.save(output);
        output.putBoolean("working", working);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        io.load(input);
        progress = 0.0D;
        working = input.getBooleanOr("working", false);
    }

    /** 整份带去客户端：进世界 / 区块加载时同步「是否在工作中」（供动画）。 */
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
