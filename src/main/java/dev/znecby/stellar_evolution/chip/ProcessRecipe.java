package dev.znecby.stellar_evolution.chip;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 四台工艺机的运行时配方（由 {@code recipe_data/process/*.json} 惰性构造）。
 * <p>本轮只建立配方数据层与机器结算接口，不提供任何内置配方 JSON。
 */
public sealed interface ProcessRecipe
        permits ProcessRecipe.ArcFurnace, ProcessRecipe.Cutter, ProcessRecipe.Etcher, ProcessRecipe.Assembler {

    String id();

    ChipMachineKind kind();

    /** 1× 热流率下的配方周期（刻）。 */
    int ticks();

    /** 电弧炉配方：每格单物品输入 → 物品（烧结模式）或流体（熔融模式）。 */
    record ArcFurnace(String id, ItemStack input, ItemStack itemOutput, FluidStack fluidOutput,
                      int ticks, double minTemperature, double temperatureDraw) implements ProcessRecipe {
        public ArcFurnace {
            input = input.copy();
            itemOutput = itemOutput.copy();
            fluidOutput = fluidOutput.copy();
        }

        @Override
        public ChipMachineKind kind() {
            return ChipMachineKind.ARC_FURNACE;
        }

        /** 顶部是储罐时走熔融模式（输出流体）；否则走烧结模式（输出物品）。 */
        public boolean meltMode() {
            return !fluidOutput.isEmpty();
        }
    }

    /** 切割机配方：每格单物品输入 → 物品，可选按刻消耗流体。 */
    record Cutter(String id, ItemStack input, ItemStack output, int ticks, FluidStack fluidPerTick)
            implements ProcessRecipe {
        public Cutter {
            input = input.copy();
            output = output.copy();
            fluidPerTick = fluidPerTick.copy();
        }

        @Override
        public ChipMachineKind kind() {
            return ChipMachineKind.CUTTER;
        }
    }

    /** 蚀刻仪配方：每格单物品输入 → 物品，可选按刻消耗流体；mask 非空时要求中心掩膜槽物品匹配。 */
    record Etcher(String id, ItemStack input, ItemStack output, int ticks, FluidStack fluidPerTick,
                  @Nullable Item mask) implements ProcessRecipe {
        public Etcher {
            input = input.copy();
            output = output.copy();
            fluidPerTick = fluidPerTick.copy();
        }

        @Override
        public ChipMachineKind kind() {
            return ChipMachineKind.ETCHER;
        }
    }

    /** 装配机配方：16 格无序多原料 → 物品，按等压分组，可选整批消耗一次流体。 */
    record Assembler(String id, List<ItemStack> inputs, List<ItemStack> outputs, int ticks,
                     int pressure, FluidStack fluid) implements ProcessRecipe {
        public Assembler {
            inputs = inputs.stream().map(ItemStack::copy).toList();
            outputs = outputs.stream().map(ItemStack::copy).toList();
            fluid = fluid.copy();
        }

        @Override
        public ChipMachineKind kind() {
            return ChipMachineKind.ASSEMBLER;
        }
    }
}
