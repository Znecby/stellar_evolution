package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.recipe.data.ProcessRecipeData;
import dev.znecby.stellar_evolution.tank.TankBlockEntity;
import dev.znecby.stellar_evolution.thermal.CopperHeat;
import dev.znecby.stellar_evolution.thermal.ThermalLoad;
import dev.znecby.stellar_evolution.thermal.ThermalNetwork;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * 电弧炉：9 格输入（每格独立并行，最多 9 路）+ 左侧 1×3 电极槽。
 *
 * <p><strong>温度场</strong>：至少 1 个电极 → 上限取已装电极最高、升温速率与 HP 需求求和；
 * 通电且网络热流率 ≥ HP 需求时每 tick 升温，停能 / 超载 / HP 不足时自然降温。
 * 工作槽按各自配方的 {@code temperature_draw} 每 tick 减温；温度低于配方要求时该槽不工作并重置进度。
 *
 * <p><strong>双输出模式</strong>：顶部为物品容器（原版箱子 / 木桶 / 其它模组物品能力）→ 烧结模式，只跑物品输出配方；
 * 顶部为本模组储罐 → 熔融模式，只跑流体输出配方：<strong>无并行</strong>，9 格物品输入按种类合并消耗，
 * 并可从底部本模组储罐抽取<strong>至多 1 种</strong>流体输入（熔融产出仍送入顶部储罐）。
 */
public class ArcFurnaceBlockEntity extends AbstractChipMachineBlockEntity {
    public static final int INPUT_SLOTS = 9;
    public static final int ELECTRODE_SLOTS = 3;
    public static final int ELECTRODE_START = INPUT_SLOTS;
    public static final int TOTAL_SLOTS = INPUT_SLOTS + ELECTRODE_SLOTS;
    /** 未通电 / 无电极时的自然降温速率（℃/t）。 */
    private static final double IDLE_COOL_RATE = 1.0D;

