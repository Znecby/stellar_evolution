package dev.znecby.stellar_evolution.large;

import dev.znecby.stellar_evolution.ae2compat.Ae2LinkHooks;
import dev.znecby.stellar_evolution.ae2compat.MePatternLinkManager;
import dev.znecby.stellar_evolution.tank.GrateSource;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * 大机器的<strong>流体能力</strong>：物流网络里储罐（流体容器）的合并视图。
 * 输入罐只可灌入、输出罐只可抽出（见 {@link LargeMachineHandler}）。
 */
public final class LargeMachineFluidHandler extends LargeMachineHandler<FluidResource> {
    public LargeMachineFluidHandler(LargeMachine machine) {
        super(machine);
    }

    /**
     * AE2 样板链接的<strong>流体</strong>虚拟缓冲：放在最前（与物品同口径），
     * 样板里的流体输入优先从这里取，机器的流体产物优先写进输出缓冲回推供应器返回槽。
     */
    @Override
    protected void appendExtraRefs(Level level, List<Ref<FluidResource>> list) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        MePatternLinkManager.Link link = MePatternLinkManager.get(serverLevel).activeLink(machine.origin());
        if (link == null) {
            return;
        }
        int index = 0;
        for (int i = 0; i < link.fluidInput().size(); i++) {
            list.add(index++, new Ref<>(link.fluidInput(), i, true, false));
        }
        for (int i = 0; i < link.fluidOutput().size(); i++) {
            list.add(index++, new Ref<>(link.fluidOutput(), i, false, true));
        }
    }

    @Nullable
    @Override
    protected ResourceHandler<FluidResource> handlerAt(Level level, BlockPos pos) {
        // 原版铜格栅没有方块实体：由本模组按「虚拟流体源」接管（含水产水）。
        if (GrateSource.isGrate(level.getBlockState(pos))) {
            return GrateSource.handler(level, pos);
        }
        return level.getCapability(Capabilities.Fluid.BLOCK, pos, null);
    }

    @Override
    protected FluidResource empty() {
        return FluidResource.EMPTY;
    }

    // ------------------------------------------------------------------ AE2 ME 接口（按资源直连）

    @Override
    protected long extraInputCount(Level level, FluidResource resource) {
        long total = 0L;
        for (BlockPos pos : meInterfaces(level)) {
            total += Ae2LinkHooks.interfaceFluidCount(level, pos, resource);
        }
        return total;
    }

    @Override
    protected int extractExtraInput(Level level, FluidResource resource, int amount, TransactionContext transaction) {
        int moved = 0;
        for (BlockPos pos : meInterfaces(level)) {
            moved += Ae2LinkHooks.interfaceFluidExtract(level, pos, resource, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    @Nullable
    @Override
    protected FluidResource firstExtraInput(Level level, Predicate<FluidResource> predicate) {
        for (BlockPos pos : meInterfaces(level)) {
            FluidResource found = Ae2LinkHooks.interfaceFirstFluid(level, pos, predicate);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Override
    protected int extractExtraInput(Level level, Predicate<FluidResource> predicate, int amount,
                                    TransactionContext transaction) {
        int moved = 0;
        for (BlockPos pos : meInterfaces(level)) {
            moved += Ae2LinkHooks.interfaceFluidExtract(level, pos, predicate, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    @Override
    protected int insertExtraOutputs(Level level, FluidResource resource, int amount,
                                     TransactionContext transaction) {
        int moved = 0;
        for (BlockPos pos : meInterfaces(level)) {
            moved += Ae2LinkHooks.interfaceFluidInsert(level, pos, resource, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    /** 机械管网里的 AE2 ME 接口位置（固定双向，不跟随剪刀方向）。 */
    private List<BlockPos> meInterfaces(Level level) {
        if (!(level instanceof ServerLevel) || !Ae2LinkHooks.AE2_LOADED) {
            return List.of();
        }
        List<BlockPos> out = new ArrayList<>();
        for (LargeMachines.Connected connected : LargeMachines.connectedContainers(level, machine)) {
            if (!connected.fluid() || !Ae2LinkHooks.isInterfaceAt(level, connected.pos())) {
                continue;
            }
            out.add(connected.pos());
        }
        return out;
    }

    /**
     * 铜格栅是<strong>虚拟流体源</strong>：机器内部可以从中抽水，但不该出现在对外能力 / Jade 的储罐列表里
     * （否则会显示成「274,877,906,943,987 mB 的水罐」这种十几位数字）。
     */
    @Override
    protected boolean showExternally(Level level, BlockPos pos) {
        return !GrateSource.isGrate(level.getBlockState(pos));
    }
}
