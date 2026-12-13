package dev.znecby.stellar_evolution.ae2compat;

import dev.znecby.stellar_evolution.StellarEvolution;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * ME 样板端口的 Jade 状态行：正常绿色，其它（未装 AE2 / 未接管 / 多供应器 / 多端口）红色。
 */
public enum MePatternPortJadeProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = StellarEvolution.id("me_pattern_port_status");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        String status = accessor.getServerData().getStringOr(MePatternPortJadeData.STATUS, "");
        if (status.isEmpty()) {
            return;
        }
        boolean ok = MePatternPortBlockEntity.Status.OK.name().equals(status);
        tooltip.add(Component.translatable("stellar_evolution.jade.me_port." + status.toLowerCase(Locale.ROOT))
                .withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
