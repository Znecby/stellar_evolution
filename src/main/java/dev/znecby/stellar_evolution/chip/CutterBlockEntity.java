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
 * 切割机：9 格输入（每格独立并行，最多 9 路）+ 左右各 1 个刀具槽。
 *
 * <p>顶部必须有物品容器、底部必须有本模组储罐；左右两个刀具槽都必须装有物品才工作。
 * 配方若声明 {@code fluid_per_tick}，按活跃槽合计每 tick 从底部储罐连续抽取；
 * 储罐缺液 / 流体不对 / 量不足时，所有耗液槽的进度归零重新计算。
 */
public class CutterBlockEntity extends AbstractChipMachineBlockEntity {
    public static final int INPUT_SLOTS = 9;
    public static final int TOOL_LEFT_SLOT = INPUT_SLOTS;
    public static final int TOOL_RIGHT_SLOT = INPUT_SLOTS + 1;
    public static final int TOTAL_SLOTS = INPUT_SLOTS + 2;

    private final double[] progress = new double[INPUT_SLOTS];
    private ChipMachineState state = ChipMachineState.NO_CONTAINER;
    private int jadeRemaining = -1;
    private double jadeProgress;

    public CutterBlockEntity(BlockPos pos, BlockState state) {
        super(ChipBlocks.CUTTER_ENTITY.get(), pos, state, TOTAL_SLOTS);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CutterBlockEntity cutter) {
        if (level instanceof ServerLevel serverLevel) {
            cutter.onThermalTick(ThermalNetwork.loadAt(serverLevel, pos));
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
        ItemStack leftTool = items.get(TOOL_LEFT_SLOT);
        ItemStack rightTool = items.get(TOOL_RIGHT_SLOT);
        if (leftTool.isEmpty() || rightTool.isEmpty()
                || !leftTool.is(ChipTags.CUTTING_TOOLS) || !rightTool.is(ChipTags.CUTTING_TOOLS)) {
            resetAll(ChipMachineState.NO_TOOL);
            return;
        }
        double speed = speedFor(load);
        if (speed <= 0.0D) {
            resetAll(ChipMachineState.NO_HEAT);
            return;
        }

        List<ProcessRecipe> recipes = ProcessRecipeData.server().recipes(ChipMachineKind.CUTTER);
        ProcessRecipe.Cutter[] matched = new ProcessRecipe.Cutter[INPUT_SLOTS];
        int candidates = 0;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack input = items.get(i);
            if (input.isEmpty()) {
                progress[i] = 0.0D;
                continue;
            }
            ProcessRecipe.Cutter recipe = findRecipe(recipes, input);
            if (recipe == null || !itemOutputReady(recipe.output())) {
                progress[i] = 0.0D;
                continue;
            }
            matched[i] = recipe;
            candidates++;
        }
        if (candidates == 0) {
            resetAll(ChipMachineState.WAITING);
            return;
        }

        // 按「活跃槽合计每刻耗液」从底部储罐连续抽取；罐是单流体，只服务与当前流体一致的配方。
        FluidStack tankFluid = tank.fluid();
        long fluidNeed = 0L;
        boolean fluidBlocked = false;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ProcessRecipe.Cutter recipe = matched[i];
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
        double bestFraction = -1.0D;
        int bestRemaining = -1;
        double bestProgress = 0.0D;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ProcessRecipe.Cutter recipe = matched[i];
            if (recipe == null) {
                continue;
            }
            FluidStack req = recipe.fluidPerTick();
            boolean usesFluid = !req.isEmpty();
            if (usesFluid && (!fluidOk || !FluidStack.isSameFluidSameComponents(tankFluid, req))) {
                progress[i] = 0.0D;
                continue;
            }
            active++;
            progress[i] = Math.min(recipe.ticks(), progress[i] + speed);
            if (progress[i] >= recipe.ticks()) {
                if (itemOutputReady(recipe.output())) {
                    insertItemOutput(recipe.output());
                    shrink(i, recipe.input().getCount());
                }
                progress[i] = 0.0D;
            }
            double fraction = progress[i] / recipe.ticks();
            if (fraction > bestFraction) {
                bestFraction = fraction;
                bestProgress = fraction;
                bestRemaining = (int) Math.ceil((recipe.ticks() - progress[i]) / speed);
            }
        }

        if (active > 0) {
            state = ChipMachineState.WORKING;
            jadeProgress = Math.min(1.0D, Math.max(0.0D, bestProgress));
            jadeRemaining = Math.max(0, bestRemaining);
        } else {
            state = fluidBlocked ? ChipMachineState.NO_FLUID : ChipMachineState.WAITING;
            jadeProgress = 0.0D;
            jadeRemaining = -1;
        }
    }

    private static ProcessRecipe.Cutter findRecipe(List<ProcessRecipe> recipes, ItemStack input) {
        for (ProcessRecipe recipe : recipes) {
            if (recipe instanceof ProcessRecipe.Cutter cutter
                    && ItemStack.isSameItemSameComponents(input, cutter.input())
                    && input.getCount() >= cutter.input().getCount()) {
                return cutter;
            }
        }
        return null;
    }

    private void resetAll(ChipMachineState newState) {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            progress[i] = 0.0D;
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
        for (int i = 0; i < INPUT_SLOTS; i++) {
            progress[i] = 0.0D;
        }
        jadeProgress = 0.0D;
        jadeRemaining = -1;
    }
}
