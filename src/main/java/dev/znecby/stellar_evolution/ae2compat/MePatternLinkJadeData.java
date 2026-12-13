package dev.znecby.stellar_evolution.ae2compat;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.large.LargeMachine;
import dev.znecby.stellar_evolution.large.LargeMachines;
import dev.znecby.stellar_evolution.pipe.MachinePipeBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * AE2 样板链接的 Jade <strong>服务端数据</strong>：瞄机械管时，把它所属机器的管网状态写进 NBT
 * （管网上到底连没连样板供应器、缓冲里还有多少料）。
 *
 * <p>数据只在服务端算：供应器坐标 / 管网扫描都依赖服务端世界。客户端显示在
 * {@link MePatternLinkJadeProvider}。
 */
public final class MePatternLinkJadeData implements IServerDataProvider<BlockAccessor> {
    /** 单例（无状态）。 */
    public static final MePatternLinkJadeData INSTANCE = new MePatternLinkJadeData();

    /** Jade 里这条信息的 ID。 */
    public static final Identifier UID = StellarEvolution.id("me_pattern_link");

    /** 管网状态（{@link MePatternLinkManager.Status} 序数）。 */
    public static final String STATUS = "MeStatus";
    /** 虚拟输入缓冲里的物品总数（0 不写）。 */
    public static final String INPUT = "MeIn";
    /** 虚拟输出缓冲里的物品总数（0 不写）。 */
    public static final String OUTPUT = "MeOut";
    /** 虚拟流体输入缓冲总量（mB，0 不写）。 */
    public static final String FLUID_INPUT = "MeFin";
    /** 虚拟流体输出缓冲总量（mB，0 不写）。 */
    public static final String FLUID_OUTPUT = "MeFout";
    /** 已连接供应器的方块名（翻译键）；没有供应器时不写。 */
    public static final String PROVIDER = "MeProv";

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getLevel() instanceof ServerLevel level)
                || !(accessor.getBlock() instanceof MachinePipeBlock)) {
            return;
        }
        LargeMachine machine = LargeMachines.pipeComponentMachine(level, accessor.getPosition());
        if (machine == null) {
            return;   // 没接机器的孤立短管：不显示 AE2 信息
        }
        MePatternLinkManager.Link link = MePatternLinkManager.get(level).linkFor(level, machine.origin());
        if (link == null) {
            return;   // 未装 AE2：功能不启用，也不显示
        }
        data.putInt(STATUS, link.status().ordinal());
        long input = link.inputAmount();
        long output = link.outputAmount();
        if (input > 0L) {
            data.putLong(INPUT, input);
        }
        if (output > 0L) {
            data.putLong(OUTPUT, output);
        }
        long fluidInput = link.fluidInputAmount();
        long fluidOutput = link.fluidOutputAmount();
        if (fluidInput > 0L) {
            data.putLong(FLUID_INPUT, fluidInput);
        }
        if (fluidOutput > 0L) {
            data.putLong(FLUID_OUTPUT, fluidOutput);
        }
        if (link.providerPos() != null) {
            data.putString(PROVIDER, level.getBlockState(link.providerPos()).getBlock().getDescriptionId());
        }
    }

    private MePatternLinkJadeData() {}
}
