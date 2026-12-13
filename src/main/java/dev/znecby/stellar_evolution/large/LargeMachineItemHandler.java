package dev.znecby.stellar_evolution.large;

import dev.znecby.stellar_evolution.ae2compat.MePatternLinkManager;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * 大机器的<strong>物品能力</strong>：物流网络里铜箱子（物品容器）的合并视图。
 * 输入容器只可灌入、输出容器只可抽出（见 {@link LargeMachineHandler}）。
 */
public final class LargeMachineItemHandler extends LargeMachineHandler<ItemResource> {
    public LargeMachineItemHandler(LargeMachine machine) {
        super(machine);
    }

    /** 按物品标签从输入容器抽取（任意原木这类配方用）；返回实际移动数量。 */
    public int extractTagFromInputs(TagKey<Item> tag, int amount, TransactionContext transaction) {
        return extractFromInputs(resource -> resource.toStack(1).is(tag), amount, transaction);
    }

    @Override
    protected void appendExtraRefs(Level level, List<Ref<ItemResource>> list) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        MePatternLinkManager.Link link = MePatternLinkManager.get(serverLevel).activeLink(machine.origin());
        if (link == null) {
            return;
        }
        // AE2 样板链接的虚拟缓冲：输入只进（供应器推料）、输出只出（产物回推供应器返回槽）。
        // 放在最前：有样板供应器时，机器的取料 / 放料优先走 AE2 缓冲（自动合成的产物必须先回 AE2，
        // 否则合成任务会一直等不到产物；输出箱只在缓冲满 / 无链接时才接手）。
        int index = 0;
        for (int i = 0; i < link.input().size(); i++) {
            list.add(index++, new Ref<>(link.input(), i, true, false));
        }
        for (int i = 0; i < link.output().size(); i++) {
            list.add(index++, new Ref<>(link.output(), i, false, true));
        }
    }

    @Nullable
    @Override
    protected ResourceHandler<ItemResource> handlerAt(Level level, BlockPos pos) {
        return LargeMachines.itemHandlerAt(level, pos);
    }

    @Override
    protected ItemResource empty() {
        return ItemResource.EMPTY;
    }
}
