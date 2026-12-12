package dev.znecby.stellar_evolution.large;

import java.util.HashMap;
import java.util.Map;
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
    protected final Map<BlockPos, LargeMachineIo> ioModes = new HashMap<>();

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
        return ioModes.getOrDefault(container, LargeMachineIo.INPUT);
    }

    @Override
    public void setIoMode(BlockPos container, LargeMachineIo mode) {
        ioModes.put(container.immutable(), mode);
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
        // 只存「输出」容器（输入是缺省值），位置按 x,y,z 三个 int 平铺
        int count = 0;
        for (LargeMachineIo mode : ioModes.values()) {
            if (mode == LargeMachineIo.OUTPUT) {
                count++;
            }
        }
        int[] outs = new int[count * 3];
        int index = 0;
        for (Map.Entry<BlockPos, LargeMachineIo> entry : ioModes.entrySet()) {
            if (entry.getValue() != LargeMachineIo.OUTPUT) {
                continue;
            }
            BlockPos pos = entry.getKey();
            outs[index++] = pos.getX();
            outs[index++] = pos.getY();
            outs[index++] = pos.getZ();
        }
        output.putIntArray("large_io_output", outs);
        output.putBoolean("working", working);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ioModes.clear();
        int[] outs = input.getIntArray("large_io_output").orElse(new int[0]);
        for (int i = 0; i + 2 < outs.length; i += 3) {
            ioModes.put(new BlockPos(outs[i], outs[i + 1], outs[i + 2]), LargeMachineIo.OUTPUT);
        }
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
