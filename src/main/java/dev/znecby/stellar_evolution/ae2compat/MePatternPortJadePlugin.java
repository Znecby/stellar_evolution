package dev.znecby.stellar_evolution.ae2compat;

import dev.znecby.stellar_evolution.StellarEvolution;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * ME 样板端口的 Jade 入口：服务端写状态、客户端画一行状态。
 * <p>不要加 private 构造器：Jade 通过反射实例化插件类。
 */
@WailaPlugin(StellarEvolution.MOD_ID)
public final class MePatternPortJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MePatternPortJadeData.INSTANCE, MePatternPortBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MePatternPortJadeProvider.INSTANCE, MePatternPortBlock.class);
    }
}