    private final double[] progress = new double[INPUT_SLOTS];
    /** 熔融模式单批进度（无并行）。 */
    private double meltProgress;
    private double temperature;
    private double maxTemperature;
    private double heatRate;
    private double hpDemand;
    /** -1 = 无输出目标；0 = 烧结（物品容器）；1 = 熔融（顶部储罐）。 */
    private int outputMode = -1;
    private ChipMachineState state = ChipMachineState.NO_CONTAINER;
    private int jadeRemaining = -1;
    private double jadeProgress;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) Math.round(temperature);
                case 1 -> (int) Math.round(maxTemperature);
                case 2 -> (int) Math.round(hpDemand);
                case 3 -> outputMode;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // 客户端只读
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public ArcFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ChipBlocks.ARC_FURNACE_ENTITY.get(), pos, state, TOTAL_SLOTS);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ArcFurnaceBlockEntity furnace) {
        if (level.isClientSide()) {
            furnace.tickClientAnimation();
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            furnace.onThermalTick(ThermalNetwork.loadAt(serverLevel, pos));
            furnace.syncWorking();
        }
    }

    public ContainerData data() {
        return data;
    }

    public double temperature() {
        return temperature;
    }

    public double maxTemperature() {
        return maxTemperature;
    }

    public double heatRate() {
        return heatRate;
    }

    public double hpDemand() {
        return hpDemand;
    }

    /** -1 无；0 烧结；1 熔融。 */
    public int outputMode() {
        return outputMode;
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

        BlockPos above = getBlockPos().above();
        TankBlockEntity tankAbove = null;
        if (level.getBlockEntity(above) instanceof TankBlockEntity tank) {
            tankAbove = tank;
            outputMode = 1;
        } else if (CopperHeat.isItemTarget(level, above)) {
            outputMode = 0;
        } else {
            outputMode = -1;
        }

        refreshElectrodes();
        boolean hasElectrode = maxTemperature > 0.0D;
        double speed = speedFor(load);
        boolean canHeat = hasElectrode && speed > 0.0D && load.flowRate() >= hpDemand;

        double oldTemperature = temperature;
        if (canHeat) {
            temperature = Math.min(maxTemperature, temperature + heatRate);
        } else {
            temperature = Math.max(0.0D, temperature - IDLE_COOL_RATE);
        }
        if (hasElectrode) {
            temperature = Math.min(temperature, maxTemperature);
        }
        if (Math.abs(temperature - oldTemperature) >= 0.5D) {
            setChanged();
        }

        if (outputMode < 0) {
            resetAll(ChipMachineState.NO_CONTAINER);
            return;
        }
        if (!hasElectrode) {
            resetAll(ChipMachineState.NO_ELECTRODE);
            return;
        }
        if (speed <= 0.0D || load.flowRate() < hpDemand) {
            resetAll(ChipMachineState.NO_HEAT);
            return;
        }

        List<ProcessRecipe> recipes = ProcessRecipeData.server().recipes(ChipMachineKind.ARC_FURNACE);
        if (outputMode == 1) {
            tickMelt(level, load, tankAbove, recipes);
            return;
        }
        int candidates = 0;
        int active = 0;
        int completed = 0;
        boolean flowBlocked = false;
        boolean tempBlocked = false;
        double totalDraw = 0.0D;
        double bestFraction = -1.0D;
        int bestRemaining = -1;
        double bestProgress = 0.0D;

        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack input = items.get(i);
            if (input.isEmpty()) {
                progress[i] = 0.0D;
                continue;
            }
            ProcessRecipe.ArcFurnace recipe = findRecipe(recipes, input, outputMode == 1);
            if (recipe == null) {
                progress[i] = 0.0D;
                continue;
            }
            boolean outputReady = outputMode == 1
                    ? tankAbove != null && tankCanAccept(tankAbove, recipe.fluidOutput())
                    : itemOutputReady(recipe.itemOutput());
            if (!outputReady) {
                progress[i] = 0.0D;
                continue;
            }
            candidates++;
            if (load.flowRate() < recipe.minFlowRate()) {
                flowBlocked = true;
                progress[i] = 0.0D;
                continue;
            }
            if (temperature < recipe.minTemperature()) {
                tempBlocked = true;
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
            totalDraw += recipe.temperatureDraw();
            progress[i] = Math.min(recipe.ticks(), progress[i] + slotSpeed);
            if (progress[i] >= recipe.ticks()) {
                boolean crafted;
                if (outputMode == 1) {
                    crafted = tankAbove != null && tankInsert(tankAbove, recipe.fluidOutput());
                } else if (itemOutputReady(recipe.itemOutput())) {
                    insertItemOutput(recipe.itemOutput());
                    crafted = true;
                } else {
                    crafted = false;
                }
                if (!crafted) {
                    progress[i] = 0.0D;
                    continue;
                }
                shrink(i, recipe.input().getCount());
                completed++;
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
            damageElectrodes(completed);
        }
        if (active > 0) {
            temperature = Math.max(0.0D, temperature - totalDraw);
        }

        if (active > 0) {
            state = ChipMachineState.WORKING;
            jadeProgress = Math.min(1.0D, Math.max(0.0D, bestProgress));
            jadeRemaining = Math.max(0, bestRemaining);
        } else {
            state = flowBlocked ? ChipMachineState.NO_HEAT
                    : candidates > 0 || tempBlocked ? ChipMachineState.TEMP_LOW
                    : ChipMachineState.WAITING;
            jadeProgress = 0.0D;
            jadeRemaining = -1;
        }
    }

    /**
     * 熔融模式：无并行；9 格物品输入按种类合计，底部储罐至多供 1 种流体输入，顶部储罐接熔融产出。
     */
    private void tickMelt(ServerLevel level, ThermalLoad load, @Nullable TankBlockEntity tankAbove,
                          List<ProcessRecipe> recipes) {
        TankBlockEntity tankBelow = tankBelow();
        ProcessRecipe.ArcFurnace matched = null;
        for (ProcessRecipe recipe : recipes) {
            if (!(recipe instanceof ProcessRecipe.ArcFurnace arc) || !arc.meltMode()) {
                continue;
            }
            if (!hasInputs(arc.inputs())) {
                continue;
            }
            if (!arc.fluidInput().isEmpty()
                    && (tankBelow == null || !tankHas(tankBelow, arc.fluidInput()))) {
                continue;
            }
            if (tankAbove == null || !tankCanAccept(tankAbove, arc.fluidOutput())) {
                continue;
            }
            matched = arc;
            break;
        }
        if (matched == null) {
            meltProgress = 0.0D;
            state = ChipMachineState.WAITING;
            jadeProgress = 0.0D;
            jadeRemaining = -1;
            return;
        }
        if (load.flowRate() < matched.minFlowRate()) {
            meltProgress = 0.0D;
            state = ChipMachineState.NO_HEAT;
            jadeProgress = 0.0D;
            jadeRemaining = -1;
            return;
        }
        if (temperature < matched.minTemperature()) {
            meltProgress = 0.0D;
            state = ChipMachineState.TEMP_LOW;
            jadeProgress = 0.0D;
            jadeRemaining = -1;
            return;
        }
        double slotSpeed = speedFor(load, matched.baseFlowRate());
        if (slotSpeed <= 0.0D) {
            meltProgress = 0.0D;
            state = ChipMachineState.NO_HEAT;
            jadeProgress = 0.0D;
            jadeRemaining = -1;
            return;
        }

        temperature = Math.max(0.0D, temperature - matched.temperatureDraw());
        meltProgress = Math.min(matched.ticks(), meltProgress + slotSpeed);
        if (meltProgress >= matched.ticks()) {
            boolean drained = matched.fluidInput().isEmpty()
                    || (tankBelow != null && tankDrain(tankBelow, matched.fluidInput()));
            if (drained && consumeInputs(matched.inputs())) {
                tankInsert(tankAbove, matched.fluidOutput());
                damageElectrodes(1);
                completedMelt();
            } else {
                meltProgress = 0.0D;
            }
        }
        state = ChipMachineState.WORKING;
        jadeProgress = Math.min(1.0D, Math.max(0.0D, meltProgress / matched.ticks()));
        jadeRemaining = Math.max(0, (int) Math.ceil((matched.ticks() - meltProgress) / slotSpeed));
    }

    /** 熔融完成一次后把单批进度归零。 */
    private void completedMelt() {
        meltProgress = 0.0D;
    }

    /** 9 格物品输入（不含电极槽）按种类合并后能否满足多格输入。 */
    private boolean hasInputs(List<ItemStack> required) {
        for (ItemStack req : required) {
            if (req.isEmpty()) {
                continue;
            }
            int have = 0;
            for (int i = 0; i < INPUT_SLOTS; i++) {
                ItemStack stack = items.get(i);
                if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, req)) {
                    have += stack.getCount();
                }
            }
            if (have < req.getCount()) {
                return false;
            }
        }
        return true;
    }

    /** 从 9 格物品输入里按种类合并扣除；全部满足才扣（失败返回 false 不扣）。 */
    private boolean consumeInputs(List<ItemStack> required) {
        if (!hasInputs(required)) {
            return false;
        }
        for (ItemStack req : required) {
            if (req.isEmpty()) {
                continue;
            }
            int remaining = req.getCount();
            for (int i = 0; i < INPUT_SLOTS && remaining > 0; i++) {
                ItemStack stack = items.get(i);
                if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, req)) {
                    int take = Math.min(remaining, stack.getCount());
                    shrink(i, take);
                    remaining -= take;
                }
            }
            if (remaining > 0) {
                return false;
            }
        }
        return true;
    }

    /** 每完成一次电弧炉配方，所有已装的可损毁电极各扣 1 点耐久；归零即损毁清空。 */
    private void damageElectrodes(int times) {
        boolean changed = false;
        for (int i = 0; i < ELECTRODE_SLOTS; i++) {
            int slot = ELECTRODE_START + i;
            ItemStack electrode = items.get(slot);
            if (electrode.isEmpty() || !electrode.is(ChipTags.ARC_ELECTRODES) || !electrode.isDamageableItem()) {
                continue;
            }
            int damage = electrode.getDamageValue() + times;
            if (damage >= electrode.getMaxDamage()) {
                items.set(slot, ItemStack.EMPTY);
            } else {
                electrode.setDamageValue(damage);
            }
            changed = true;
        }
        if (changed) {
            setChanged();
        }
    }

    private static ProcessRecipe.ArcFurnace findRecipe(List<ProcessRecipe> recipes, ItemStack input, boolean melt) {
        for (ProcessRecipe recipe : recipes) {
            if (recipe instanceof ProcessRecipe.ArcFurnace arc
                    && arc.meltMode() == melt
                    && arc.inputs().size() == 1
                    && ItemStack.isSameItemSameComponents(input, arc.inputs().get(0))
                    && input.getCount() >= arc.inputs().get(0).getCount()) {
                return arc;
            }
        }
        return null;
    }

    private void refreshElectrodes() {
        maxTemperature = 0.0D;
        heatRate = 0.0D;
        hpDemand = 0.0D;
        double maxTemp = 0.0D;
        double heatSum = 0.0D;
        double hpMax = 0.0D;
        int valid = 0;
        for (int i = 0; i < ELECTRODE_SLOTS; i++) {
            ItemStack electrode = items.get(ELECTRODE_START + i);
            if (electrode.isEmpty() || !electrode.is(ChipTags.ARC_ELECTRODES)) {
                continue;
            }
            ArcFurnaceElectrodes.Spec spec = ArcFurnaceElectrodes.spec(electrode);
            if (spec == null) {
                continue;
            }
            valid++;
            maxTemp = Math.max(maxTemp, spec.maxTemperature());
            heatSum += spec.heatRatePerTick();
            hpMax = Math.max(hpMax, spec.hpDemand());
        }
        if (valid < ELECTRODE_SLOTS) {
            // 必须同时装齐 3 根电极才工作；缺任意一根则全部属性归零（状态 NO_ELECTRODE）
            return;
        }
        maxTemperature = maxTemp;
        heatRate = heatSum;
        hpDemand = hpMax;
    }

    private void resetAll(ChipMachineState newState) {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            progress[i] = 0.0D;
        }
        meltProgress = 0.0D;
        state = newState;
        jadeProgress = 0.0D;
        jadeRemaining = -1;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putDouble("temperature", temperature);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        temperature = Math.max(0.0D, input.getDoubleOr("temperature", 0.0D));
        for (int i = 0; i < INPUT_SLOTS; i++) {
            progress[i] = 0.0D;
        }
        meltProgress = 0.0D;
        jadeProgress = 0.0D;
        jadeRemaining = -1;
    }
}
