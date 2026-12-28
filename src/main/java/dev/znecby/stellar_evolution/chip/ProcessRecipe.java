package dev.znecby.stellar_evolution.chip;

import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 四台工艺机的运行时配方（由 {@code recipe_data/process/*.json} 惰性构造）。
 *
 * <p>热压差口径（芯片线超高耗能工业）：
 * <ul>
 *   <li>{@link #minFlowRate()}：最低网络热流率（HP/t），低于它该配方不启动；</li>
 *   <li>{@link #baseFlowRate()}：1× 速度所需的热流率（HP/t）；实际倍速 = 网络热流率 / 本值，
 *       并封顶到机种满速阈值。</li>
 * </ul>
 */
public sealed interface ProcessRecipe
        permits ProcessRecipe.ArcFurnace, ProcessRecipe.Cutter, ProcessRecipe.Etcher, ProcessRecipe.Assembler {

    String id();

    ChipMachineKind kind();

    /** 1× 热流率下的配方周期（刻）。 */
    int ticks();

    /** 最低网络热流率（HP/t）。 */
    double minFlowRate();

    /** 1× 速度所需的热流率（HP/t）。 */
    double baseFlowRate();

    /**
     * 电弧炉配方：烧结模式每格单物品输入 → 物品；熔融模式无并行、支持多格物品输入
     * + 底部储罐至多 1 种流体输入 → 流体（顶部储罐承接）。
     */
    record ArcFurnace(String id, List<ItemStack> inputs, FluidStack fluidInput,
                      ItemStack itemOutput, FluidStack fluidOutput,
                      int ticks, double minTemperature, double temperatureDraw,
                      double minFlowRate, double baseFlowRate) implements ProcessRecipe {
        public ArcFurnace {
            inputs = inputs.stream().map(ItemStack::copy).toList();
            fluidInput = fluidInput.copy();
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

        /** 烧结模式的单物品输入；熔融模式可能为多个。 */
        public ItemStack input() {
            return inputs.isEmpty() ? ItemStack.EMPTY : inputs.get(0);
        }
    }

    /** 切割机配方：每格单物品输入 → 物品，可选按刻消耗流体 / 四档纯净度冷却水。 */
    record Cutter(String id, ItemStack input, ItemStack output, int ticks, FluidStack fluidPerTick,
                  @Nullable Coolant coolant, double minFlowRate, double baseFlowRate) implements ProcessRecipe {
        public Cutter {
            input = input.copy();
            output = output.copy();
            fluidPerTick = fluidPerTick.copy();
        }

        @Override
        public ChipMachineKind kind() {
            return ChipMachineKind.CUTTER;
        }

        /**
         * 纯净度冷却水（四档：超纯 / 去离子 / 蒸馏 / 水）。
         *
         * @param amountPerTick 每个活跃槽每刻消耗的 mB
         * @param maxCount      超纯水档的产出数量（其余档位取 {@code output} 的标准数量）
         */
        public record Coolant(int amountPerTick, int maxCount) {}
    }

    /**
     * 蚀刻仪配方：每格单物品输入 → 物品，可选按刻消耗流体；mask 非空时要求中心掩膜槽物品匹配。
     *
     * <p>{@code chance} 为完成一次时的产出概率（(0, 1]，缺省 1）：未命中时仍消耗输入与已耗流体，
     * 仅不产出物品（用于「硅板直接蚀刻」类 75% 概率配方）。
     */
    record Etcher(String id, ItemStack input, ItemStack output, int ticks, FluidStack fluidPerTick,
                  @Nullable Item mask, double chance, double minFlowRate, double baseFlowRate) implements ProcessRecipe {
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
    record Assembler(String id, List<Input> inputs, List<ItemStack> outputs, int ticks,
                     int pressure, FluidStack fluid, double minFlowRate, double baseFlowRate)
            implements ProcessRecipe {
        public Assembler {
            inputs = inputs.stream().map(Input::copy).toList();
            outputs = outputs.stream().map(ItemStack::copy).toList();
            fluid = fluid.copy();
        }

        @Override
        public ChipMachineKind kind() {
            return ChipMachineKind.ASSEMBLER;
        }

        /** 一条物品原料：{@code tag} 非空时按标签匹配，{@code stack} 仅作 JEI 展示代表。 */
        public record Input(ItemStack stack, @Nullable TagKey<Item> tag) {
            public Input {
                stack = stack.copy();
            }

            public Input copy() {
                return new Input(stack, tag);
            }
        }
    }
}
