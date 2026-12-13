package dev.znecby.stellar_evolution.ae2compat;

import dev.znecby.stellar_evolution.StellarEvolution;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * ME 样板端口的 Jade 服务端数据：只写一个状态枚举名，客户端按名字选翻译键。
 */
public final class MePatternPortJadeData implements IServerDataProvider<BlockAccessor> {
    public static final MePatternPortJadeData INSTANCE = new MePatternPortJadeData();
    public static final String STATUS = "MePortStatus";

    private static final Identifier UID = StellarEvolution.id("me_pattern_port_data");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof MePatternPortBlockEntity port) {
            data.putString(STATUS, port.status().name());
        }
    }

    private MePatternPortJadeData() {}
}
