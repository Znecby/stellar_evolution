package dev.znecby.stellar_evolution.bio;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * 一条生化配方（《生化线》§5.3）：<strong>配方类型 + 物品 / 流体输入 + 物品 / 流体输出 + 条件</strong>。
 *
 * <p>配方来自<strong>数据包</strong>（{@code recipe_data/bio/*.json}，见 {@code BioRecipeJson}）；JEI 直接读同一份快照（见
 * {@code BioJeiPlugin}），所以「机器真跑的」与「JEI 显示的」永远是同一份数据。
 *
 * <p>条件（{@link #conditionsMet}）：
 * <ul>
 *   <li>{@link #requiredBand 温度带要求} —— 发酵罐用它把同一份进料分到沼气 / 乙醇 / 醋酸（见 {@link FermentationKinetics}）；</li>
 *   <li>{@link #minFlowRate 热流率门槛} —— 灭菌罐这类「吃热流率」的机器的额外条件。</li>
 * </ul>
 */
public record BioRecipe(String id,
                        BioRecipeType type,
                        List<ItemIngredient> itemInputs,
                        List<FluidIngredient> fluidInputs,
                        List<ItemIngredient> itemOutputs,
                        List<FluidIngredient> fluidOutputs,
                        int baseTicks,
                        @Nullable FermentationKinetics.Band requiredBand,
                        double minFlowRate,
                        @Nullable Item catalyst) implements dev.znecby.stellar_evolution.recipe.MachineRecipe {

    /** 无催化剂的旧签名（保持既有配方写法不变）。 */
    public BioRecipe(String id, BioRecipeType type,
                     List<ItemIngredient> itemInputs, List<FluidIngredient> fluidInputs,
                     List<ItemIngredient> itemOutputs, List<FluidIngredient> fluidOutputs,
                     int baseTicks, @Nullable FermentationKinetics.Band requiredBand, double minFlowRate) {
        this(id, type, itemInputs, fluidInputs, itemOutputs, fluidOutputs,
                baseTicks, requiredBand, minFlowRate, null);
    }

    /**
     * 计数的物品原料 / 产物；{@code chance} 仅对产物有意义（<1.0 表示概率产出，默认必出）。
     * <p>{@code tag} 非空时表示「任意属于该标签的物品」（原料标签输入），
     * {@code resource} 只作为 JEI 展示的代表物品。
     */
    public record ItemIngredient(ItemResource resource, int count, double chance, @Nullable TagKey<Item> tag)
            implements dev.znecby.stellar_evolution.recipe.ItemIngredient {
        public ItemIngredient(ItemResource resource, int count) {
            this(resource, count, 1.0D, null);
        }

        public ItemIngredient(ItemResource resource, int count, double chance) {
            this(resource, count, chance, null);
        }

        /** 给 JEI / 命令看的一格物品堆。 */
        public ItemStack stack() {
            return resource.toStack(count);
        }
    }

    /** 计量的流体原料 / 产物。 */
    public record FluidIngredient(FluidResource resource, int amount)
            implements dev.znecby.stellar_evolution.recipe.FluidIngredient {
        /** 给 JEI / 命令看的一格流体堆。 */
        public FluidStack stack() {
            return resource.toStack(amount);
        }
    }

    /** 温度带 + 热流率门槛是否都满足。 */
    public boolean conditionsMet(FermentationKinetics.Band band, double flowRate) {
        if (requiredBand != null && requiredBand != band) {
            return false;
        }
        return flowRate >= minFlowRate;
    }

    /** 条件的紧凑描述（命令 / JEI 用）；无条件返回空串。 */
    public String describeConditions() {
        List<String> parts = new ArrayList<>();
        if (requiredBand != null) {
            parts.add(switch (requiredBand) {
                case ANAEROBIC -> "厌氧带（供能铜块 1 块）";
                case MESOPHILIC -> "中温带（供能铜块 2 块）";
                case THERMOPHILIC -> "高温带（供能铜块 ≥4 块）";
            });
        }
        if (minFlowRate > 0.0D) {
            parts.add("热流率 ≥" + (int) minFlowRate + " HP/t");
        }
        return String.join("，", parts);
    }

    /** 输入侧的可读描述。 */
    public String describeInputs() {
        return describe(itemInputs(), fluidInputs());
    }

    /** 输出侧的可读描述。 */
    public String describeOutputs() {
        return describe(itemOutputs(), fluidOutputs());
    }

    private static String describe(List<ItemIngredient> items, List<FluidIngredient> fluids) {
        List<String> parts = new ArrayList<>();
        for (ItemIngredient item : items) {
            String text = item.stack().getHoverName().getString() + " x" + item.count();
            if (item.chance() < 1.0D) {
                text += "（" + Math.round(item.chance() * 100) + "%）";
            }
            parts.add(text);
        }
        for (FluidIngredient fluid : fluids) {
            parts.add(fluid.stack().getHoverName().getString() + " " + fluid.amount() + "mB");
        }
        return parts.isEmpty() ? "—" : String.join(" + ", parts);
    }
}
