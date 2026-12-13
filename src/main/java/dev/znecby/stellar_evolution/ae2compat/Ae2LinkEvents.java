package dev.znecby.stellar_evolution.ae2compat;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.pipe.PipeBlocks;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * AE2 样板供应器<strong>直连机械管</strong>的事件挂接。
 *
 * <p>两部分：
 * <ol>
 *   <li>机械管方块注册 {@code Capabilities.Item.BLOCK}：AE2 供应器贴管后，它推料时拿到的就是
 *       管网虚拟输入缓冲（{@link MePatternLinkManager.Link#externalInput()}，只可插入）；</li>
 *   <li>服务端每 tick 驱动 {@link MePatternLinkManager#tick}：把产物 / 静置剩料回推供应器返回槽。</li>
 * </ol>
 *
 * <p>整条链路由 {@link Ae2LinkHooks#AE2_LOADED} 守卫：<strong>无 AE2 时不注册任何行为</strong>，
 * 机械管照旧只是物流管。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID)
public final class Ae2LinkEvents {
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!Ae2LinkHooks.AE2_LOADED) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            MePatternLinkManager.get(level).tick(level);
        }
    }

    /** 机械管对外能力：样板供应器贴管推料（物品 / 流体）走虚拟输入缓冲；管子没接机器 / 没装 AE2 时返回 null。 */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.Item.BLOCK,
                (level, pos, state, blockEntity, side) -> level instanceof ServerLevel serverLevel
                        ? MePatternLinkManager.get(serverLevel).externalInputFor(serverLevel, pos)
                        : null,
                PipeBlocks.MACHINE_PIPE.get());
        event.registerBlock(Capabilities.Fluid.BLOCK,
                (level, pos, state, blockEntity, side) -> level instanceof ServerLevel serverLevel
                        ? MePatternLinkManager.get(serverLevel).externalFluidInputFor(serverLevel, pos)
                        : null,
                PipeBlocks.MACHINE_PIPE.get());
    }

    private Ae2LinkEvents() {}
}
