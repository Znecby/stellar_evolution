package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.recipe.data.ProcessRecipeData;
import dev.znecby.stellar_evolution.tank.TankBlockEntity;
import dev.znecby.stellar_evolution.thermal.ThermalLoad;
import dev.znecby.stellar_evolution.thermal.ThermalNetwork;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 蚀刻仪：3×3 共 9 格，最中心（索引 4）是掩膜专属槽，其余 8 格为处理槽（最多 8 并行）。
 *
 * <p>顶部必须有物品容器、底部必须有本模组储罐、中心掩膜槽必须非空；
 * 配方若声明 {@code fluid_per_tick}，按活跃槽合计每 tick 从底部储罐连续抽取，
 * 缺液 / 流体不对 / 量不足时耗液槽进度归零。配方可选的 {@code mask} 字段用于限定具体掩膜物品。
 * 产物概率 {@code chance} 小于 1 时，完成一次按概率产出：未命中仍消耗输入（及已耗流体）。
 */
public class EtcherBlockEntity extends AbstractChipMachineBlockEntity {
    public static final int TOTAL_SLOTS = 9;
    public static final int MASK_SLOT = 4;
    /** 除中心掩膜槽外的 8 个处理槽索引。 */
    private static final int[] PROCESS_SLOTS = {0, 1, 2, 3, 5, 6, 7, 8};

    private final double[] progress = new double[TOTAL_SLOTS];
    private ChipMachineState state = ChipMachineState.NO_CONTAINER;
    private int jadeRemaining = -1;
    private double jadeProgress;

    public EtcherBlockEntity(BlockPos pos, BlockState state) {
        super(ChipBlocks.ETCHER_ENTITY.get(), pos, state, TOTAL_SLOTS);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EtcherBlockEntity etcher) {
        if (level.isClientSide()) {
            etcher.tickClientAnimation();
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            etcher.onThermalTick(ThermalNetwork.loadAt(serverLevel, pos));
            etcher.syncWorking();
        }
    }

    @Override
    public ChipMachineState state() {
        return state;
    }

    @Override
    public int jadeRemainingTicks() {
        return jadeRemaining;
    }

    @Override
    public double jadeProgress() {
        return jadeProgress;
    }

