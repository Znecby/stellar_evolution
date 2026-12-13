package dev.znecby.stellar_evolution.large;

import dev.znecby.stellar_evolution.ae2compat.Ae2LinkHooks;
import dev.znecby.stellar_evolution.ae2compat.MePatternLinkManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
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

    // ------------------------------------------------------------------ AE2 ME 接口（按资源直连）

    @Override
    protected long extraInputCount(Level level, ItemResource resource) {
        long total = 0L;
        for (BlockPos pos : meInterfaces(level)) {
            total += Ae2LinkHooks.interfaceItemCount(level, pos, resource);
        }
        return total;
    }

    @Override
    protected int extractExtraInput(Level level, ItemResource resource, int amount, TransactionContext transaction) {
        int moved = 0;
        for (BlockPos pos : meInterfaces(level)) {
            moved += Ae2LinkHooks.interfaceItemExtract(level, pos, resource, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    @Nullable
    @Override
    protected ItemResource firstExtraInput(Level level, Predicate<ItemResource> predicate) {
        for (BlockPos pos : meInterfaces(level)) {
            ItemResource found = Ae2LinkHooks.interfaceFirstItem(level, pos, predicate);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Override
    protected int extractExtraInput(Level level, Predicate<ItemResource> predicate, int amount,
                                    TransactionContext transaction) {
        int moved = 0;
        for (BlockPos pos : meInterfaces(level)) {
            moved += Ae2LinkHooks.interfaceItemExtract(level, pos, predicate, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    @Override
    protected int insertExtraOutputs(Level level, ItemResource resource, int amount,
                                     TransactionContext transaction) {
        int moved = 0;
        for (BlockPos pos : meInterfaces(level)) {
            moved += Ae2LinkHooks.interfaceItemInsert(level, pos, resource, amount - moved, transaction);
            if (moved >= amount) {
                break;
            }
        }
        return moved;
    }

    /**
     * 机械管网里的 AE2 ME 接口位置。
     * <p>接口<strong>固定双向</strong>（输入 / 输出同时生效），不跟随剪刀切换的方向：
     * 机器可按配方取料，产物也能写回同一接口（AE2 会把多出的库存推回网络）。
     */
    private List<BlockPos> meInterfaces(Level level) {
        if (!(level instanceof ServerLevel) || !Ae2LinkHooks.AE2_LOADED) {
            return List.of();
        }
        List<BlockPos> out = new ArrayList<>();
        for (LargeMachines.Connected connected : LargeMachines.connectedContainers(level, machine)) {
            if (connected.fluid() || !Ae2LinkHooks.isInterfaceAt(level, connected.pos())) {
                continue;
            }
            out.add(connected.pos());
        }
        return out;
    }

    @Override
    protected ItemResource empty() {
        return ItemResource.EMPTY;
    }
}
