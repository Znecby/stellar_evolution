package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.recipe.data.ProcessRecipeData;
import dev.znecby.stellar_evolution.tank.TankBlockEntity;
import dev.znecby.stellar_evolution.thermal.ThermalLoad;
import dev.znecby.stellar_evolution.thermal.ThermalNetwork;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 切割机：9 格输入（每格独立并行，最多 9 路）+ 左右各 1 个刀具槽。
 *
 * <p>顶部必须有物品容器、底部必须有本模组储罐；左右两个刀具槽都必须装有物品才工作。
 * 配方若声明 {@code fluid_per_tick}，按活跃槽合计每 tick 从底部储罐连续抽取；
 * 储罐缺液 / 流体不对 / 量不足时，所有耗液槽的进度归零重新计算。
 *
 * <p><strong>纯净度冷却水（{@code coolant}）</strong>：储罐放四档水之一（超纯水 / 去离子水 / 蒸馏水 / 原版水），
 * 按 {@link CutterPurity} 决定产出数量与概率；含冷却水的配方每槽每刻消耗 {@code coolant.amount} mB。
 *
 * <p><strong>刀具耐久</strong>：无等级；每完成一次切割（无论掷点是否出货），左右两把可损毁刀具各扣 1 点耐久，
 * 归零即损毁清空；稀土合金刀具不注册耐久（永不损毁）。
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
        if (level.isClientSide()) {
            cutter.tickClientAnimation();
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            cutter.onThermalTick(ThermalNetwork.loadAt(serverLevel, pos));
            cutter.syncWorking();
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
        FluidStack tankFluid = tank.fluid();
        CutterPurity waterPurity = waterPurityOf(tankFluid);
        ProcessRecipe.Cutter[] matched = new ProcessRecipe.Cutter[INPUT_SLOTS];
        ItemStack[] planned = new ItemStack[INPUT_SLOTS];
        int candidates = 0;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack input = items.get(i);
            if (input.isEmpty()) {
                progress[i] = 0.0D;
                continue;
            }
            ProcessRecipe.Cutter recipe = findRecipe(recipes, input);
            if (recipe == null) {
                progress[i] = 0.0D;
                continue;
            }
            ItemStack output = plannedOutput(recipe, waterPurity);
            if (!itemOutputReady(output)) {
                progress[i] = 0.0D;
                continue;
            }
            matched[i] = recipe;
            planned[i] = output;
            candidates++;
        }
        if (candidates == 0) {
            resetAll(ChipMachineState.WAITING);
            return;
        }

        // 按「活跃槽合计每刻耗液」从底部储罐连续抽取；冷却水配方接受四档水，普通流体配方要求精确匹配。
        long fluidNeed = 0L;
        boolean fluidBlocked = false;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ProcessRecipe.Cutter recipe = matched[i];
            if (recipe == null) {
                continue;
            }
            if (recipe.coolant() != null) {
                if (waterPurity == null) {
                    fluidBlocked = true;
                } else {
                    fluidNeed += recipe.coolant().amountPerTick();
                }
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
        int completed = 0;
        boolean flowBlocked = false;
        double bestFraction = -1.0D;
        int bestRemaining = -1;
        double bestProgress = 0.0D;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ProcessRecipe.Cutter recipe = matched[i];
            if (recipe == null) {
                continue;
            }
            boolean usesCoolant = recipe.coolant() != null;
            FluidStack req = recipe.fluidPerTick();
            boolean usesFluid = !req.isEmpty();
            if (usesCoolant && waterPurity == null) {
                progress[i] = 0.0D;
                continue;
            }
            if (usesFluid && !FluidStack.isSameFluidSameComponents(tankFluid, req)) {
                progress[i] = 0.0D;
                continue;
            }
            if ((usesCoolant || usesFluid) && !fluidOk) {
                progress[i] = 0.0D;
                continue;
            }
            if (load.flowRate() < recipe.minFlowRate()) {
                flowBlocked = true;
                progress[i] = 0.0D;
                continue;
            }
            double slotSpeed = speedFor(load, recipe.baseFlowRate());
            if (slotSpeed <= 0.0D) {
                flowBlocked = true;
                progress[i] = 0.0D;
                continue;
            }
            active++;
            progress[i] = Math.min(recipe.ticks(), progress[i] + slotSpeed);
            if (progress[i] >= recipe.ticks()) {
                if (itemOutputReady(planned[i])) {
                    if (yieldSucceeds(level, recipe, waterPurity)) {
                        insertItemOutput(planned[i]);
                    }
                    shrink(i, recipe.input().getCount());
                    completed++;
                }
                progress[i] = 0.0D;
            }
            double fraction = progress[i] / recipe.ticks();
            if (fraction > bestFraction) {
                bestFraction = fraction;
                bestProgress = fraction;
                bestRemaining = (int) Math.ceil((recipe.ticks() - progress[i]) / slotSpeed);
            }
        }
        if (completed > 0) {
            damageTools(completed);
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

    @Nullable
    private static CutterPurity waterPurityOf(FluidStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return CutterPurity.byFluidId(BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString());
    }

    /** 按当前储罐水质计算这次能放下的产物堆（超纯水取 max_count，其余取标准数量）。 */
    private static ItemStack plannedOutput(ProcessRecipe.Cutter recipe, @Nullable CutterPurity purity) {
        if (recipe.coolant() == null) {
            return recipe.output();
        }
        int count = purity == null
                ? recipe.output().getCount()
                : purity.outputCount(recipe.output().getCount(), recipe.coolant().maxCount());
        return recipe.output().copyWithCount(count);
    }

    private static boolean yieldSucceeds(ServerLevel level, ProcessRecipe.Cutter recipe,
                                         @Nullable CutterPurity purity) {
        if (recipe.coolant() == null) {
            return true;
        }
        return purity != null && purity.succeeds(level.getRandom().nextDouble());
    }

    /** 每次完成的切割让左右两把可损毁刀具各掉 1 点耐久；归零即损毁清空。 */
    private void damageTools(int times) {
        boolean changed = false;
        for (int slot : new int[] {TOOL_LEFT_SLOT, TOOL_RIGHT_SLOT}) {
            ItemStack tool = items.get(slot);
            if (tool.isEmpty() || !tool.isDamageableItem()) {
                continue;
            }
            int damage = tool.getDamageValue() + times;
            if (damage >= tool.getMaxDamage()) {
                items.set(slot, ItemStack.EMPTY);
            } else {
                tool.setDamageValue(damage);
            }
            changed = true;
        }
        if (changed) {
            setChanged();
        }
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
