package dev.znecby.stellar_evolution.ae2compat;

import com.mojang.serialization.Codec;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.large.LargeMachine;
import dev.znecby.stellar_evolution.large.LargeMachines;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * AE2 样板供应器 ↔ 机械管网的<strong>虚拟缓冲</strong>（每个关卡一份 {@link SavedData}，按机器原点记账）。
 *
 * <p>工作方式（不新增任何方块）：
 * <ol>
 *   <li>样板供应器<strong>直接贴着机械管</strong>即可 —— 机械管对外暴露 {@code Capabilities.Item.BLOCK}，
 *       返回本类 {@link Link#externalInput()}（只可插入）。供应器推料时料落进 <strong>输入缓冲</strong>；</li>
 *   <li>大机器把输入缓冲当作自己的输入容器（见 {@code LargeMachineItemHandler#appendExtraRefs}），
 *       从里面取料、把产物放进 <strong>输出缓冲</strong>；</li>
 *   <li>本类每 tick 把输出缓冲（产物）推回供应器的<strong>返回槽</strong>；输入缓冲静置
 *       {@value #IDLE_RETURN_TICKS} tick 仍有剩料时也回推，避免配方对不上时卡死管网。</li>
 * </ol>
 *
 * <p><strong>一张管网只允许 1 个样板供应器</strong>：扫描整张管网（{@link LargeMachines#machinePipes}）六面贴着的
 * 供应器，0 个 = {@link Status#NO_PROVIDER}、1 个 = {@link Status#OK}、多个 = {@link Status#MULTIPLE_PROVIDERS}
 * （停止工作，Jade 报错）。
 *
 * <p>供应器识别 / 回推都在 {@link Ae2LinkHooks} 后面，<strong>无 AE2 时本类不会创建任何 link</strong>。
 */
public final class MePatternLinkManager extends SavedData {
    /** 虚拟缓冲槽数（输入 / 输出各一份）。 */
    public static final int SLOTS = 18;
    /** 流体虚拟缓冲每格容量（mB）：一次合成的流体输入 / 产物通常 ≤ 几桶。 */
    public static final int FLUID_SLOT_CAPACITY = 8000;
    /** 输入缓冲静置多少 tick 后把剩料回推供应器。 */
    public static final int IDLE_RETURN_TICKS = 600;
    /** 管网供应器重扫间隔（tick）。 */
    private static final int SCAN_INTERVAL = 20;

    private static final Codec<MePatternLinkManager> CODEC =
            CompoundTag.CODEC.xmap(MePatternLinkManager::new, MePatternLinkManager::save);

    public static final SavedDataType<MePatternLinkManager> TYPE =
            new SavedDataType<>(StellarEvolution.id("me_pattern_links"),
                    MePatternLinkManager::new, CODEC);

    /** 管网状态（Jade 直接按序数显示）。 */
    public enum Status {
        /** 管网上没有样板供应器。 */
        NO_PROVIDER,
        /** 正常：恰好 1 个样板供应器。 */
        OK,
        /** 管网上贴了多个样板供应器（只允许 1 个）。 */
        MULTIPLE_PROVIDERS
    }

    /** 一台机器的样板链接：供应器坐标 + 输入 / 输出缓冲 + 状态。 */
    public static final class Link {
        private final ItemStacksResourceHandler input = new ItemStacksResourceHandler(SLOTS);
        private final ItemStacksResourceHandler output = new ItemStacksResourceHandler(SLOTS);
        private final ResourceHandler<ItemResource> externalInput = new ExternalInput();
        /** 流体缓冲：样板里的流体输入 / 机器的流体产物同样回推供应器返回槽。 */
        private final FluidStacksResourceHandler fluidInput =
                new FluidStacksResourceHandler(SLOTS, FLUID_SLOT_CAPACITY);
        private final FluidStacksResourceHandler fluidOutput =
                new FluidStacksResourceHandler(SLOTS, FLUID_SLOT_CAPACITY);
        private final ResourceHandler<FluidResource> externalFluidInput = new ExternalFluidInput();
        @Nullable
        private BlockPos providerPos;
        private Status status = Status.NO_PROVIDER;
        /** 链接已注销（机器 / 管网没了）：外露的旧句柄必须拒绝写入。 */
        private boolean active = true;
        private long lastInputChange;
        private long inputStamp;
        private long lastFluidInputChange;
        private long fluidInputStamp;
        private long savedStamp;
        /** 上次扫描时刻；初始为 {@code -SCAN_INTERVAL}，让新链接 / 刚读档的链接在下一 tick 立刻重扫。 */
        private long lastScan = -SCAN_INTERVAL;

        public Status status() {
            return status;
        }

        @Nullable
        public BlockPos providerPos() {
            return providerPos;
        }

        public ItemStacksResourceHandler input() {
            return input;
        }

        public ItemStacksResourceHandler output() {
            return output;
        }

        /** 机械管对外暴露的句柄：<strong>只可插入</strong>，状态不是 {@link Status#OK} 时拒绝。 */
        public ResourceHandler<ItemResource> externalInput() {
            return externalInput;
        }

        public long inputAmount() {
            return amount(input);
        }

        public long outputAmount() {
            return amount(output);
        }

        public FluidStacksResourceHandler fluidInput() {
            return fluidInput;
        }

        public FluidStacksResourceHandler fluidOutput() {
            return fluidOutput;
        }

        /** 机械管对外暴露的<strong>流体</strong>句柄：只可插入，状态不是 OK 时拒绝。 */
        public ResourceHandler<FluidResource> externalFluidInput() {
            return externalFluidInput;
        }

        public long fluidInputAmount() {
            return amount(fluidInput);
        }

        public long fluidOutputAmount() {
            return amount(fluidOutput);
        }

        /** 只可插入的管道句柄：AE2 供应器贴管推料走这里。 */
        private final class ExternalInput implements ResourceHandler<ItemResource> {
            @Override
            public int size() {
                return input.size();
            }

            @Override
            public ItemResource getResource(int index) {
                return input.getResource(index);
            }

            @Override
            public long getAmountAsLong(int index) {
                return input.getAmountAsLong(index);
            }

            @Override
            public long getCapacityAsLong(int index, ItemResource resource) {
                return input.getCapacityAsLong(index, resource);
            }

            @Override
            public boolean isValid(int index, ItemResource resource) {
                return input.isValid(index, resource);
            }

            @Override
            public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
                if (!active || status != Status.OK) {
                    return 0;
                }
                return input.insert(index, resource, amount, transaction);
            }

            @Override
            public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
                return 0;   // 管道只是入口：别的管道不能从这里抽料
            }
        }

        /** 流体的只可插入句柄：AE2 样板里的流体输入走这里。 */
        private final class ExternalFluidInput implements ResourceHandler<FluidResource> {
            @Override
            public int size() {
                return fluidInput.size();
            }

            @Override
            public FluidResource getResource(int index) {
                return fluidInput.getResource(index);
            }

            @Override
            public long getAmountAsLong(int index) {
                return fluidInput.getAmountAsLong(index);
            }

            @Override
            public long getCapacityAsLong(int index, FluidResource resource) {
                return fluidInput.getCapacityAsLong(index, resource);
            }

            @Override
            public boolean isValid(int index, FluidResource resource) {
                return fluidInput.isValid(index, resource);
            }

            @Override
            public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
                if (!active || status != Status.OK) {
                    return 0;
                }
                return fluidInput.insert(index, resource, amount, transaction);
            }

            @Override
            public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
                return 0;
            }
        }
    }

    private final Map<Long, Link> links = new HashMap<>();

    public MePatternLinkManager() {}

    private MePatternLinkManager(CompoundTag root) {
        for (String key : root.keySet()) {
            long originKey;
            try {
                originKey = Long.parseLong(key);
            } catch (NumberFormatException ignored) {
                continue;   // 坏键直接跳过，不阻塞整份存档
            }
            CompoundTag tag = root.getCompoundOrEmpty(key);
            Link link = new Link();
            if (tag.contains("Provider")) {
                link.providerPos = BlockPos.of(tag.getLongOr("Provider", 0L));
            }
            readStacks(link.input, tag.getListOrEmpty("Input"));
            readStacks(link.output, tag.getListOrEmpty("Output"));
            readFluids(link.fluidInput, tag.getListOrEmpty("FluidInput"));
            readFluids(link.fluidOutput, tag.getListOrEmpty("FluidOutput"));
            link.lastInputChange = tag.getLongOr("Idle", 0L);
            link.lastFluidInputChange = tag.getLongOr("FluidIdle", 0L);
            link.inputStamp = stamp(link.input);
            link.fluidInputStamp = stamp(link.fluidInput);
            link.savedStamp = link.inputStamp * 31L + stamp(link.output)
                    + link.fluidInputStamp * 31L + stamp(link.fluidOutput);
            links.put(originKey, link);
        }
    }

    private CompoundTag save() {
        CompoundTag root = new CompoundTag();
        for (Map.Entry<Long, Link> entry : links.entrySet()) {
            Link link = entry.getValue();
            if (!link.active) {
                continue;
            }
            CompoundTag tag = new CompoundTag();
            if (link.providerPos != null) {
                tag.putLong("Provider", link.providerPos.asLong());
            }
            tag.put("Input", encodeStacks(link.input));
            tag.put("Output", encodeStacks(link.output));
            tag.put("FluidInput", encodeFluids(link.fluidInput));
            tag.put("FluidOutput", encodeFluids(link.fluidOutput));
            tag.putLong("Idle", link.lastInputChange);
            tag.putLong("FluidIdle", link.lastFluidInputChange);
            root.put(Long.toString(entry.getKey()), tag);
        }
        return root;
    }

    public static MePatternLinkManager get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    /** 机器名下的链接（没有则 null）；机器自己取缓冲用，不触发扫描。 */
    @Nullable
    public Link activeLink(BlockPos origin) {
        Link link = links.get(origin.asLong());
        return link != null && link.active ? link : null;
    }

    /**
     * 机械管对外物品能力的入口：管子属于某台机器时返回该机器链接的输入句柄（必要时创建并立刻扫描一次）。
     * <p>返回非 null 的句柄后，状态变化（供应器接上 / 拆掉 / 重复）由句柄内部的 {@link Link#status} 动态决定，
     * 不需要让能力缓存失效。
     */
    @Nullable
    public ResourceHandler<ItemResource> externalInputFor(ServerLevel level, BlockPos pipePos) {
        if (!Ae2LinkHooks.AE2_LOADED) {
            return null;
        }
        BlockPos origin = LargeMachines.pipeOwner(level, pipePos);
        if (origin == null) {
            return null;
        }
        ResourceHandler<ItemResource> handler = linkFor(level, origin).externalInput();
        return handler;
    }

    /**
     * 机械管对外<strong>流体</strong>能力的入口：样板里的流体输入（水 / 酸等）推进管网虚拟流体缓冲。
     * <p>与物品入口同口径：管子不属于机器 / 未装 AE2 时返回 null。
     */
    @Nullable
    public ResourceHandler<FluidResource> externalFluidInputFor(ServerLevel level, BlockPos pipePos) {
        if (!Ae2LinkHooks.AE2_LOADED) {
            return null;
        }
        BlockPos origin = LargeMachines.pipeOwner(level, pipePos);
        if (origin == null) {
            return null;
        }
        return linkFor(level, origin).externalFluidInput();
    }

    /**
     * 取（必要时创建）某台机器的链接；AE2 未加载时返回 null。
     * <p>新建链接会立刻扫描一次管网，保证「供应器第一次推料」就能命中。
     */
    @Nullable
    public Link linkFor(ServerLevel level, BlockPos origin) {
        if (!Ae2LinkHooks.AE2_LOADED) {
            return null;
        }
        Link existing = links.get(origin.asLong());
        if (existing != null && existing.active) {
            return existing;
        }
        Link link = new Link();
        links.put(origin.asLong(), link);
        LargeMachine machine = LargeMachines.machineAt(level, origin);
        if (machine != null) {
            scan(level, machine, link, level.getGameTime());
        }
        setDirty();
        return link;
    }

    /** 每 tick：重扫供应器、把产物 / 静置剩料回推供应器返回槽。 */
    public void tick(ServerLevel level) {
        if (!Ae2LinkHooks.AE2_LOADED || links.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        Iterator<Map.Entry<Long, Link>> iterator = links.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Long, Link> entry = iterator.next();
            BlockPos origin = BlockPos.of(entry.getKey());
            Link link = entry.getValue();
            if (!link.active) {
                iterator.remove();
                setDirty();
                continue;
            }
            LargeMachine machine = LargeMachines.machineAt(level, origin);
            if (machine == null || now - link.lastScan >= SCAN_INTERVAL) {
                if (machine == null || !scan(level, machine, link, now)) {
                    // 机器没了 / 管网没了：注销链接，外露的旧句柄会自动拒写
                    link.active = false;
                    iterator.remove();
                    setDirty();
                    continue;
                }
            }

            if (link.status == Status.OK && link.providerPos != null) {
                if (amount(link.output) > 0L) {
                    Ae2LinkHooks.pushToReturn(level, link.providerPos, link.output);
                }
                if (amount(link.fluidOutput) > 0L) {
                    Ae2LinkHooks.pushFluidsToReturn(level, link.providerPos, link.fluidOutput);
                }
                long inputStamp = stamp(link.input);
                if (inputStamp != link.inputStamp) {
                    link.inputStamp = inputStamp;
                    link.lastInputChange = now;
                } else if (now - link.lastInputChange > IDLE_RETURN_TICKS && amount(link.input) > 0L) {
                    Ae2LinkHooks.pushToReturn(level, link.providerPos, link.input);
                }
                long fluidStamp = stamp(link.fluidInput);
                if (fluidStamp != link.fluidInputStamp) {
                    link.fluidInputStamp = fluidStamp;
                    link.lastFluidInputChange = now;
                } else if (now - link.lastFluidInputChange > IDLE_RETURN_TICKS && amount(link.fluidInput) > 0L) {
                    Ae2LinkHooks.pushFluidsToReturn(level, link.providerPos, link.fluidInput);
                }
            }

            long savedStamp = stamp(link.input) * 31L + stamp(link.output)
                    + stamp(link.fluidInput) * 31L + stamp(link.fluidOutput);
            if (savedStamp != link.savedStamp) {
                link.savedStamp = savedStamp;
                setDirty();
            }
        }
    }

    /** 重扫管网贴着的供应器；返回 false 表示管网已经不存在（链接该注销）。 */
    private boolean scan(ServerLevel level, LargeMachine machine, Link link, long now) {
        link.lastScan = now;
        Set<BlockPos> pipes = LargeMachines.machinePipes(level, machine);
        if (pipes.isEmpty()) {
            return false;
        }
        List<BlockPos> providers = Ae2LinkHooks.findProviders(level, pipes);
        Status old = link.status;
        if (providers.size() == 1) {
            link.status = Status.OK;
            link.providerPos = providers.get(0);
        } else {
            link.status = providers.isEmpty() ? Status.NO_PROVIDER : Status.MULTIPLE_PROVIDERS;
            link.providerPos = null;
        }
        if (old != link.status) {
            setDirty();
        }
        return true;
    }

    // ------------------------------------------------------------------ 存档

    private static final Codec<ItemStack> STACK_CODEC = ItemStack.OPTIONAL_CODEC;

    private static ListTag encodeStacks(ItemStacksResourceHandler handler) {
        ListTag list = new ListTag();
        for (int i = 0; i < handler.size(); i++) {
            ItemResource resource = handler.getResource(i);
            long amount = handler.getAmountAsLong(i);
            Tag tag = resource.isEmpty() || amount <= 0L
                    ? new CompoundTag()
                    : STACK_CODEC.encodeStart(NbtOps.INSTANCE, resource.toStack((int) Math.min(amount, 64)))
                            .result().orElseGet(CompoundTag::new);
            list.add(tag);
        }
        return list;
    }

    private static void readStacks(ItemStacksResourceHandler handler, ListTag list) {
        for (int i = 0; i < handler.size() && i < list.size(); i++) {
            Optional<ItemStack> parsed = STACK_CODEC.parse(NbtOps.INSTANCE, list.get(i)).result();
            if (parsed.isEmpty() || parsed.get().isEmpty()) {
                continue;
            }
            ItemStack stack = parsed.get();
            handler.set(i, ItemResource.of(stack), stack.getCount());
        }
    }

    private static long amount(ItemStacksResourceHandler handler) {
        long total = 0L;
        for (int i = 0; i < handler.size(); i++) {
            total += handler.getAmountAsLong(i);
        }
        return total;
    }

    /** 内容指纹：资源 + 数量，用来判断缓冲有没有变化（静置回推 / 标脏）。 */
    private static long stamp(ItemStacksResourceHandler handler) {
        long stamp = 1L;
        for (int i = 0; i < handler.size(); i++) {
            ItemResource resource = handler.getResource(i);
            long amount = handler.getAmountAsLong(i);
            stamp = stamp * 31L + (resource.isEmpty() ? 0L : resource.hashCode());
            stamp = stamp * 31L + amount;
        }
        return stamp;
    }

    // ---- 流体缓冲（与物品同口径：逐格编码，空槽存空 CompoundTag）

    private static ListTag encodeFluids(FluidStacksResourceHandler handler) {
        ListTag list = new ListTag();
        for (int i = 0; i < handler.size(); i++) {
            FluidResource resource = handler.getResource(i);
            long amount = handler.getAmountAsLong(i);
            Tag tag = resource.isEmpty() || amount <= 0L
                    ? new CompoundTag()
                    : FluidStack.CODEC.encodeStart(NbtOps.INSTANCE,
                            resource.toStack((int) Math.min(amount, Integer.MAX_VALUE)))
                            .result().orElseGet(CompoundTag::new);
            list.add(tag);
        }
        return list;
    }

    private static void readFluids(FluidStacksResourceHandler handler, ListTag list) {
        for (int i = 0; i < handler.size() && i < list.size(); i++) {
            Optional<FluidStack> parsed = FluidStack.CODEC.parse(NbtOps.INSTANCE, list.get(i)).result();
            if (parsed.isEmpty() || parsed.get().isEmpty()) {
                continue;
            }
            FluidStack stack = parsed.get();
            handler.set(i, FluidResource.of(stack), stack.getAmount());
        }
    }

    private static long amount(FluidStacksResourceHandler handler) {
        long total = 0L;
        for (int i = 0; i < handler.size(); i++) {
            total += handler.getAmountAsLong(i);
        }
        return total;
    }

    private static long stamp(FluidStacksResourceHandler handler) {
        long stamp = 1L;
        for (int i = 0; i < handler.size(); i++) {
            FluidResource resource = handler.getResource(i);
            long amount = handler.getAmountAsLong(i);
            stamp = stamp * 31L + (resource.isEmpty() ? 0L : resource.hashCode());
            stamp = stamp * 31L + amount;
        }
        return stamp;
    }
}
