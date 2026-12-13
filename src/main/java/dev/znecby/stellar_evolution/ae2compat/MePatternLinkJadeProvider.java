package dev.znecby.stellar_evolution.ae2compat;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * AE2 样板链接的 Jade <strong>客户端显示</strong>：在机械管上补一行状态 ——
 * 「已连接样板供应器 / 未连接样板供应器 / 多个样板供应器」，有缓冲时再加一行数量。
 *
 * <p>数值全部来自 {@link MePatternLinkJadeData} 的服务端数据；没装 AE2 时服务端不写数据，这里也就不显示。
 */
public final class MePatternLinkJadeProvider implements IBlockComponentProvider {
    /** 单例（无状态）。 */
    public static final MePatternLinkJadeProvider INSTANCE = new MePatternLinkJadeProvider();

    @Override
    public Identifier getUid() {
        return MePatternLinkJadeData.UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(MePatternLinkJadeData.STATUS)) {
            return;
        }
        int status = data.getIntOr(MePatternLinkJadeData.STATUS, 0);
        if (status == MePatternLinkManager.Status.OK.ordinal()) {
            String provider = data.getStringOr(MePatternLinkJadeData.PROVIDER, "");
            tooltip.add(provider.isEmpty()
                    ? Component.translatable("stellar_evolution.jade.me_link.ok")
                            .withStyle(ChatFormatting.GREEN)
                    : Component.translatable("stellar_evolution.jade.me_link.ok_named",
                            Component.translatable(provider)).withStyle(ChatFormatting.GREEN));
        } else if (status == MePatternLinkManager.Status.MULTIPLE_PROVIDERS.ordinal()) {
            tooltip.add(Component.translatable("stellar_evolution.jade.me_link.multiple_providers")
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("stellar_evolution.jade.me_link.no_provider")
                    .withStyle(ChatFormatting.YELLOW));
        }
        long input = data.getLongOr(MePatternLinkJadeData.INPUT, 0L);
        long output = data.getLongOr(MePatternLinkJadeData.OUTPUT, 0L);
        if (input > 0L || output > 0L) {
            tooltip.add(Component.translatable("stellar_evolution.jade.me_link.buffer", input, output)
                    .withStyle(ChatFormatting.GRAY));
        }
        long fluidInput = data.getLongOr(MePatternLinkJadeData.FLUID_INPUT, 0L);
        long fluidOutput = data.getLongOr(MePatternLinkJadeData.FLUID_OUTPUT, 0L);
        if (fluidInput > 0L || fluidOutput > 0L) {
            tooltip.add(Component.translatable("stellar_evolution.jade.me_link.fluid_buffer", fluidInput, fluidOutput)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private MePatternLinkJadeProvider() {}
}
