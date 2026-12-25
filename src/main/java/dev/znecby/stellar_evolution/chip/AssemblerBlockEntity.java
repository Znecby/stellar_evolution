package dev.znecby.stellar_evolution.chip;

import dev.znecby.stellar_evolution.recipe.data.ProcessRecipeData;
import dev.znecby.stellar_evolution.tank.TankBlockEntity;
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
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 装配机：4×4 共 16 格无序多原料输入、单工位（无并行）。
 *
 * <p>配方可带 {@code pressure}（等压值 0–999）：机器只匹配当前等压相同的配方组，
 * 等压沿用热室口径（蹲下 + 剪刀右键打开输入界面）。顶部必须有物品容器；
 * 配方带流体需求时才要求底部储罐并消耗对应流体（整批一次消耗）。
 */
public class AssemblerBlockEntity extends AbstractChipMachineBlockEntity {
    public static final int SLOTS = 16;
    public static final int MAX_PRESSURE = 999;

    private double progress;
    private String currentRecipeId;
    private int pressure;
    private ChipMachineState state = ChipMachineState.NO_CONTAINER;
    private int jadeRemaining = -1;
    private double jadeProgress;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? pressure : 0;
        }

        @Override
        public void set(int index, int value) {
            // 客户端只读
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public AssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ChipBlocks.ASSEMBLER_ENTITY.get(), pos, state, SLOTS);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AssemblerBlockEntity assembler) {
        if (level.isClientSide()) {
            assembler.tickClientAnimation();
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            assembler.onThermalTick(ThermalNetwork.loadAt(serverLevel, pos));
            assembler.syncWorking();
        }
    }

    public ContainerData data() {
        return data;
    }

    public int pressure() {
        return pressure;
    }

    public void setPressure(int value) {
        int clamped = Math.max(0, Math.min(MAX_PRESSURE, value));
        if (pressure == clamped) {
            return;
        }
        pressure = clamped;
        progress = 0.0D;
        currentRecipeId = null;
        setChanged();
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

        List<ProcessRecipe> recipes = ProcessRecipeData.server().recipes(ChipMachineKind.ASSEMBLER);
        ProcessRecipe.Assembler ready = null;
        boolean blockedOutput = false;
        boolean missingTank = false;
        boolean noFluid = false;
        TankBlockEntity tank = tankBelow();
        for (ProcessRecipe recipe : recipes) {
            if (!(recipe instanceof ProcessRecipe.Assembler assembler) || assembler.pressure() != pressure) {
                continue;
            }
            if (!inputsAvailable(assembler.inputs())) {
                continue;
            }
            if (!itemOutputsReady(assembler.outputs())) {
                blockedOutput = true;
                continue;
            }
            if (!assembler.fluid().isEmpty()) {
                if (tank == null) {
                    missingTank = true;
                    continue;
                }
                if (!tankHas(tank, assembler.fluid())) {
                    noFluid = true;
                    continue;
                }
            }
            ready = assembler;
            break;
        }

        if (ready == null) {
            resetAll(missingTank ? ChipMachineState.NO_TANK
                    : noFluid ? ChipMachineState.NO_FLUID
                    : ChipMachineState.WAITING);
            return;
        }
        if (load.flowRate() < ready.minFlowRate()) {
            resetAll(ChipMachineState.NO_HEAT);
            return;
        }
        double speed = speedFor(load, ready.baseFlowRate());
        if (speed <= 0.0D) {
            resetAll(ChipMachineState.NO_HEAT);
            return;
        }
        if (!ready.id().equals(currentRecipeId)) {
            currentRecipeId = ready.id();
            progress = 0.0D;
        }
        progress = Math.min(ready.ticks(), progress + speed);
        if (progress < ready.ticks()) {
            state = ChipMachineState.WORKING;
            jadeProgress = Math.min(1.0D, Math.max(0.0D, progress / ready.ticks()));
            jadeRemaining = (int) Math.ceil((ready.ticks() - progress) / speed);
            return;
        }

        // 完成：先再校验一次（防止进度推进期间外部变化），再扣流体 / 扣物品 / 放产物。
        if (!inputsAvailable(ready.inputs()) || !itemOutputsReady(ready.outputs())) {
            resetAll(ChipMachineState.WAITING);
            return;
        }
        if (!ready.fluid().isEmpty()) {
            TankBlockEntity currentTank = tankBelow();
            if (currentTank == null) {
                resetAll(ChipMachineState.NO_TANK);
                return;
            }
            if (!tankDrain(currentTank, ready.fluid())) {
                resetAll(ChipMachineState.NO_FLUID);
                return;
            }
        }
        consumeInputs(ready.inputs());
        for (ItemStack output : ready.outputs()) {
            insertItemOutput(output);
        }
        progress = 0.0D;
        currentRecipeId = null;
        state = ChipMachineState.WORKING;
        jadeProgress = 0.0D;
        jadeRemaining = Math.max(0, (int) Math.ceil(ready.ticks() / speed));
        setChanged();
    }

    private boolean inputsAvailable(List<ProcessRecipe.Assembler.Input> required) {
        int[] remaining = new int[SLOTS];
        for (int i = 0; i < SLOTS; i++) {
            remaining[i] = items.get(i).getCount();
        }
        for (ProcessRecipe.Assembler.Input req : required) {
            int need = req.stack().getCount();
            for (int i = 0; i < SLOTS && need > 0; i++) {
                ItemStack stack = items.get(i);
                if (!stack.isEmpty() && matches(stack, req)) {
                    int take = Math.min(need, remaining[i]);
                    remaining[i] -= take;
                    need -= take;
                }
            }
            if (need > 0) {
                return false;
            }
        }
        return true;
    }

    private void consumeInputs(List<ProcessRecipe.Assembler.Input> required) {
        for (ProcessRecipe.Assembler.Input req : required) {
            int need = req.stack().getCount();
            for (int i = 0; i < SLOTS && need > 0; i++) {
                ItemStack stack = items.get(i);
                if (!stack.isEmpty() && matches(stack, req)) {
                    int take = Math.min(need, stack.getCount());
                    stack.shrink(take);
                    if (stack.isEmpty()) {
                        items.set(i, ItemStack.EMPTY);
                    }
                    need -= take;
                }
            }
        }
    }

    /** 原料匹配：{@code tag} 非空时接受标签内任意物品，否则按物品 + 数据组件精确匹配。 */
    private static boolean matches(ItemStack stack, ProcessRecipe.Assembler.Input req) {
        return req.tag() != null ? stack.is(req.tag()) : ItemStack.isSameItemSameComponents(stack, req.stack());
    }

    private void resetAll(ChipMachineState newState) {
        progress = 0.0D;
        currentRecipeId = null;
        state = newState;
        jadeProgress = 0.0D;
        jadeRemaining = -1;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("pressure", pressure);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        pressure = Math.max(0, Math.min(MAX_PRESSURE, input.getIntOr("pressure", 0)));
        progress = 0.0D;
        currentRecipeId = null;
        jadeProgress = 0.0D;
        jadeRemaining = -1;
    }
}
