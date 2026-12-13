package dev.znecby.stellar_evolution.ae2compat;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.pipe.MachinePipeBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * AE2 样板链接的 Jade 入口：把状态行挂在<strong>机械管</strong>上（面板本身仍是那条管）。
 *
 * <p>与热压差 HUD 分属两条独立的 Jade 组件（数据 {@link MePatternLinkJadeData}、
 * 显示 {@link MePatternLinkJadeProvider}），互不干扰。
 *
 * <p><strong>别给它加 private 构造器</strong>：Jade 反射实例化插件类，拿不到无参构造会在加载期崩客户端。
 */
@WailaPlugin(StellarEvolution.MOD_ID)
public final class MePatternLinkJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MePatternLinkJadeData.INSTANCE, MachinePipeBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MePatternLinkJadeProvider.INSTANCE, MachinePipeBlock.class);
    }
}