    @Override
    public void onThermalTick(ThermalLoad load) {
        if (!(getLevel() instanceof ServerLevel level)) {
            return;
        }
        ThermalNetwork.syncAlarm(level, getBlockPos());

        if (!topItemTarget()) {
            resetAll(ChipMachineState.NO_CONTAINER);
            return;
        }
        TankBlockEntity tank = tankBelow();
        if (tank == null) {
            resetAll(ChipMachineState.NO_TANK);
            return;
        }
        ItemStack maskStack = items.get(MASK_SLOT);
        if (maskStack.isEmpty() || !maskStack.is(ChipTags.ETCH_MASKS)) {
            resetAll(ChipMachineState.NO_MASK);
            return;
        }
        double speed = speedFor(load);
        if (speed <= 0.0D) {
            resetAll(ChipMachineState.NO_HEAT);
            return;
        }

        List<ProcessRecipe> recipes = ProcessRecipeData.server().recipes(ChipMachineKind.ETCHER);
        ProcessRecipe.Etcher[] matched = new ProcessRecipe.Etcher[TOTAL_SLOTS];
        int candidates = 0;
        for (int slot : PROCESS_SLOTS) {
            ItemStack input = items.get(slot);
            if (input.isEmpty()) {
                progress[slot] = 0.0D;
                continue;
            }
            ProcessRecipe.Etcher recipe = findRecipe(recipes, input, maskStack);
            if (recipe == null || !itemOutputReady(recipe.output())) {
                progress[slot] = 0.0D;
                continue;
            }
            matched[slot] = recipe;
            candidates++;
        }
        if (candidates == 0) {
            resetAll(ChipMachineState.WAITING);
            return;
        }

        FluidStack tankFluid = tank.fluid();
        long fluidNeed = 0L;
        boolean fluidBlocked = false;
        for (int slot : PROCESS_SLOTS) {
            ProcessRecipe.Etcher recipe = matched[slot];
            if (recipe == null) {
                continue;
            }
            FluidStack req = recipe.fluidPerTick();
            if (req.isEmpty()) {
                continue;
            }
            if (FluidStack.isSameFluidSameComponents(tankFluid, req)) {
                fluidNeed += req.getAmount();
            } else {
                fluidBlocked = true;
            }
        }
        boolean fluidOk = true;
        if (fluidNeed > 0L) {
            if (tankFluid.getAmount() < fluidNeed) {
                fluidOk = false;
                fluidBlocked = true;
            } else {
                FluidStack total = tankFluid.copyWithAmount((int) fluidNeed);
                fluidOk = tankDrain(tank, total);
                if (!fluidOk) {
                    fluidBlocked = true;
                }
            }
        }

        int active = 0;
        boolean flowBlocked = false;
        double bestFraction = -1.0D;
        int bestRemaining = -1;
        double bestProgress = 0.0D;
        for (int slot : PROCESS_SLOTS) {
            ProcessRecipe.Etcher recipe = matched[slot];
            if (recipe == null) {
                continue;
            }
            FluidStack req = recipe.fluidPerTick();
            if (!req.isEmpty() && (!fluidOk || !FluidStack.isSameFluidSameComponents(tankFluid, req))) {
                progress[slot] = 0.0D;
                continue;
            }
            if (load.flowRate() < recipe.minFlowRate()) {
                flowBlocked = true;
                progress[slot] = 0.0D;
                continue;
            }
            double slotSpeed = speedFor(load, recipe.baseFlowRate());
            if (slotSpeed <= 0.0D) {
                flowBlocked = true;
                progress[slot] = 0.0D;
                continue;
            }
            active++;
            progress[slot] = Math.min(recipe.ticks(), progress[slot] + slotSpeed);
            if (progress[slot] >= recipe.ticks()) {
                if (itemOutputReady(recipe.output())) {
                    if (recipe.chance() >= 1.0D || level.getRandom().nextDouble() < recipe.chance()) {
                        insertItemOutput(recipe.output());
                    }
                    shrink(slot, recipe.input().getCount());
                }
                progress[slot] = 0.0D;
            }
            double fraction = progress[slot] / recipe.ticks();
            if (fraction > bestFraction) {
                bestFraction = fraction;
                bestProgress = fraction;
                bestRemaining = (int) Math.ceil((recipe.ticks() - progress[slot]) / slotSpeed);
            }
        }

        if (active > 0) {
            state = ChipMachineState.WORKING;
            jadeProgress = Math.min(1.0D, Math.max(0.0D, bestProgress));
            jadeRemaining = Math.max(0, bestRemaining);
        } else {
            state = fluidBlocked ? ChipMachineState.NO_FLUID
                    : flowBlocked ? ChipMachineState.NO_HEAT
                    : ChipMachineState.WAITING;
            jadeProgress = 0.0D;
            jadeRemaining = -1;
        }
    }

    /**
     * 同时按「输入物品」和「槽内已装掩膜」匹配：同一输入（P / N 型硅板）配不同颜色的玻璃板可得到不同晶圆。
     */
    private static ProcessRecipe.Etcher findRecipe(List<ProcessRecipe> recipes, ItemStack input, ItemStack mask) {
        for (ProcessRecipe recipe : recipes) {
            if (recipe instanceof ProcessRecipe.Etcher etcher
                    && ItemStack.isSameItemSameComponents(input, etcher.input())
                    && input.getCount() >= etcher.input().getCount()
                    && (etcher.mask() == null || mask.is(etcher.mask()))) {
                return etcher;
            }
        }
        return null;
    }

    private void resetAll(ChipMachineState newState) {
        for (int slot : PROCESS_SLOTS) {
            progress[slot] = 0.0D;
        }
        state = newState;
        jadeProgress = 0.0D;
        jadeRemaining = -1;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < progress.length; i++) {
            progress[i] = 0.0D;
        }
        jadeProgress = 0.0D;
        jadeRemaining = -1;
    }
}
