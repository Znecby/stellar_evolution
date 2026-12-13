package dev.znecby.stellar_evolution.petro;

import dev.znecby.stellar_evolution.recipe.FluidIngredient;
import dev.znecby.stellar_evolution.recipe.ItemIngredient;
import dev.znecby.stellar_evolution.recipe.MachineRecipe;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * 石化线的一行配方<strong>数据结构</strong>（P5 起代码表已删除，只剩记录定义）。
 *
 * <p>实际配方在 {@code data/stellar_evolution/recipe_data/petro/*.json}，由 {@code PetroRecipeJson#toRow()}
 * 构造成 {@link Row}；机器结算与 JEI 都读同一份快照（见 {@code PetroRecipes}）。
 *
 * <p>结构：
 * <ul>
 *   <li>{@link Row}：一行 = 多路流体 / 物品输入 → 多路流体 / 物品输出 + 一句展示文案；</li>
 *   <li><strong>全部行都是定值配方</strong>（进料多少、产出多少写在 JSON 里），网络热流率<strong>只决定倍速</strong>，
 *       不参与产率计算 —— 这样加速机制（堆热压差）才能线性生效。</li>
 * </ul>
 */
public final class PetroLine {
    /** 一行里的流体输入（量为 mB）。 */
    public record FluidIn(FluidResource resource, int amount) implements FluidIngredient {}
    /**
     * 一行里的物品输入（量为个数）。
     *
     * @param tag 非空时按<strong>物品标签</strong>匹配（{@code resource} 只作为 JEI 展示代表）
     */
    public record ItemIn(ItemResource resource, int count, @Nullable TagKey<Item> tag) implements ItemIngredient {
        /** 无标签的普通物品输入。 */
        public ItemIn(ItemResource resource, int count) {
            this(resource, count, null);
        }
    }
    /** 一行里的流体输出（量为 mB）。 */
    public record FluidOut(FluidResource resource, int amount) implements FluidIngredient {}
    /** 一行里的物品输出（量为个数）。 */
    public record ItemOut(ItemResource resource, int count) implements ItemIngredient {}

    /**
     * 一行配方。
     *
     * @param id 稳定 id（JEI 内联 id / 调试用）
     * @param kind 承载它的机种
     * @param note 展示文案（JEI 备注行 / {@code /se petro recipes}）
     * @param catalyst 可选<strong>催化剂</strong>：匹配时只检查输入容器里有没有，<strong>不消耗</strong>；
     *                 {@code null} = 无催化剂
     */
    public record Row(String id, PetroMachineKind kind, String note,
                      List<FluidIn> fluidIn, List<ItemIn> itemIn,
                      List<FluidOut> fluidOut, List<ItemOut> itemOut, Item catalyst)
            implements MachineRecipe {

        /** 无催化剂的重载。 */
        public Row(String id, PetroMachineKind kind, String note,
                   List<FluidIn> fluidIn, List<ItemIn> itemIn,
                   List<FluidOut> fluidOut, List<ItemOut> itemOut) {
            this(id, kind, note, fluidIn, itemIn, fluidOut, itemOut, null);
        }

        @Override
        public List<ItemIn> itemInputs() {
            return itemIn;
        }

        @Override
        public List<FluidIn> fluidInputs() {
            return fluidIn;
        }

        @Override
        public List<ItemOut> itemOutputs() {
            return itemOut;
        }

        @Override
        public List<FluidOut> fluidOutputs() {
            return fluidOut;
        }
    }

    private PetroLine() {}
}
