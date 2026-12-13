package dev.znecby.stellar_evolution.welding;

import dev.znecby.stellar_evolution.recipe.RecipeTable;
import dev.znecby.stellar_evolution.recipe.data.WeldingRecipeData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 焊接机的配方入口（P5 起<strong>数据包驱动</strong>，代码表已删除）。
 *
 * <p>一条配方：
 * <ul>
 *   <li><strong>最多 3 件物品输入</strong>（<strong>固定顺序</strong>，例如槽 0 钨板 / 槽 1 铜板 / 槽 2 钨板）；</li>
 *   <li><strong>最多 1 种流体输入</strong>（从机器<strong>正下方储罐</strong>抽，空配方表示不需要流体）；</li>
 *   <li>产物固定 1 份，放进<strong>正上方容器</strong>；</li>
 *   <li>{@code duration} 为 1.0 倍速下的周期刻数。</li>
 * </ul>
 * JSON 在 {@code data/stellar_evolution/recipe_data/welding/*.json}。
 */
public final class WeldingRecipes {
    /** 一条焊接配方：物品输入 + 可选流体 + 产物 + 周期 + 最低 / 基准热流率。 */
    public record Recipe(List<ItemStack> items, FluidStack fluid, ItemStack output, int duration,
                         double minFlowRate, double baseFlowRate) {}

    /** 命中结果：配方 + 「每个配方输入对应哪个料仓格」（重复材料不会错扣）。 */
    public record Match(Recipe recipe, int[] slots) {}

    /** 全部配方（服务端命令 / 导出用；输入与产物都是副本）。 */
    public static List<Recipe> all() {
        return copies(WeldingRecipeData.server().table());
    }

    /** JEI 展示用：读客户端资源包里的同一份配方。 */
    public static List<Recipe> clientAll() {
        return copies(WeldingRecipeData.client().table());
    }

    private static List<Recipe> copies(RecipeTable<Recipe> table) {
        List<Recipe> out = new ArrayList<>(table.entries().size());
        for (Recipe recipe : table.entries()) {
            List<ItemStack> items = new ArrayList<>(recipe.items().size());
            for (ItemStack stack : recipe.items()) {
                items.add(stack.copy());
            }
            out.add(new Recipe(List.copyOf(items), recipe.fluid().copy(), recipe.output().copy(), recipe.duration(),
                    recipe.minFlowRate(), recipe.baseFlowRate()));
        }
        return out;
    }

    /**
     * 按<strong>固定顺序</strong>匹配物品（不看流体）——示例配方必须槽 0 钨板 / 槽 1 铜板 / 槽 2 钨板。
     * <p>配方不足 3 件时，后续槽必须为空；槽内数量必须<strong>达到</strong>配方要求（多放不扣多余）。
     *
     * @param slots 料仓三格（可含空）
     * @return 命中结果；没有配方则 {@code null}
     */
    @Nullable
    public static Match findByItems(NonNullList<ItemStack> slots) {
        Recipe recipe = WeldingRecipeData.server().table().firstMatch(candidate -> itemsMatch(candidate, slots));
        if (recipe == null) {
            return null;
        }
        int[] order = new int[recipe.items().size()];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }
        return new Match(recipe, order);
    }

    private static boolean itemsMatch(Recipe recipe, NonNullList<ItemStack> slots) {
        if (recipe.items().size() > slots.size()) {
            return false;
        }
        for (int i = 0; i < slots.size(); i++) {
            ItemStack want = i < recipe.items().size() ? recipe.items().get(i) : ItemStack.EMPTY;
            if (!ItemStack.isSameItemSameComponents(slots.get(i), want)
                    || slots.get(i).getCount() < want.getCount()) {
                return false;
            }
        }
        return true;
    }

    /** 配方流体需求是否满足（空需求恒满足）。 */
    public static boolean fluidMatches(Recipe recipe, FluidStack tankFluid) {
        FluidStack required = recipe.fluid();
        if (required.isEmpty()) {
            return true;
        }
        return FluidStack.isSameFluidSameComponents(tankFluid, required)
                && tankFluid.getAmount() >= required.getAmount();
    }

    private WeldingRecipes() {}
}
